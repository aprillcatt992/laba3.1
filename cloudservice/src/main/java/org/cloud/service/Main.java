package org.cloud.service;

import org.cloud.service.billing.CloudManager;
import org.cloud.service.exception.DuplicateSubscriptionException;
import org.cloud.service.exception.InsufficientFundsException;
import org.cloud.service.exception.InvalidSubscriptionException;
import org.cloud.service.exception.SubscriptionNotFoundException;
import org.cloud.service.model.BackupOption;
import org.cloud.service.model.CloudStorage;
import org.cloud.service.model.CorporateCloudStorage;
import org.cloud.service.model.UserCloudStorage;
import org.cloud.service.service.impl.EmailNotification;
/**
 * Демонстрация контролируемого поведения системы при критических сбоях (try-catch).
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("ДОБРО ПОЖАЛОВАТЬ В СИСТЕМУ ОФОРМЛЕНИЯ ПОДПИСОК");
        System.out.println();

        CloudManager billing = new CloudManager(new EmailNotification());

        BackupOption dailyBackup = new BackupOption("Ежедневный бэкап", 50);
        BackupOption hourlyBackup = new BackupOption("Почасовой бэкап", 120);
        BackupOption weeklyBackup = new BackupOption("Еженедельный бэкап", 20);

        try {
            // ---------- База данных: 3 подписки со списками услуг ----------
            UserCloudStorage user1 = new UserCloudStorage("Подписка 512GB", 500, CloudStorage.TARIFF_512GB);
            user1.addOption(dailyBackup);
            user1.addOption(hourlyBackup);
            user1.deposit(5000);

            UserCloudStorage user2 = new UserCloudStorage("Подписка 100GB", 500);
            user2.addOption(weeklyBackup);
            user2.deposit(300); // специально мало: цена 520 > 300

            CorporateCloudStorage corp = new CorporateCloudStorage(
                    "Корпоративная 2TB", 500, CloudStorage.TARIFF_2TB, 5);
            corp.addOption(dailyBackup);
            corp.addOption(weeklyBackup);
            corp.addOption(hourlyBackup);
            corp.deposit(50000);

            billing.registerSubscription("ivan@mail.ru", user1);
            billing.registerSubscription("maria@mail.ru", user2);
            billing.registerSubscription("corp@business.ru", corp);
            System.out.println("Зарегистрировано подписок в базе: " + billing.getDatabaseSize());
            System.out.println();

            // ---------- Сценарий 1: успешная оплата ----------
            System.out.println("=== СЦЕНАРИЙ 1: ОПЛАТА СУЩЕСТВУЮЩЕГО КЛИЕНТА ===");
            billing.processPaymentByEmail("ivan@mail.ru");   // 500*2.0 + 50 + 120 = 1170
            billing.processPaymentByEmail("corp@business.ru"); // (500*4.0 + 50 + 20 + 120) * 5 = 10950
            System.out.println();

            // ---------- Сценарий 2: проверяемое исключение ----------
            System.out.println("=== СЦЕНАРИЙ 2: ОПЛАТА НЕСУЩЕСТВУЮЩЕГО EMAIL ===");
            try {
                billing.processPaymentByEmail("fake@mail.com");
            } catch (SubscriptionNotFoundException e) {
                System.out.println("[ОШИБКА] " + e.getMessage());
                System.out.println("Программа продолжила работу — аварийного завершения нет.");
            }
            System.out.println();

            // ---------- Сценарий 3: непроверяемое исключение ----------
            System.out.println("=== СЦЕНАРИЙ 3: ПОДПИСКА С ОТРИЦАТЕЛЬНОЙ ЦЕНОЙ ===");
            try {
                new UserCloudStorage("Сломанная подписка", -300, CloudStorage.TARIFF_100GB);
            } catch (InvalidSubscriptionException e) {
                System.out.println("[ОШИБКА] " + e.getMessage());
            }
            System.out.println();

            // ---------- Дополнительные проверки ----------
            System.out.println("=== ДОПОЛНИТЕЛЬНЫЕ ПРОВЕРКИ ===");
            try {
                billing.registerSubscription("ivan@mail.ru", user1);
            } catch (DuplicateSubscriptionException e) {
                System.out.println("[ОШИБКА] " + e.getMessage());
            }
            try {
                billing.processPaymentByEmail("maria@mail.ru"); // 300 < 520 -> недостаточно средств
            } catch (InsufficientFundsException e) {
                System.out.println("[ОШИБКА] " + e.getMessage());
            }
            System.out.println();

        } catch (DuplicateSubscriptionException | SubscriptionNotFoundException
                 | InsufficientFundsException e) {
            System.out.println("[КРИТИЧЕСКАЯ ОШИБКА] " + e.getMessage());
        } finally {
            System.out.println("=== ГЛОБАЛЬНАЯ СТАТИСТИКА ===");
            CloudManager.printGlobalStats();
        }
    }
}