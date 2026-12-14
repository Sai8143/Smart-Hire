-- ============================================================================
-- Migration Script (v2): Upgrade Existing Database with 4 Transparency Features
-- ============================================================================
USE smart_recruitment;

-- Feature 1: Anti-Ghost Job & Recruiter Activity System
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS last_active_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE jobs
    ADD COLUMN IF NOT EXISTS expires_at TIMESTAMP NOT NULL DEFAULT (CURRENT_TIMESTAMP + INTERVAL 30 DAY),
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;

-- Feature 2: Transparent Application Pipeline & Rejection Feedback
ALTER TABLE applications
    MODIFY COLUMN status ENUM('APPLIED', 'VIEWED', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'REJECTED', 'HIRED') NOT NULL DEFAULT 'APPLIED',
    ADD COLUMN IF NOT EXISTS rejection_reason VARCHAR(100) NULL,
    ADD COLUMN IF NOT EXISTS status_updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- Feature 3: Weighted Skill-Match Score Breakdown
CREATE TABLE IF NOT EXISTS job_skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    job_id INT NOT NULL,
    skill_name VARCHAR(100) NOT NULL,
    weight_type ENUM('MUST_HAVE', 'GOOD_TO_HAVE') NOT NULL DEFAULT 'MUST_HAVE',
    CONSTRAINT fk_job_skills_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    UNIQUE KEY uq_job_skill (job_id, skill_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Feature 4: Mandatory Salary & Hybrid Work-Mode Transparency
ALTER TABLE jobs
    ADD COLUMN IF NOT EXISTS min_salary DECIMAL(10,2) NOT NULL DEFAULT 1.00,
    ADD COLUMN IF NOT EXISTS max_salary DECIMAL(10,2) NOT NULL DEFAULT 1.00,
    ADD COLUMN IF NOT EXISTS work_mode ENUM('REMOTE', 'HYBRID', 'ONSITE') NOT NULL DEFAULT 'ONSITE',
    ADD COLUMN IF NOT EXISTS hybrid_days_office INT DEFAULT 0;
