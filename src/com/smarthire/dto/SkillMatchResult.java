package com.smarthire.dto;

import java.util.Collections;
import java.util.List;

public class SkillMatchResult {
    private final int matchPercentage;
    private final List<String> matchedSkills;
    private final List<String> missingSkills;

    public SkillMatchResult(int matchPercentage, List<String> matchedSkills, List<String> missingSkills) {
        this.matchPercentage = matchPercentage;
        this.matchedSkills = matchedSkills != null ? matchedSkills : Collections.emptyList();
        this.missingSkills = missingSkills != null ? missingSkills : Collections.emptyList();
    }

    public int getMatchPercentage() {
        return matchPercentage;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }
}
