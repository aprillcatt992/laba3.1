package org.cloud.service.model;

/** Дополнительная услуга: резервное копирование. */
public class BackupOption {

    private final String name;
    private double cost;

    public BackupOption(String name, double cost) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название опции не может быть пустым");
        }
        this.name = name;
        setCost(cost);
    }

    public String getName() {
        return name;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        if (cost < 0) {
            throw new IllegalArgumentException("Стоимость не может быть отрицательной: " + cost);
        }
        this.cost = cost;
    }
}