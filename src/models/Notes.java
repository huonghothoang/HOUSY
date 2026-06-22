package models;

import java.sql.Timestamp;

public class Notes {
    private int noteId;
    private int tagId;
    private int userId;
    private String noteContent;
    private Timestamp sendAt;
    private String description;

    public Notes() {}

    public int getNoteId() { return noteId; }
    public void setNoteId(int noteId) { this.noteId = noteId; }
    public int getTagId() { return tagId; }
    public void setTagId(int tagId) { this.tagId = tagId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getNoteContent() { return noteContent; }
    public void setNoteContent(String noteContent) { this.noteContent = noteContent; }
    public Timestamp getSendAt() { return sendAt; }
    public void setSendAt(Timestamp sendAt) { this.sendAt = sendAt; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}