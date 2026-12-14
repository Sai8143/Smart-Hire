-- ============================================================================
-- Hybrid Smart Recruitment & Job Management Platform - Full MySQL Schema
-- ============================================================================
CREATE DATABASE IF NOT EXISTS smart_recruitment;
USE smart_recruitment;

-- 1. Users Table (Candidate, Recruiter, Admin)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('CANDIDATE', 'RECRUITER', 'ADMIN') NOT NULL DEFAULT 'CANDIDATE',
    skills TEXT NULL COMMENT 'Comma-separated skills for candidates',
    company_name VARCHAR(150) NULL COMMENT 'For recruiters',
    last_active_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Jobs Table (Anti-Ghost Job + Salary & Hybrid Transparency)
CREATE TABLE IF NOT EXISTS jobs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id INT NOT NULL,
    title VARCHAR(180) NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    location VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    min_salary DECIMAL(10,2) NOT NULL,
    max_salary DECIMAL(10,2) NOT NULL,
    work_mode ENUM('REMOTE', 'HYBRID', 'ONSITE') NOT NULL,
    hybrid_days_office INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    expires_at TIMESTAMP NOT NULL DEFAULT (CURRENT_TIMESTAMP + INTERVAL 30 DAY),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_jobs_recruiter FOREIGN KEY (recruiter_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_salary_positive CHECK (min_salary > 0 AND max_salary >= min_salary),
    CONSTRAINT chk_hybrid_days CHECK (hybrid_days_office BETWEEN 0 AND 7)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Job Skills Table (Weighted Skill-Match Score Breakdown)
CREATE TABLE IF NOT EXISTS job_skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    job_id INT NOT NULL,
    skill_name VARCHAR(100) NOT NULL,
    weight_type ENUM('MUST_HAVE', 'GOOD_TO_HAVE') NOT NULL DEFAULT 'MUST_HAVE',
    CONSTRAINT fk_job_skills_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    UNIQUE KEY uq_job_skill (job_id, skill_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Applications Table (Transparent Pipeline & Rejection Feedback)
CREATE TABLE IF NOT EXISTS applications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    job_id INT NOT NULL,
    candidate_id INT NOT NULL,
    resume_path VARCHAR(255) NULL,
    cover_note TEXT NULL,
    status ENUM('APPLIED', 'VIEWED', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'REJECTED', 'HIRED') NOT NULL DEFAULT 'APPLIED',
    rejection_reason VARCHAR(100) NULL,
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status_updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_app_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT fk_app_candidate FOREIGN KEY (candidate_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uq_job_candidate (job_id, candidate_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Helpful Indexes
CREATE INDEX idx_jobs_active_expires ON jobs (is_active, expires_at);
CREATE INDEX idx_users_last_active ON users (last_active_at);
CREATE INDEX idx_applications_status ON applications (status);
