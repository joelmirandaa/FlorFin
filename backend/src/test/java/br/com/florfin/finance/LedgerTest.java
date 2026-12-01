package br.com.florfin.finance;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.florfin.account.Account;
import br.com.florfin.account.AccountType;
import br.com.florfin.card.Card;
import br.com.florfin.card.InvoicePayment;
import br.com.florfin.common.Kind;
import br.com.florfin.transaction.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LedgerTest {

    private static final UUID USER = UUID.randomUUID();
    private static final LocalDate TODAY = LocalDate.of(2026, 3, 10);

    private Account account;
    private Card card;
    private final List<Transaction> transactions = new ArrayList<>();
    private final List<InvoicePayment> payments = new ArrayList<>();

    @BeforeEach
    void setUp() {
        account = new Account(USER);
        account.setName("Banco");
        account.setType(AccountType.CORRENTE);
        account.setInitialBalance(new BigDecimal("1000.00"));
        account.setBalanceDate(LocalDate.of(2026, 3, 1));

        card = new Card(USER);
        card.setName("Cartão");
        card.setCreditLimit(new BigDecimal("2000.00"));
        card.setClosingDay(5);
        card.setDueDay(12);
    }

    private Ledger ledger() {
        return new Ledger(TODAY, List.of(account), List.of(card), transactions, payments);
    }

    private Transaction tx(Kind kind, String amount, LocalDate date) {
        Transaction tx = new Transaction(USER, kind);
        tx.setDescription(kind + " " + amount);
        tx.setAmount(new BigDecimal(amount));
        tx.setDueDate(date);
        tx.setAccountId(account.getId());
        transactions.add(tx);
        return tx;
    }

    private Transaction purchase(String amount, LocalDate date) {
        Transaction tx = new Transaction(USER, Kind.DESPESA);
        tx.setDescription("Compra " + amount);
        tx.setAmount(new BigDecimal(amount));
        tx.setDueDate(date);
        tx.setCardId(card.getId());
        tx.setInvoiceYearMonth(card.cycle().invoiceFor(date));
        transactions.add(tx);
        return tx;
    }

    @Test
    void saldoAtualSoConsideraMovimentacoesConcluidas() {
        tx(Kind.RECEITA, "500.00", LocalDate.of(2026, 3, 5)).settle(LocalDate.of(2026, 3, 5), account.getId());
        tx(Kind.DESPESA, "200.00", LocalDate.of(2026, 3, 6)).settle(LocalDate.of(2026, 3, 6), account.getId());
        tx(Kind.DESPESA, "300.00", LocalDate.of(2026, 3, 20));

        assertThat(ledger().currentBalance()).isEqualByComparingTo("1300.00");
    }

    @Test
    void movimentacaoAnteriorAoSaldoInformadoNaoEContadaDeNovo() {
        tx(Kind.DESPESA, "100.00", LocalDate.of(2026, 2, 20)).settle(LocalDate.of(2026, 2, 20), account.getId());

        assertThat(ledger().currentBalance()).isEqualByComparingTo("1000.00");
    }

    @Test
    void pagarDespesaNaoDescontaDuasVezes() {
        Transaction bill = tx(Kind.DESPESA, "300.00", LocalDate.of(2026, 3, 20));
        BigDecimal before = ledger().projectionAt(LocalDate.of(2026, 3, 31));

        bill.settle(TODAY, account.getId());

        Ledger after = ledger();
        assertThat(after.currentBalance()).isEqualByComparingTo("700.00");
        assertThat(after.projectionAt(LocalDate.of(2026, 3, 31))).isEqualByComparingTo(before);
    }

    @Test
    void projecaoRespeitaAsDatas() {
        tx(Kind.DESPESA, "800.00", LocalDate.of(2026, 3, 15));
        tx(Kind.RECEITA, "1500.00", LocalDate.of(2026, 3, 25));

        Ledger ledger = ledger();
        assertThat(ledger.projectionAt(LocalDate.of(2026, 3, 14))).isEqualByComparingTo("1000.00");
        assertThat(ledger.projectionAt(LocalDate.of(2026, 3, 15))).isEqualByComparingTo("200.00");
        assertThat(ledger.projectionAt(LocalDate.of(2026, 3, 31))).isEqualByComparingTo("1700.00");
    }

    @Test
    void disponivelParaGastarEOMenorSaldoDoMes() {
        tx(Kind.DESPESA, "800.00", LocalDate.of(2026, 3, 15));
        tx(Kind.RECEITA, "1500.00", LocalDate.of(2026, 3, 25));

        assertThat(ledger().availableToSpend(YearMonth.of(2026, 3))).hasValueSatisfying(
                value -> assertThat(value).isEqualByComparingTo("200.00"));
    }

    @Test
    void despesaAtrasadaContinuaComprometendoOSaldo() {
        tx(Kind.DESPESA, "150.00", LocalDate.of(2026, 3, 2));

        Ledger ledger = ledger();
        assertThat(ledger.projectionAt(TODAY)).isEqualByComparingTo("850.00");
        assertThat(ledger.summary(YearMonth.of(2026, 3)).overdue()).isEqualByComparingTo("150.00");
    }

    @Test
    void compraNoCartaoSoSaiDaContaNoPagamentoDaFatura() {
        purchase("120.00", LocalDate.of(2026, 3, 8));
        purchase("80.00", LocalDate.of(2026, 3, 9));

        Ledger ledger = ledger();
        Ledger.Invoice invoice = ledger.invoice(card, YearMonth.of(2026, 4));
        assertThat(invoice.total()).isEqualByComparingTo("200.00");
        assertThat(invoice.dueDate()).isEqualTo(LocalDate.of(2026, 4, 12));
        assertThat(ledger.currentBalance()).isEqualByComparingTo("1000.00");
        assertThat(ledger.projectionAt(LocalDate.of(2026, 4, 30))).isEqualByComparingTo("800.00");
        assertThat(ledger.availableLimit(card)).isEqualByComparingTo("1800.00");

        payments.add(new InvoicePayment(USER, card.getId(), YearMonth.of(2026, 4), new BigDecimal("200.00"),
                LocalDate.of(2026, 4, 12), account.getId()));

        Ledger paid = new Ledger(LocalDate.of(2026, 4, 13), List.of(account), List.of(card), transactions, payments);
        assertThat(paid.currentBalance()).isEqualByComparingTo("800.00");
        assertThat(paid.projectionAt(LocalDate.of(2026, 4, 30))).isEqualByComparingTo("800.00");
        assertThat(paid.availableLimit(card)).isEqualByComparingTo("2000.00");
    }

    @Test
    void resumoContaFaturaUmaVezSoPeloVencimento() {
        purchase("120.00", LocalDate.of(2026, 3, 1));
        tx(Kind.DESPESA, "50.00", LocalDate.of(2026, 3, 20));

        Ledger.MonthSummary march = ledger().summary(YearMonth.of(2026, 3));
        assertThat(march.expensesPending()).isEqualByComparingTo("170.00");
        assertThat(march.committed()).isEqualByComparingTo("170.00");
    }

    @Test
    void faturaVencidaSemPagamentoFicaAtrasada() {
        purchase("60.00", LocalDate.of(2026, 2, 1));

        Ledger.Invoice february = ledger().invoice(card, YearMonth.of(2026, 2));
        assertThat(february.status()).isEqualTo(Ledger.InvoiceStatus.ATRASADA);
    }

    @Test
    void contaArquivadaNaoEntraNoSaldo() {
        account.setArchived(true);

        assertThat(ledger().currentBalance()).isEqualByComparingTo("0.00");
    }
}
