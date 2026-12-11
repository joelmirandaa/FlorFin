package br.com.florfin.user;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import br.com.florfin.account.AccountService;
import br.com.florfin.category.CategoryService;
import br.com.florfin.common.BusinessException;
import br.com.florfin.common.NotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Duration RESET_TOKEN_VALIDITY = Duration.ofMinutes(30);

    private final UserRepository users;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordEncoder passwordEncoder;
    private final CategoryService categoryService;
    private final AccountService accountService;
    private final PasswordResetNotifier resetNotifier;
    private final SecureRandom random = new SecureRandom();

    public AuthService(
            UserRepository users,
            PasswordResetTokenRepository resetTokens,
            PasswordEncoder passwordEncoder,
            CategoryService categoryService,
            AccountService accountService,
            PasswordResetNotifier resetNotifier) {
        this.users = users;
        this.resetTokens = resetTokens;
        this.passwordEncoder = passwordEncoder;
        this.categoryService = categoryService;
        this.accountService = accountService;
        this.resetNotifier = resetNotifier;
    }

    @Transactional
    public User register(String name, String email, String password) {
        String normalizedEmail = email.trim().toLowerCase();
        if (users.existsByEmail(normalizedEmail)) {
            throw new BusinessException("Já existe uma conta com este e-mail. Tente entrar ou recuperar a senha.");
        }
        User user = users.save(new User(name.trim(), normalizedEmail, passwordEncoder.encode(password)));
        categoryService.createDefaults(user.getId());
        accountService.createDefaults(user.getId());
        return user;
    }

    @Transactional(readOnly = true)
    public User get(UUID userId) {
        return users.findById(userId).orElseThrow(() -> new NotFoundException("Usuário não encontrado."));
    }

    @Transactional
    public User rename(UUID userId, String name) {
        User user = get(userId);
        user.setName(name.trim());
        return user;
    }

    @Transactional
    public User completeTutorial(UUID userId) {
        User user = get(userId);
        if (user.getTutorialCompletedAt() == null) {
            user.setTutorialCompletedAt(Instant.now());
        }
        return user;
    }

    @Transactional
    public void changePassword(UUID userId, String currentPassword, String newPassword) {
        User user = get(userId);
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BusinessException("A senha atual não confere.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    @Transactional
    public void deleteAccount(UUID userId, String password) {
        User user = get(userId);
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException("A senha não confere.");
        }
        users.delete(user);
    }

    /** Sempre termina sem erro, exista ou não o e-mail, para não revelar quem tem conta. */
    @Transactional
    public void requestPasswordReset(String email) {
        users.findByEmail(email.trim()).ifPresent(user -> {
            byte[] bytes = new byte[32];
            random.nextBytes(bytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            resetTokens.save(new PasswordResetToken(user.getId(), sha256(token),
                    Instant.now().plus(RESET_TOKEN_VALIDITY)));
            resetNotifier.send(user, token);
        });
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        Instant now = Instant.now();
        PasswordResetToken resetToken = resetTokens.findByTokenHash(sha256(token))
                .filter(t -> t.isUsable(now))
                .orElseThrow(() -> new BusinessException("Este link expirou ou já foi usado. Peça um novo."));
        resetToken.markUsed(now);
        get(resetToken.getUserId()).setPasswordHash(passwordEncoder.encode(newPassword));
    }

    private static String sha256(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
