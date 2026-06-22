package dao;

import database.DBConnection;
import models.Chores;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChoresDAO {

    public boolean insert(Chores chore) {
        String sql = "INSERT INTO Chores (tag_id, chore_name, location, deliver_id, receiver_id, finish_at, status, start_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = database.DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            long now = System.currentTimeMillis();
            Timestamp startAt = new Timestamp(now);

            long twoDaysInMs = 2L * 24 * 60 * 60 * 1000;
            Timestamp deadline = new Timestamp(now + twoDaysInMs);

            ps.setInt(1, chore.getTagId());
            ps.setString(2, chore.getChoreName());
            ps.setString(3, chore.getLocation());
            ps.setInt(4, chore.getDeliverId());
            ps.setInt(5, chore.getReceiverId());

            ps.setTimestamp(6, deadline);
            ps.setString(7, chore.getStatus());

            ps.setTimestamp(8, startAt);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Chores chore) {
        String sql = "UPDATE Chores SET tag_id = ?, chore_name = ?, location = ?, deliver_id = ?, receiver_id = ?, finish_at = ?, status = ?, start_at = ? WHERE chore_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, chore.getTagId());
            ps.setString(2, chore.getChoreName());
            ps.setString(3, chore.getLocation());
            ps.setInt(4, chore.getDeliverId());
            ps.setInt(5, chore.getReceiverId());
            ps.setTimestamp(6, chore.getFinishAt());
            ps.setString(7, chore.getStatus());
            ps.setTimestamp(8, chore.getStartAt());
            ps.setInt(9, chore.getChoreId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int choreId) {
        String sql = "DELETE FROM Chores WHERE chore_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, choreId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Chores> selectAll() {
        List<Chores> list = new ArrayList<>();
        String sql = "SELECT * FROM Chores";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Chores c = new Chores();
                c.setChoreId(rs.getInt("chore_id"));
                c.setTagId(rs.getInt("tag_id"));
                c.setChoreName(rs.getString("chore_name"));
                c.setLocation(rs.getString("location"));
                c.setDeliverId(rs.getInt("deliver_id"));
                c.setReceiverId(rs.getInt("receiver_id"));
                c.setFinishAt(rs.getTimestamp("finish_at"));
                c.setStatus(rs.getString("status"));
                c.setStartAt(rs.getTimestamp("start_at"));
                list.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Chores> selectByReceiver(int receiverId) {
        List<Chores> list = new ArrayList<>();
        String sql = "SELECT * FROM Chores WHERE receiver_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, receiverId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Chores c = new Chores();
                    c.setChoreId(rs.getInt("chore_id"));
                    c.setTagId(rs.getInt("tag_id"));
                    c.setChoreName(rs.getString("chore_name"));
                    c.setLocation(rs.getString("location"));
                    c.setDeliverId(rs.getInt("deliver_id"));
                    c.setReceiverId(rs.getInt("receiver_id"));
                    c.setFinishAt(rs.getTimestamp("finish_at"));
                    c.setStatus(rs.getString("status"));
                    c.setStartAt(rs.getTimestamp("start_at"));
                    list.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}