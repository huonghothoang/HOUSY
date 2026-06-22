package services;

import dao.ChoresDAO;
import dao.UsersDAO;
import dao.TagsDAO;
import models.Chores;
import models.Users;
import models.Tags;
import java.util.List;
import java.util.stream.Collectors;
import java.sql.Timestamp;

public class ChoreService {
    private ChoresDAO choresDAO;
    private UsersDAO usersDAO;
    private TagsDAO tagsDAO;

    public ChoreService() {
        this.choresDAO = new ChoresDAO();
        this.usersDAO = new UsersDAO();
        this.tagsDAO = new TagsDAO();
    }

    public List<Chores> getAllChores() {
        return choresDAO.selectAll();
    }

    public boolean assignTask(Chores chore) {
        chore.setStartAt(new Timestamp(System.currentTimeMillis()));
        if (chore.getStatus() == null || chore.getStatus().isEmpty()) {
            chore.setStatus("Chưa bắt đầu");
        }
        return choresDAO.insert(chore);
    }

    public boolean updateTask(Chores chore) {
        return choresDAO.update(chore);
    }

    public boolean deleteTask(int choreId) {
        return choresDAO.delete(choreId);
    }

    public List<Chores> getMyTasks(int userId) {
        return choresDAO.selectByReceiver(userId);
    }

    public boolean updateTaskStatus(int choreId, String status) {
        Chores chore = getChoreById(choreId);
        if (chore != null) {
            chore.setStatus(status);
            if (status.equalsIgnoreCase("Hoàn thành") || status.equalsIgnoreCase("Đã hoàn thành")) {
                chore.setFinishAt(new Timestamp(System.currentTimeMillis()));
            }
            return choresDAO.update(chore);
        }
        return false;
    }

    public boolean submitTaskNote(int choreId, String note) {
        Chores chore = getChoreById(choreId);
        if (chore != null) {
            return choresDAO.update(chore);
        }
        return false;
    }

    public Chores getChoreById(int choreId) {
        return choresDAO.selectAll().stream()
                .filter(c -> c.getChoreId() == choreId)
                .findFirst()
                .orElse(null);
    }

    public List<Chores> getPendingTasks(int userId) {
        return getMyTasks(userId).stream()
                .filter(c -> !c.getStatus().equalsIgnoreCase("Hoàn thành"))
                .collect(Collectors.toList());
    }

    public long countCompletedTasks(int userId) {
        return getMyTasks(userId).stream()
                .filter(c -> c.getStatus().equalsIgnoreCase("Hoàn thành"))
                .count();
    }

    public List<Tags> getChoreCategories() {
        return tagsDAO.selectAll().stream()
                .filter(t -> t.getTagId() >= 1 && t.getTagId() <= 10)
                .collect(Collectors.toList());
    }
}