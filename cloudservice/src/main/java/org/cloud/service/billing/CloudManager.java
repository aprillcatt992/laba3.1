package org.cloud.service.billing;

import org.cloud.service.exception.DuplicateSubscriptionException;
import org.cloud.service.exception.InsufficientFundsException;
import org.cloud.service.exception.InvalidEmailException;
import org.cloud.service.exception.SubscriptionNotFoundException;
import org.cloud.service.model.CloudStorage;
import org.cloud.service.service.NotificationService;

import java.util.HashMap;
import java.util.Map;

/**
 * Сервисный слой учёта: имитация базы данных подписок на HashMap.
 * Ключ (Key) — email пользователя, значение (Value) — объект подписки.
 * Поиск в HashMap работает за O(1), в ArrayList — за O(N).
 */
public class CloudManager {

    private final Map<String, CloudStorage> database = new HashMap<>();
    private final NotificationService notificationService;

    private static int totalOrdersCount = 0;
    private static double totalRevenue = 0.0;

    public CloudManager(NotificationService notificationService) {
        if (notificationService == null) {
            throw new IllegalArgumentException("Сервис уведомлений не может быть null");
        }
        this.notificationService = notificationService;
    }

    /** Регистрация подписки в базе. Перед put() проверяем containsKey(). */
    public void registerSubscription(String email, CloudStorage subscription)
            throws DuplicateSubscriptionException {
        if (!isValidEmail(email)) {
            throw new InvalidEmailException("Некорректный email: \"" + email + "\"");
        }
        if (database.containsKey(email)) {
            throw new DuplicateSubscriptionException("Email " + email + " уже зарегистрирован в системе!");
        }
        database.put(email, subscription);
    }

    /**
     * Оплата по email: поиск в HashMap -> расчёт цены по цепочке коллекций ->
     * проверка баланса -> списание -> уведомление клиента.
     */
    public void processPaymentByEmail(String email)
            throws SubscriptionNotFoundException, InsufficientFundsException {
        CloudStorage subscription = database.get(email);
        if (subscription == null) {
            throw new SubscriptionNotFoundException(
                    "Пользователь с email " + email + " не зарегистрирован в CloudService!");
        }
        double price = subscription.calculateBillingPrice();
        if (subscription.getBalance() < price) {
            throw new InsufficientFundsException("Недостаточно средств: баланс "
                    + subscription.getBalance() + ", требуется " + price);
        }
        subscription.charge(price);
        totalOrdersCount++;
        totalRevenue += price;

        String receipt = "Оплачена подписка \"" + subscription.getName()
                + "\" (тариф " + subscription.getTariff() + "). Сумма: " + price + " руб.";
        notificationService.sendNotification(email, receipt);
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    public int getDatabaseSize() {
        return database.size();
    }

    public static int getTotalOrdersCount() {
        return totalOrdersCount;
    }

    public static double getTotalRevenue() {
        return totalRevenue;
    }

    public static void printGlobalStats() {
        System.out.println("========== ОБЩАЯ СТАТИСТИКА ==========");
        System.out.println("Всего заказов : " + totalOrdersCount);
        System.out.println("Общая выручка : " + totalRevenue);
        System.out.println("======================================");
    }
}