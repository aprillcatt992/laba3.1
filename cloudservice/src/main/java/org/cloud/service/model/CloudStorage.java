package org.cloud.service.model;

import org.cloud.service.exception.InvalidSubscriptionException;

import java.util.ArrayList;
import java.util.List;

/**
 * Единичная опция заменена списком услуг (ArrayList):
 * услуг может быть подключено неограниченно много.
 */
public abstract class CloudStorage {

    protected static final double COEF_100GB = 1.0;
    protected static final double COEF_512GB = 2.0;
    protected static final double COEF_2TB   = 4.0;

    public static final String TARIFF_100GB = "100GB";
    public static final String TARIFF_512GB = "512GB";
    public static final String TARIFF_2TB   = "2TB";

    private final String name;
    private final double basePrice;
    private final String tariff;

    /** Список подключённых услуг (Java Collections Framework). */
    protected final List<BackupOption> appliedOptions = new ArrayList<>();

    /** Баланс лицевого счёта — для демонстрации InsufficientFundsException. */
    private double balance;

    public CloudStorage(String name, double basePrice, String tariff) {
        if (name == null || name.isBlank()) {
            throw new InvalidSubscriptionException("Название подписки не может быть пустым");
        }
        if (basePrice <= 0) {
            throw new InvalidSubscriptionException(
                    "Базовая цена подписки \"" + name + "\" некорректна: " + basePrice);
        }
        if (tariff == null || tariff.isBlank()) {
            throw new InvalidSubscriptionException("Тариф не может быть пустым");
        }
        this.name = name;
        this.basePrice = basePrice;
        this.tariff = tariff;
    }

    /** Цепочка конструкторов: тариф по умолчанию — 100GB. */
    public CloudStorage(String name, double basePrice) {
        this(name, basePrice, TARIFF_100GB);
    }

    /** Добавляет услугу в список опций подписки. */
    public void addOption(BackupOption option) {
        if (option == null) {
            throw new IllegalArgumentException("Опция не может быть null");
        }
        appliedOptions.add(option);
    }

    /** Пополнение баланса лицевого счёта. */
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть положительной: " + amount);
        }
        this.balance += amount;
    }

    /** Списание средств с баланса (проверка достаточности — в сервисном слое). */
    public void charge(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Сумма списания не может быть отрицательной: " + amount);
        }
        this.balance -= amount;
    }

    /** Абстрактный расчёт итоговой стоимости с учётом списка опций. */
    public abstract double calculateBillingPrice();

    /** Коэффициент тарифа. Неизвестный тариф — исключение (ЛР3: без «исправлений на лету»). */
    protected static double coefficientFor(String tariff) {
        return switch (tariff) {
            case TARIFF_100GB -> COEF_100GB;
            case TARIFF_512GB -> COEF_512GB;
            case TARIFF_2TB   -> COEF_2TB;
            default -> throw new InvalidSubscriptionException("Неизвестный тариф: " + tariff);
        };
    }

    public String getName() {
        return name;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public String getTariff() {
        return tariff;
    }

    public List<BackupOption> getAppliedOptions() {
        return appliedOptions;
    }

    public double getBalance() {
        return balance;
    }
}