package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import Utility.DBConnection;

public class AgentOrdersDAO {

    public List<Orders> getOrdersByAgentId(int agentId) {
        List<Orders> orders = new ArrayList<>();
        String query = "SELECT o.* FROM orders o " +
                       "JOIN deliveries d ON o.orderID = d.orderID " +
                       "WHERE d.agentID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, agentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Orders order = new Orders(
                        rs.getInt("orderID"),
                        rs.getInt("clientID"),
                        rs.getString("orderStatus"),
                        rs.getTimestamp("createdOn"),
                        rs.getString("orderNotes")
                );
                order.setTotalAmount(rs.getDouble("totalAmount"));
                orders.add(order);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orders;
    }
}
