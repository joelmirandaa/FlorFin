package br.com.florfin.card;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import br.com.florfin.common.BusinessException;
import br.com.florfin.common.Money;
import br.com.florfin.common.NotFoundException;
import br.com.florfin.finance.Ledger;
import br.com.florfin.finance.LedgerLoader;
import br.com.florfin.finance.OwnedRefs;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CardService {

    public record CardData(String name, String institution, BigDecimal creditLimit, int closingDay, int dueDay,
            UUID paymentAccountId) {
    }

    private final CardRepository cards;
    private final InvoicePaymentRepository payments;
    private final OwnedRefs refs;
    private final LedgerLoader ledgerLoader;

    public CardService(CardRepository cards, InvoicePaymentRepository payments, OwnedRefs refs,
            LedgerLoader ledgerLoader) {
        this.cards = cards;
        this.payments = payments;
        this.refs = refs;
        this.ledgerLoader = ledgerLoader;
    }

    @Transactional(readOnly = true)
    public List<Card> list(UUID userId) {
        return cards.findByUserIdOrderByNameAsc(userId);
    }

    @Transactional(readOnly = true)
    public Card get(UUID userId, UUID id) {
        return cards.findByIdAndUserId(id, userId).orElseThrow(() -> new NotFoundException("Cartão não encontrado."));
    }

    @Transactional
    public Card create(UUID userId, CardData data) {
        Card card = new Card(userId);
        apply(userId, card, data);
        return cards.save(card);
    }

    @Transactional
    public Card update(UUID userId, UUID id, CardData data) {
        Card card = get(userId, id);
        // Mudar o fechamento vale só para compras novas: as já lançadas mantêm a fatura em que foram registradas.
        apply(userId, card, data);
        return card;
    }

    @Transactional
    public Card setArchived(UUID userId, UUID id, boolean archived) {
        Card card = get(userId, id);
        card.setArchived(archived);
        return card;
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        cards.delete(get(userId, id));
    }

    /** Registra o pagamento da fatura inteira. A saída acontece na conta escolhida, na data informada. */
    @Transactional
    public InvoicePayment pay(UUID userId, UUID cardId, YearMonth month, LocalDate paidDate, UUID accountId) {
        Card card = get(userId, cardId);
        UUID account = refs.account(userId, accountId).getId();
        if (paidDate.isAfter(LocalDate.now())) {
            throw new BusinessException("A data do pagamento não pode ser no futuro.");
        }
        if (payments.findByUserIdAndCardIdAndInvoiceMonth(userId, cardId, month.atDay(1)).isPresent()) {
            throw new BusinessException("Esta fatura já está paga.");
        }
        Ledger ledger = ledgerLoader.load(userId);
        Ledger.Invoice invoice = ledger.invoice(card, month);
        if (invoice.total().signum() <= 0) {
            throw new BusinessException("Esta fatura não tem valor a pagar.");
        }
        return payments.save(new InvoicePayment(userId, cardId, month, Money.of(invoice.total()), paidDate, account));
    }

    @Transactional
    public void undoPayment(UUID userId, UUID cardId, YearMonth month) {
        get(userId, cardId);
        InvoicePayment payment = payments.findByUserIdAndCardIdAndInvoiceMonth(userId, cardId, month.atDay(1))
                .orElseThrow(() -> new NotFoundException("Esta fatura não tem pagamento registrado."));
        payments.delete(payment);
    }

    private void apply(UUID userId, Card card, CardData data) {
        card.setName(data.name().trim());
        card.setInstitution(data.institution() == null || data.institution().isBlank() ? null : data.institution().trim());
        card.setCreditLimit(Money.of(data.creditLimit()));
        card.setClosingDay(data.closingDay());
        card.setDueDay(data.dueDay());
        card.setPaymentAccountId(refs.optionalAccount(userId, data.paymentAccountId()));
    }
}
