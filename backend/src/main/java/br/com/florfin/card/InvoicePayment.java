package br.com.florfin.card;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Pagamento de uma fatura. É o único momento em que compras no cartão saem do saldo de uma conta. */
@Entity
@Table(name = "invoice_payments")
public class InvoicePayment {

    @Id
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "card_id")
    private UUID cardId;

    @Column(name = "invoice_month")
    private LocalDate invoiceMonth;

    private BigDecimal amount;

    @Column(name = "paid_date")
    private LocalDate paidDate;

    @Column(name = "account_id")
    private UUID accountId;

    protected InvoicePayment() {
    }

    public InvoicePayment(UUID userId, UUID cardId, YearMonth invoice, BigDecimal amount, LocalDate paidDate,
            UUID accountId) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.cardId = cardId;
        this.invoiceMonth = invoice.atDay(1);
        this.amount = amount;
        this.paidDate = paidDate;
        this.accountId = accountId;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCardId() {
        return cardId;
    }

    public YearMonth getInvoice() {
        return YearMonth.from(invoiceMonth);
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getPaidDate() {
        return paidDate;
    }

    public UUID getAccountId() {
        return accountId;
    }
}
