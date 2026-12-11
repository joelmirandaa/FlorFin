package br.com.florfin.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import br.com.florfin.card.Card;
import br.com.florfin.common.BusinessException;
import br.com.florfin.common.Kind;
import br.com.florfin.common.Money;
import br.com.florfin.common.NotFoundException;
import br.com.florfin.finance.OwnedRefs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    public enum Scope {
        /** Só este lançamento. */
        ONE,
        /** Este e os próximos da mesma recorrência. */
        FOLLOWING
    }

    public record TransactionData(
            Kind kind,
            String description,
            BigDecimal amount,
            LocalDate date,
            UUID categoryId,
            UUID accountId,
            UUID cardId,
            Frequency frequency,
            boolean settled,
            LocalDate settledDate) {
    }

    private final TransactionRepository transactions;
    private final OwnedRefs refs;
    private final int horizonMonths;

    public TransactionService(TransactionRepository transactions, OwnedRefs refs,
            @Value("${florfin.recurrence-horizon-months}") int horizonMonths) {
        this.transactions = transactions;
        this.refs = refs;
        this.horizonMonths = horizonMonths;
    }

    @Transactional(readOnly = true)
    public Transaction get(UUID userId, UUID id) {
        return transactions.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Lançamento não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Transaction> list(UUID userId, LocalDate from, LocalDate to) {
        return transactions.findByUserIdAndDueDateBetweenOrderByDueDateAscDescriptionAsc(userId, from, to);
    }

    /**
     * Cria um lançamento. Se for recorrente, gera as ocorrências até o horizonte configurado
     * (12 meses; anual gera 3 anos), todas ligadas pelo mesmo seriesId.
     */
    @Transactional
    public List<Transaction> create(UUID userId, TransactionData data) {
        Frequency frequency = data.frequency() == null ? Frequency.UNICA : data.frequency();
        Card card = data.cardId() == null ? null : refs.card(userId, data.cardId());
        if (card != null && data.kind() != Kind.DESPESA) {
            throw new BusinessException("Só despesas podem ser lançadas no cartão.");
        }
        if (card != null && data.settled()) {
            throw new BusinessException("Compras no cartão são pagas pela fatura.");
        }
        UUID categoryId = refs.optionalCategory(userId, data.categoryId(), data.kind());
        UUID accountId = refs.optionalAccount(userId, data.accountId());
        if (data.kind() == Kind.RECEITA) {
            requireOneOffIncome(accountId, frequency, data.settled());
        }
        if (data.settled() && accountId == null) {
            throw new BusinessException("Escolha a carteira em que o valor entrou ou saiu.");
        }
        LocalDate settledDate = data.settledDate() == null ? LocalDate.now() : data.settledDate();
        if (data.settled()) {
            requireNotFuture(settledDate);
        }

        int count = occurrences(frequency);
        UUID seriesId = frequency == Frequency.UNICA ? null : UUID.randomUUID();
        List<Transaction> created = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Transaction tx = new Transaction(userId, data.kind());
            tx.setDescription(data.description().trim());
            tx.setAmount(Money.of(data.amount()));
            tx.setDueDate(frequency.occurrence(data.date(), i));
            tx.setFrequency(frequency);
            tx.setSeriesId(seriesId);
            tx.setCategoryId(categoryId);
            if (card != null) {
                tx.setCardId(card.getId());
                tx.setInvoiceYearMonth(card.cycle().invoiceFor(tx.getDueDate()));
            } else {
                tx.setAccountId(accountId);
            }
            if (i == 0 && data.settled()) {
                tx.settle(settledDate, accountId);
            }
            created.add(transactions.save(tx));
        }
        return created;
    }

    /**
     * Atualiza um lançamento. Com o escopo FOLLOWING, descrição, valor, categoria, conta e cartão valem
     * também para as próximas ocorrências ainda pendentes; a data muda só neste lançamento.
     */
    @Transactional
    public Transaction update(UUID userId, UUID id, TransactionData data, Scope scope) {
        Transaction tx = get(userId, id);
        if (tx.getKind() != data.kind()) {
            throw new BusinessException("Não é possível transformar uma receita em despesa. Exclua e crie de novo.");
        }
        Card card = data.cardId() == null ? null : refs.card(userId, data.cardId());
        if (tx.getInstallmentPlanId() != null && !Objects.equals(tx.getCardId(), data.cardId())) {
            throw new BusinessException("Para mudar o cartão de um parcelamento, exclua e cadastre de novo.");
        }
        if (card != null && tx.getStatus() == TransactionStatus.CONCLUIDA) {
            throw new BusinessException("Reabra o lançamento antes de movê-lo para um cartão.");
        }
        UUID categoryId = refs.optionalCategory(userId, data.categoryId(), data.kind());
        UUID accountId = refs.optionalAccount(userId, data.accountId());
        if (card == null && accountId == null && tx.getStatus() == TransactionStatus.CONCLUIDA) {
            // Um lançamento concluído sem conta sumiria do saldo sem estorno visível.
            throw new BusinessException(tx.getKind() == Kind.RECEITA
                    ? "Esta receita já foi recebida: escolha a conta em que o valor entrou."
                    : "Esta despesa já foi paga: escolha a conta de onde o valor saiu.");
        }

        tx.setDueDate(data.date());
        List<Transaction> targets = new ArrayList<>();
        targets.add(tx);
        if (scope == Scope.FOLLOWING && tx.getSeriesId() != null) {
            transactions.findByUserIdAndSeriesIdAndDueDateGreaterThanEqual(userId, tx.getSeriesId(), tx.getDueDate())
                    .stream()
                    .filter(other -> !other.getId().equals(tx.getId()))
                    .filter(other -> other.getStatus() == TransactionStatus.PENDENTE)
                    .forEach(targets::add);
        }
        for (Transaction target : targets) {
            target.setDescription(data.description().trim());
            target.setAmount(Money.of(data.amount()));
            target.setCategoryId(categoryId);
            if (card != null) {
                target.setCardId(card.getId());
                target.setAccountId(null);
                target.setInvoiceYearMonth(card.cycle().invoiceFor(target.getDueDate()));
            } else {
                target.setCardId(null);
                target.setInvoiceYearMonth(null);
                target.setAccountId(accountId);
            }
        }
        return tx;
    }

    @Transactional
    public void delete(UUID userId, UUID id, Scope scope) {
        Transaction tx = get(userId, id);
        if (tx.getInstallmentPlanId() != null) {
            throw new BusinessException("Esta é uma parcela. Para excluir, use a tela de parcelamentos.");
        }
        // Excluir um lançamento concluído desfaz o efeito dele no saldo: como o saldo é calculado a partir
        // dos lançamentos, não sobra nenhuma movimentação para estornar à parte.
        transactions.delete(tx);
        if (scope == Scope.FOLLOWING && tx.getSeriesId() != null) {
            // Das próximas ocorrências, só as pendentes saem: o que já foi pago ou recebido é histórico.
            deletePendingSeries(userId, tx.getSeriesId(), tx.getDueDate());
        }
    }

    /**
     * Cria a série de receitas previstas do recebimento regular de uma conta (ex.: salário todo dia 5).
     * As ocorrências ficam pendentes: só entram no saldo quando o recebimento é confirmado.
     */
    @Transactional
    public List<Transaction> createIncomeSeries(UUID userId, UUID accountId, UUID seriesId, String description,
            BigDecimal amount, Frequency frequency, LocalDate firstDate, LocalDate notBefore) {
        // As datas partem sempre da primeira ocorrência (ex.: todo dia 31 volta ao 31 nos meses longos);
        // notBefore pula as ocorrências que já existem ou já passaram.
        int start = 0;
        while (frequency != Frequency.UNICA && frequency.occurrence(firstDate, start).isBefore(notBefore)) {
            start++;
        }
        List<Transaction> created = new ArrayList<>();
        for (int i = start; i < start + occurrences(frequency); i++) {
            Transaction tx = new Transaction(userId, Kind.RECEITA);
            tx.setDescription(description);
            tx.setAmount(Money.of(amount));
            tx.setDueDate(frequency.occurrence(firstDate, i));
            tx.setFrequency(frequency);
            tx.setSeriesId(seriesId);
            tx.setAccountId(accountId);
            created.add(transactions.save(tx));
        }
        return created;
    }

    /** Exclui as ocorrências ainda pendentes de uma série a partir da data. As concluídas ficam no histórico. */
    @Transactional
    public void deletePendingSeries(UUID userId, UUID seriesId, LocalDate from) {
        transactions.deleteAll(transactions.findByUserIdAndSeriesIdAndDueDateGreaterThanEqual(userId, seriesId, from)
                .stream()
                .filter(other -> other.getStatus() == TransactionStatus.PENDENTE)
                .toList());
    }

    /** Marca como paga (despesa) ou recebida (receita). O valor efetivo pode ser diferente do previsto. */
    @Transactional
    public Transaction settle(UUID userId, UUID id, LocalDate date, UUID accountId, BigDecimal amount) {
        Transaction tx = get(userId, id);
        if (tx.isCardPurchase()) {
            throw new BusinessException("Compras no cartão são pagas pela fatura.");
        }
        if (tx.getStatus() == TransactionStatus.CONCLUIDA) {
            throw new BusinessException(tx.getKind() == Kind.RECEITA
                    ? "Esta receita já foi marcada como recebida."
                    : "Esta despesa já foi marcada como paga.");
        }
        UUID account = refs.account(userId, accountId != null ? accountId : requireAccount(tx)).getId();
        if (amount != null) {
            tx.setAmount(Money.of(amount));
        }
        LocalDate settledDate = date == null ? LocalDate.now() : date;
        requireNotFuture(settledDate);
        tx.settle(settledDate, account);
        return tx;
    }

    @Transactional
    public Transaction reopen(UUID userId, UUID id) {
        Transaction tx = get(userId, id);
        if (tx.getStatus() != TransactionStatus.CONCLUIDA) {
            throw new BusinessException("Este lançamento ainda está pendente.");
        }
        tx.reopen();
        return tx;
    }

    private int occurrences(Frequency frequency) {
        return switch (frequency) {
            case UNICA -> 1;
            case MENSAL -> horizonMonths;
            case SEMANAL -> horizonMonths * 52 / 12;
            case QUINZENAL -> horizonMonths * 26 / 12;
            case ANUAL -> 3;
        };
    }

    /** Pagamento e recebimento registram algo que já aconteceu: a data não pode ser no futuro. */
    /**
     * Receita lançada à mão é sempre avulsa (um Pix, um trabalho extra): registrada quando o dinheiro entra,
     * numa carteira, sem repetição. O que entra regularmente (salário, auxílio) é configurado na carteira.
     */
    private static void requireOneOffIncome(UUID accountId, Frequency frequency, boolean settled) {
        if (accountId == null) {
            throw new BusinessException("Escolha a carteira em que o dinheiro entrou.");
        }
        if (frequency != Frequency.UNICA) {
            throw new BusinessException("Receitas avulsas não se repetem. Para um valor regular, como salário ou "
                    + "auxílio, configure o recebimento na carteira.");
        }
        if (!settled) {
            throw new BusinessException("Registre a receita quando o dinheiro entrar, com a data em que você recebeu.");
        }
    }

    private static void requireNotFuture(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new BusinessException("A data não pode ser no futuro. Marque como pago ou recebido quando acontecer.");
        }
    }

    private static UUID requireAccount(Transaction tx) {
        if (tx.getAccountId() == null) {
            throw new BusinessException("Escolha a carteira em que o valor entrou ou saiu.");
        }
        return tx.getAccountId();
    }
}
