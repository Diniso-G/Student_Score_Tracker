package com.example.phun_dingscore.util;

import com.example.phun_dingscore.model.Assessment;

import java.util.List;

public class PassMarkCalculator {
    public enum Status {
        NO_DATA, SECURED, SAFE, WARNING, DANGER, IMPOSSIBLE, FINAL_PASS, FINAL_FAIL
    }

    public static class Stats {
        public double passMark, targetMark, totalWeight, completedWeight, remainingWeight, earnedPoints;
        public Double requiredOnRemaining, finalMark;
        public boolean hasAnyData;
        public Status status;
    }

    public static Stats compute(double passMark, Double targetMarkRaw, List<Assessment> assessments) {
        Stats stats = new Stats();
        stats.passMark = clamp(passMark, 0, 100);
        double target = targetMarkRaw == null ? stats.passMark : Math.max(clamp(targetMarkRaw, 0, 100), stats.passMark);
        stats.targetMark = target;

        double totalWeight = 0;
        double completedWeight = 0;
        double earned = 0;

        for (Assessment assessment : assessments) {
            double w = clamp(assessment.getWeight(), 0, 100);
            totalWeight += w;
            if (assessment.isCompleted()) {
                double sc = assessment.getScore() == null ? 0 : clamp(assessment.getScore(), 0, 100);
                completedWeight += w;
                earned += w * sc /100.0;
            }
        }

        double remaining = Math.max(totalWeight - completedWeight, 0);
        boolean hasAnyData = !assessments.isEmpty() && totalWeight > 0;

        stats.totalWeight = round2(totalWeight);
        stats.completedWeight = round2(completedWeight);
        stats.remainingWeight = round2(remaining);
        stats.earnedPoints = round2(earned);
        stats.hasAnyData = hasAnyData;

        if (!hasAnyData) {
            stats.status = Status.NO_DATA;
            return stats;
        }

        if (remaining <= 0.001) {
            double finalMark = totalWeight > 0 ? (earned / totalWeight) * 100 : 0;
            stats.finalMark = round2(finalMark);
            stats.status = finalMark >= stats.passMark ? Status.FINAL_PASS : Status.FINAL_FAIL;
            return stats;
        }

        double pointsNeeded = (target / 100.0) * totalWeight - earned;
        double required = (pointsNeeded / remaining) * 100.0;
        stats.requiredOnRemaining = round2(required);

        if (required <= 0) stats.status = Status.SECURED;
        else if (required > 100) stats.status = Status.IMPOSSIBLE;
        else if (required <= 50) stats.status = Status.SAFE;
        else if (required <= 80) stats.status = Status.WARNING;
        else stats.status = Status.DANGER;

        return stats;
    }

    public static double clamp(double v, double min, double max) {
        if (Double.isNaN(v)) return min;
        return Math.max(min, Math.min(max,v));
    }

    private static double round2(double n) {
        return Math.round(n * 100.0) / 100.0;
    }
}
