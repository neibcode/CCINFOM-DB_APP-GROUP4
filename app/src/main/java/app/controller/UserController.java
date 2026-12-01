package app.controller;

import app.database.UserDB;
import app.model.User;

import java.util.ArrayList;

public class UserController {
    private final UserDB userDB = new UserDB();

    // so in the GUI this is how itll be used:
        // - Button/Form -> Event Handler -> Calls controller function then backend

    // call this function for registration after user inputs details in form panel
    public boolean registerUser(String username, String password) {
        if (!validateUser(username, password)) {
            return false;
        }

        username = username.trim(); // remove whitespace

        if (userDB.getUserByUsername(username) != null) {
            System.out.println("Username is already taken");
            return false;
        }

        if (userDB.getUserByUsername(username) != null) {
            System.out.println("Username is already taken");
            return false;
        }

        return userDB.addUser(username, password);
    }

    // call this function for login after user inputs details in form panel
    public User login(String username, String password) {
        if (!validateUser(username, password)) {
            return null;
        }

        return userDB.login(username.trim(), password);
    }

    // call this function for updating password after user inputs details in form panel
    public boolean updatePassword(int userId, String currentPassword, String newPassword) {
        if (userId <= 0) {
            System.out.println("Invalid user ID");
            return false;
        }

        if (currentPassword == null || currentPassword.isBlank()) {
            System.out.println("Current password is required.");
            return false;
        }

        if (newPassword == null || newPassword.isBlank()) {
            System.out.println("New password is required.");
            return false;
        }

        return userDB.updatePassword(userId, currentPassword, newPassword);
    }

    // deleting account
    public boolean deleteUser(int userId) {
        if (userId <= 0) {
            System.out.println("Invalid user ID");
            return false;
        }

        return userDB.deleteUser(userId);
    }

    // searching by userID
    public User getUserById(int userId) {
        if (userId <= 0) {
            System.out.println("Invalid user ID");
            return null;
        }

        return userDB.getUserById(userId);
    }

    // search by username
    public User getUserByUsername(String username) {
        if (username == null || username.isBlank()) {
            System.out.println("Username is required.");
            return null;
        }

        return userDB.getUserByUsername(username.trim());
    }

    // list of all users
    public ArrayList<User> getAllUsers() {
        return userDB.getAllUsers();
    }

    // view filtered list of users
    public ArrayList<User> filterUsers(String username) {
        return userDB.filterUsers(username);
    }

    // validate user details (username, password)
    private boolean validateUser(String username, String password) {
        if (username == null || username.isBlank()) {
            System.out.println("Username is required.");
            return false;
        }

        if (password == null || password.isBlank()) {
            System.out.println("Password is required.");
            return false;
        }

        return true;
    }
}
