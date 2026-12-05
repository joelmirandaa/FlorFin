package br.com.florfin.account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import br.com.florfin.transaction.Frequency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Conta bancária, poupança ou dinheiro em espécie. O saldo inicial é informado pelo usuário. */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    private String name;

    private String institution;

    @Enumerated(EnumType.STRING)
    private AccountType type;

    @Column(name = "initial_balance")
    private BigDecimal initialBalance;

    @Column(name = "balance_date")
    private LocalDate balanceDate;

    private boolean archived;

    /** Recebimento regular previsto nesta conta (ex.: salário). Tudo nulo quando não há. */
    @Column(name = "income_description")
    private String incomeDescription;

    @Column(name = "income_amount")
    private BigDecimal incomeAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "income_frequency")
    private Frequency incomeFrequency;

    @Column(name = "income_first_date")
    private LocalDate incomeFirstDate;

    /** Liga as receitas previstas geradas por este recebimento. */
    @Column(name = "income_series_id")
    private UUID incomeSeriesId;

    protected Account() {
    }

    public Account(UUID userId) {
        this.id = UUID.randomUUID();
        this.userId = userId;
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

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }

    public LocalDate getBalanceDate() {
        return balanceDate;
    }

    public void setBalanceDate(LocalDate balanceDate) {
        this.balanceDate = balanceDate;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public boolean hasRecurringIncome() {
        return incomeSeriesId != null;
    }

    public void setRecurringIncome(String description, BigDecimal amount, Frequency frequency, LocalDate firstDate,
            UUID seriesId) {
        this.incomeDescription = description;
        this.incomeAmount = amount;
        this.incomeFrequency = frequency;
        this.incomeFirstDate = firstDate;
        this.incomeSeriesId = seriesId;
    }

    public void clearRecurringIncome() {
        setRecurringIncome(null, null, null, null, null);
    }

    public String getIncomeDescription() {
        return incomeDescription;
    }

    public BigDecimal getIncomeAmount() {
        return incomeAmount;
    }

    public Frequency getIncomeFrequency() {
        return incomeFrequency;
    }

    public LocalDate getIncomeFirstDate() {
        return incomeFirstDate;
    }

    public UUID getIncomeSeriesId() {
        return incomeSeriesId;
    }
}
