package br.com.florfin.category;

import java.util.List;
import java.util.UUID;

import br.com.florfin.common.Kind;
import br.com.florfin.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private static final List<String> DEFAULT_INCOME = List.of(
            "Salário", "Benefícios", "Trabalhos extras", "Vendas", "Outras receitas");

    private static final List<String> DEFAULT_EXPENSE = List.of(
            "Alimentação", "Moradia", "Energia e água", "Internet e telefone", "Transporte",
            "Combustível", "Saúde", "Educação", "Lazer", "Assinaturas", "Compras", "Empréstimos",
            "Outras despesas");

    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    @Transactional
    public void createDefaults(UUID userId) {
        DEFAULT_INCOME.forEach(name -> categories.save(new Category(userId, name, Kind.RECEITA)));
        DEFAULT_EXPENSE.forEach(name -> categories.save(new Category(userId, name, Kind.DESPESA)));
    }

    @Transactional(readOnly = true)
    public List<Category> list(UUID userId) {
        return categories.findByUserIdOrderByKindAscNameAsc(userId);
    }

    @Transactional(readOnly = true)
    public Category get(UUID userId, UUID id) {
        return categories.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada."));
    }

    @Transactional
    public Category create(UUID userId, String name, Kind kind) {
        return categories.save(new Category(userId, name.trim(), kind));
    }

    @Transactional
    public Category rename(UUID userId, UUID id, String name) {
        Category category = get(userId, id);
        category.setName(name.trim());
        return category;
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        categories.delete(get(userId, id));
    }
}
