package Model;

import Utility.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdersDAO {

    public void addOrder(Orders order) {
        long startTime = System.currentTimeMillis();
        String sql = "INSERT INTO orders (clientID, orderStatus, totalAmount, orderNotes) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sql)) {
            long connTime = System.currentTimeMillis();
            System.out.println("[DB Timing] addOrder - DB connection time: " + (connTime - startTime) + " ms");

            s.setInt(1, order.getClientID());
            s.setString(2, order.getOrderStatus());
            s.setDouble(3, order.getTotalAmount());
            s.setString(4, order.getOrderNotes());

            long execStart = System.currentTimeMillis();
            s.executeUpdate();
            long execEnd = System.currentTimeMillis();
            System.out.println("[DB Timing] addOrder - Query execution time: " + (execEnd - execStart) + " ms");
        } catch (SQLException e) {
            System.out.println("Error adding order: " + e.getMessage());
            e.printStackTrace();
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] addOrder - Total time: " + (endTime - startTime) + " ms");
    }

    public void updateOrder(Orders order) {
        long startTime = System.currentTimeMillis();
        String sql = "UPDATE orders SET clientID = ?, orderStatus = ?, totalAmount = ?, orderNotes = ? WHERE orderID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sql)) {
            long connTime = System.currentTimeMillis();
            System.out.println("[DB Timing] updateOrder - DB connection time: " + (connTime - startTime) + " ms");

            s.setInt(1, order.getClientID());
            s.setString(2, order.getOrderStatus());
            s.setDouble(3, order.getTotalAmount());
            s.setString(4, order.getOrderNotes());
            s.setInt(5, order.getOrderID());

            long execStart = System.currentTimeMillis();
            s.executeUpdate();
            long execEnd = System.currentTimeMillis();
            System.out.println("[DB Timing] updateOrder - Query execution time: " + (execEnd - execStart) + " ms");
        } catch (SQLException e) {
            System.out.println("Error updating order: " + e.getMessage());
            e.printStackTrace();
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] updateOrder - Total time: " + (endTime - startTime) + " ms");
    }

    public void deleteOrder(int orderID) {
        long startTime = System.currentTimeMillis();
        String sql = "DELETE FROM orders WHERE orderID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sql)) {
            long connTime = System.currentTimeMillis();
            System.out.println("[DB Timing] deleteOrder - DB connection time: " + (connTime - startTime) + " ms");

            s.setInt(1, orderID);

            long execStart = System.currentTimeMillis();
            s.executeUpdate();
            long execEnd = System.currentTimeMillis();
            System.out.println("[DB Timing] deleteOrder - Query execution time: " + (execEnd - execStart) + " ms");
        } catch (SQLException e) {
            System.out.println("Error deleting order: " + e.getMessage());
            e.printStackTrace();
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] deleteOrder - Total time: " + (endTime - startTime) + " ms");
    }

    public List<Orders> getAllOrders() {
        long startTime = System.currentTimeMillis();
        List<Orders> list = new ArrayList<>();
        String sql = "SELECT * FROM orders";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet result = stmt.executeQuery(sql)) {
            long connTime = System.currentTimeMillis();
            System.out.println("[DB Timing] getAllOrders - DB connection time: " + (connTime - startTime) + " ms");

            long execStart = System.currentTimeMillis();
            while (result.next()) {
                Orders order = new Orders(
                        result.getInt("orderID"),
                        result.getInt("clientID"),
                        result.getString("orderStatus"),
                        result.getTimestamp("createdOn"),
                        result.getString("orderNotes"),
                        result.getDouble("totalAmount")
                );
                list.add(order);
            }
            long execEnd = System.currentTimeMillis();
            System.out.println("[DB Timing] getAllOrders - Query execution time: " + (execEnd - execStart) + " ms");
        } catch (SQLException e) {
            System.out.println("Error getting orders list: " + e.getMessage());
            e.printStackTrace();
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] getAllOrders - Total time: " + (endTime - startTime) + " ms");
        return list;
    }

    public void updateOrderStatus(int orderID, String orderStatus, double totalAmount) {
        long startTime = System.currentTimeMillis();
        String sql = "UPDATE orders SET orderStatus = ?, totalAmount = ? WHERE orderID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sql)) {
            s.setString(1, orderStatus);
            s.setDouble(2, totalAmount);
            s.setInt(3, orderID);
            s.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error updating order status: " + e.getMessage());
            e.printStackTrace();
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] updateOrderStatus - Total time: " + (endTime - startTime) + " ms");
    }
}
