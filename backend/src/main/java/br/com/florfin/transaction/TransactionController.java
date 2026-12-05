package br.com.florfin.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import br.com.florfin.common.Kind;
import br.com.florfin.user.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    /** Situação mostrada ao usuário, derivada do tipo, do status e da data. */
    public enum DisplayStatus {
        PREVISTA,
        RECEBIDA,
        PENDENTE,
        PAGA,
        ATRASADA,
        NO_CARTAO;

        public static DisplayStatus of(Transaction tx, LocalDate today) {
            if (tx.isCardPurchase()) {
                return NO_CARTAO;
            }
            boolean done = tx.getStatus() == TransactionStatus.CONCLUIDA;
            if (tx.getKind() == Kind.RECEITA) {
                return done ? RECEBIDA : PREVISTA;
            }
            if (done) {
                return PAGA;
            }
            return tx.isOverdue(today) ? ATRASADA : PENDENTE;
        }
    }

    public record TransactionDto(UUID id, Kind kind, String description, BigDecimal amount, LocalDate date,
            DisplayStatus status, LocalDate settledDate, Frequency frequency, UUID seriesId, UUID accountId,
            UUID cardId, String invoiceMonth, UUID categoryId, UUID installmentPlanId, Integer installmentNumber) {

        public static TransactionDto from(Transaction tx, LocalDate today) {
            YearMonth invoice = tx.getInvoiceYearMonth();
            return new TransactionDto(tx.getId(), tx.getKind(), tx.getDescription(), tx.getAmount(), tx.getDueDate(),
                    DisplayStatus.of(tx, today), tx.getSettledDate(), tx.getFrequency(), tx.getSeriesId(),
                    tx.getAccountId(), tx.getCardId(), invoice == null ? null : invoice.toString(), tx.getCategoryId(),
                    tx.getInstallmentPlanId(), tx.getInstallmentNumber());
        }
    }

    public record TransactionRequest(
            @NotNull(message = "Escolha receita ou despesa.") Kind kind,
            @NotBlank(message = "Informe a descrição.") @Size(max = 120, message = "Use até 120 caracteres.")
            String description,
            @NotNull(message = "Informe o valor.") @DecimalMin(value = "0.01", message = "O valor precisa ser maior que zero.")
            @Digits(integer = 12, fraction = 2, message = "Valor inválido.") BigDecimal amount,
            @NotNull(message = "Informe a data.") LocalDate date,
            UUID categoryId,
            UUID accountId,
            UUID cardId,
            Frequency frequency,
            Boolean settled,
            LocalDate settledDate) {

        TransactionService.TransactionData toData() {
            return new TransactionService.TransactionData(kind, description, amount, date, categoryId, accountId,
                    cardId, frequency, Boolean.TRUE.equals(settled), settledDate);
        }
    }

    public record SettleRequest(LocalDate date, UUID accountId,
            @DecimalMin(value = "0.01", message = "O valor precisa ser maior que zero.")
            @Digits(integer = 12, fraction = 2, message = "Valor inválido.") BigDecimal amount) {
    }

    private final TransactionService service;
    private final CurrentUser currentUser;

    public TransactionController(TransactionService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    /** Lista por período (padrão: mês atual), com filtros opcionais. */
    @GetMapping
    List<TransactionDto> list(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false) Kind kind,
            @RequestParam(required = false) DisplayStatus status,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) UUID cardId,
            @RequestParam(required = false) String q) {
        YearMonth current = YearMonth.now();
        LocalDate start = from != null ? from : current.atDay(1);
        LocalDate end = to != null ? to : current.atEndOfMonth();
        LocalDate today = LocalDate.now();
        String query = q == null ? null : q.trim().toLowerCase();
        return service.list(currentUser.id(), start, end).stream()
                .filter(tx -> kind == null || tx.getKind() == kind)
                .filter(tx -> categoryId == null || categoryId.equals(tx.getCategoryId()))
                .filter(tx -> accountId == null || accountId.equals(tx.getAccountId()))
                .filter(tx -> cardId == null || cardId.equals(tx.getCardId()))
                .filter(tx -> query == null || query.isEmpty() || tx.getDescription().toLowerCase().contains(query))
                .map(tx -> TransactionDto.from(tx, today))
                .filter(dto -> status == null || dto.status() == status)
                .toList();
    }

    @GetMapping("/{id}")
    TransactionDto get(@PathVariable UUID id) {
        return TransactionDto.from(service.get(currentUser.id(), id), LocalDate.now());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    List<TransactionDto> create(@Valid @RequestBody TransactionRequest request) {
        LocalDate today = LocalDate.now();
        return service.create(currentUser.id(), request.toData()).stream()
                .map(tx -> TransactionDto.from(tx, today))
                .toList();
    }

    @PutMapping("/{id}")
    TransactionDto update(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "ONE") TransactionService.Scope scope,
            @Valid @RequestBody TransactionRequest request) {
        return TransactionDto.from(service.update(currentUser.id(), id, request.toData(), scope), LocalDate.now());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id, @RequestParam(defaultValue = "ONE") TransactionService.Scope scope) {
        service.delete(currentUser.id(), id, scope);
    }

    @PostMapping("/{id}/settle")
    TransactionDto settle(@PathVariable UUID id, @Valid @RequestBody SettleRequest request) {
        return TransactionDto.from(
                service.settle(currentUser.id(), id, request.date(), request.accountId(), request.amount()),
                LocalDate.now());
    }

    @PostMapping("/{id}/reopen")
    TransactionDto reopen(@PathVariable UUID id) {
        return TransactionDto.from(service.reopen(currentUser.id(), id), LocalDate.now());
    }
}
