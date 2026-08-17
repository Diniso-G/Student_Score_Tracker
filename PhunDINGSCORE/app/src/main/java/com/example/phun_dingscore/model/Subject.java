package com.example.phun_dingscore.model;

public class Subject {
    private long id;
    private String name;
    private double passMark;
    private Double targetMark;

    public Subject() {}

    public Subject(long id, String name, double passMark, Double targetMark) {
        this.id = id;
        this.name = name;
        this.passMark = passMark;
        this.targetMark = targetMark;
    }

    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public double getPassMark() {
        return passMark;
    }
    public void setPassMark(double passMark) {
        this.passMark = passMark;
    }

    public Double getTargetMark() {
        return targetMark;
    }
    public void setTargetMark(Double targetMark) {
        this.targetMark = targetMark;
    }
}
