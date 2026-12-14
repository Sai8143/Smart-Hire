package com.smarthire.service;

import com.smarthire.dto.SkillMatchResult;
import com.smarthire.model.JobSkill;

import java.util.*;
import java.util.stream.Collectors;

public class SkillMatchService {

    private static final double MUST_HAVE_WEIGHT = 70.0;
    private static final double GOOD_TO_HAVE_WEIGHT = 30.0;

    /**
     * Compares candidate's comma-separated skills against weighted job_skills.
     * MUST_HAVE accounts for 70%, GOOD_TO_HAVE accounts for 30%.
     */
    public SkillMatchResult calculateMatch(String candidateSkillsCsv, List<JobSkill> jobSkills) {
        if (jobSkills == null || jobSkills.isEmpty()) {
            return new SkillMatchResult(100, Collections.emptyList(), Collections.emptyList());
        }

        Set<String> candidateSet = parseSkills(candidateSkillsCsv);
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        List<JobSkill> mustHaves = new ArrayList<>();
        List<JobSkill> goodToHaves = new ArrayList<>();

        for (JobSkill js : jobSkills) {
            if ("GOOD_TO_HAVE".equalsIgnoreCase(js.getWeightType())) {
                goodToHaves.add(js);
            } else {
                mustHaves.add(js);
            }
        }

        int mustMatched = 0;
        for (JobSkill js : mustHaves) {
            if (candidateSet.contains(js.getSkillName().trim().toLowerCase())) {
                mustMatched++;
                matched.add(js.getSkillName());
            } else {
                missing.add(js.getSkillName());
            }
        }

        int goodMatched = 0;
        for (JobSkill js : goodToHaves) {
            if (candidateSet.contains(js.getSkillName().trim().toLowerCase())) {
                goodMatched++;
                matched.add(js.getSkillName());
            } else {
                missing.add(js.getSkillName());
            }
        }

        double score = 0.0;
        if (!mustHaves.isEmpty() && !goodToHaves.isEmpty()) {
            score += ((double) mustMatched / mustHaves.size()) * MUST_HAVE_WEIGHT;
            score += ((double) goodMatched / goodToHaves.size()) * GOOD_TO_HAVE_WEIGHT;
        } else if (!mustHaves.isEmpty()) {
            score = ((double) mustMatched / mustHaves.size()) * 100.0;
        } else {
            score = ((double) goodMatched / goodToHaves.size()) * 100.0;
        }

        return new SkillMatchResult((int) Math.round(score), matched, missing);
    }

    private Set<String> parseSkills(String csv) {
        if (csv == null || csv.trim().isEmpty()) {
            return Collections.emptySet();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }
}
