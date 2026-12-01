package br.com.florfin.category;

import java.util.List;
import java.util.UUID;

import br.com.florfin.common.BusinessException;
import br.com.florfin.common.Kind;
import br.com.florfin.user.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/api/categories")
public class CategoryController {

    public record CategoryDto(UUID id, String name, Kind kind) {

        static CategoryDto from(Category c) {
            return new CategoryDto(c.getId(), c.getName(), c.getKind());
        }
    }

    public record CategoryRequest(
            @NotBlank(message = "Informe o nome.") @Size(max = 60, message = "Use até 60 caracteres.") String name,
            Kind kind) {
    }

    private final CategoryService service;
    private final CurrentUser currentUser;

    public CategoryController(CategoryService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    List<CategoryDto> list() {
        return service.list(currentUser.id()).stream().map(CategoryDto::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CategoryDto create(@Valid @RequestBody CategoryRequest request) {
        if (request.kind() == null) {
            throw new BusinessException("Informe se a categoria é de receita ou despesa.");
        }
        return CategoryDto.from(service.create(currentUser.id(), request.name(), request.kind()));
    }

    @PutMapping("/{id}")
    CategoryDto rename(@PathVariable UUID id, @Valid @RequestBody CategoryRequest request) {
        return CategoryDto.from(service.rename(currentUser.id(), id, request.name()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) {
        service.delete(currentUser.id(), id);
    }
}
