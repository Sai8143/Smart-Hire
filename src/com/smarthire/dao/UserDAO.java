package com.smarthire.dao;

import com.smarthire.model.User;
import com.smarthire.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User authenticate(String email, String passwordHash) throws SQLException {
        String sql = "SELECT id, full_name, email, role, skills, company_name, last_active_at, created_at " +
                     "FROM users WHERE email = ? AND password_hash = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    user.setSkills(rs.getString("skills"));
                    user.setCompanyName(rs.getString("company_name"));
                    user.setLastActiveAt(rs.getTimestamp("last_active_at"));
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Refreshes last_active_at whenever a recruiter logs in or posts/updates a job.
     */
    public void updateLastActive(int userId) throws SQLException {
        String sql = "UPDATE users SET last_active_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }
}
