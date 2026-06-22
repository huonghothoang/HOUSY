package dao;

import database.DBConnection;
import models.Tags;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TagsDAO {

    public boolean insert(Tags tag) {
        String sql = "INSERT INTO Tags (tag_name) VALUES (?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tag.getTagName());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Tags tag) {
        String sql = "UPDATE Tags SET tag_name = ? WHERE tag_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tag.getTagName());
            ps.setInt(2, tag.getTagId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int tagId) {
        String sql = "DELETE FROM Tags WHERE tag_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, tagId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Tags> selectAll() {
        List<Tags> list = new ArrayList<>();
        String sql = "SELECT * FROM Tags";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Tags(rs.getInt("tag_id"), rs.getString("tag_name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Tags selectById(int tagId) {
        String sql = "SELECT * FROM Tags WHERE tag_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, tagId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Tags(rs.getInt("tag_id"), rs.getString("tag_name"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}