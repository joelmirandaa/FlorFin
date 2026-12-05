package br.com.florfin.user;

import java.util.UUID;

import br.com.florfin.common.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record MeDto(UUID id, String name, String email, boolean tutorialCompleted) {

        static MeDto from(User user) {
            return new MeDto(user.getId(), user.getName(), user.getEmail(), user.getTutorialCompletedAt() != null);
        }
    }

    public record RegisterRequest(
            @NotBlank(message = "Informe seu nome.") @Size(max = 120, message = "Use até 120 caracteres.") String name,
            @NotBlank(message = "Informe seu e-mail.") @Email(message = "E-mail inválido.") @Size(max = 254) String email,
            @NotBlank(message = "Crie uma senha.") @Size(min = 8, max = 72, message = "Use de 8 a 72 caracteres.")
            String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "Informe seu e-mail.") String email,
            @NotBlank(message = "Informe sua senha.") String password) {
    }

    public record ForgotRequest(@NotBlank(message = "Informe seu e-mail.") @Email(message = "E-mail inválido.") String email) {
    }

    public record ResetRequest(
            @NotBlank String token,
            @NotBlank @Size(min = 8, max = 72, message = "Use de 8 a 72 caracteres.") String password) {
    }

    public record RenameRequest(@NotBlank(message = "Informe seu nome.") @Size(max = 120) String name) {
    }

    public record ChangePasswordRequest(
            @NotBlank(message = "Informe a senha atual.") String currentPassword,
            @NotBlank @Size(min = 8, max = 72, message = "Use de 8 a 72 caracteres.") String newPassword) {
    }

    public record DeleteAccountRequest(@NotBlank(message = "Informe sua senha.") String password) {
    }

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final LoginAttemptLimiter limiter;
    private final CurrentUser currentUser;

    public AuthController(
            AuthService authService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            LoginAttemptLimiter limiter,
            CurrentUser currentUser) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.limiter = limiter;
        this.currentUser = currentUser;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    MeDto register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        User user = authService.register(request.name(), request.email(), request.password());
        authenticate(user.getEmail(), request.password(), httpRequest, httpResponse);
        return MeDto.from(user);
    }

    @PostMapping("/login")
    ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        if (limiter.isBlocked(request.email())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(ApiError.of("Muitas tentativas. Aguarde 15 minutos e tente de novo."));
        }
        try {
            UserPrincipal principal = authenticate(request.email(), request.password(), httpRequest, httpResponse);
            limiter.succeeded(request.email());
            return ResponseEntity.ok(MeDto.from(authService.get(principal.id())));
        } catch (AuthenticationException e) {
            limiter.failed(request.email());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiError.of("E-mail ou senha incorretos."));
        }
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        new SecurityContextLogoutHandler().logout(request, response, auth);
    }

    @GetMapping("/me")
    MeDto me() {
        return MeDto.from(authService.get(currentUser.id()));
    }

    /** Marca o tutorial de primeiro acesso como concluído (ou pulado). */
    @PostMapping("/me/tutorial")
    MeDto completeTutorial() {
        return MeDto.from(authService.completeTutorial(currentUser.id()));
    }

    @PatchMapping("/me")
    MeDto rename(@Valid @RequestBody RenameRequest request) {
        return MeDto.from(authService.rename(currentUser.id(), request.name()));
    }

    @PostMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(currentUser.id(), request.currentPassword(), request.newPassword());
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteAccount(
            @Valid @RequestBody DeleteAccountRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        authService.deleteAccount(currentUser.id(), request.password());
        logout(httpRequest, httpResponse);
    }

    @PostMapping("/password/forgot")
    @ResponseStatus(HttpStatus.ACCEPTED)
    void forgot(@Valid @RequestBody ForgotRequest request) {
        authService.requestPasswordReset(request.email());
    }

    @PostMapping("/password/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reset(@Valid @RequestBody ResetRequest request) {
        authService.resetPassword(request.token(), request.password());
    }

    private UserPrincipal authenticate(
            String email,
            String password,
            HttpServletRequest request,
            HttpServletResponse response) {
        Authentication auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email.trim(), password));
        UserPrincipal principal = ((UserPrincipal) auth.getPrincipal()).withoutPassword();
        Authentication stored = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, principal.getAuthorities());

        // Evita fixação de sessão: troca o identificador da sessão no login.
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(stored);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
        return principal;
    }
}
