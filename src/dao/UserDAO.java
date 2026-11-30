package dao;

import connection.DBConnection;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * UserDAO - Data Access Object for User Authentication and Registration
 * Implements CRUD operations using PreparedStatement.
 */
public class UserDAO {

    /**
     * Registers a new user in the database.
     *
     * @param user User object containing name, email, username, and password
     * @return true if registration succeeded, false otherwise
     */
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (name, email, username, password) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getName().trim());
            pstmt.setString(2, user.getEmail().trim());
            pstmt.setString(3, user.getUsername().trim());
            pstmt.setString(4, user.getPassword());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[UserDAO] registerUser Error: " + e.getMessage());
            return false;
        } finally {
            DBConnection.close(pstmt, conn);
        }
    }

    /**
     * Authenticates a user with username and password.
     *
     * @param username user entered username
     * @param password user entered password
     * @return User object if credentials are valid, null otherwise
     */
    public User loginUser(String username, String password) {
        String sql = "SELECT user_id, name, email, username, password, created_at FROM users WHERE username = ? AND password = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username.trim());
            pstmt.setString(2, password);

            rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("created_at")
                );
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] loginUser Error: " + e.getMessage());
        } finally {
            DBConnection.close(rs, pstmt, conn);
        }
        return null;
    }

    /**
     * Checks if a given username already exists in the database.
     *
     * @param username username to verify
     * @return true if already taken, false if available
     */
    public boolean isUsernameTaken(String username) {
        String sql = "SELECT user_id FROM users WHERE username = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username.trim());

            rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("[UserDAO] isUsernameTaken Error: " + e.getMessage());
            return false;
        } finally {
            DBConnection.close(rs, pstmt, conn);
        }
    }

    /**
     * Retrieves user details by primary key ID.
     */
    public User getUserById(int userId) {
        String sql = "SELECT user_id, name, email, username, password, created_at FROM users WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);

            rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("created_at")
                );
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] getUserById Error: " + e.getMessage());
        } finally {
            DBConnection.close(rs, pstmt, conn);
        }
        return null;
    }

    /**
     * Retrieves total count of registered users.
     */
    public int getTotalUsersCount() {
        String sql = "SELECT COUNT(*) FROM users";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] getTotalUsersCount Error: " + e.getMessage());
        } finally {
            DBConnection.close(rs, pstmt, conn);
        }
        return 0;
    }
}
