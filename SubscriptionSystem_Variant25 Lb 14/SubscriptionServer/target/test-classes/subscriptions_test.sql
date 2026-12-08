-- Скрипт створює окрему тестову БД. Не запускайте його замість database.sql.
CREATE DATABASE IF NOT EXISTS subscriptions_test
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE subscriptions_test;

CREATE TABLE IF NOT EXISTS subscriptions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    subscription_type VARCHAR(100) NOT NULL,
    end_date DATE NOT NULL
);
