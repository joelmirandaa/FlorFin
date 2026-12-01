package br.com.florfin.finance;

import java.time.LocalDate;
import java.util.UUID;

import br.com.florfin.account.AccountRepository;
import br.com.florfin.card.CardRepository;
import br.com.florfin.card.InvoicePaymentRepository;
import br.com.florfin.transaction.TransactionRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carrega os dados de um usuário para o motor de cálculo. Para o volume de um uso pessoal, calcular em
 * memória é simples e confiável; se ficar lento, trocar por consultas agregadas mantendo os testes.
 */
@Component
public class LedgerLoader {

    private final AccountRepository accounts;
    private final CardRepository cards;
    private final TransactionRepository transactions;
    private final InvoicePaymentRepository payments;

    public LedgerLoader(AccountRepository accounts, CardRepository cards, TransactionRepository transactions,
            InvoicePaymentRepository payments) {
        this.accounts = accounts;
        this.cards = cards;
        this.transactions = transactions;
        this.payments = payments;
    }

    @Transactional(readOnly = true)
    public Ledger load(UUID userId) {
        return new Ledger(
                LocalDate.now(),
                accounts.findByUserIdOrderByNameAsc(userId),
                cards.findByUserIdOrderByNameAsc(userId),
                transactions.findByUserId(userId),
                payments.findByUserId(userId));
    }
}
