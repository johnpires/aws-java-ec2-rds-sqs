package com.destinodev.ecommerce.exception;

/**
 * Exceção lançada quando um recurso não é encontrado
 *
 * @author Destinodev
 * @version 1.0.0
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Construtor com mensagem
     *
     * @param message mensagem da exceção
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Construtor com mensagem e causa
     *
     * @param message mensagem da exceção
     * @param cause exceção original
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
