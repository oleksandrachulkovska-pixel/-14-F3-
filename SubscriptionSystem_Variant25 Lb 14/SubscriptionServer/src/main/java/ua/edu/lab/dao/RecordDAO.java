package ua.edu.lab.dao;

import ua.edu.lab.model.Record;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecordDAO {
    public List<Record> getAll() {
        String sql = "SELECT id, username, subscription_type, end_date FROM subscriptions ORDER BY id";
        List<Record> records = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) records.add(map(rs));
            return records;
        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося отримати підписки з БД", e);
        }
    }

    public Record getById(int id) {
        String sql = "SELECT id, username, subscription_type, end_date FROM subscriptions WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося знайти підписку", e);
        }
    }

    public Record add(Record record) {
        String sql = "INSERT INTO subscriptions(username, subscription_type, end_date) VALUES(?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, record.getUsername());
            ps.setString(2, record.getSubscriptionType());
            ps.setDate(3, Date.valueOf(record.getEndDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) record.setId(keys.getInt(1));
            }
            return record;
        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося додати підписку", e);
        }
    }

    public boolean update(Record record) {
        String sql = "UPDATE subscriptions SET username=?, subscription_type=?, end_date=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, record.getUsername());
            ps.setString(2, record.getSubscriptionType());
            ps.setDate(3, Date.valueOf(record.getEndDate()));
            ps.setInt(4, record.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося оновити підписку", e);
        }
    }

    public boolean delete(int id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM subscriptions WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося видалити підписку", e);
        }
    }

    private Record map(ResultSet rs) throws SQLException {
        return new Record(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("subscription_type"),
                rs.getDate("end_date").toLocalDate()
        );
    }
}
