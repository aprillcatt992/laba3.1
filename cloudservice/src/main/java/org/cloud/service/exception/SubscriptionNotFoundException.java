package org.cloud.service.exception;

/** Проверяемое исключение: подписка не найдена в базе данных. */
public class SubscriptionNotFoundException extends Exception {

    public SubscriptionNotFoundException(String message) {
        super(message);
    }
}