package br.com.florfin.finance;

import java.util.UUID;

import br.com.florfin.account.Account;
import br.com.florfin.account.AccountRepository;
import br.com.florfin.card.Card;
import br.com.florfin.card.CardRepository;
import br.com.florfin.category.Category;
import br.com.florfin.category.CategoryRepository;
import br.com.florfin.common.BusinessException;
import br.com.florfin.common.Kind;
import br.com.florfin.common.NotFoundException;
import org.springframework.stereotype.Component;

/**
 * Confere que contas, cartões e categorias citados numa requisição pertencem ao usuário autenticado.
 * Impede que alguém associe um lançamento a um registro de outra pessoa.
 */
@Component
public class OwnedRefs {

    private final AccountRepository accounts;
    private final CardRepository cards;
    private final CategoryRepository categories;

    public OwnedRefs(AccountRepository accounts, CardRepository cards, CategoryRepository categories) {
        this.accounts = accounts;
        this.cards = cards;
        this.categories = categories;
    }

    public Account account(UUID userId, UUID id) {
        return accounts.findByIdAndUserId(id, userId).orElseThrow(() -> new NotFoundException("Carteira não encontrada."));
    }

    public Card card(UUID userId, UUID id) {
        return cards.findByIdAndUserId(id, userId).orElseThrow(() -> new NotFoundException("Cartão não encontrado."));
    }

    public UUID optionalAccount(UUID userId, UUID id) {
        return id == null ? null : account(userId, id).getId();
    }

    public UUID optionalCategory(UUID userId, UUID id, Kind kind) {
        if (id == null) {
            return null;
        }
        Category category = categories.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada."));
        if (category.getKind() != kind) {
            throw new BusinessException(kind == Kind.RECEITA
                    ? "Escolha uma categoria de receita."
                    : "Escolha uma categoria de despesa.");
        }
        return category.getId();
    }
}
