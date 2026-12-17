package Model;

import Utility.DBConnection;
import java.sql.*;

public class MonthlyReportDAO {
    private Connection conn;

    public MonthlyReportDAO() {
        this.conn = DBConnection.getConnection();
    }

    public MonthlyReport generateReport(int year, String month) {
        MonthlyReport report = new MonthlyReport();

        try {
            // Total orders placed in the given month
            String sqlTotalOrders = "SELECT COUNT(*) FROM orders WHERE YEAR(createdOn) = ? AND MONTHNAME(createdOn) = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlTotalOrders)) {
                stmt.setInt(1, year);
                stmt.setString(2, month);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) report.setTotalOrders(rs.getInt(1));
            }

            // Total revenue from delivered orders in the given month
            String sqlRevenue = "SELECT COALESCE(SUM(totalAmount), 0) FROM orders WHERE YEAR(createdOn) = ? AND MONTHNAME(createdOn) = ? AND orderStatus = 'Delivered'";
            try (PreparedStatement stmt = conn.prepareStatement(sqlRevenue)) {
                stmt.setInt(1, year);
                stmt.setString(2, month);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) report.setTotalRevenue(rs.getDouble(1));
            }

            // Total deliveries completed in the given month
            String sqlDeliveries = "SELECT COUNT(*) FROM deliveries WHERE YEAR(createdOn) = ? AND MONTHNAME(createdOn) = ? AND deliveryStatus = 'Delivered'";
            try (PreparedStatement stmt = conn.prepareStatement(sqlDeliveries)) {
                stmt.setInt(1, year);
                stmt.setString(2, month);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) report.setTotalDeliveries(rs.getInt(1));
            }

            // Failed deliveries in the given month
            String sqlFailed = "SELECT COUNT(*) FROM deliveries WHERE YEAR(createdOn) = ? AND MONTHNAME(createdOn) = ? AND deliveryStatus = 'Failed'";
            try (PreparedStatement stmt = conn.prepareStatement(sqlFailed)) {
                stmt.setInt(1, year);
                stmt.setString(2, month);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) report.setFailedDeliveries(rs.getInt(1));
            }

            // Low-stock items (quantityOnHand below reorderLevel)
            String sqlLowStock = "SELECT COUNT(*) FROM inventory WHERE quantityOnHand < reorderLevel";
            try (PreparedStatement stmt = conn.prepareStatement(sqlLowStock)) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) report.setLowStockItems(rs.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return report;
    }
}
