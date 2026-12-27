
package com.utem.parking;

import com.utem.parking.util.PasswordUtil;

public class PasswordTest {

    public static void main(String[] args) {

        String password = "Admin@123";

        String hashedPassword =
                PasswordUtil.hashPassword(password);

        System.out.println("================================");
        System.out.println("       BCRYPT PASSWORD TEST");
        System.out.println("================================");

        System.out.println("Original password: " + password);
        System.out.println("Hashed password: " + hashedPassword);

        boolean correctPassword =
                PasswordUtil.verifyPassword(
                        password, hashedPassword);

        boolean wrongPassword =
                PasswordUtil.verifyPassword(
                        "WrongPassword123", hashedPassword);

        System.out.println("\nCorrect password: " + correctPassword);
        System.out.println("Wrong password: " + wrongPassword);

        if (correctPassword && !wrongPassword) {
            System.out.println("\nBCRYPT TEST SUCCESSFUL!");
        } else {
            System.out.println("\nBCRYPT TEST FAILED!");
        }
    }
}
