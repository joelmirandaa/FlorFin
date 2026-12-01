package br.com.florfin.account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import br.com.florfin.finance.Ledger;
import br.com.florfin.finance.LedgerLoader;
import br.com.florfin.user.CurrentUser;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    public record AccountDto(UUID id, String name, String institution, AccountType type, BigDecimal initialBalance,
            LocalDate balanceDate, BigDecimal balance, boolean archived) {
    }

    public record AccountRequest(
            @NotBlank(message = "Informe o nome.") @Size(max = 80, message = "Use até 80 caracteres.") String name,
            @Size(max = 80, message = "Use até 80 caracteres.") String institution,
            @NotNull(message = "Escolha o tipo.") AccountType type,
            @NotNull(message = "Informe o saldo.") @Digits(integer = 12, fraction = 2, message = "Valor inválido.")
            BigDecimal initialBalance,
            @NotNull(message = "Informe a data do saldo.") LocalDate balanceDate) {

        AccountService.AccountData toData() {
            return new AccountService.AccountData(name, institution, type, initialBalance, balanceDate);
        }
    }

    private final AccountService service;
    private final LedgerLoader ledgerLoader;
    private final CurrentUser currentUser;

    public AccountController(AccountService service, LedgerLoader ledgerLoader, CurrentUser currentUser) {
        this.service = service;
        this.ledgerLoader = ledgerLoader;
        this.currentUser = currentUser;
    }

    @GetMapping
    List<AccountDto> list() {
        UUID userId = currentUser.id();
        Ledger ledger = ledgerLoader.load(userId);
        return ledger.accounts().stream().map(account -> toDto(account, ledger)).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AccountDto create(@Valid @RequestBody AccountRequest request) {
        UUID userId = currentUser.id();
        Account account = service.create(userId, request.toData());
        return toDto(account, ledgerLoader.load(userId));
    }

    @PutMapping("/{id}")
    AccountDto update(@PathVariable UUID id, @Valid @RequestBody AccountRequest request) {
        UUID userId = currentUser.id();
        Account account = service.update(userId, id, request.toData());
        return toDto(account, ledgerLoader.load(userId));
    }

    @PostMapping("/{id}/archive")
    AccountDto archive(@PathVariable UUID id) {
        UUID userId = currentUser.id();
        return toDto(service.setArchived(userId, id, true), ledgerLoader.load(userId));
    }

    @PostMapping("/{id}/unarchive")
    AccountDto unarchive(@PathVariable UUID id) {
        UUID userId = currentUser.id();
        return toDto(service.setArchived(userId, id, false), ledgerLoader.load(userId));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) {
        service.delete(currentUser.id(), id);
    }

    private static AccountDto toDto(Account account, Ledger ledger) {
        return new AccountDto(account.getId(), account.getName(), account.getInstitution(), account.getType(),
                account.getInitialBalance(), account.getBalanceDate(), ledger.accountBalance(account),
                account.isArchived());
    }
}
