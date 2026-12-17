package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import Utility.DBConnection;

public class AgentNotificationDAO {

    public void addNotification(int agentId, int deliveryId, String message) {
        String sql = "INSERT INTO agentnotifications (agentID, deliveryID, message) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, agentId);
            if (deliveryId > 0) {
                stmt.setInt(2, deliveryId);
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setString(3, message);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public java.util.List<AgentNotification> getNotificationsByAgentId(int agentId) {
        java.util.List<AgentNotification> notifications = new java.util.ArrayList<>();
        String sql = "SELECT * FROM agentnotifications WHERE agentID = ? ORDER BY sentOn DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, agentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                AgentNotification notification = new AgentNotification(
                        rs.getInt("notificationID"),
                        rs.getInt("agentID"),
                        rs.getObject("deliveryID") != null ? rs.getInt("deliveryID") : 0,
                        rs.getString("message"),
                        rs.getTimestamp("sentOn")
                );
                notifications.add(notification);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return notifications;
    }

    public void clearAllNotificationsForAgent(int agentId) {
        String sql = "DELETE FROM agentnotifications WHERE agentID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, agentId);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int getNotificationIdByMessageAndTimestamp(int agentId, String message, String sentOn) {
        String sql = "SELECT notificationID FROM agentnotifications WHERE agentID = ? AND message = ? AND sentOn = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, agentId);
            stmt.setString(2, message);
            stmt.setString(3, sentOn);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("notificationID");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public void deleteNotification(int notificationId) {
        String sql = "DELETE FROM agentnotifications WHERE notificationID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, notificationId);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
