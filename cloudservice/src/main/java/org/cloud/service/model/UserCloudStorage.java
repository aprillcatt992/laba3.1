package org.cloud.service.model;

/**
 * Подписка физического лица.
 * Цена = базовая цена * коэффициент тарифа + сумма всех подключённых услуг.
 */
public class UserCloudStorage extends CloudStorage {

    public UserCloudStorage(String name, double basePrice, String tariff) {
        super(name, basePrice, tariff);
    }

    public UserCloudStorage(String name, double basePrice) {
        super(name, basePrice);
    }

    @Override
    public double calculateBillingPrice() {
        double price = getBasePrice() * coefficientFor(getTariff());
        for (BackupOption option : appliedOptions) {
            price += option.getCost();
        }
        return price;
    }
}