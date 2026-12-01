package br.com.florfin.account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import br.com.florfin.common.Money;
import br.com.florfin.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    public record AccountData(String name, String institution, AccountType type, BigDecimal initialBalance,
            LocalDate balanceDate) {
    }

    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional(readOnly = true)
    public List<Account> list(UUID userId) {
        return accounts.findByUserIdOrderByNameAsc(userId);
    }

    @Transactional(readOnly = true)
    public Account get(UUID userId, UUID id) {
        return accounts.findByIdAndUserId(id, userId).orElseThrow(() -> new NotFoundException("Conta não encontrada."));
    }

    @Transactional
    public Account create(UUID userId, AccountData data) {
        Account account = new Account(userId);
        apply(account, data);
        return accounts.save(account);
    }

    @Transactional
    public Account update(UUID userId, UUID id, AccountData data) {
        Account account = get(userId, id);
        apply(account, data);
        return account;
    }

    @Transactional
    public Account setArchived(UUID userId, UUID id, boolean archived) {
        Account account = get(userId, id);
        account.setArchived(archived);
        return account;
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        accounts.delete(get(userId, id));
    }

    private static void apply(Account account, AccountData data) {
        account.setName(data.name().trim());
        account.setInstitution(data.institution() == null || data.institution().isBlank() ? null : data.institution().trim());
        account.setType(data.type());
        account.setInitialBalance(Money.of(data.initialBalance()));
        account.setBalanceDate(data.balanceDate());
    }
}
