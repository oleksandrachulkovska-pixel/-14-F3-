package ua.edu.lab.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.edu.lab.dao.RecordDAO;
import ua.edu.lab.model.Record;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecordServiceTest {
    private static final LocalDate TEST_TODAY = LocalDate.of(2026, 12, 1);

    private RecordDAO dao;
    private RecordService service;

    @BeforeEach
    void setUp() {
        dao = mock(RecordDAO.class);
        Clock fixedClock = Clock.fixed(
                Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);
        service = new RecordService(dao, fixedClock);
    }

    @Test
    void addValidSubscription() {
        Record record = new Record("Олена", "Місячна", TEST_TODAY.plusDays(1));
        when(dao.add(record)).thenReturn(record);

        Record result = service.add(record);

        assertSame(record, result);
        assertEquals("Олена", result.getUsername());
        assertEquals("Місячна", result.getSubscriptionType());
        assertEquals(LocalDate.of(2026, 12, 2), result.getEndDate());
        verify(dao).add(record);
    }

    @Test
    void rejectsNullSubscription() {
        assertThrows(IllegalArgumentException.class, () -> service.add(null));
        verifyNoInteractions(dao);
    }

    @Test
    void rejectsBlankUsername() {
        Record record = new Record("   ", "Місячна", TEST_TODAY.plusDays(1));
        assertThrows(IllegalArgumentException.class, () -> service.add(record));
        verifyNoInteractions(dao);
    }

    @Test
    void rejectsBlankSubscriptionType() {
        Record record = new Record("Олена", "  ", TEST_TODAY.plusDays(1));
        assertThrows(IllegalArgumentException.class, () -> service.add(record));
        verifyNoInteractions(dao);
    }

    @Test
    void rejectsMissingEndDate() {
        Record record = new Record("Олена", "Місячна", null);
        assertThrows(IllegalArgumentException.class, () -> service.add(record));
        verifyNoInteractions(dao);
    }

    @Test
    void rejectsEndDateEqualToFixedToday() {
        Record record = new Record("Олена", "Місячна", TEST_TODAY);
        assertThrows(IllegalArgumentException.class, () -> service.add(record));
        verifyNoInteractions(dao);
    }

    @Test
    void rejectsPastEndDate() {
        Record record = new Record("Олена", "Місячна", TEST_TODAY.minusDays(1));
        assertThrows(IllegalArgumentException.class, () -> service.add(record));
        verifyNoInteractions(dao);
    }

    @Test
    void updateChangesSubscriptionBySpecificId() {
        Record record = new Record(7, "Олена", "Річна", TEST_TODAY.plusDays(30));
        when(dao.update(record)).thenReturn(true);

        assertTrue(service.update(record));
        verify(dao).update(record);
        verifyNoMoreInteractions(dao);
    }

    @Test
    void updateRejectsNonPositiveId() {
        Record record = new Record(0, "Олена", "Річна", TEST_TODAY.plusDays(30));
        assertThrows(IllegalArgumentException.class, () -> service.update(record));
        verifyNoInteractions(dao);
    }

    @Test
    void deleteRemovesSubscriptionBySpecificId() {
        when(dao.delete(7)).thenReturn(true);

        assertTrue(service.delete(7));
        verify(dao).delete(7);
        verifyNoMoreInteractions(dao);
    }

    @Test
    void deleteRejectsNonPositiveId() {
        assertThrows(IllegalArgumentException.class, () -> service.delete(0));
        verifyNoInteractions(dao);
    }

    @Test
    void getByIdReturnsRequestedSubscription() {
        Record expected = new Record(7, "Олена", "Місячна", TEST_TODAY.plusDays(10));
        when(dao.getById(7)).thenReturn(expected);

        Record actual = service.getById(7);

        assertNotNull(actual);
        assertEquals(7, actual.getId());
        assertEquals("Олена", actual.getUsername());
        verify(dao).getById(7);
    }

    @Test
    void getByIdRejectsNonPositiveId() {
        assertThrows(IllegalArgumentException.class, () -> service.getById(-1));
        verifyNoInteractions(dao);
    }

    @Test
    void getAllReturnsAllSubscriptions() {
        List<Record> expected = List.of(
                new Record(7, "Олена", "Місячна", TEST_TODAY.plusDays(10)),
                new Record(8, "Іван", "Річна", TEST_TODAY.plusDays(20)));
        when(dao.getAll()).thenReturn(expected);

        List<Record> actual = service.getAll();

        assertEquals(2, actual.size());
        assertEquals(List.of(7, 8), actual.stream().map(Record::getId).toList());
        verify(dao).getAll();
    }
}
