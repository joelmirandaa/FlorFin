package br.com.florfin.common;

/** Recurso inexistente ou que não pertence ao usuário autenticado. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
