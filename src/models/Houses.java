package models;

public class Houses {
    private int houseId;
    private String houseName;
    private String inviteCode;

    public Houses() {}

    public Houses(int houseId, String houseName, String inviteCode) {
        this.houseId = houseId;
        this.houseName = houseName;
        this.inviteCode = inviteCode;
    }

    public int getHouseId() { return houseId; }
    public void setHouseId(int houseId) { this.houseId = houseId; }
    public String getHouseName() { return houseName; }
    public void setHouseName(String houseName) { this.houseName = houseName; }
    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }
}