package Controller;

import Model.Users;
import Model.UsersDAO;
import Utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class UsersController {
    private final UsersDAO usersDAO = new UsersDAO();

    public boolean addUser(String email, String username, String password, String role) {
        Users user = new Users(email, username, password);
        return usersDAO.addUser(user, role);
    }

    public boolean updateUser(String email, String username, String password, String role) {
        Users user = new Users(email, username, password);
        return usersDAO.updateUser(user, role);
    }

    public boolean deleteUser(String email) {
        try (Connection conn = DBConnection.getConnection()) {

            // Step 1: Get userid from email
            int userId = -1;
            PreparedStatement getIdStmt = conn.prepareStatement(
                    "SELECT userid FROM users WHERE email = ?");
            getIdStmt.setString(1, email);
            ResultSet rs = getIdStmt.executeQuery();
            if (rs.next()) userId = rs.getInt("userid");

            if (userId == -1) return false;

            // Step 2: Delete from deliveryagents if exists (foreign key)
            PreparedStatement deleteAgent = conn.prepareStatement(
                    "DELETE FROM deliveryagents WHERE agentID = ?");
            deleteAgent.setInt(1, userId);
            deleteAgent.executeUpdate();

            // Step 3: Delete from deliveries if exists
            PreparedStatement deleteDeliveries = conn.prepareStatement(
                    "DELETE FROM deliveries WHERE agentID = ?");
            deleteDeliveries.setInt(1, userId);
            deleteDeliveries.executeUpdate();

            // Step 4: Delete from agentnotifications if exists
            PreparedStatement deleteNotifs = conn.prepareStatement(
                    "DELETE FROM agentnotifications WHERE agentID = ?");
            deleteNotifs.setInt(1, userId);
            deleteNotifs.executeUpdate();

            // Step 5: Now delete from users
            PreparedStatement deleteUser = conn.prepareStatement(
                    "DELETE FROM users WHERE email = ?");
            deleteUser.setString(1, email);
            int rows = deleteUser.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            System.out.println("Delete user error: " + e.getMessage());
            return false;
        }
    }

    public List<Users> getAllUsers() {
        return usersDAO.getAllUsers();
    }

    public String getUserRole(String email) {
        return usersDAO.getUserRole(email);
    }
}