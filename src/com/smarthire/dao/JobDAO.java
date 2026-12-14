package com.smarthire.dao;

import com.smarthire.model.Job;
import com.smarthire.model.JobSkill;
import com.smarthire.util.DBConnection;

import java.sql.*;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class JobDAO {

    private static final long ACTIVE_HOURS_THRESHOLD = 48L;

    public List<Job> getAllActiveJobs() throws SQLException {
        String sql = "SELECT j.*, u.last_active_at AS recruiter_last_active " +
                     "FROM jobs j " +
                     "JOIN users u ON j.recruiter_id = u.id " +
                     "WHERE j.is_active = TRUE AND j.expires_at > NOW() " +
                     "ORDER BY j.created_at DESC";
        List<Job> jobs = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Job job = mapJob(rs);
                job.setSkills(getJobSkills(conn, job.getId()));
                jobs.add(job);
            }
        }
        return jobs;
    }

    public List<Job> searchJobs(String keyword, String workMode) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT j.*, u.last_active_at AS recruiter_last_active " +
            "FROM jobs j " +
            "JOIN users u ON j.recruiter_id = u.id " +
            "WHERE j.is_active = TRUE AND j.expires_at > NOW() "
        );

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasWorkMode = workMode != null && !workMode.trim().isEmpty() && !"ALL".equalsIgnoreCase(workMode);

        if (hasKeyword) {
            sql.append("AND (j.title LIKE ? OR j.company_name LIKE ? OR j.location LIKE ?) ");
        }
        if (hasWorkMode) {
            sql.append("AND j.work_mode = ? ");
        }
        sql.append("ORDER BY j.created_at DESC");

        List<Job> jobs = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            if (hasWorkMode) {
                ps.setString(idx, workMode.trim().toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Job job = mapJob(rs);
                    job.setSkills(getJobSkills(conn, job.getId()));
                    jobs.add(job);
                }
            }
        }
        return jobs;
    }

    public List<Job> getJobsByRecruiter(int recruiterId) throws SQLException {
        String sql = "SELECT j.*, u.last_active_at AS recruiter_last_active " +
                     "FROM jobs j " +
                     "JOIN users u ON j.recruiter_id = u.id " +
                     "WHERE j.recruiter_id = ? " +
                     "ORDER BY j.created_at DESC";
        List<Job> jobs = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recruiterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Job job = mapJob(rs);
                    job.setSkills(getJobSkills(conn, job.getId()));
                    jobs.add(job);
                }
            }
        }
        return jobs;
    }

    public int createJob(Job job, List<JobSkill> skills) throws SQLException {
        String insertJobSql = "INSERT INTO jobs (recruiter_id, title, company_name, location, description, " +
                              "min_salary, max_salary, work_mode, hybrid_days_office, is_active, expires_at) " +
                              "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, DATE_ADD(NOW(), INTERVAL 30 DAY))";
        String insertSkillSql = "INSERT INTO job_skills (job_id, skill_name, weight_type) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int jobId;
            try (PreparedStatement ps = conn.prepareStatement(insertJobSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, job.getRecruiterId());
                ps.setString(2, job.getTitle());
                ps.setString(3, job.getCompanyName());
                ps.setString(4, job.getLocation());
                ps.setString(5, job.getDescription());
                ps.setBigDecimal(6, job.getMinSalary());
                ps.setBigDecimal(7, job.getMaxSalary());
                ps.setString(8, job.getWorkMode());
                ps.setInt(9, "HYBRID".equalsIgnoreCase(job.getWorkMode()) ? job.getHybridDaysOffice() : 0);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Creating job failed, no ID obtained.");
                    }
                    jobId = keys.getInt(1);
                }
            }

            if (skills != null && !skills.isEmpty()) {
                try (PreparedStatement psSkill = conn.prepareStatement(insertSkillSql)) {
                    for (JobSkill skill : skills) {
                        if (skill.getSkillName() != null && !skill.getSkillName().trim().isEmpty()) {
                            psSkill.setInt(1, jobId);
                            psSkill.setString(2, skill.getSkillName().trim());
                            psSkill.setString(3, skill.getWeightType());
                            psSkill.addBatch();
                        }
                    }
                    psSkill.executeBatch();
                }
            }

            conn.commit();
            return jobId;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    /**
     * Extends expires_at by 30 days from NOW() and ensures job is active.
     */
    public boolean renewJob(int jobId, int recruiterId) throws SQLException {
        String sql = "UPDATE jobs SET expires_at = DATE_ADD(NOW(), INTERVAL 30 DAY), is_active = TRUE " +
                     "WHERE id = ? AND recruiter_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            ps.setInt(2, recruiterId);
            return ps.executeUpdate() > 0;
        }
    }

    private List<JobSkill> getJobSkills(Connection conn, int jobId) throws SQLException {
        String sql = "SELECT id, job_id, skill_name, weight_type FROM job_skills WHERE job_id = ?";
        List<JobSkill> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JobSkill skill = new JobSkill();
                    skill.setId(rs.getInt("id"));
                    skill.setJobId(rs.getInt("job_id"));
                    skill.setSkillName(rs.getString("skill_name"));
                    skill.setWeightType(rs.getString("weight_type"));
                    list.add(skill);
                }
            }
        }
        return list;
    }

    private Job mapJob(ResultSet rs) throws SQLException {
        Job job = new Job();
        job.setId(rs.getInt("id"));
        job.setRecruiterId(rs.getInt("recruiter_id"));
        job.setTitle(rs.getString("title"));
        job.setCompanyName(rs.getString("company_name"));
        job.setLocation(rs.getString("location"));
        job.setDescription(rs.getString("description"));
        job.setMinSalary(rs.getBigDecimal("min_salary"));
        job.setMaxSalary(rs.getBigDecimal("max_salary"));
        job.setWorkMode(rs.getString("work_mode"));
        job.setHybridDaysOffice(rs.getInt("hybrid_days_office"));
        job.setActive(rs.getBoolean("is_active"));
        job.setExpiresAt(rs.getTimestamp("expires_at"));
        job.setCreatedAt(rs.getTimestamp("created_at"));

        Timestamp lastActive = rs.getTimestamp("recruiter_last_active");
        job.setRecruiterLastActiveAt(lastActive);
        if (lastActive != null) {
            long hoursAgo = Duration.between(lastActive.toInstant(), Instant.now()).toHours();
            job.setRecruiterActiveRecently(hoursAgo <= ACTIVE_HOURS_THRESHOLD);
        }

        if (job.getExpiresAt() != null) {
            long days = Duration.between(Instant.now(), job.getExpiresAt().toInstant()).toDays();
            job.setDaysRemaining(Math.max(0, days));
        }
        return job;
    }
}
