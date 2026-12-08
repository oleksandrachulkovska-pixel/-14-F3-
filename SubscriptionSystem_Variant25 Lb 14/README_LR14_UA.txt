ЛАБОРАТОРНА РОБОТА №14 — ВАРІАНТ 25
Тема: Система обліку підписок

ЩО ЗМІНЕНО
1. У SubscriptionServer/pom.xml додано JUnit 5, Mockito, Surefire та Failsafe.
2. У RecordService додано ін'єкцію RecordDAO і Clock для модульних тестів.
3. RecordService перевіряє обов'язкові поля, додатність ID та дату завершення,
   яка має бути строго пізнішою за поточну дату.
4. У DBConnection додано можливість перевизначити параметри БД через -Dsubscription.db.*.
5. Додано RecordServiceTest, RecordDateFormatTest, SubscriptionStatisticsTest.
6. Додано RecordDAOIT для окремої тестової БД subscriptions_test.

ВАЖЛИВО
У початковому проєкті немає пошуку за ім'ям і точної фільтрації за типом.
Відповідно до умови варіанта ці функції не додавалися та не тестуються.
Предметні поля не змінювалися: username, subscriptionType, endDate.
Технічне поле id збережено для CRUD.

ЗАПУСК МОДУЛЬНИХ ТЕСТІВ
1. Відкрити SubscriptionSystem_Variant25 в IntelliJ IDEA.
2. Відкрити Maven-проєкт SubscriptionServer.
3. Переконатися, що Project SDK = 21.
4. У терміналі перейти в SubscriptionServer.
5. Виконати: mvn clean test
6. Звіти: target/surefire-reports

ІНТЕГРАЦІЙНИЙ ТЕСТ
1. Запустити в MySQL Workbench скрипт:
   src/test/resources/subscriptions_test.sql
2. Переконатися, що створена БД subscriptions_test і таблиця subscriptions.
3. Запустити з каталогу SubscriptionServer:
   mvn verify -Dsubscription.it.enabled=true \
     -Dsubscription.db.url="jdbc:mysql://localhost:3306/subscriptions_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true" \
     -Dsubscription.db.user=root \
     -Dsubscription.db.password="ВАШ_ПАРОЛЬ"
4. Якщо пароль MySQL порожній, залишити значення password порожнім.
5. Не вказувати subscription_db як адресу тестового підключення.

ФІКСОВАНА ДАТА ДЛЯ RecordServiceTest: 2026-12-01.
Коректна дата завершення для позитивного тесту: 2026-12-02.
Дата 2026-12-01 і дати раніше мають відхилятися.
Формат JSON дати перевіряється окремо: yyyy-MM-dd.
