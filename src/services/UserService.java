package services;

import dao.UsersDAO;
import dao.ChoresDAO;
import dao.TagsDAO;
import models.Users;
import models.Chores;
import models.Tags;
import java.util.List;
import java.util.ArrayList;

public class UserService {
    private UsersDAO usersDAO;
    private ChoresDAO choresDAO;
    private TagsDAO tagsDAO;

    public UserService() {
        this.usersDAO = new UsersDAO();
        this.choresDAO = new ChoresDAO();
        this.tagsDAO = new TagsDAO();
    }

    public boolean updateMemberProfile(Users user) {
        return usersDAO.update(user);
    }

    public boolean changePassword(int userId, String newPassword) {
        Users user = usersDAO.selectById(userId);
        if (user != null) {
            user.setPassword(newPassword);
            return usersDAO.update(user);
        }
        return false;
    }

    public List<Tags> getStatusList() {
        List<Tags> allTags = tagsDAO.selectAll();
        List<Tags> statusTags = new ArrayList<>();
        for (Tags t : allTags) {
            if (t.getTagId() >= 11 && t.getTagId() <= 16) {
                statusTags.add(t);
            }
        }
        return statusTags;
    }

    public boolean updateCurrentStatus(int userId, int tagId) {
        Users user = usersDAO.selectById(userId);
        if (user != null) {
            user.setTagId(tagId);
            return usersDAO.update(user);
        }
        return false;
    }

    public List<Users> getFamilyMembers(int houseId) {
        return usersDAO.selectByHouseId(houseId);
    }

    public List<Chores> getMemberTasks(int userId) {
        return choresDAO.selectByReceiver(userId);
    }

    public boolean addMemberToFamily(Users newUser, int houseId) {
        newUser.setHouseId(houseId);
        if (usersDAO.selectByUsername(newUser.getUsername()) != null) {
            return false;
        }
        return usersDAO.insert(newUser);
    }

    public boolean removeMemberFromFamily(int userId) {
        Users user = usersDAO.selectById(userId);
        if (user != null && user.getRoleId() != 1) {
            return usersDAO.delete(userId);
        }
        return false;
    }

    public boolean selfDeleteAccount(int userId) {
        Users user = usersDAO.selectById(userId);
        if (user != null) {
            if (user.getRoleId() == 1) {
                return false;
            }
            return usersDAO.delete(userId);
        }
        return false;
    }
}