package ua.edu.lab.service;

import ua.edu.lab.dao.RecordDAO;
import ua.edu.lab.model.Record;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Бізнес-логіка системи обліку підписок. */
public class RecordService {
    private final RecordDAO dao;
    private final Clock clock;

    /** Конструктор для звичайної роботи застосунку. */
    public RecordService() {
        this(new RecordDAO(), Clock.systemDefaultZone());
    }

    /** Конструктор для тестування з підміною DAO. */
    public RecordService(RecordDAO dao) {
        this(dao, Clock.systemDefaultZone());
    }

    /** Конструктор дає змогу зафіксувати поточну дату в тестах. */
    public RecordService(RecordDAO dao, Clock clock) {
        if (dao == null) {
            throw new IllegalArgumentException("DAO не може бути null");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Годинник не може бути null");
        }
        this.dao = dao;
        this.clock = clock;
    }

    public List<Record> getAll() {
        return dao.getAll();
    }

    public Record getById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID має бути додатним");
        }
        return dao.getById(id);
    }

    public Record add(Record record) {
        validate(record);
        return dao.add(record);
    }

    public boolean update(Record record) {
        validate(record);
        if (record.getId() <= 0) {
            throw new IllegalArgumentException("ID має бути додатним");
        }
        return dao.update(record);
    }

    public boolean delete(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID має бути додатним");
        }
        return dao.delete(id);
    }

    /** Перевіряє обов'язкові поля та дату завершення підписки. */
    public void validate(Record record) {
        if (record == null) {
            throw new IllegalArgumentException("Дані підписки відсутні");
        }
        if (record.getUsername() == null || record.getUsername().isBlank()) {
            throw new IllegalArgumentException("Введіть ім'я користувача");
        }
        if (record.getSubscriptionType() == null || record.getSubscriptionType().isBlank()) {
            throw new IllegalArgumentException("Введіть тип підписки");
        }
        if (record.getEndDate() == null) {
            throw new IllegalArgumentException("Вкажіть дату завершення");
        }
        if (!record.getEndDate().isAfter(LocalDate.now(clock))) {
            throw new IllegalArgumentException(
                    "Дата завершення має бути пізнішою за поточну дату");
        }
    }
}
