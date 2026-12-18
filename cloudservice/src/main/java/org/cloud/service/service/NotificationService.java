package org.cloud.service.service;

/** Архитектурный контракт сервиса уведомлений (Dependency Injection). */
public interface NotificationService {

    void sendNotification(String message, String recipient);
}