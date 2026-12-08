package ua.edu.lab.service;

import org.junit.jupiter.api.Test;
import ua.edu.lab.model.Record;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SubscriptionStatisticsTest {
    @Test
    void calculatesTotalCountDistinctTypesAndEndingSoon() {
        LocalDate today = LocalDate.now();
        List<Record> records = List.of(
                new Record(1, "Іван", "Місячна", today.plusDays(5)),
                new Record(2, "Олена", "Місячна", today.plusDays(20)),
                new Record(3, "Марія", "Річна", today.plusDays(45)));

        SubscriptionStatistics statistics = new SubscriptionStatistics(records);

        assertEquals(3, statistics.getTotalSubscriptions());
        assertEquals(2, statistics.getDistinctTypes());
        assertEquals(2, statistics.getEndingWithin30Days());
    }

    @Test
    void emptyListProducesZeroStatistics() {
        SubscriptionStatistics statistics = new SubscriptionStatistics(List.of());
        assertAll(
                () -> assertEquals(0, statistics.getTotalSubscriptions()),
                () -> assertEquals(0, statistics.getDistinctTypes()),
                () -> assertEquals(0, statistics.getEndingWithin30Days()));
    }
}
