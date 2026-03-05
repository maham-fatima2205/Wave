package dao;

import models.DatabaseConnection;
import models.TaskList;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * US-09  – Create List
 * US-09a – Rename List
 * US-09b – Delete Lists
 * US-09c – Reorder Lists
 */
public class ListDAO {

    // ── US-09: Create List ────────────────────────────────────────────────────
    public TaskList createList(int boardId, String name) {
        int nextPos = getMaxPosition(boardId) + 1;
        String sql = "INSERT INTO lists (board_id, name, position) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, boardId);
            ps.setString(2, name);
            ps.setInt(3, nextPos);
            if (ps.executeUpdate() > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    TaskList tl = new TaskList(boardId, name, nextPos);
                    tl.setId(keys.getInt(1));
                    return tl;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── US-09a: Rename List ───────────────────────────────────────────────────
    public boolean renameList(int listId, String newName) {
        String sql = "UPDATE lists SET name = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setInt(2, listId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-09b: Delete List ───────────────────────────────────────────────────
    public boolean deleteList(int listId) {
        String sql = "DELETE FROM lists WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, listId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-09c: Reorder Lists ─────────────────────────────────────────────────
    /** Move a list to a new position; shifts others accordingly. */
    public boolean moveList(int listId, int newPosition, int boardId) {
        List<TaskList> lists = getListsForBoard(boardId);
        TaskList target = lists.stream().filter(l -> l.getId() == listId).findFirst().orElse(null);
        if (target == null) return false;
        int oldPos = target.getPosition();
        if (oldPos == newPosition) return true;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Shift other lists
                if (newPosition < oldPos) {
                    String shift = "UPDATE lists SET position = position + 1 WHERE board_id = ? AND position >= ? AND position < ? AND id != ?";
                    try (PreparedStatement ps = conn.prepareStatement(shift)) {
                        ps.setInt(1, boardId); ps.setInt(2, newPosition); ps.setInt(3, oldPos); ps.setInt(4, listId);
                        ps.executeUpdate();
                    }
                } else {
                    String shift = "UPDATE lists SET position = position - 1 WHERE board_id = ? AND position > ? AND position <= ? AND id != ?";
                    try (PreparedStatement ps = conn.prepareStatement(shift)) {
                        ps.setInt(1, boardId); ps.setInt(2, oldPos); ps.setInt(3, newPosition); ps.setInt(4, listId);
                        ps.executeUpdate();
                    }
                }
                // Set target position
                String setPos = "UPDATE lists SET position = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(setPos)) {
                    ps.setInt(1, newPosition); ps.setInt(2, listId);
                    ps.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback(); e.printStackTrace();
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── Archive List ──────────────────────────────────────────────────────────
    public boolean archiveList(int listId) {
        String sql = "UPDATE lists SET is_archived = 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, listId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── Queries ───────────────────────────────────────────────────────────────
    public List<TaskList> getListsForBoard(int boardId) {
        List<TaskList> result = new ArrayList<>();
        String sql = "SELECT * FROM lists WHERE board_id = ? AND is_archived = 0 ORDER BY position ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { result.add(mapList(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return result;
    }

    public TaskList getListById(int listId) {
        String sql = "SELECT * FROM lists WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, listId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapList(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private int getMaxPosition(int boardId) {
        String sql = "SELECT COALESCE(MAX(position), 0) FROM lists WHERE board_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private TaskList mapList(ResultSet rs) throws SQLException {
        TaskList tl = new TaskList();
        tl.setId(rs.getInt("id"));
        tl.setBoardId(rs.getInt("board_id"));
        tl.setName(rs.getString("name"));
        tl.setPosition(rs.getInt("position"));
        tl.setArchived(rs.getInt("is_archived") == 1);
        tl.setCreatedAt(rs.getString("created_at"));
        return tl;
    }
}
