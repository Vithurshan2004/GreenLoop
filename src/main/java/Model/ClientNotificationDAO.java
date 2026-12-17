package Model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Utility.DBConnection;

public class ClientNotificationDAO {
    private Connection conn;

    public ClientNotificationDAO() {
        conn = DBConnection.getConnection();
    }

    public List<ClientNotification> getNotificationsByClientID(int clientId) {
        List<ClientNotification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM clientnotifications WHERE clientID = ? ORDER BY sentOn DESC";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ClientNotification notification = new ClientNotification(
                        rs.getInt("notificationID"),
                        rs.getInt("clientID"),
                        rs.getObject("orderID") != null ? rs.getInt("orderID") : 0,
                        rs.getString("message"),
                        rs.getString("sentOn")
                );
                notifications.add(notification);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return notifications;
    }

    public void addNotification(int clientId, int orderId, String message) {
        String sql = "INSERT INTO clientnotifications (clientID, orderID, message) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            if (orderId > 0) {
                stmt.setInt(2, orderId);
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setString(3, message);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<ClientNotification> getAllNotifications() {
        List<ClientNotification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM clientnotifications ORDER BY sentOn DESC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ClientNotification notification = new ClientNotification(
                        rs.getInt("notificationID"),
                        rs.getInt("clientID"),
                        rs.getObject("orderID") != null ? rs.getInt("orderID") : 0,
                        rs.getString("message"),
                        rs.getString("sentOn")
                );
                notifications.add(notification);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notifications;
    }

    public int getNotificationIdByMessageAndTimestamp(String message, String timestamp, int clientId) {
        String sql = "SELECT notificationID FROM clientnotifications WHERE message = ? AND sentOn = ? AND clientID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, message);
            stmt.setString(2, timestamp);
            stmt.setInt(3, clientId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("notificationID");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public void deleteNotification(int notificationId) {
        String sql = "DELETE FROM clientnotifications WHERE notificationID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, notificationId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void clearAllNotificationsForClient(int clientId) {
        String sql = "DELETE FROM clientnotifications WHERE clientID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            int rowsAffected = stmt.executeUpdate();
            System.out.println("Rows affected by clear all: " + rowsAffected);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
