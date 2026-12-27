
package com.utem.parking.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    // Generate secure password hash
    public static String hashPassword(String password) {

        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    // Verify password against stored hash
    public static boolean verifyPassword(
            String password,
            String hashedPassword) {

        if (password == null || hashedPassword == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(password, hashedPassword);
        } catch (IllegalArgumentException e) {
            // Invalid or placeholder hash
            return false;
        }
    }
}
