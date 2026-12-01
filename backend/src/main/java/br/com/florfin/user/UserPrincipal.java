package br.com.florfin.user;

import java.io.Serial;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Usuário autenticado guardado na sessão. Só carrega o necessário para identificar o dono dos dados. */
public record UserPrincipal(UUID id, String email, String passwordHash) implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    /** Não guarda o hash da senha na sessão depois do login. */
    public UserPrincipal withoutPassword() {
        return new UserPrincipal(id, email, "");
    }
}
