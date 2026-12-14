package com.smarthire.dao;

import com.smarthire.model.Application;
import com.smarthire.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ApplicationDAO {

    /**
     * Automatically transitions status from 'APPLIED' to 'VIEWED' when recruiter opens applicant profile.
     */
    public void markAsViewedIfApplied(int applicationId) throws SQLException {
        String sql = "UPDATE applications SET status = 'VIEWED' WHERE id = ? AND status = 'APPLIED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicationId);
            ps.executeUpdate();
        }
    }

    public boolean updateStatus(int applicationId, String status, String rejectionReason) throws SQLException {
        String sql = "UPDATE applications SET status = ?, rejection_reason = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            if ("REJECTED".equalsIgnoreCase(status)) {
                ps.setString(2, rejectionReason);
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setInt(3, applicationId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Application> getApplicationsByCandidate(int candidateId) throws SQLException {
        String sql = "SELECT a.*, j.title AS job_title, j.company_name " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.id " +
                     "WHERE a.candidate_id = ? " +
                     "ORDER BY a.status_updated_at DESC";
        List<Application> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Application app = mapApplication(rs);
                    app.setJobTitle(rs.getString("job_title"));
                    app.setCompanyName(rs.getString("company_name"));
                    list.add(app);
                }
            }
        }
        return list;
    }

    public List<Application> getApplicationsByRecruiter(int recruiterId) throws SQLException {
        String sql = "SELECT a.*, j.title AS job_title, j.company_name, " +
                     "u.full_name AS candidate_name, u.email AS candidate_email, u.skills AS candidate_skills " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.id " +
                     "JOIN users u ON a.candidate_id = u.id " +
                     "WHERE j.recruiter_id = ? " +
                     "ORDER BY a.applied_at DESC";
        List<Application> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recruiterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Application app = mapApplication(rs);
                    app.setJobTitle(rs.getString("job_title"));
                    app.setCompanyName(rs.getString("company_name"));
                    app.setCandidateName(rs.getString("candidate_name"));
                    app.setCandidateEmail(rs.getString("candidate_email"));
                    app.setCandidateSkills(rs.getString("candidate_skills"));
                    list.add(app);
                }
            }
        }
        return list;
    }

    public Application getApplicationById(int applicationId) throws SQLException {
        String sql = "SELECT a.*, j.title AS job_title, j.company_name, " +
                     "u.full_name AS candidate_name, u.email AS candidate_email, u.skills AS candidate_skills " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.id " +
                     "JOIN users u ON a.candidate_id = u.id " +
                     "WHERE a.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Application app = mapApplication(rs);
                    app.setJobTitle(rs.getString("job_title"));
                    app.setCompanyName(rs.getString("company_name"));
                    app.setCandidateName(rs.getString("candidate_name"));
                    app.setCandidateEmail(rs.getString("candidate_email"));
                    app.setCandidateSkills(rs.getString("candidate_skills"));
                    return app;
                }
            }
        }
        return null;
    }

    private Application mapApplication(ResultSet rs) throws SQLException {
        Application app = new Application();
        app.setId(rs.getInt("id"));
        app.setJobId(rs.getInt("job_id"));
        app.setCandidateId(rs.getInt("candidate_id"));
        app.setResumePath(rs.getString("resume_path"));
        app.setCoverNote(rs.getString("cover_note"));
        app.setStatus(rs.getString("status"));
        app.setRejectionReason(rs.getString("rejection_reason"));
        app.setAppliedAt(rs.getTimestamp("applied_at"));
        app.setStatusUpdatedAt(rs.getTimestamp("status_updated_at"));
        return app;
    }
}
