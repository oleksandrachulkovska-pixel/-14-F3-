CREATE DATABASE IF NOT EXISTS subscription_db
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE subscription_db;

CREATE TABLE IF NOT EXISTS subscriptions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    subscription_type VARCHAR(100) NOT NULL,
    end_date DATE NOT NULL
);

INSERT INTO subscriptions (username, subscription_type, end_date) VALUES
('Іван', 'Місячна', DATE_ADD(CURDATE(), INTERVAL 5 DAY)),
('Петро', 'Річна', DATE_ADD(CURDATE(), INTERVAL 45 DAY)),
('Олена', 'Місячна', DATE_ADD(CURDATE(), INTERVAL 20 DAY)),
('Марія', 'Семестрова', DATE_ADD(CURDATE(), INTERVAL 10 DAY)),
('Андрій', 'Річна', DATE_ADD(CURDATE(), INTERVAL 60 DAY));
