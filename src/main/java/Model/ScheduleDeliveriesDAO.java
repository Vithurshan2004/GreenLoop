package Model;

import Utility.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDeliveriesDAO {

    public List<Delivery> getDeliveriesByClientId(int clientId) {
        List<Delivery> deliveries = new ArrayList<>();
        String query = "SELECT d.* FROM deliveries d " +
                       "JOIN orders o ON d.orderID = o.orderID " +
                       "WHERE o.clientID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Delivery delivery = new Delivery();
                delivery.setDeliveryID(rs.getInt("deliveryID"));
                delivery.setOrderID(rs.getInt("orderID"));
                delivery.setAgentID(rs.getInt("agentID"));
                delivery.setScheduledDate(rs.getString("scheduledDate"));
                delivery.setTimeSlot(rs.getString("timeSlot"));
                delivery.setDeliveryStatus(rs.getString("deliveryStatus"));
                delivery.setDeliveredOn(rs.getString("deliveredOn"));
                deliveries.add(delivery);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return deliveries;
    }
}
