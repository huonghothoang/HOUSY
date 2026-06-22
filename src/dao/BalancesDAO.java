package dao;

import database.DBConnection;
import models.Balances;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BalancesDAO {

    public boolean insert(Balances balance) {
        String sql = "INSERT INTO Balances (house_id, amount) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, balance.getHouseId());
            ps.setBigDecimal(2, balance.getAmount());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Balances balance) {
        String sql = "UPDATE Balances SET house_id = ?, amount = ? WHERE balance_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, balance.getHouseId());
            ps.setBigDecimal(2, balance.getAmount());
            ps.setInt(3, balance.getBalanceId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int balanceId) {
        String sql = "DELETE FROM Balances WHERE balance_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, balanceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Balances> selectAll() {
        List<Balances> list = new ArrayList<>();
        String sql = "SELECT * FROM Balances";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Balances b = new Balances();
                b.setBalanceId(rs.getInt("balance_id"));
                b.setHouseId(rs.getInt("house_id"));
                b.setAmount(rs.getBigDecimal("amount"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Balances selectById(int balanceId) {
        String sql = "SELECT * FROM Balances WHERE balance_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, balanceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Balances b = new Balances();
                    b.setBalanceId(rs.getInt("balance_id"));
                    b.setHouseId(rs.getInt("house_id"));
                    b.setAmount(rs.getBigDecimal("amount"));
                    return b;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Balances selectByHouseId(int houseId) {
        String sql = "SELECT * FROM Balances WHERE house_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, houseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Balances b = new Balances();
                    b.setBalanceId(rs.getInt("balance_id"));
                    b.setHouseId(rs.getInt("house_id"));
                    b.setAmount(rs.getBigDecimal("amount"));
                    return b;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}