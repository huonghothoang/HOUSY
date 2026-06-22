package services;

import dao.UsersDAO;
import models.Users;

public class AuthService {
    private UsersDAO usersDAO;

    public AuthService() {
        this.usersDAO = new UsersDAO();
    }

    public Users login(String username, String password) {
        Users user = usersDAO.selectByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public boolean isUsernameTaken(String username) {
        return usersDAO.selectByUsername(username) != null;
    }

    public boolean registerUser(Users newUser) {
        if (isUsernameTaken(newUser.getUsername())) {
            return false;
        }
        return usersDAO.insert(newUser);
    }
}