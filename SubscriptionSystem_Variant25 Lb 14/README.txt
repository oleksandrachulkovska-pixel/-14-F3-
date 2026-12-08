ЛАБОРАТОРНА РОБОТА №13 — ВАРІАНТ 25
Система обліку підписок

Структура:
- SubscriptionServer — серверний Maven WAR-проєкт для Apache Tomcat 9
- SubscriptionClient — JavaFX Maven-клієнт

ПОРЯДОК ЗАПУСКУ:
1. Встановити JDK 21, Maven, XAMPP/MySQL та Apache Tomcat 9.
2. Виконати SubscriptionServer/database.sql у phpMyAdmin.
3. Перевірити логін/пароль у SubscriptionServer/src/main/java/ua/edu/lab/dao/DBConnection.java.
4. Відкрити SubscriptionServer як Maven-проєкт та виконати: mvn clean package
5. Скопіювати SubscriptionServer/target/subscription-server.war до Tomcat 9/webapps.
6. Запустити Tomcat. Перевірити: http://localhost:8080/subscription-server/
7. Відкрити SubscriptionClient як Maven-проєкт. Виконати: mvn clean javafx:run
8. Для Gemini задати змінну середовища GEMINI_API_KEY. Не вставляти ключ у код, звіт або скриншоти.
   За потреби можна задати GEMINI_MODEL (типово gemini-2.0-flash).

ВАЖЛИВО:
- Tomcat 9 використовує javax.servlet. Не використовуйте Tomcat 10 без міграції на jakarta.servlet.
- Для MySQL з паролем змініть PASSWORD у DBConnection.java.
- При першому запуску не запускайте клієнт, доки сервер і MySQL не працюють.
- Дати у SQL — демонстраційні. Змініть їх за потреби на актуальні для перевірки показника "наступні 30 днів".
