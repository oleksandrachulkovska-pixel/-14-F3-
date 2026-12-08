package ua.edu.lab.service;

import ua.edu.lab.model.Record;
import java.time.LocalDate;
import java.util.List;

public class SubscriptionStatistics {
    private final int totalSubscriptions;
    private final int distinctTypes;
    private final int endingWithin30Days;

    public SubscriptionStatistics(List<Record> records) {
        LocalDate today = LocalDate.now();
        LocalDate limit = today.plusDays(30);
        this.totalSubscriptions = records.size();
        this.distinctTypes = (int) records.stream()
                .map(Record::getSubscriptionType).filter(s -> s != null).distinct().count();
        this.endingWithin30Days = (int) records.stream()
                .map(Record::getEndDate).filter(d -> d != null)
                .filter(d -> !d.isBefore(today) && !d.isAfter(limit)).count();
    }

    public int getTotalSubscriptions() { return totalSubscriptions; }
    public int getDistinctTypes() { return distinctTypes; }
    public int getEndingWithin30Days() { return endingWithin30Days; }
}
