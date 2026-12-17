package Model;

import Utility.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsersDAO {

    public boolean addUser(Users user, String role) {
        String sql = "INSERT INTO users (email, username, password, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getEmail());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, role);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateUser(Users user, String role) {
        String sql = "UPDATE users SET username = ?, password = ?, role = ? WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, role);
            stmt.setString(4, user.getEmail());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUser(String email) {
        try (Connection conn = DBConnection.getConnection()) {

            // Step 1: Get userid from email
            int userId = -1;
            try (PreparedStatement getIdStmt = conn.prepareStatement(
                    "SELECT userid FROM users WHERE email = ?")) {
                getIdStmt.setString(1, email);
                try (ResultSet rs = getIdStmt.executeQuery()) {
                    if (rs.next()) userId = rs.getInt("userid");
                }
            }
            if (userId == -1) return false;

            // Step 2: Delete from agentnotifications
            try (PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM agentnotifications WHERE agentID = ?")) {
                stmt.setInt(1, userId);
                stmt.executeUpdate();
            }

            // Step 3: Delete from deliveries
            try (PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM deliveries WHERE agentID = ?")) {
                stmt.setInt(1, userId);
                stmt.executeUpdate();
            }

            // Step 4: Delete from deliveryagents
            try (PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM deliveryagents WHERE agentID = ?")) {
                stmt.setInt(1, userId);
                stmt.executeUpdate();
            }

            // Step 5: Delete from clientnotifications
            try (PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM clientnotifications WHERE clientID = ?")) {
                stmt.setInt(1, userId);
                stmt.executeUpdate();
            }

            // Step 6: Delete from orders
            try (PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM orders WHERE clientID = ?")) {
                stmt.setInt(1, userId);
                stmt.executeUpdate();
            }

            // Step 7: Finally delete from users
            try (PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM users WHERE email = ?")) {
                stmt.setString(1, email);
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Users> getAllUsers() {
        List<Users> users = new ArrayList<>();
        String sql = "SELECT email, username, password, userid FROM users";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(new Users(
                        rs.getString("email"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getInt("userid")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public String getUserRole(String email) {
        String sql = "SELECT role FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("role");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getUsernameByEmail(String email) {
        String sql = "SELECT username FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("username");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int getUserIdByEmail(String email) {
        String sql = "SELECT userid FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt("userid");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}