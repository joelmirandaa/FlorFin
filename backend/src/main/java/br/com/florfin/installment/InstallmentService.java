package br.com.florfin.installment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.florfin.card.Card;
import br.com.florfin.common.BusinessException;
import br.com.florfin.common.Kind;
import br.com.florfin.common.Money;
import br.com.florfin.common.NotFoundException;
import br.com.florfin.finance.OwnedRefs;
import br.com.florfin.transaction.Frequency;
import br.com.florfin.transaction.Transaction;
import br.com.florfin.transaction.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InstallmentService {

    public record InstallmentData(Kind kind, String description, BigDecimal totalAmount, int installments,
            LocalDate firstDate, Frequency frequency, UUID accountId, UUID cardId, UUID categoryId) {
    }

    private final InstallmentPlanRepository plans;
    private final TransactionRepository transactions;
    private final OwnedRefs refs;

    public InstallmentService(InstallmentPlanRepository plans, TransactionRepository transactions, OwnedRefs refs) {
        this.plans = plans;
        this.transactions = transactions;
        this.refs = refs;
    }

    /**
     * Divide o total em parcelas iguais arredondadas para baixo; a diferença de centavos vai para a
     * última parcela, para que a soma das parcelas seja exatamente o total.
     */
    public static List<BigDecimal> split(BigDecimal total, int installments) {
        BigDecimal base = total.divide(BigDecimal.valueOf(installments), 2, RoundingMode.DOWN);
        BigDecimal last = total.subtract(base.multiply(BigDecimal.valueOf(installments - 1)));
        List<BigDecimal> values = new ArrayList<>();
        for (int i = 0; i < installments - 1; i++) {
            values.add(base);
        }
        values.add(Money.of(last));
        return values;
    }

    @Transactional(readOnly = true)
    public List<InstallmentPlan> list(UUID userId) {
        return plans.findByUserIdOrderByFirstDateDesc(userId);
    }

    @Transactional(readOnly = true)
    public InstallmentPlan get(UUID userId, UUID id) {
        return plans.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Parcelamento não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Transaction> schedule(UUID userId, UUID planId) {
        return transactions.findByUserIdAndInstallmentPlanIdOrderByInstallmentNumberAsc(userId, planId);
    }

    /**
     * Cria o parcelamento e uma movimentação para cada parcela. No cartão, a primeira parcela entra na
     * fatura da data da compra e cada parcela seguinte na fatura do mês seguinte.
     */
    @Transactional
    public InstallmentPlan create(UUID userId, InstallmentData data) {
        Frequency frequency = data.frequency() == null ? Frequency.MENSAL : data.frequency();
        if (frequency == Frequency.UNICA) {
            throw new BusinessException("Escolha a frequência das parcelas.");
        }
        Card card = data.cardId() == null ? null : refs.card(userId, data.cardId());
        if (card != null && data.kind() != Kind.DESPESA) {
            throw new BusinessException("Só despesas podem ser parceladas no cartão.");
        }
        if (card != null && frequency != Frequency.MENSAL) {
            throw new BusinessException("No cartão, as parcelas são sempre mensais.");
        }
        UUID accountId = card == null ? refs.optionalAccount(userId, data.accountId()) : null;
        UUID categoryId = refs.optionalCategory(userId, data.categoryId(), data.kind());
        BigDecimal total = Money.of(data.totalAmount());

        InstallmentPlan plan = plans.save(new InstallmentPlan(userId, data.kind(), data.description().trim(), total,
                data.installments(), data.firstDate(), frequency, accountId, card == null ? null : card.getId(),
                categoryId));

        List<BigDecimal> values = split(total, data.installments());
        YearMonth firstInvoice = card == null ? null : card.cycle().invoiceFor(data.firstDate());
        for (int i = 0; i < data.installments(); i++) {
            Transaction tx = new Transaction(userId, data.kind());
            tx.setDescription(plan.getDescription() + " (" + (i + 1) + "/" + data.installments() + ")");
            tx.setAmount(values.get(i));
            tx.setDueDate(frequency.occurrence(data.firstDate(), i));
            tx.setCategoryId(categoryId);
            tx.setInstallmentPlanId(plan.getId());
            tx.setInstallmentNumber(i + 1);
            if (card != null) {
                tx.setCardId(card.getId());
                tx.setInvoiceYearMonth(firstInvoice.plusMonths(i));
            } else {
                tx.setAccountId(accountId);
            }
            transactions.save(tx);
        }
        return plan;
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        plans.delete(get(userId, id));
    }
}
