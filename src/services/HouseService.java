package services;

import dao.HouseDAO;
import dao.UsersDAO;
import dao.BalancesDAO;
import models.Houses;
import models.Users;
import models.Balances;
import java.math.BigDecimal;

public class HouseService {
    private HouseDAO houseDAO;
    private UsersDAO usersDAO;
    private BalancesDAO balancesDAO;

    public HouseService() {
        this.houseDAO = new HouseDAO();
        this.usersDAO = new UsersDAO();
        this.balancesDAO = new BalancesDAO();
    }

    public boolean createNewHouse(Houses house, Users owner) {
        if (houseDAO.selectByInviteCode(house.getInviteCode()) != null) {
            return false;
        }

        String sqlInsertHouse = "INSERT INTO HOUSY.dbo.Houses (house_name, invite_code) VALUES (?, ?)";

        try (java.sql.Connection con = database.DBConnection.getConnection()) {
            java.sql.PreparedStatement ps = con.prepareStatement(sqlInsertHouse, java.sql.Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, house.getHouseName());
            ps.setString(2, house.getInviteCode());

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                java.sql.ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    int generatedHouseId = rs.getInt(1);

                    owner.setHouseId(generatedHouseId);
                    owner.setRoleId(1);
                    return usersDAO.insert(owner);
                }
            }
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean joinHouse(String inviteCode, Users member) {
        Houses house = houseDAO.selectByInviteCode(inviteCode);
        if (house != null) {
            member.setHouseId(house.getHouseId());
            member.setRoleId(2);
            return usersDAO.insert(member);
        }
        return false;
    }

    public String getHouseNameByCode(String inviteCode) {
        Houses house = houseDAO.selectByInviteCode(inviteCode);
        return (house != null) ? house.getHouseName() : null;
    }
}