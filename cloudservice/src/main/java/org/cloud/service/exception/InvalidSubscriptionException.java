package org.cloud.service.exception;

/**
 * Непроверяемое исключение: некорректные данные подписки
 * (базовая цена <= 0, пустое название, неизвестный тариф, лицензии < 1).
 */
public class InvalidSubscriptionException extends RuntimeException {

    public InvalidSubscriptionException(String message) {
        super(message);
    }
}