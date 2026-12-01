package br.com.florfin.common;

/** Violação de uma regra de negócio, com mensagem pronta para o usuário. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
