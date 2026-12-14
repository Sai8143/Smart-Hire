package com.smarthire.model;

public class JobSkill {
    private int id;
    private int jobId;
    private String skillName;
    private String weightType; // MUST_HAVE, GOOD_TO_HAVE

    public JobSkill() {}

    public JobSkill(String skillName, String weightType) {
        this.skillName = skillName;
        this.weightType = weightType;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getJobId() { return jobId; }
    public void setJobId(int jobId) { this.jobId = jobId; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public String getWeightType() { return weightType; }
    public void setWeightType(String weightType) { this.weightType = weightType; }
}
