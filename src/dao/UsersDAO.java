package dao;

import database.DBConnection;
import models.Users;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsersDAO {

    public boolean insert(Users user) {
        String sql = "INSERT INTO HOUSY.dbo.Users (username, password, full_name, role_id, title, age, email, phone, avatar, caption, tag_id, house_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = database.DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setInt(4, user.getRoleId());
            ps.setString(5, user.getTitle());
            ps.setInt(6, user.getAge());
            ps.setString(7, user.getEmail());
            ps.setString(8, user.getPhone());
            ps.setString(9, user.getAvatar());
            ps.setString(10, user.getCaption());
            ps.setInt(11, user.getTagId());
            ps.setInt(12, user.getHouseId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Users user) {
        String sql = "UPDATE Users SET username = ?, password = ?, full_name = ?, role_id = ?, title = ?, age = ?, " +
                "email = ?, phone = ?, avatar = ?, caption = ?, tag_id = ?, house_id = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setInt(4, user.getRoleId());
            ps.setString(5, user.getTitle());
            ps.setInt(6, user.getAge());
            ps.setString(7, user.getEmail());
            ps.setString(8, user.getPhone());
            ps.setString(9, user.getAvatar());
            ps.setString(10, user.getCaption());
            ps.setInt(11, user.getTagId());
            ps.setInt(12, user.getHouseId());
            ps.setInt(13, user.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int userId) {
        // Câu lệnh 1: Dọn dẹp bảng Chores (Người nhận và người giao)
        String sqlUpdateChores = "UPDATE Chores SET receiver_id = NULL, deliver_id = NULL " +
                "WHERE receiver_id = ? OR deliver_id = ?";

        // Câu lệnh 2: Dọn dẹp bảng Rooms (Người quản lý)
        String sqlUpdateRooms = "UPDATE Rooms SET Manager = NULL WHERE Manager = ?";

        // Câu lệnh 3: Xóa User
        String sqlDeleteUser = "DELETE FROM Users WHERE user_id = ?";

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            try (PreparedStatement psChores = con.prepareStatement(sqlUpdateChores)) {
                psChores.setInt(1, userId);
                psChores.setInt(2, userId);
                psChores.executeUpdate();
            }
            try (PreparedStatement psRooms = con.prepareStatement(sqlUpdateRooms)) {
                psRooms.setInt(1, userId);
                psRooms.executeUpdate();
            }
            int result = 0;
            try (PreparedStatement psUser = con.prepareStatement(sqlDeleteUser)) {
                psUser.setInt(1, userId);
                result = psUser.executeUpdate();
            }

            con.commit();
            return result > 0;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<Users> selectAll() {
        List<Users> list = new ArrayList<>();
        String sql = "SELECT * FROM Users";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Users user = new Users();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setFullName(rs.getString("full_name"));
                user.setRoleId(rs.getInt("role_id"));
                user.setTitle(rs.getString("title"));
                user.setAge(rs.getInt("age"));
                user.setEmail(rs.getString("email"));
                user.setPhone(rs.getString("phone"));
                user.setAvatar(rs.getString("avatar"));
                user.setCaption(rs.getString("caption"));
                user.setTagId(rs.getInt("tag_id"));
                user.setHouseId(rs.getInt("house_id"));
                list.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Users selectById(int userId) {
        String sql = "SELECT * FROM Users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Users user = new Users();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setFullName(rs.getString("full_name"));
                    user.setRoleId(rs.getInt("role_id"));
                    user.setTitle(rs.getString("title"));
                    user.setAge(rs.getInt("age"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));
                    user.setAvatar(rs.getString("avatar"));
                    user.setCaption(rs.getString("caption"));
                    user.setTagId(rs.getInt("tag_id"));
                    user.setHouseId(rs.getInt("house_id"));
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Users selectByUsername(String username) {
        String sql = "SELECT * FROM Users WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Users user = new Users();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setFullName(rs.getString("full_name"));
                    user.setRoleId(rs.getInt("role_id"));
                    user.setTitle(rs.getString("title"));
                    user.setAge(rs.getInt("age"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));
                    user.setAvatar(rs.getString("avatar"));
                    user.setCaption(rs.getString("caption"));
                    user.setTagId(rs.getInt("tag_id"));
                    user.setHouseId(rs.getInt("house_id"));
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Users> selectByHouseId(int houseId) {
        List<Users> list = new ArrayList<>();
        String sql = "SELECT * FROM Users WHERE house_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, houseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Users user = new Users();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setFullName(rs.getString("full_name"));
                    user.setRoleId(rs.getInt("role_id"));
                    user.setTitle(rs.getString("title"));
                    user.setAge(rs.getInt("age"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));
                    user.setAvatar(rs.getString("avatar"));
                    user.setCaption(rs.getString("caption"));
                    user.setTagId(rs.getInt("tag_id"));
                    user.setHouseId(rs.getInt("house_id"));
                    list.add(user);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}