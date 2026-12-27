
package com.utem.parking.controller;

import java.sql.SQLException;
import java.util.List;

import com.utem.parking.dao.ActivityLogDAO;
import com.utem.parking.model.ActivityLog;
import com.utem.parking.model.User;

public class ActivityLogController {

    private final ActivityLogDAO activityLogDAO =
            new ActivityLogDAO();

    public List<ActivityLog> getAllLogs(User currentUser)
            throws SQLException {

        requireAdmin(currentUser);

        return activityLogDAO.findAll();
    }

    public List<ActivityLog> searchLogs(
            String keyword, User currentUser)
            throws SQLException {

        requireAdmin(currentUser);

        if (keyword == null || keyword.trim().isEmpty()) {
            return activityLogDAO.findAll();
        }

        return activityLogDAO.search(keyword.trim());
    }

    public void recordActivity(Integer userId,
            String activityType, String description)
            throws SQLException {

        if (activityType == null ||
                activityType.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Activity type cannot be empty.");
        }

        if (description == null ||
                description.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Activity description cannot be empty.");
        }

        activityLogDAO.createLog(
                userId,
                activityType.trim(),
                description.trim());
    }

    private void requireAdmin(User currentUser) {

        if (currentUser == null ||
                !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {

            throw new SecurityException(
                    "Only Admin can access Activity Log Management.");
        }
    }
}
