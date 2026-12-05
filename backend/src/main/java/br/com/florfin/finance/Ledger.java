package br.com.florfin.finance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeSet;
import java.util.UUID;

import br.com.florfin.account.Account;
import br.com.florfin.card.Card;
import br.com.florfin.card.InvoicePayment;
import br.com.florfin.common.Kind;
import br.com.florfin.common.Money;
import br.com.florfin.transaction.Transaction;
import br.com.florfin.transaction.TransactionStatus;

/**
 * Motor de cálculo financeiro de um usuário. Recebe os dados já carregados e não acessa o banco,
 * para poder ser testado de forma isolada. As regras estão documentadas em
 * docs/ciclos/ciclo-1-regras-financeiras.md.
 */
public final class Ledger {

    public enum InvoiceStatus {
        ABERTA,
        FECHADA,
        PAGA,
        ATRASADA
    }

    public record Invoice(
            Card card,
            YearMonth month,
            LocalDate closingDate,
            LocalDate dueDate,
            BigDecimal total,
            InvoiceStatus status,
            InvoicePayment payment) {

        /** Quanto ainda falta pagar. Uma fatura paga não compromete mais nada. */
        public BigDecimal remaining() {
            return payment != null ? Money.ZERO : total;
        }
    }

    /** Entrada ou saída futura (ou atrasada) que afeta a projeção. Valor positivo entra, negativo sai. */
    public record Event(LocalDate date, BigDecimal signedAmount, String description, UUID transactionId, Invoice invoice) {
    }

    private final LocalDate today;
    private final List<Account> accounts;
    private final List<Card> cards;
    private final List<Transaction> transactions;
    private final List<InvoicePayment> payments;

    public Ledger(LocalDate today, List<Account> accounts, List<Card> cards, List<Transaction> transactions,
            List<InvoicePayment> payments) {
        this.today = today;
        this.accounts = accounts;
        this.cards = cards;
        this.transactions = transactions;
        this.payments = payments;
    }

    public LocalDate today() {
        return today;
    }

    // ---------------------------------------------------------------- saldos

    /**
     * Saldo calculado da conta: saldo informado + movimentações concluídas a partir da data do saldo
     * informado + pagamentos de fatura feitos pela conta.
     */
    public BigDecimal accountBalance(Account account) {
        return accountBalanceAt(account, LocalDate.MAX);
    }

    public BigDecimal accountBalanceAt(Account account, LocalDate date) {
        BigDecimal balance = account.getInitialBalance();
        for (Transaction tx : transactions) {
            if (!tx.isCardPurchase()
                    && tx.getStatus() == TransactionStatus.CONCLUIDA
                    && account.getId().equals(tx.getAccountId())
                    && !tx.getSettledDate().isBefore(account.getBalanceDate())
                    && !tx.getSettledDate().isAfter(date)) {
                balance = balance.add(signed(tx.getKind(), tx.getAmount()));
            }
        }
        for (InvoicePayment payment : payments) {
            if (account.getId().equals(payment.getAccountId())
                    && !payment.getPaidDate().isBefore(account.getBalanceDate())
                    && !payment.getPaidDate().isAfter(date)) {
                balance = balance.subtract(payment.getAmount());
            }
        }
        return Money.of(balance);
    }

