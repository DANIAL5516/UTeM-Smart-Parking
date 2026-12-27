
package com.utem.parking;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.UserDAO;
import com.utem.parking.model.User;

public class UserDAOTest {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        try {

            System.out.println("====================================");
            System.out.println("       UTEM SMART PARKING");
            System.out.println("          USER DAO TEST");
            System.out.println("====================================");

            // Test View All Users
            System.out.println("\n--- ALL ACTIVE USERS ---");

            List<User> users = userDAO.findAll();

            for (User user : users) {
                System.out.println(
                        user.getUserIdentifier() + " | " +
                        user.getFullName() + " | " +
                        user.getEmail() + " | " +
                        user.getRole()
                );
            }

            System.out.println("\nTotal active users: " + users.size());

            // Test Search User
            System.out.println("\n--- SEARCH USER: Ahmad ---");

            List<User> searchResults = userDAO.search("Ahmad");

            for (User user : searchResults) {
                System.out.println(user);
            }

            System.out.println("\nSearch results: " + searchResults.size());

            System.out.println("\n====================================");
            System.out.println("          TEST COMPLETED");
            System.out.println("====================================");

        } catch (SQLException e) {

            System.out.println("USER DAO TEST FAILED!");
            e.printStackTrace();
        }
    }
}
