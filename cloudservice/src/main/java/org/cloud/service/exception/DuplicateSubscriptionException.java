package org.cloud.service.exception;

/** Проверяемое исключение: регистрация с уже существующим email. */
public class DuplicateSubscriptionException extends Exception {

    public DuplicateSubscriptionException(String message) {
        super(message);
    }
}