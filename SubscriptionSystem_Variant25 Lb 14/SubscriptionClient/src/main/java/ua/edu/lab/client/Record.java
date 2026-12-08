package ua.edu.lab.client;

import java.time.LocalDate;

public class Record {
    private int id;
    private String username;
    private String subscriptionType;
    private LocalDate endDate;

    public Record() {}
    public Record(int id, String username, String subscriptionType, LocalDate endDate) {
        this.id = id; this.username = username;
        this.subscriptionType = subscriptionType; this.endDate = endDate;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getSubscriptionType() { return subscriptionType; }
    public void setSubscriptionType(String subscriptionType) { this.subscriptionType = subscriptionType; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
