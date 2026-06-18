package com.mycompany.pbl.model;

public class RoommatePair {
    private final String student1Id;
    private final String student2Id;
    private final String student1Name;
    private final String student2Name;
    private final double compatibilityScore;

    public RoommatePair(String student1Id, String student2Id, String student1Name, String student2Name,
                        double compatibilityScore) {
        this.student1Id = student1Id;
        this.student2Id = student2Id;
        this.student1Name = student1Name;
        this.student2Name = student2Name;
        this.compatibilityScore = compatibilityScore;
    }

    public String getStudent1Id() {
        return student1Id;
    }

    public String getStudent2Id() {
        return student2Id;
    }

    public String getStudent1Name() {
        return student1Name;
    }

    public String getStudent2Name() {
        return student2Name;
    }

    public double getCompatibilityScore() {
        return compatibilityScore;
    }

    public String pairKey() {
        return student1Id.compareTo(student2Id) <= 0
                ? student1Id + "|" + student2Id
                : student2Id + "|" + student1Id;
    }
}
