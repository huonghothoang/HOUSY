package models;

import java.sql.Timestamp;

public class Chores {
    private int choreId;
    private int tagId;
    private String choreName;
    private String location;
    private int deliverId;
    private int receiverId;
    private Timestamp finishAt;
    private String status;
    private Timestamp startAt;

    public Chores() {}

    public int getChoreId() { return choreId; }
    public void setChoreId(int choreId) { this.choreId = choreId; }
    public int getTagId() { return tagId; }
    public void setTagId(int tagId) { this.tagId = tagId; }
    public String getChoreName() { return choreName; }
    public void setChoreName(String choreName) { this.choreName = choreName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public int getDeliverId() { return deliverId; }
    public void setDeliverId(int deliverId) { this.deliverId = deliverId; }
    public int getReceiverId() { return receiverId; }
    public void setReceiverId(int receiverId) { this.receiverId = receiverId; }
    public Timestamp getFinishAt() { return finishAt; }
    public void setFinishAt(Timestamp finishAt) { this.finishAt = finishAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getStartAt() { return startAt; }
    public void setStartAt(Timestamp startAt) { this.startAt = startAt; }
}