    /** Soma dos saldos calculados das contas ativas. */
    public BigDecimal currentBalance() {
        return Money.of(activeAccounts().stream()
                .map(this::accountBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    /** Saldo ao fim de um dia passado, considerando só contas cujo saldo informado já existia. */
    public BigDecimal balanceAt(LocalDate date) {
        return Money.of(activeAccounts().stream()
                .filter(account -> !account.getBalanceDate().isAfter(date))
                .map(account -> accountBalanceAt(account, date))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private List<Account> activeAccounts() {
        return accounts.stream().filter(account -> !account.isArchived()).toList();
    }

    // ---------------------------------------------------------------- faturas

    public Invoice invoice(Card card, YearMonth month) {
        var cycle = card.cycle();
        BigDecimal total = transactions.stream()
                .filter(tx -> card.getId().equals(tx.getCardId()) && month.equals(tx.getInvoiceYearMonth()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        InvoicePayment payment = payments.stream()
                .filter(p -> p.getCardId().equals(card.getId()) && p.getInvoice().equals(month))
                .findFirst()
                .orElse(null);
        LocalDate closing = cycle.closingDate(month);
        LocalDate due = cycle.dueDate(month);
        InvoiceStatus status;
        if (payment != null) {
            status = InvoiceStatus.PAGA;
        } else if (today.isBefore(closing)) {
            status = InvoiceStatus.ABERTA;
        } else if (today.isAfter(due) && total.signum() > 0) {
            status = InvoiceStatus.ATRASADA;
        } else {
            status = InvoiceStatus.FECHADA;
        }
        return new Invoice(card, month, closing, due, Money.of(total), status, payment);
    }

    /** Todas as faturas que têm compras ou pagamento, mais a fatura atual, em ordem de mês. */
    public List<Invoice> invoices(Card card) {
        TreeSet<YearMonth> months = new TreeSet<>();
        months.add(card.cycle().invoiceFor(today));
        transactions.stream()
                .filter(tx -> card.getId().equals(tx.getCardId()))
                .map(Transaction::getInvoiceYearMonth)
                .forEach(months::add);
        payments.stream()
                .filter(p -> p.getCardId().equals(card.getId()))
                .map(InvoicePayment::getInvoice)
                .forEach(months::add);
        return months.stream().map(month -> invoice(card, month)).toList();
    }

    /** Fatura que recebe compras feitas hoje. */
    public Invoice currentInvoice(Card card) {
        return invoice(card, card.cycle().invoiceFor(today));
    }

    /** Limite disponível: limite total menos tudo o que ainda não foi pago, inclusive parcelas futuras. */
    public BigDecimal availableLimit(Card card) {
        BigDecimal used = invoices(card).stream()
                .map(Invoice::remaining)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Money.of(card.getCreditLimit().subtract(used));
    }

    // ---------------------------------------------------------------- projeção

    /**
     * Entradas e saídas ainda não concluídas. Itens atrasados são tratados como se acontecessem hoje,
     * porque continuam comprometendo o saldo.
     */
    public List<Event> pendingEvents() {
        List<Event> events = new ArrayList<>();
        for (Transaction tx : transactions) {
            if (!tx.isCardPurchase() && tx.getStatus() == TransactionStatus.PENDENTE) {
                events.add(new Event(atLeastToday(tx.getDueDate()), signed(tx.getKind(), tx.getAmount()),
                        tx.getDescription(), tx.getId(), null));
            }
        }
        for (Card card : cards) {
            for (Invoice invoice : invoices(card)) {
                if (invoice.payment() == null && invoice.total().signum() > 0) {
                    events.add(new Event(atLeastToday(invoice.dueDate()), invoice.total().negate(),
                            "Fatura " + card.getName(), null, invoice));
                }
            }
        }
        events.sort(Comparator.comparing(Event::date));
        return events;
    }

    /** Saldo projetado ao fim do dia informado (hoje ou depois). */
    public BigDecimal projectionAt(LocalDate date) {
        BigDecimal result = currentBalance();
        for (Event event : pendingEvents()) {
            if (!event.date().isAfter(date)) {
                result = result.add(event.signedAmount());
            }
        }
        return Money.of(result);
    }

    /** Saldo ao fim de cada dia do período: real para dias passados, projetado de hoje em diante. */
    public Map<LocalDate, BigDecimal> dailyBalance(LocalDate from, LocalDate to) {
        Map<LocalDate, BigDecimal> result = new HashMap<>();
        List<Event> events = pendingEvents();
        BigDecimal projected = currentBalance();
        int eventIndex = 0;
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            if (day.isBefore(today)) {
                result.put(day, balanceAt(day));
                continue;
            }
            while (eventIndex < events.size() && !events.get(eventIndex).date().isAfter(day)) {
                projected = projected.add(events.get(eventIndex).signedAmount());
                eventIndex++;
            }
            result.put(day, Money.of(projected));
        }
        return result;
    }

    /**
     * Valor disponível para gastar no mês: o saldo atual das contas menos tudo o que ainda precisa ser
     * pago até o fim do mês (despesas pendentes, atrasadas e faturas em aberto). Receitas previstas
     * não entram: só contam depois de recebidas. Para meses passados, não se aplica.
     */
    public Optional<BigDecimal> availableToSpend(YearMonth month) {
        LocalDate end = month.atEndOfMonth();
        if (end.isBefore(today)) {
            return Optional.empty();
        }
        return Optional.of(Money.of(currentBalance().subtract(committedUntil(end))));
    }

    /** Tudo o que ainda precisa ser pago até a data, incluindo atrasos. Cada compromisso entra uma vez. */
    public BigDecimal committedUntil(LocalDate end) {
        return Money.of(pendingEvents().stream()
                .filter(event -> event.signedAmount().signum() < 0 && !event.date().isAfter(end))
                .map(event -> event.signedAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    /** Despesa ou fatura a pagar mais próxima, pela data de vencimento. Atrasadas vêm primeiro. */
    public record Due(LocalDate dueDate, BigDecimal amount, String description, Transaction transaction,
            Invoice invoice) {
    }

    public Optional<Due> nextDue() {
        List<Due> dues = new ArrayList<>();
        for (Transaction tx : transactions) {
            if (!tx.isCardPurchase() && tx.getKind() == Kind.DESPESA && tx.getStatus() == TransactionStatus.PENDENTE) {
                dues.add(new Due(tx.getDueDate(), tx.getAmount(), tx.getDescription(), tx, null));
            }
        }
        for (Card card : cards) {
            for (Invoice invoice : invoices(card)) {
                if (invoice.payment() == null && invoice.total().signum() > 0) {
                    dues.add(new Due(invoice.dueDate(), invoice.total(), "Fatura " + card.getName(), null, invoice));
                }
            }
        }
        return dues.stream().min(Comparator.comparing(Due::dueDate));
    }

    // ---------------------------------------------------------------- contas

    /** Receitas ainda previstas para a conta no mês. Não fazem parte do saldo até serem recebidas. */
    public BigDecimal expectedIncome(Account account, YearMonth month) {
        return Money.of(transactions.stream()
                .filter(tx -> tx.getKind() == Kind.RECEITA && tx.getStatus() == TransactionStatus.PENDENTE)
                .filter(tx -> account.getId().equals(tx.getAccountId()))
                .filter(tx -> YearMonth.from(tx.getDueDate()).equals(month))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    /** Data da próxima receita prevista para a conta (atrasadas incluídas). */
    public Optional<LocalDate> nextIncomeDate(Account account) {
        return transactions.stream()
                .filter(tx -> tx.getKind() == Kind.RECEITA && tx.getStatus() == TransactionStatus.PENDENTE)
                .filter(tx -> account.getId().equals(tx.getAccountId()))
                .map(Transaction::getDueDate)
                .min(Comparator.naturalOrder());
    }

    /** Se algo já foi pago ou recebido pela conta: nesse caso ela não pode ser excluída, só arquivada. */
    public boolean hasMovements(Account account) {
        return transactions.stream().anyMatch(tx -> !tx.isCardPurchase()
                        && tx.getStatus() == TransactionStatus.CONCLUIDA && account.getId().equals(tx.getAccountId()))
                || payments.stream().anyMatch(payment -> account.getId().equals(payment.getAccountId()));
    }

    /** Parcelas no cartão em faturas ainda não pagas depois do mês informado. */
    public BigDecimal futureInstallments(Card card, YearMonth after) {
        return Money.of(invoices(card).stream()
                .filter(invoice -> invoice.payment() == null && invoice.month().isAfter(after))
                .flatMap(invoice -> transactions.stream()
                        .filter(tx -> card.getId().equals(tx.getCardId()) && tx.getInstallmentPlanId() != null
                                && invoice.month().equals(tx.getInvoiceYearMonth())))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    // ---------------------------------------------------------------- resumo do mês

    public record MonthSummary(
            BigDecimal incomeReceived,
            BigDecimal incomeExpected,
            BigDecimal expensesPaid,
            BigDecimal expensesPending,
            BigDecimal committed,
            BigDecimal overdue) {
    }

    /**
     * Resumo pelo mês de vencimento. Compras no cartão entram pelo valor da fatura que vence no mês,
     * nunca compra a compra, para não contar a mesma despesa duas vezes.
     */
    public MonthSummary summary(YearMonth month) {
        BigDecimal incomeReceived = BigDecimal.ZERO;
        BigDecimal incomeExpected = BigDecimal.ZERO;
        BigDecimal expensesPaid = BigDecimal.ZERO;
        BigDecimal expensesPending = BigDecimal.ZERO;
        BigDecimal overdue = BigDecimal.ZERO;

        for (Transaction tx : transactions) {
            if (tx.isCardPurchase()) {
                continue;
            }
            boolean inMonth = YearMonth.from(tx.getDueDate()).equals(month);
            boolean done = tx.getStatus() == TransactionStatus.CONCLUIDA;
            if (tx.getKind() == Kind.RECEITA && inMonth) {
                if (done) {
                    incomeReceived = incomeReceived.add(tx.getAmount());
                } else {
                    incomeExpected = incomeExpected.add(tx.getAmount());
                }
            } else if (tx.getKind() == Kind.DESPESA) {
                if (inMonth && done) {
                    expensesPaid = expensesPaid.add(tx.getAmount());
                } else if (inMonth) {
                    expensesPending = expensesPending.add(tx.getAmount());
                }
                if (tx.isOverdue(today)) {
                    overdue = overdue.add(tx.getAmount());
                }
            }
        }
        for (Card card : cards) {
            for (Invoice invoice : invoices(card)) {
                boolean dueInMonth = YearMonth.from(invoice.dueDate()).equals(month);
                if (dueInMonth && invoice.payment() != null) {
                    expensesPaid = expensesPaid.add(invoice.payment().getAmount());
                } else if (dueInMonth) {
                    expensesPending = expensesPending.add(invoice.total());
                }
                if (invoice.status() == InvoiceStatus.ATRASADA) {
                    overdue = overdue.add(invoice.total());
                }
            }
        }
        // Comprometido: tudo o que ainda precisa ser pago até o fim do mês, incluindo atrasos de meses anteriores.
        LocalDate end = month.atEndOfMonth();
        BigDecimal committed = committedUntil(end);
        if (end.isBefore(today)) {
            committed = BigDecimal.ZERO;
        }
        return new MonthSummary(Money.of(incomeReceived), Money.of(incomeExpected), Money.of(expensesPaid),
                Money.of(expensesPending), Money.of(committed), Money.of(overdue));
    }

    // ---------------------------------------------------------------- auxiliares

    public List<Transaction> transactions() {
        return transactions;
    }

    public List<Card> cards() {
        return cards;
    }

    public List<Account> accounts() {
        return accounts;
    }

    public Optional<Card> card(UUID id) {
        return cards.stream().filter(card -> Objects.equals(card.getId(), id)).findFirst();
    }

    private LocalDate atLeastToday(LocalDate date) {
        return date.isBefore(today) ? today : date;
    }

    static BigDecimal signed(Kind kind, BigDecimal amount) {
        return kind == Kind.RECEITA ? amount : amount.negate();
    }
}
