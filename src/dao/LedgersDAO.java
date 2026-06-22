package dao;

import database.DBConnection;
import models.Ledgers;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LedgersDAO {

    public boolean insert(Ledgers ledger) {
        String sql = "INSERT INTO Ledgers (balance_id, ledger_name, time, tag_id, amount) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ledger.getBalanceId());
            ps.setString(2, ledger.getLedgerName());
            ps.setTimestamp(3, ledger.getTime());
            ps.setInt(4, ledger.getTagId());
            ps.setBigDecimal(5, ledger.getAmount());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Ledgers ledger) {
        String sql = "UPDATE Ledgers SET balance_id = ?, ledger_name = ?, time = ?, tag_id = ?, amount = ? WHERE ledger_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ledger.getBalanceId());
            ps.setString(2, ledger.getLedgerName());
            ps.setTimestamp(3, ledger.getTime());
            ps.setInt(4, ledger.getTagId());
            ps.setBigDecimal(5, ledger.getAmount());
            ps.setInt(6, ledger.getLedgerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int ledgerId) {
        String sql = "DELETE FROM Ledgers WHERE ledger_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ledgerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Ledgers> selectAll() {
        List<Ledgers> list = new ArrayList<>();
        String sql = "SELECT * FROM Ledgers ORDER BY time DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Ledgers l = new Ledgers();
                l.setLedgerId(rs.getInt("ledger_id"));
                l.setBalanceId(rs.getInt("balance_id"));
                l.setLedgerName(rs.getString("ledger_name"));
                l.setTime(rs.getTimestamp("time"));
                l.setTagId(rs.getInt("tag_id"));
                l.setAmount(rs.getBigDecimal("amount"));
                list.add(l);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Ledgers selectById(int ledgerId) {
        String sql = "SELECT * FROM Ledgers WHERE ledger_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ledgerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Ledgers l = new Ledgers();
                    l.setLedgerId(rs.getInt("ledger_id"));
                    l.setBalanceId(rs.getInt("balance_id"));
                    l.setLedgerName(rs.getString("ledger_name"));
                    l.setTime(rs.getTimestamp("time"));
                    l.setTagId(rs.getInt("tag_id"));
                    l.setAmount(rs.getBigDecimal("amount"));
                    return l;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Ledgers> selectByBalanceId(int balanceId) {
        List<Ledgers> list = new ArrayList<>();
        String sql = "SELECT * FROM Ledgers WHERE balance_id = ? ORDER BY time DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, balanceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ledgers l = new Ledgers();
                    l.setLedgerId(rs.getInt("ledger_id"));
                    l.setBalanceId(rs.getInt("balance_id"));
                    l.setLedgerName(rs.getString("ledger_name"));
                    l.setTime(rs.getTimestamp("time"));
                    l.setTagId(rs.getInt("tag_id"));
                    l.setAmount(rs.getBigDecimal("amount"));
                    list.add(l);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}