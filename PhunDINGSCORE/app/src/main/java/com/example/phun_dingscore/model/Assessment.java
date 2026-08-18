package com.example.phun_dingscore.model;

public class Assessment {
    private long id, subjectId;
    private String name;
    private double weight;
    private Double score;
    private boolean completed;
    private Long dueDateMillis;

    public Assessment() {}

    public Assessment(long id, long subjectId, String name, double weight, boolean completed, Double score, Long dueDateMillis) {
        this.id = id;
        this.subjectId = subjectId;
        this.name = name;
        this.weight = weight;
        this.completed = completed;
        this.score = score;
        this.dueDateMillis = dueDateMillis;
    }

    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }

    public long getSubjectId() {
        return subjectId;
    }
    public void setSubjectId(long subjectId) {
        this.subjectId = subjectId;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public double getWeight() {
        return weight;
    }
    public void setWeight(double weight) {
        this.weight = weight;
    }

    public boolean isCompleted() {
        return completed;
    }
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public Double getScore() {
        return score;
    }
    public void setScore(Double score) {
        this.score = score;
    }

    public Long getDueDateMillis() {
        return dueDateMillis;
    }
    public void setDueDateMillis(Long dueDateMillis) {
        this.dueDateMillis = dueDateMillis;
    }

}
