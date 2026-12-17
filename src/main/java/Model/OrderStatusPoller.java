package Model;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import Utility.DBConnection;

public class OrderStatusPoller {
    private final Connection conn;
    private final ClientNotificationDAO notificationDAO;
    private final Map<Integer, OrderSnapshot> lastSnapshot = new HashMap<>();

    public OrderStatusPoller() {
        conn = DBConnection.getConnection();
        notificationDAO = new ClientNotificationDAO();
    }

    public void startPolling() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::poll, 0, 3, TimeUnit.SECONDS);
    }

    private void poll() {
        String sql = "SELECT orderID, clientID, orderStatus, totalAmount FROM orders";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int orderID   = rs.getInt("orderID");
                int clientID  = rs.getInt("clientID");
                String status = rs.getString("orderStatus");
                double total  = rs.getDouble("totalAmount");

                OrderSnapshot prev = lastSnapshot.get(orderID);
                if (prev != null) {
                    if (!Objects.equals(prev.status, status)) {
                        notificationDAO.addNotification(clientID, orderID,
                                "Your order #" + orderID + " status has changed to: " + status);
                    }
                    if (prev.totalAmount != total) {
                        notificationDAO.addNotification(clientID, orderID,
                                "Your order #" + orderID + " total has been updated to: " + total);
                    }
                }
                lastSnapshot.put(orderID, new OrderSnapshot(status, total));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static class OrderSnapshot {
        String status;
        double totalAmount;

        OrderSnapshot(String status, double totalAmount) {
            this.status = status;
            this.totalAmount = totalAmount;
        }
    }
}
