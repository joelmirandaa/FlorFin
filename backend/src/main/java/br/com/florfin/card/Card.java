package br.com.florfin.card;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "cards")
public class Card {

    @Id
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    private String name;

    private String institution;

    @Column(name = "credit_limit")
    private BigDecimal creditLimit;

    @Column(name = "closing_day")
    private int closingDay;

    @Column(name = "due_day")
    private int dueDay;

    @Column(name = "payment_account_id")
    private UUID paymentAccountId;

    private boolean archived;

    protected Card() {
    }

    public Card(UUID userId) {
        this.id = UUID.randomUUID();
        this.userId = userId;
    }

    public InvoiceCycle cycle() {
        return new InvoiceCycle(closingDay, dueDay);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }

    public int getClosingDay() {
        return closingDay;
    }

    public void setClosingDay(int closingDay) {
        this.closingDay = closingDay;
    }

    public int getDueDay() {
        return dueDay;
    }

    public void setDueDay(int dueDay) {
        this.dueDay = dueDay;
    }

    public UUID getPaymentAccountId() {
        return paymentAccountId;
    }

    public void setPaymentAccountId(UUID paymentAccountId) {
        this.paymentAccountId = paymentAccountId;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }
}
