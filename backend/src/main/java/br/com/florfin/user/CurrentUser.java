package br.com.florfin.user;

import java.util.UUID;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Fonte única do identificador do usuário autenticado. Os serviços usam este id em todas as consultas;
 * nunca um id de usuário vindo da requisição.
 */
@Component
public class CurrentUser {

    public UUID id() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.id();
        }
        throw new AuthenticationCredentialsNotFoundException("Sem usuário autenticado");
    }
}
