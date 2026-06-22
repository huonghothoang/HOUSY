package dao;

import database.DBConnection;
import models.Rooms;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomsDAO {

    public boolean insert(Rooms room) {
        String sql = "INSERT INTO Rooms (house_id, room_name, location, tag_id, Manager) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, room.getHouseId());
            ps.setString(2, room.getRoomName());
            ps.setString(3, room.getLocation());
            ps.setInt(4, room.getTagId());
            ps.setInt(5, room.getManager());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Rooms room) {
        String sql = "UPDATE Rooms SET house_id = ?, room_name = ?, location = ?, tag_id = ?, Manager = ? WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, room.getHouseId());
            ps.setString(2, room.getRoomName());
            ps.setString(3, room.getLocation());
            ps.setInt(4, room.getTagId());
            ps.setInt(5, room.getManager());
            ps.setInt(6, room.getRoomId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int roomId) {
        String sql = "DELETE FROM Rooms WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Rooms> selectAll() {
        List<Rooms> list = new ArrayList<>();
        String sql = "SELECT * FROM Rooms";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Rooms room = new Rooms();
                room.setRoomId(rs.getInt("room_id"));
                room.setHouseId(rs.getInt("house_id"));
                room.setRoomName(rs.getString("room_name"));
                room.setLocation(rs.getString("location"));
                room.setTagId(rs.getInt("tag_id"));
                room.setManager(rs.getInt("Manager"));
                list.add(room);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Rooms selectById(int roomId) {
        String sql = "SELECT * FROM Rooms WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Rooms room = new Rooms();
                    room.setRoomId(rs.getInt("room_id"));
                    room.setHouseId(rs.getInt("house_id"));
                    room.setRoomName(rs.getString("room_name"));
                    room.setLocation(rs.getString("location"));
                    room.setTagId(rs.getInt("tag_id"));
                    room.setManager(rs.getInt("Manager"));
                    return room;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Rooms> selectByHouseId(int houseId) {
        List<Rooms> list = new ArrayList<>();
        String sql = "SELECT * FROM Rooms WHERE house_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, houseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Rooms room = new Rooms();
                    room.setRoomId(rs.getInt("room_id"));
                    room.setHouseId(rs.getInt("house_id"));
                    room.setRoomName(rs.getString("room_name"));
                    room.setLocation(rs.getString("location"));
                    room.setTagId(rs.getInt("tag_id"));
                    room.setManager(rs.getInt("Manager"));
                    list.add(room);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}