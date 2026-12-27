
package com.utem.parking.controller;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.NotificationDAO;
import com.utem.parking.model.ParkingNotification;
import com.utem.parking.model.User;

public class NotificationController {

    private final NotificationDAO notificationDAO;

    public NotificationController() {
        notificationDAO = new NotificationDAO();
    }

    // Get notifications based on user role
    public List<ParkingNotification> getNotifications(User user)
            throws SQLException {

        validateUser(user);

        if (isAdmin(user)) {
            return notificationDAO.findAll();
        }

        return notificationDAO.findByUserId(user.getUserId());
    }

    // Search notifications (Admin only)
    public List<ParkingNotification> searchNotifications(
            String keyword, User user) throws SQLException {

        validateUser(user);
        requireAdmin(user);

        if (keyword == null || keyword.trim().isEmpty()) {
            return notificationDAO.findAll();
        }

        return notificationDAO.search(keyword);
    }

    // Create notification (Admin only)
    public boolean createNotification(
            int userId, String title, String message, User currentUser)
            throws SQLException {

        validateUser(currentUser);
        requireAdmin(currentUser);

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Notification title is required.");
        }

        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Notification message is required.");
        }

        ParkingNotification notification = new ParkingNotification();

        notification.setUserId(userId);
        notification.setTitle(title.trim());
        notification.setMessage(message.trim());

        return notificationDAO.createNotification(notification);
    }

    // Mark one notification as read
    public boolean markAsRead(int notificationId, User user)
            throws SQLException {

        validateUser(user);

        if (notificationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid notification ID.");
        }

        return notificationDAO.markAsRead(
                notificationId, user.getUserId());
    }

    // Mark all notifications as read
    public boolean markAllAsRead(User user) throws SQLException {

        validateUser(user);

        return notificationDAO.markAllAsRead(user.getUserId());
    }

    // Delete notification (Admin only)
    public boolean deleteNotification(
            int notificationId, User currentUser) throws SQLException {

        validateUser(currentUser);
        requireAdmin(currentUser);

        if (notificationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid notification ID.");
        }

        return notificationDAO.deleteNotification(notificationId);
    }

    private void validateUser(User user) {
        if (user == null || user.getUserId() <= 0) {
            throw new IllegalArgumentException(
                    "A valid logged-in user is required.");
        }
    }

    private boolean isAdmin(User user) {
        return user.getRole() != null
                && user.getRole().equalsIgnoreCase("ADMIN");
    }

    private void requireAdmin(User user) {
        if (!isAdmin(user)) {
            throw new SecurityException(
                    "Only Admin can perform this action.");
        }
    }
}
