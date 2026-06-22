package dao;

import database.DBConnection;
import models.Notes;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotesDAO {

    public boolean insert(Notes note) {
        String sql = "INSERT INTO Notes (tag_id, user_id, note_content, send_at, description) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, note.getTagId());
            ps.setInt(2, note.getUserId());
            ps.setString(3, note.getNoteContent());
            ps.setTimestamp(4, note.getSendAt());
            ps.setString(5, note.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Notes note) {
        String sql = "UPDATE Notes SET tag_id = ?, user_id = ?, note_content = ?, send_at = ?, description = ? WHERE note_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, note.getTagId());
            ps.setInt(2, note.getUserId());
            ps.setString(3, note.getNoteContent());
            ps.setTimestamp(4, note.getSendAt());
            ps.setString(5, note.getDescription());
            ps.setInt(6, note.getNoteId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int noteId) {
        String sql = "DELETE FROM Notes WHERE note_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, noteId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Notes> selectAll() {
        List<Notes> list = new ArrayList<>();
        String sql = "SELECT * FROM Notes ORDER BY send_at DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Notes n = new Notes();
                n.setNoteId(rs.getInt("note_id"));
                n.setTagId(rs.getInt("tag_id"));
                n.setUserId(rs.getInt("user_id"));
                n.setNoteContent(rs.getString("note_content"));
                n.setSendAt(rs.getTimestamp("send_at"));
                n.setDescription(rs.getString("description"));
                list.add(n);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Notes selectById(int noteId) {
        String sql = "SELECT * FROM Notes WHERE note_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, noteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Notes n = new Notes();
                    n.setNoteId(rs.getInt("note_id"));
                    n.setTagId(rs.getInt("tag_id"));
                    n.setUserId(rs.getInt("user_id"));
                    n.setNoteContent(rs.getString("note_content"));
                    n.setSendAt(rs.getTimestamp("send_at"));
                    n.setDescription(rs.getString("description"));
                    return n;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Notes> selectByUserId(int userId) {
        List<Notes> list = new ArrayList<>();
        String sql = "SELECT * FROM Notes WHERE user_id = ? ORDER BY send_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notes n = new Notes();
                    n.setNoteId(rs.getInt("note_id"));
                    n.setTagId(rs.getInt("tag_id"));
                    n.setUserId(rs.getInt("user_id"));
                    n.setNoteContent(rs.getString("note_content"));
                    n.setSendAt(rs.getTimestamp("send_at"));
                    n.setDescription(rs.getString("description"));
                    list.add(n);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}