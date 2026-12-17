package Model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Utility.DBConnection;

public class DeliveryAgentDAO {

    public void addAgent(DeliveryAgent a) {
        long startTime = System.currentTimeMillis();
        String sql = "INSERT INTO deliveryagents (agentID, agentName, agentContact, vehicleType, vehicleNumber, deliveryHistory, availability) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, a.getAgentID());
            stmt.setString(2, a.getAgentName());
            stmt.setString(3, a.getAgentContact());
            stmt.setString(4, a.getVehicleType());
            stmt.setString(5, a.getVehicleNumber());
            stmt.setString(6, a.getDeliveryHistory());
            stmt.setString(7, a.getAvailability());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error adding agent: " + e.getMessage());
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] addAgent - Total time: " + (endTime - startTime) + " ms");
    }

    public void updateAgent(DeliveryAgent a) {
        long startTime = System.currentTimeMillis();
        String sql = "UPDATE deliveryagents SET agentContact = ?, vehicleType = ?, vehicleNumber = ?, deliveryHistory = ?, availability = ? WHERE agentID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sql)) {
            long connTime = System.currentTimeMillis();
            System.out.println("[DB Timing] updateAgent - DB connection time: " + (connTime - startTime) + " ms");
            s.setString(1, a.getAgentContact());
            s.setString(2, a.getVehicleType());
            s.setString(3, a.getVehicleNumber());
            s.setString(4, a.getDeliveryHistory());
            s.setString(5, a.getAvailability());
            s.setInt(6, a.getAgentID());
            long execStart = System.currentTimeMillis();
            s.executeUpdate();
            long execEnd = System.currentTimeMillis();
            System.out.println("[DB Timing] updateAgent - Query execution time: " + (execEnd - execStart) + " ms");
        } catch (SQLException e) {
            System.out.println("Error updating agent: " + e.getMessage());
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] updateAgent - Total time: " + (endTime - startTime) + " ms");
    }

    public void deleteAgent(int agentID) {
        long startTime = System.currentTimeMillis();
        String sql = "DELETE FROM deliveryagents WHERE agentID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement s = conn.prepareStatement(sql)) {
            long connTime = System.currentTimeMillis();
            System.out.println("[DB Timing] deleteAgent - DB connection time: " + (connTime - startTime) + " ms");
            s.setInt(1, agentID);
            long execStart = System.currentTimeMillis();
            s.executeUpdate();
            long execEnd = System.currentTimeMillis();
            System.out.println("[DB Timing] deleteAgent - Query execution time: " + (execEnd - execStart) + " ms");
        } catch (SQLException e) {
            System.out.println("Error deleting agent: " + e.getMessage());
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] deleteAgent - Total time: " + (endTime - startTime) + " ms");
    }

    public List<DeliveryAgent> getAllAgents() {
        long startTime = System.currentTimeMillis();
        List<DeliveryAgent> list = new ArrayList<>();
        String sql = "SELECT da.*, u.username FROM deliveryagents da JOIN users u ON da.agentID = u.userid";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet result = stmt.executeQuery(sql)) {
            long connTime = System.currentTimeMillis();
            System.out.println("[DB Timing] getAllAgents - DB connection time: " + (connTime - startTime) + " ms");
            long execStart = System.currentTimeMillis();
            while (result.next()) {
                DeliveryAgent a = new DeliveryAgent();
                a.setAgentID(result.getInt("agentID"));
                a.setAgentName(result.getString("username"));
                a.setAgentContact(result.getString("agentContact"));
                a.setVehicleType(result.getString("vehicleType"));
                a.setVehicleNumber(result.getString("vehicleNumber"));
                a.setDeliveryHistory(result.getString("deliveryHistory"));
                a.setAvailability(result.getString("availability"));
                a.setCreatedOn(result.getString("createdOn"));
                a.setLastUpdated(result.getString("lastUpdated"));
                list.add(a);
            }
            long execEnd = System.currentTimeMillis();
            System.out.println("[DB Timing] getAllAgents - Query execution time: " + (execEnd - execStart) + " ms");
        } catch (SQLException e) {
            System.out.println("Error getting agents list: " + e.getMessage());
        }
        long endTime = System.currentTimeMillis();
        System.out.println("[DB Timing] getAllAgents - Total time: " + (endTime - startTime) + " ms");
        return list;
    }
}
