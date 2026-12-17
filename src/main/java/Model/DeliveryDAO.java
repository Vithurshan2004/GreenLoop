package Model;

import Utility.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeliveryDAO {

    public void addDelivery(Delivery delivery) {
        long startTime = System.currentTimeMillis();
        String sql = "INSERT INTO deliveries (orderID, agentID, scheduledDate, timeSlot, deliveryStatus) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sql)) {
            long connTime = System.currentTimeMillis();
            System.out.println("[DB Timing] addDelivery - DB connection time: " + (connTime - startTime) + " ms");
            s.setInt(1, delivery.getOrderID());
            s.setInt(2, delivery.getAgentID());
            s.setString(3, delivery.getScheduledDate());
            s.setString(4, delivery.getTimeSlot());
            s.setString(5, delivery.getDeliveryStatus());
            long execStart = System.currentTimeMillis();
            s.executeUpdate();
            long execEnd = System.currentTimeMillis();
            System.out.println("[DB Timing] addDelivery - Query execution time: " + (execEnd - execStart) + " ms");
        } catch (SQLException e) {
            System.out.println("Error adding delivery: " + e.getMessage());
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] addDelivery - Total time: " + (endTime - startTime) + " ms");
    }

    public void updateDelivery(Delivery delivery) {
        long startTime = System.currentTimeMillis();
        String sql = "UPDATE deliveries SET orderID = ?, agentID = ?, scheduledDate = ?, timeSlot = ?, deliveryStatus = ? WHERE deliveryID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sql)) {
            long connTime = System.currentTimeMillis();
            System.out.println("[DB Timing] updateDelivery - DB connection time: " + (connTime - startTime) + " ms");
            s.setInt(1, delivery.getOrderID());
            s.setInt(2, delivery.getAgentID());
            s.setString(3, delivery.getScheduledDate());
            s.setString(4, delivery.getTimeSlot());
            s.setString(5, delivery.getDeliveryStatus());
            s.setInt(6, delivery.getDeliveryID());
            long execStart = System.currentTimeMillis();
            s.executeUpdate();
            long execEnd = System.currentTimeMillis();
            System.out.println("[DB Timing] updateDelivery - Query execution time: " + (execEnd - execStart) + " ms");
        } catch (SQLException e) {
            System.out.println("Error updating delivery: " + e.getMessage());
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] updateDelivery - Total time: " + (endTime - startTime) + " ms");
    }

    public List<Delivery> getAllDeliveries() {
        long startTime = System.currentTimeMillis();
        List<Delivery> list = new ArrayList<>();
        String sql = "SELECT * FROM deliveries";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet result = stmt.executeQuery(sql)) {
            long connTime = System.currentTimeMillis();
            System.out.println("[DB Timing] getAllDeliveries - DB connection time: " + (connTime - startTime) + " ms");
            long execStart = System.currentTimeMillis();
            while (result.next()) {
                Delivery delivery = new Delivery(
                        result.getInt("deliveryID"),
                        result.getInt("orderID"),
                        result.getInt("agentID"),
                        result.getString("scheduledDate"),
                        result.getString("timeSlot"),
                        result.getString("deliveryStatus"),
                        result.getString("deliveredOn")
                );
                list.add(delivery);
            }
            long execEnd = System.currentTimeMillis();
            System.out.println("[DB Timing] getAllDeliveries - Query execution time: " + (execEnd - execStart) + " ms");
        } catch (SQLException e) {
            System.out.println("Error retrieving deliveries: " + e.getMessage());
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] getAllDeliveries - Total time: " + (endTime - startTime) + " ms");
        return list;
    }
}
