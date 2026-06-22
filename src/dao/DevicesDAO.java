package dao;

import database.DBConnection;
import models.Devices;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DevicesDAO {

    public boolean insert(Devices device) {
        String sql = "INSERT INTO Devices (house_id, device_name, device_type, location, owner, tag_id, value) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, device.getHouseId());
            ps.setString(2, device.getDeviceName());
            ps.setString(3, device.getDeviceType());
            ps.setInt(4, device.getLocation());
            ps.setString(5, device.getOwner());
            ps.setInt(6, device.getTagId());
            ps.setBigDecimal(7, device.getValue());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Devices device) {
        String sql = "UPDATE Devices SET house_id = ?, device_name = ?, device_type = ?, location = ?, owner = ?, tag_id = ?, value = ? WHERE device_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, device.getHouseId());
            ps.setString(2, device.getDeviceName());
            ps.setString(3, device.getDeviceType());
            ps.setInt(4, device.getLocation());
            ps.setString(5, device.getOwner());
            ps.setInt(6, device.getTagId());
            ps.setBigDecimal(7, device.getValue());
            ps.setInt(8, device.getDeviceId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int deviceId) {
        String sql = "DELETE FROM Devices WHERE device_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, deviceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Devices> selectAll() {
        List<Devices> list = new ArrayList<>();
        String sql = "SELECT * FROM Devices";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Devices d = new Devices();
                d.setDeviceId(rs.getInt("device_id"));
                d.setHouseId(rs.getInt("house_id"));
                d.setDeviceName(rs.getString("device_name"));
                d.setDeviceType(rs.getString("device_type"));
                d.setLocation(rs.getInt("location"));
                d.setOwner(rs.getString("owner"));
                d.setTagId(rs.getInt("tag_id"));
                d.setValue(rs.getBigDecimal("value"));
                list.add(d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Devices selectById(int deviceId) {
        String sql = "SELECT * FROM Devices WHERE device_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, deviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Devices d = new Devices();
                    d.setDeviceId(rs.getInt("device_id"));
                    d.setHouseId(rs.getInt("house_id"));
                    d.setDeviceName(rs.getString("device_name"));
                    d.setDeviceType(rs.getString("device_type"));
                    d.setLocation(rs.getInt("location"));
                    d.setOwner(rs.getString("owner"));
                    d.setTagId(rs.getInt("tag_id"));
                    d.setValue(rs.getBigDecimal("value"));
                    return d;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}