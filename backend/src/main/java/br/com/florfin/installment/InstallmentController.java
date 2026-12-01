package br.com.florfin.installment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import br.com.florfin.card.Card;
import br.com.florfin.common.Kind;
import br.com.florfin.common.Money;
import br.com.florfin.finance.Ledger;
import br.com.florfin.finance.LedgerLoader;
import br.com.florfin.transaction.Frequency;
import br.com.florfin.transaction.Transaction;
import br.com.florfin.transaction.TransactionController.TransactionDto;
import br.com.florfin.transaction.TransactionStatus;
import br.com.florfin.user.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/installments")
public class InstallmentController {

    public record InstallmentDto(UUID id, Kind kind, String description, BigDecimal totalAmount, int installments,
            BigDecimal installmentAmount, LocalDate firstDate, LocalDate lastDate, Frequency frequency,
            UUID accountId, UUID cardId, UUID categoryId, int paidCount, BigDecimal remainingAmount,
            LocalDate nextDate, boolean finished) {
    }

    public record InstallmentDetailDto(InstallmentDto plan, List<TransactionDto> schedule) {
    }

    public record InstallmentRequest(
            @NotNull(message = "Escolha receita ou despesa.") Kind kind,
            @NotBlank(message = "Informe a descrição.") @Size(max = 100, message = "Use até 100 caracteres.")
            String description,
            @NotNull(message = "Informe o valor total.") @DecimalMin(value = "0.02", message = "Valor muito baixo.")
            @Digits(integer = 12, fraction = 2, message = "Valor inválido.") BigDecimal totalAmount,
            @NotNull(message = "Informe a quantidade.") @Min(value = 2, message = "Use pelo menos 2 parcelas.")
            @Max(value = 120, message = "Use até 120 parcelas.") Integer installments,
            @NotNull(message = "Informe a data da primeira parcela.") LocalDate firstDate,
            Frequency frequency,
            UUID accountId,
            UUID cardId,
            UUID categoryId) {
    }

    private final InstallmentService service;
    private final LedgerLoader ledgerLoader;
    private final CurrentUser currentUser;

    public InstallmentController(InstallmentService service, LedgerLoader ledgerLoader, CurrentUser currentUser) {
        this.service = service;
        this.ledgerLoader = ledgerLoader;
        this.currentUser = currentUser;
    }

    @GetMapping
    List<InstallmentDto> list() {
        UUID userId = currentUser.id();
        Ledger ledger = ledgerLoader.load(userId);
        return service.list(userId).stream()
                .map(plan -> toDto(plan, scheduleOf(ledger, plan), ledger))
                .toList();
    }

    @GetMapping("/{id}")
    InstallmentDetailDto get(@PathVariable UUID id) {
        UUID userId = currentUser.id();
        InstallmentPlan plan = service.get(userId, id);
        Ledger ledger = ledgerLoader.load(userId);
        List<Transaction> schedule = scheduleOf(ledger, plan);
        return new InstallmentDetailDto(toDto(plan, schedule, ledger),
                schedule.stream().map(tx -> TransactionDto.from(tx, ledger.today())).toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    InstallmentDto create(@Valid @RequestBody InstallmentRequest request) {
        UUID userId = currentUser.id();
        InstallmentPlan plan = service.create(userId, new InstallmentService.InstallmentData(request.kind(),
                request.description(), request.totalAmount(), request.installments(), request.firstDate(),
                request.frequency(), request.accountId(), request.cardId(), request.categoryId()));
        Ledger ledger = ledgerLoader.load(userId);
        return toDto(plan, scheduleOf(ledger, plan), ledger);
    }

    /** Exclui o parcelamento e todas as parcelas, inclusive as já pagas. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) {
        service.delete(currentUser.id(), id);
    }

    private static List<Transaction> scheduleOf(Ledger ledger, InstallmentPlan plan) {
        return ledger.transactions().stream()
                .filter(tx -> plan.getId().equals(tx.getInstallmentPlanId()))
                .sorted((a, b) -> Integer.compare(a.getInstallmentNumber(), b.getInstallmentNumber()))
                .toList();
    }

    /** No cartão, a parcela conta como paga quando a fatura em que ela está foi paga. */
    private static boolean isPaid(Transaction tx, Ledger ledger) {
        if (!tx.isCardPurchase()) {
            return tx.getStatus() == TransactionStatus.CONCLUIDA;
        }
        Card card = ledger.card(tx.getCardId()).orElse(null);
        return card != null && ledger.invoice(card, tx.getInvoiceYearMonth()).payment() != null;
    }

    private static InstallmentDto toDto(InstallmentPlan plan, List<Transaction> schedule, Ledger ledger) {
        int paid = 0;
        BigDecimal remaining = BigDecimal.ZERO;
        LocalDate next = null;
        for (Transaction tx : schedule) {
            if (isPaid(tx, ledger)) {
                paid++;
            } else {
                remaining = remaining.add(tx.getAmount());
                if (next == null) {
                    next = tx.getDueDate();
                }
            }
        }
        LocalDate last = schedule.isEmpty() ? plan.getFirstDate() : schedule.getLast().getDueDate();
        BigDecimal installmentAmount = schedule.isEmpty() ? Money.ZERO : schedule.getFirst().getAmount();
        return new InstallmentDto(plan.getId(), plan.getKind(), plan.getDescription(), plan.getTotalAmount(),
                plan.getInstallments(), installmentAmount, plan.getFirstDate(), last, plan.getFrequency(),
                plan.getAccountId(), plan.getCardId(), plan.getCategoryId(), paid, Money.of(remaining), next,
                paid == schedule.size());
    }
}
