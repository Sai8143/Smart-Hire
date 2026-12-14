package com.smarthire.model;

import com.smarthire.dto.SkillMatchResult;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

public class Job {
    private int id;
    private int recruiterId;
    private String title;
    private String companyName;
    private String location;
    private String description;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private String workMode; // REMOTE, HYBRID, ONSITE
    private int hybridDaysOffice;
    private boolean active;
    private Timestamp expiresAt;
    private Timestamp createdAt;

    // Joined / Computed fields for UI
    private Timestamp recruiterLastActiveAt;
    private boolean recruiterActiveRecently;
    private long daysRemaining;
    private List<JobSkill> skills;
    private SkillMatchResult skillMatch;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRecruiterId() { return recruiterId; }
    public void setRecruiterId(int recruiterId) { this.recruiterId = recruiterId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getMinSalary() { return minSalary; }
    public void setMinSalary(BigDecimal minSalary) { this.minSalary = minSalary; }

    public BigDecimal getMaxSalary() { return maxSalary; }
    public void setMaxSalary(BigDecimal maxSalary) { this.maxSalary = maxSalary; }

    public String getWorkMode() { return workMode; }
    public void setWorkMode(String workMode) { this.workMode = workMode; }

    public int getHybridDaysOffice() { return hybridDaysOffice; }
    public void setHybridDaysOffice(int hybridDaysOffice) { this.hybridDaysOffice = hybridDaysOffice; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Timestamp getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Timestamp expiresAt) { this.expiresAt = expiresAt; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getRecruiterLastActiveAt() { return recruiterLastActiveAt; }
    public void setRecruiterLastActiveAt(Timestamp recruiterLastActiveAt) { this.recruiterLastActiveAt = recruiterLastActiveAt; }

    public boolean isRecruiterActiveRecently() { return recruiterActiveRecently; }
    public void setRecruiterActiveRecently(boolean recruiterActiveRecently) { this.recruiterActiveRecently = recruiterActiveRecently; }

    public long getDaysRemaining() { return daysRemaining; }
    public void setDaysRemaining(long daysRemaining) { this.daysRemaining = daysRemaining; }

    public List<JobSkill> getSkills() { return skills; }
    public void setSkills(List<JobSkill> skills) { this.skills = skills; }

    public SkillMatchResult getSkillMatch() { return skillMatch; }
    public void setSkillMatch(SkillMatchResult skillMatch) { this.skillMatch = skillMatch; }
}
