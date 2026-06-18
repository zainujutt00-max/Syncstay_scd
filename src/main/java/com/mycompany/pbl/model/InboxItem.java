package com.mycompany.pbl.model;

public class InboxItem {

    public enum Kind { ROOMMATE, SKILL }
    public enum Direction { INCOMING, SENT }

    private String requestId;
    private Kind kind;
    private Direction direction;
    private String otherPartyId;
    private String otherPartyName;
    private String status;
    private double compatibilityScore;
    private String skillName;
    private String skillMode;
    private boolean actionable;

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public Kind getKind() { return kind; }
    public void setKind(Kind kind) { this.kind = kind; }
    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public String getOtherPartyId() { return otherPartyId; }
    public void setOtherPartyId(String otherPartyId) { this.otherPartyId = otherPartyId; }
    public String getOtherPartyName() { return otherPartyName; }
    public void setOtherPartyName(String otherPartyName) { this.otherPartyName = otherPartyName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getCompatibilityScore() { return compatibilityScore; }
    public void setCompatibilityScore(double compatibilityScore) { this.compatibilityScore = compatibilityScore; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public String getSkillMode() { return skillMode; }
    public void setSkillMode(String skillMode) { this.skillMode = skillMode; }
    public boolean isActionable() { return actionable; }
    public void setActionable(boolean actionable) { this.actionable = actionable; }
}
