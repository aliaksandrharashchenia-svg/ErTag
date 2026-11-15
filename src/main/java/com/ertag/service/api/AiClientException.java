package com.ertag.service.api;

/**
 * Исключение при работе с ИИ.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public class AiClientException extends Exception {
    public AiClientException(String message) {
        super(message);
    }

    public AiClientException(String message, Throwable cause) {
        super(message, cause);
    }
}