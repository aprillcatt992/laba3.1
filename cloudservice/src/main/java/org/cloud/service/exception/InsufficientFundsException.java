package org.cloud.service.exception;

/** Проверяемое исключение: на балансе недостаточно средств для оплаты. */
public class InsufficientFundsException extends Exception {

    public InsufficientFundsException(String message) {
        super(message);
    }
}