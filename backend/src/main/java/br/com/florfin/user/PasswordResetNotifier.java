package br.com.florfin.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Envia o link de redefinição de senha.
 * No Ciclo 1 ainda não há serviço de e-mail definido: em desenvolvimento, o link é escrito no log.
 * Trocar por um envio real de e-mail antes de publicar.
 */
@Component
public class PasswordResetNotifier {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetNotifier.class);

    private final String frontendUrl;

    public PasswordResetNotifier(@Value("${florfin.frontend-url}") String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    public void send(User user, String token) {
        log.info("[DEV] Link de redefinição de senha: {}/redefinir-senha?token={}", frontendUrl, token);
    }
}
