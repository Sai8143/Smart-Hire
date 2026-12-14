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

    public User register(String fullName, String email, String passwordHash, String role, String skills, String companyName) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash, role, skills, company_name) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.setString(4, role);
            ps.setString(5, skills);
            ps.setString(6, companyName);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    User user = new User();
                    user.setId(keys.getInt(1));
                    user.setFullName(fullName);
                    user.setEmail(email);
                    user.setRole(role);
                    user.setSkills(skills);
                    user.setCompanyName(companyName);
                    return user;
                }
            }
        }
        return null;
    }
}
