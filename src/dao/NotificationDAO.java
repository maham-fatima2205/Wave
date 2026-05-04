package dao;

import models.ActivityLog;
import models.DatabaseConnection;
import models.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * US-12 – Receive Notifications
 * US-17 – View Activity Log
 */
public class NotificationDAO {

    // ── US-12: Notifications ──────────────────────────────────────────────────

    public boolean createNotification(int userId, String message) {
        String sql = "INSERT INTO notifications (user_id, message) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, message);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Creates a mention notification for each @username found in the comment text. */
    public void processMentions(String commentText, int senderUserId, String cardTitle) {
        // Find all @username patterns
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("@(\\w+)");
        java.util.regex.Matcher m = p.matcher(commentText);
        while (m.find()) {
            String username = m.group(1);
            int targetId = findUserIdByUsername(username);
            if (targetId > 0 && targetId != senderUserId) {
                createNotification(targetId,
                    "You were mentioned in a comment on card \"" + cardTitle + "\".");
            }
        }
    }

    public List<Notification> getNotificationsForUser(int userId) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT 100";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Notification n = new Notification();
                n.setId(rs.getInt("id"));
                n.setUserId(rs.getInt("user_id"));
                n.setMessage(rs.getString("message"));
                n.setRead(rs.getInt("is_read") == 1);
                n.setCreatedAt(rs.getString("created_at"));
                list.add(n);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getUnreadCount(int userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean markAllRead(int userId) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean markRead(int notificationId) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, notificationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-17: Activity Log ───────────────────────────────────────────────────

    public boolean logActivity(int boardId, int userId, String action) {
        String sql = "INSERT INTO activity_log (board_id, user_id, action) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            ps.setInt(2, userId);
            ps.setString(3, action);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<ActivityLog> getActivityLog(int boardId, int limit) {
        List<ActivityLog> list = new ArrayList<>();
        String sql = "SELECT al.*, u.username, u.full_name FROM activity_log al " +
                     "JOIN users u ON al.user_id = u.id WHERE al.board_id = ? " +
                     "ORDER BY al.created_at DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ActivityLog log = new ActivityLog();
                log.setId(rs.getInt("id"));
                log.setBoardId(rs.getInt("board_id"));
                log.setUserId(rs.getInt("user_id"));
                log.setAction(rs.getString("action"));
                log.setCreatedAt(rs.getString("created_at"));
                log.setUsername(rs.getString("username"));
                log.setFullName(rs.getString("full_name"));
                list.add(log);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private int findUserIdByUsername(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }
}
