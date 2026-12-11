package br.com.florfin.account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import br.com.florfin.card.InvoicePaymentRepository;
import br.com.florfin.common.BusinessException;
import br.com.florfin.common.Money;
import br.com.florfin.common.NotFoundException;
import br.com.florfin.transaction.Frequency;
import br.com.florfin.transaction.Transaction;
import br.com.florfin.transaction.TransactionRepository;
import br.com.florfin.transaction.TransactionService;
import br.com.florfin.transaction.TransactionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    /**
     * Recebimento previsto na conta. Com {@code recurring}, repete na frequência informada a partir de
     * {@code date}; sem, vira uma única receita prevista nessa data.
     */
    public record IncomeData(String description, BigDecimal amount, LocalDate date, boolean recurring,
            Frequency frequency) {
    }

    public record AccountData(String name, String institution, AccountType type, BigDecimal initialBalance,
            LocalDate balanceDate, IncomeData income) {
    }

    private static final LocalDate BEGINNING = LocalDate.of(1900, 1, 1);

    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final InvoicePaymentRepository payments;
    private final TransactionService transactionService;

    public AccountService(AccountRepository accounts, TransactionRepository transactions,
            InvoicePaymentRepository payments, TransactionService transactionService) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.payments = payments;
        this.transactionService = transactionService;
    }

    @Transactional(readOnly = true)
    public List<Account> list(UUID userId) {
        return accounts.findByUserIdOrderByNameAsc(userId);
    }

    @Transactional(readOnly = true)
    public Account get(UUID userId, UUID id) {
        return accounts.findByIdAndUserId(id, userId).orElseThrow(() -> new NotFoundException("Carteira não encontrada."));
    }

    /**
     * Carteiras com que todo usuário novo começa: o dinheiro em espécie e a carteira onde cai o salário.
     * Começam zeradas; o usuário ajusta o saldo e configura o recebimento regular depois.
     */
    @Transactional
    public void createDefaults(UUID userId) {
        LocalDate today = LocalDate.now();
        create(userId, new AccountData("Dinheiro em espécie", null, AccountType.DINHEIRO, BigDecimal.ZERO, today, null));
        create(userId, new AccountData("Salário", null, AccountType.CORRENTE, BigDecimal.ZERO, today, null));
    }

    @Transactional
    public Account create(UUID userId, AccountData data) {
        Account draft = new Account(userId);
        apply(draft, data);
        // Com id já definido, save() faz merge e devolve a instância gerenciada: as mudanças seguintes vão nela.
        Account account = accounts.save(draft);
        IncomeData income = data.income();
        if (income != null) {
            validateIncome(account, income, true);
            if (income.recurring()) {
                startRecurringIncome(userId, account, income, income.date());
            } else {
                transactionService.createIncomeSeries(userId, account.getId(), null, incomeDescription(account, income),
                        income.amount(), Frequency.UNICA, income.date(), income.date());
            }
        }
        return account;
    }

    /**
     * Atualiza a conta. O recebimento regular pode ser criado, alterado ou encerrado: as ocorrências
     * futuras ainda previstas são refeitas, e as já recebidas continuam no histórico.
     */
    @Transactional
    public Account update(UUID userId, UUID id, AccountData data) {
        Account account = get(userId, id);
        apply(account, data);
        IncomeData income = data.income();
        boolean wantsRecurring = income != null && income.recurring();
        if (!wantsRecurring) {
            if (account.hasRecurringIncome()) {
                transactionService.deletePendingSeries(userId, account.getIncomeSeriesId(), LocalDate.now());
                account.clearRecurringIncome();
            }
            return account;
        }
        if (sameIncome(account, income)) {
            return account;
        }
        validateIncome(account, income, !account.hasRecurringIncome());
        LocalDate notBefore = income.date();
        if (account.hasRecurringIncome()) {
            UUID seriesId = account.getIncomeSeriesId();
            LocalDate today = LocalDate.now();
            transactionService.deletePendingSeries(userId, seriesId, today);
            // Recomeça depois do que ficou da série (recebidos ou ainda atrasados), para não duplicar.
            LocalDate lastKept = transactions.findByUserIdAndSeriesId(userId, seriesId).stream()
                    .map(Transaction::getDueDate)
                    .max(Comparator.naturalOrder())
                    .orElse(BEGINNING);
            notBefore = latest(income.date(), today, lastKept.plusDays(1));
        }
        startRecurringIncome(userId, account, income, notBefore);
        return account;
    }

    @Transactional
    public Account setArchived(UUID userId, UUID id, boolean archived) {
        Account account = get(userId, id);
        account.setArchived(archived);
        return account;
    }

    /**
     * Exclui a conta só se nada foi pago ou recebido por ela: senão, o histórico e os saldos passados
     * ficariam incoerentes. Nesse caso, o caminho é arquivar.
     */
    @Transactional
    public void delete(UUID userId, UUID id) {
        Account account = get(userId, id);
        if (hasMovements(userId, id)) {
            throw new BusinessException("Esta carteira já tem pagamentos ou recebimentos registrados. Para manter o "
                    + "histórico e os saldos corretos, arquive a carteira em vez de excluir.");
        }
        if (account.hasRecurringIncome()) {
            transactionService.deletePendingSeries(userId, account.getIncomeSeriesId(), BEGINNING);
        }
        accounts.delete(account);
    }

    @Transactional(readOnly = true)
    public boolean hasMovements(UUID userId, UUID accountId) {
        return transactions.existsByUserIdAndAccountIdAndStatus(userId, accountId, TransactionStatus.CONCLUIDA)
                || payments.existsByUserIdAndAccountId(userId, accountId);
    }

    private void startRecurringIncome(UUID userId, Account account, IncomeData income, LocalDate notBefore) {
        UUID seriesId = account.hasRecurringIncome() ? account.getIncomeSeriesId() : UUID.randomUUID();
        String description = incomeDescription(account, income);
        account.setRecurringIncome(description, Money.of(income.amount()), income.frequency(), income.date(), seriesId);
        transactionService.createIncomeSeries(userId, account.getId(), seriesId, description, income.amount(),
                income.frequency(), income.date(), notBefore);
    }

    private static void validateIncome(Account account, IncomeData income, boolean checkBalanceDate) {
        if (income.amount() == null || income.amount().signum() <= 0) {
            throw new BusinessException("Informe o valor do recebimento.");
        }
        if (income.date() == null) {
            throw new BusinessException("Informe a data do recebimento.");
        }
        if (income.recurring() && (income.frequency() == null || income.frequency() == Frequency.UNICA
                || income.frequency() == Frequency.ANUAL)) {
            throw new BusinessException("Escolha se o recebimento é semanal, quinzenal ou mensal.");
        }
        if (checkBalanceDate && income.date().isBefore(account.getBalanceDate())) {
            throw new BusinessException("O próximo recebimento precisa ser de hoje em diante: o que já entrou "
                    + "está no saldo atual.");
        }
    }

    private static boolean sameIncome(Account account, IncomeData income) {
        return account.hasRecurringIncome()
                && Objects.equals(account.getIncomeDescription(), incomeDescription(account, income))
                && account.getIncomeAmount().compareTo(Money.of(income.amount())) == 0
                && account.getIncomeFrequency() == income.frequency()
                && account.getIncomeFirstDate().equals(income.date());
    }

    private static String incomeDescription(Account account, IncomeData income) {
        // Sem descrição, o recebimento leva o nome da carteira (ex.: "Salário").
        String text = income.description() == null || income.description().isBlank()
                ? account.getName()
                : income.description().trim();
        return text.length() > 120 ? text.substring(0, 120) : text;
    }

    private static LocalDate latest(LocalDate... dates) {
        LocalDate result = dates[0];
        for (LocalDate date : dates) {
            if (date.isAfter(result)) {
                result = date;
            }
        }
        return result;
    }

    private static void apply(Account account, AccountData data) {
        account.setName(data.name().trim());
        account.setInstitution(data.institution() == null || data.institution().isBlank() ? null : data.institution().trim());
        account.setType(data.type());
        account.setInitialBalance(Money.of(data.initialBalance()));
        account.setBalanceDate(data.balanceDate());
    }
}
