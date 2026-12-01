package br.com.florfin.installment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import br.com.florfin.common.Kind;
import br.com.florfin.transaction.Frequency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "installment_plans")
public class InstallmentPlan {

    @Id
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Enumerated(EnumType.STRING)
    private Kind kind;

    private String description;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    private int installments;

    @Column(name = "first_date")
    private LocalDate firstDate;

    @Enumerated(EnumType.STRING)
    private Frequency frequency;

    @Column(name = "account_id")
    private UUID accountId;

    @Column(name = "card_id")
    private UUID cardId;

    @Column(name = "category_id")
    private UUID categoryId;

    protected InstallmentPlan() {
    }

    public InstallmentPlan(UUID userId, Kind kind, String description, BigDecimal totalAmount, int installments,
            LocalDate firstDate, Frequency frequency, UUID accountId, UUID cardId, UUID categoryId) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.kind = kind;
        this.description = description;
        this.totalAmount = totalAmount;
        this.installments = installments;
        this.firstDate = firstDate;
        this.frequency = frequency;
        this.accountId = accountId;
        this.cardId = cardId;
        this.categoryId = categoryId;
    }

    public UUID getId() {
        return id;
    }

    public Kind getKind() {
        return kind;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public int getInstallments() {
        return installments;
    }

    public LocalDate getFirstDate() {
        return firstDate;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public UUID getCardId() {
        return cardId;
    }

    public UUID getCategoryId() {
        return categoryId;
    }
}
