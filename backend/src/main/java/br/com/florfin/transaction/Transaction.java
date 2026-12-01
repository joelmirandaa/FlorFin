package br.com.florfin.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

import br.com.florfin.common.Kind;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Receita ou despesa. Quando tem cartão, é uma compra no cartão: não mexe no saldo das contas,
 * entra na fatura indicada por {@code invoiceMonth}, e só o pagamento da fatura sai da conta.
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Enumerated(EnumType.STRING)
    private Kind kind;

    private String description;

    private BigDecimal amount;

    /** Data prevista (receita), vencimento (despesa) ou data da compra (cartão). */
    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    @Column(name = "settled_date")
    private LocalDate settledDate;

    @Enumerated(EnumType.STRING)
    private Frequency frequency;

    @Column(name = "series_id")
    private UUID seriesId;

    @Column(name = "account_id")
    private UUID accountId;

    @Column(name = "card_id")
    private UUID cardId;

    @Column(name = "invoice_month")
    private LocalDate invoiceMonth;

    @Column(name = "category_id")
    private UUID categoryId;

    @Column(name = "installment_plan_id")
    private UUID installmentPlanId;

    @Column(name = "installment_number")
    private Integer installmentNumber;

    protected Transaction() {
    }

    public Transaction(UUID userId, Kind kind) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.kind = kind;
        this.status = TransactionStatus.PENDENTE;
        this.frequency = Frequency.UNICA;
    }

    public boolean isCardPurchase() {
        return cardId != null;
    }

    public boolean isOverdue(LocalDate today) {
        return !isCardPurchase() && status == TransactionStatus.PENDENTE && dueDate.isBefore(today);
    }

    public YearMonth getInvoiceYearMonth() {
        return invoiceMonth == null ? null : YearMonth.from(invoiceMonth);
    }

    public void setInvoiceYearMonth(YearMonth month) {
        this.invoiceMonth = month == null ? null : month.atDay(1);
    }

    public void settle(LocalDate date, UUID account) {
        this.status = TransactionStatus.CONCLUIDA;
        this.settledDate = date;
        this.accountId = account;
    }

    public void reopen() {
        this.status = TransactionStatus.PENDENTE;
        this.settledDate = null;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public Kind getKind() {
        return kind;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public LocalDate getSettledDate() {
        return settledDate;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public UUID getSeriesId() {
        return seriesId;
    }

    public void setSeriesId(UUID seriesId) {
        this.seriesId = seriesId;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }

    public UUID getCardId() {
        return cardId;
    }

    public void setCardId(UUID cardId) {
        this.cardId = cardId;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(UUID categoryId) {
        this.categoryId = categoryId;
    }

    public UUID getInstallmentPlanId() {
        return installmentPlanId;
    }

    public void setInstallmentPlanId(UUID installmentPlanId) {
        this.installmentPlanId = installmentPlanId;
    }

    public Integer getInstallmentNumber() {
        return installmentNumber;
    }

    public void setInstallmentNumber(Integer installmentNumber) {
        this.installmentNumber = installmentNumber;
    }
}
