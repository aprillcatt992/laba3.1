package org.cloud.service.model;

import org.cloud.service.exception.InvalidSubscriptionException;

/**
 * Подписка юридического лица.
 * Цена = (базовая цена * коэффициент тарифа + услуги) * количество лицензий.
 */
public class CorporateCloudStorage extends CloudStorage {

    private final int activeLicensesCount;

    public CorporateCloudStorage(String name, double basePrice, String tariff, int activeLicensesCount) {
        super(name, basePrice, tariff);
        if (activeLicensesCount < 1) {
            throw new InvalidSubscriptionException(
                    "Количество лицензий не может быть меньше 1: " + activeLicensesCount);
        }
        this.activeLicensesCount = activeLicensesCount;
    }

    @Override
    public double calculateBillingPrice() {
        double price = getBasePrice() * coefficientFor(getTariff());
        for (BackupOption option : appliedOptions) {
            price += option.getCost();
        }
        return price * activeLicensesCount;
    }

    public int getActiveLicensesCount() {
        return activeLicensesCount;
    }}