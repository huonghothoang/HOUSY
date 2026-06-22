package dao;

import database.DBConnection;
import models.Houses;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HouseDAO {

    public boolean insert(Houses house) {
        String sql = "INSERT INTO Houses (house_name, invite_code) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, house.getHouseName());
            ps.setString(2, house.getInviteCode());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Houses house) {
        String sql = "UPDATE Houses SET house_name = ?, invite_code = ? WHERE house_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, house.getHouseName());
            ps.setString(2, house.getInviteCode());
            ps.setInt(3, house.getHouseId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int houseId) {
        String sql = "DELETE FROM Houses WHERE house_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, houseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Houses> selectAll() {
        List<Houses> list = new ArrayList<>();
        String sql = "SELECT * FROM Houses";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Houses(
                        rs.getInt("house_id"),
                        rs.getString("house_name"),
                        rs.getString("invite_code")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Houses selectById(int houseId) {
        String sql = "SELECT * FROM Houses WHERE house_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, houseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Houses(
                            rs.getInt("house_id"),
                            rs.getString("house_name"),
                            rs.getString("invite_code")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Houses selectByInviteCode(String inviteCode) {
        String sql = "SELECT * FROM Houses WHERE invite_code = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, inviteCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Houses(
                            rs.getInt("house_id"),
                            rs.getString("house_name"),
                            rs.getString("invite_code")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}