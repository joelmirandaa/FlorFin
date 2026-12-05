package br.com.florfin.card;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import br.com.florfin.common.YearMonths;
import br.com.florfin.finance.Ledger;
import br.com.florfin.finance.LedgerLoader;
import br.com.florfin.transaction.TransactionController.TransactionDto;
import br.com.florfin.transaction.TransactionRepository;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    public record InvoiceDto(String month, LocalDate closingDate, LocalDate dueDate, BigDecimal total,
            Ledger.InvoiceStatus status, LocalDate paidDate, UUID paidFromAccountId) {

        static InvoiceDto from(Ledger.Invoice invoice) {
            return new InvoiceDto(invoice.month().toString(), invoice.closingDate(), invoice.dueDate(), invoice.total(),
                    invoice.status(), invoice.payment() == null ? null : invoice.payment().getPaidDate(),
                    invoice.payment() == null ? null : invoice.payment().getAccountId());
        }
    }

    public record CardDto(UUID id, String name, String institution, BigDecimal creditLimit, int closingDay,
            int dueDay, UUID paymentAccountId, boolean archived, BigDecimal availableLimit, InvoiceDto currentInvoice,
            BigDecimal futureInstallments) {
    }

    public record InvoiceDetailDto(InvoiceDto invoice, List<TransactionDto> purchases, String previousMonth,
            String nextMonth) {
    }

    public record CardRequest(
            @NotBlank(message = "Informe o nome.") @Size(max = 80, message = "Use até 80 caracteres.") String name,
            @Size(max = 80, message = "Use até 80 caracteres.") String institution,
            @NotNull(message = "Informe o limite.") @DecimalMin(value = "0.00", message = "O limite não pode ser negativo.")
            @Digits(integer = 12, fraction = 2, message = "Valor inválido.") BigDecimal creditLimit,
            @NotNull(message = "Informe o dia.") @Min(value = 1, message = "Use um dia de 1 a 31.")
            @Max(value = 31, message = "Use um dia de 1 a 31.") Integer closingDay,
            @NotNull(message = "Informe o dia.") @Min(value = 1, message = "Use um dia de 1 a 31.")
            @Max(value = 31, message = "Use um dia de 1 a 31.") Integer dueDay,
            UUID paymentAccountId) {

        CardService.CardData toData() {
            return new CardService.CardData(name, institution, creditLimit, closingDay, dueDay, paymentAccountId);
        }
    }

    public record PayRequest(@NotNull(message = "Escolha a conta.") UUID accountId,
            @NotNull(message = "Informe a data.") LocalDate paidDate) {
    }

    private final CardService service;
    private final LedgerLoader ledgerLoader;
    private final TransactionRepository transactions;
    private final CurrentUser currentUser;

    public CardController(CardService service, LedgerLoader ledgerLoader, TransactionRepository transactions,
            CurrentUser currentUser) {
        this.service = service;
        this.ledgerLoader = ledgerLoader;
        this.transactions = transactions;
        this.currentUser = currentUser;
    }

    @GetMapping
    List<CardDto> list() {
        Ledger ledger = ledgerLoader.load(currentUser.id());
        return ledger.cards().stream().map(card -> toDto(card, ledger)).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CardDto create(@Valid @RequestBody CardRequest request) {
        UUID userId = currentUser.id();
        Card card = service.create(userId, request.toData());
        return toDto(card, ledgerLoader.load(userId));
    }

    @PutMapping("/{id}")
    CardDto update(@PathVariable UUID id, @Valid @RequestBody CardRequest request) {
        UUID userId = currentUser.id();
        Card card = service.update(userId, id, request.toData());
        return toDto(card, ledgerLoader.load(userId));
    }

    @PostMapping("/{id}/archive")
    CardDto archive(@PathVariable UUID id) {
        UUID userId = currentUser.id();
        return toDto(service.setArchived(userId, id, true), ledgerLoader.load(userId));
    }

    @PostMapping("/{id}/unarchive")
    CardDto unarchive(@PathVariable UUID id) {
        UUID userId = currentUser.id();
        return toDto(service.setArchived(userId, id, false), ledgerLoader.load(userId));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) {
        service.delete(currentUser.id(), id);
    }

    @GetMapping("/{id}/invoices")
    List<InvoiceDto> invoices(@PathVariable UUID id) {
        UUID userId = currentUser.id();
        Card card = service.get(userId, id);
        return ledgerLoader.load(userId).invoices(card).stream().map(InvoiceDto::from).toList();
    }

    @GetMapping("/{id}/invoices/{month}")
    InvoiceDetailDto invoice(@PathVariable UUID id, @PathVariable String month) {
        UUID userId = currentUser.id();
        Card card = service.get(userId, id);
        YearMonth yearMonth = YearMonths.parseOrCurrent(month);
        Ledger ledger = ledgerLoader.load(userId);
        List<TransactionDto> purchases = transactions
                .findByUserIdAndCardIdAndInvoiceMonthOrderByDueDateAsc(userId, id, yearMonth.atDay(1))
                .stream()
                .map(tx -> TransactionDto.from(tx, ledger.today()))
                .toList();
        return new InvoiceDetailDto(InvoiceDto.from(ledger.invoice(card, yearMonth)), purchases,
                yearMonth.minusMonths(1).toString(), yearMonth.plusMonths(1).toString());
    }

    @PostMapping("/{id}/invoices/{month}/payment")
    InvoiceDto pay(@PathVariable UUID id, @PathVariable String month, @Valid @RequestBody PayRequest request) {
        UUID userId = currentUser.id();
        YearMonth yearMonth = YearMonths.parseOrCurrent(month);
        service.pay(userId, id, yearMonth, request.paidDate(), request.accountId());
        return InvoiceDto.from(ledgerLoader.load(userId).invoice(service.get(userId, id), yearMonth));
    }

    @DeleteMapping("/{id}/invoices/{month}/payment")
    InvoiceDto undoPayment(@PathVariable UUID id, @PathVariable String month) {
        UUID userId = currentUser.id();
        YearMonth yearMonth = YearMonths.parseOrCurrent(month);
        service.undoPayment(userId, id, yearMonth);
        return InvoiceDto.from(ledgerLoader.load(userId).invoice(service.get(userId, id), yearMonth));
    }

    private static CardDto toDto(Card card, Ledger ledger) {
        return new CardDto(card.getId(), card.getName(), card.getInstitution(), card.getCreditLimit(),
                card.getClosingDay(), card.getDueDay(), card.getPaymentAccountId(), card.isArchived(),
                ledger.availableLimit(card), InvoiceDto.from(ledger.currentInvoice(card)),
                ledger.futureInstallments(card, ledger.currentInvoice(card).month()));
    }
}
