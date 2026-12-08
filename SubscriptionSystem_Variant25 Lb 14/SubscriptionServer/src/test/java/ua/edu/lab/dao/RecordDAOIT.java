package ua.edu.lab.dao;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ua.edu.lab.model.Record;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Інтеграційний тест RecordDAO. Дозволений лише для окремої БД subscriptions_test. */
class RecordDAOIT {
    private static RecordDAO dao;

    @BeforeAll
    static void checkTestDatabase() {
        Assumptions.assumeTrue(
                "true".equalsIgnoreCase(System.getProperty("subscription.it.enabled")),
                "Інтеграційні тести вимкнені. Додайте -Dsubscription.it.enabled=true");

        String url = System.getProperty("subscription.db.url", "");
        Assumptions.assumeTrue(url.contains("/subscriptions_test"),
                "Інтеграційний тест дозволений тільки для subscriptions_test");

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT DATABASE()")) {
            assertTrue(result.next());
            assertEquals("subscriptions_test", result.getString(1),
                    "Заборонено виконувати тест на навчальній БД");
        } catch (Exception e) {
            throw new IllegalStateException("Не вдалося перевірити тестову БД", e);
        }
        dao = new RecordDAO();
    }

    @Test
    void createReadUpdateDeleteRecordInTestDatabase() {
        Record created = dao.add(new Record(
                "Тестовий користувач", "Тестова", LocalDate.now().plusDays(30)));
        int generatedId = created.getId();
        assertTrue(generatedId > 0, "База даних повинна повернути ID нового запису");

        try {
            Record fromDb = dao.getById(generatedId);
            assertNotNull(fromDb);
            assertEquals("Тестовий користувач", fromDb.getUsername());

            fromDb.setUsername("Оновлений тестовий користувач");
            assertTrue(dao.update(fromDb));
            assertEquals("Оновлений тестовий користувач",
                    dao.getById(generatedId).getUsername());
        } finally {
            assertTrue(dao.delete(generatedId),
                    "Тест повинен видалити лише власний тимчасовий запис");
        }
        assertNull(dao.getById(generatedId));
    }
}
