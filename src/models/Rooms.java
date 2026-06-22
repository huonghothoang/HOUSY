package models;

public class Rooms {
    private int roomId;
    private int houseId;
    private String roomName;
    private String location;
    private int tagId;
    private int manager;

    public Rooms() {}

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public int getHouseId() { return houseId; }
    public void setHouseId(int houseId) { this.houseId = houseId; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public int getTagId() { return tagId; }
    public void setTagId(int tagId) { this.tagId = tagId; }
    public int getManager() { return manager; }
    public void setManager(int manager) { this.manager = manager; }
}