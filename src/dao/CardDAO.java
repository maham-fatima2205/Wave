package dao;

import models.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * US-10   – Create Card
 * US-10a  – Edit Card
 * US-10b  – Delete Card
 * US-10c  – Move Card
 * US-10d  – Assign Members
 * US-10e  – Set Due Date
 * US-10f  – Set Priority
 * US-10g  – Add Labels
 * US-10h  – Add Checklist Item
 * US-10i  – Mark Checklist Complete
 * US-11   – Add Comment
 * US-11a  – Mention Users (stored in comment text, notifications generated)
 * US-11b  – Upload Attachment
 * US-11c  – Download Attachment (returns path)
 * US-13   – Search Cards
 * US-14   – Filter Cards
 * US-16   – Archive Card
 */
public class CardDAO {

    // ── US-10: Create Card ────────────────────────────────────────────────────
    public Card createCard(int listId, String title, String description, int createdBy) {
        int nextPos = getMaxCardPosition(listId) + 1;
        String sql = "INSERT INTO cards (list_id, title, description, position, created_by) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, listId);
            ps.setString(2, title);
            ps.setString(3, description);
            ps.setInt(4, nextPos);
            ps.setInt(5, createdBy);
            if (ps.executeUpdate() > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    Card card = new Card(listId, title, description, nextPos, createdBy);
                    card.setId(keys.getInt(1));
                    return card;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── US-10a: Edit Card ─────────────────────────────────────────────────────
    public boolean editCard(int cardId, String title, String description) {
        String sql = "UPDATE cards SET title = ?, description = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setInt(3, cardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-10b: Delete Card ───────────────────────────────────────────────────
    public boolean deleteCard(int cardId) {
        String sql = "DELETE FROM cards WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-10c: Move Card ─────────────────────────────────────────────────────
    public boolean moveCard(int cardId, int targetListId) {
        int newPos = getMaxCardPosition(targetListId) + 1;
        String sql = "UPDATE cards SET list_id = ?, position = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, targetListId);
            ps.setInt(2, newPos);
            ps.setInt(3, cardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-10d: Assign Members ────────────────────────────────────────────────
    public boolean assignMember(int cardId, int userId) {
        String sql = "INSERT IGNORE INTO card_members (card_id, user_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean unassignMember(int cardId, int userId) {
        String sql = "DELETE FROM card_members WHERE card_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<User> getAssignedMembers(int cardId) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.* FROM card_members cm JOIN users u ON cm.user_id = u.id WHERE cm.card_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setEmail(rs.getString("email"));
                u.setFullName(rs.getString("full_name"));
                list.add(u);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── US-10e: Set Due Date ──────────────────────────────────────────────────
    public boolean setDueDate(int cardId, String dueDate) {
        String sql = "UPDATE cards SET due_date = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (dueDate == null || dueDate.isEmpty()) ps.setNull(1, Types.DATE);
            else ps.setString(1, dueDate);
            ps.setInt(2, cardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-10f: Set Priority ──────────────────────────────────────────────────
    public boolean setPriority(int cardId, String priority) {
        String sql = "UPDATE cards SET priority = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, priority);
            ps.setInt(2, cardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-10g: Add Labels ────────────────────────────────────────────────────
    public boolean setLabels(int cardId, String labels) {
        String sql = "UPDATE cards SET labels = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, labels);
            ps.setInt(2, cardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-10h: Add Checklist Item ────────────────────────────────────────────
    public ChecklistItem addChecklistItem(int cardId, String description) {
        int pos = getMaxChecklistPosition(cardId) + 1;
        String sql = "INSERT INTO checklist_items (card_id, description, position) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cardId);
            ps.setString(2, description);
            ps.setInt(3, pos);
            if (ps.executeUpdate() > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    ChecklistItem item = new ChecklistItem(cardId, description, pos);
                    item.setId(keys.getInt(1));
                    return item;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean deleteChecklistItem(int itemId) {
        String sql = "DELETE FROM checklist_items WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-10i: Mark Checklist Complete ──────────────────────────────────────
    public boolean setChecklistItemComplete(int itemId, boolean complete) {
        String sql = "UPDATE checklist_items SET is_complete = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, complete ? 1 : 0);
            ps.setInt(2, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<ChecklistItem> getChecklistItems(int cardId) {
        List<ChecklistItem> list = new ArrayList<>();
        String sql = "SELECT * FROM checklist_items WHERE card_id = ? ORDER BY position ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ChecklistItem item = new ChecklistItem();
                item.setId(rs.getInt("id"));
                item.setCardId(rs.getInt("card_id"));
                item.setDescription(rs.getString("description"));
                item.setComplete(rs.getInt("is_complete") == 1);
                item.setPosition(rs.getInt("position"));
                item.setCreatedAt(rs.getString("created_at"));
                list.add(item);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── US-11: Add Comment ────────────────────────────────────────────────────
    public Comment addComment(int cardId, int userId, String content) {
        String sql = "INSERT INTO comments (card_id, user_id, content) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cardId);
            ps.setInt(2, userId);
            ps.setString(3, content);
            if (ps.executeUpdate() > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    Comment c = new Comment(cardId, userId, content);
                    c.setId(keys.getInt(1));
                    return c;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean deleteComment(int commentId, int requesterId) {
        String sql = "DELETE FROM comments WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, commentId);
            ps.setInt(2, requesterId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<Comment> getComments(int cardId) {
        List<Comment> list = new ArrayList<>();
        String sql = "SELECT c.*, u.username, u.full_name FROM comments c JOIN users u ON c.user_id = u.id WHERE c.card_id = ? ORDER BY c.created_at ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Comment comment = new Comment();
                comment.setId(rs.getInt("id"));
                comment.setCardId(rs.getInt("card_id"));
                comment.setUserId(rs.getInt("user_id"));
                comment.setContent(rs.getString("content"));
                comment.setCreatedAt(rs.getString("created_at"));
                comment.setUsername(rs.getString("username"));
                comment.setFullName(rs.getString("full_name"));
                list.add(comment);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── US-11b/c: Attachments ─────────────────────────────────────────────────
    public Attachment saveAttachment(int cardId, int userId, String fileName, String filePath, long fileSize) {
        String sql = "INSERT INTO attachments (card_id, user_id, file_name, file_path, file_size) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cardId);
            ps.setInt(2, userId);
            ps.setString(3, fileName);
            ps.setString(4, filePath);
            ps.setLong(5, fileSize);
            if (ps.executeUpdate() > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    Attachment att = new Attachment();
                    att.setId(keys.getInt(1));
                    att.setCardId(cardId);
                    att.setUserId(userId);
                    att.setFileName(fileName);
                    att.setFilePath(filePath);
                    att.setFileSize(fileSize);
                    return att;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean deleteAttachment(int attachmentId) {
        String sql = "DELETE FROM attachments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attachmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<Attachment> getAttachments(int cardId) {
        List<Attachment> list = new ArrayList<>();
        String sql = "SELECT a.*, u.username FROM attachments a JOIN users u ON a.user_id = u.id WHERE a.card_id = ? ORDER BY a.uploaded_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Attachment att = new Attachment();
                att.setId(rs.getInt("id"));
                att.setCardId(rs.getInt("card_id"));
                att.setUserId(rs.getInt("user_id"));
                att.setFileName(rs.getString("file_name"));
                att.setFilePath(rs.getString("file_path"));
                att.setFileSize(rs.getLong("file_size"));
                att.setUploadedAt(rs.getString("uploaded_at"));
                att.setUsername(rs.getString("username"));
                list.add(att);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Attachment getAttachmentById(int attachmentId) {
        String sql = "SELECT * FROM attachments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attachmentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Attachment att = new Attachment();
                att.setId(rs.getInt("id"));
                att.setCardId(rs.getInt("card_id"));
                att.setUserId(rs.getInt("user_id"));
                att.setFileName(rs.getString("file_name"));
                att.setFilePath(rs.getString("file_path"));
                att.setFileSize(rs.getLong("file_size"));
                att.setUploadedAt(rs.getString("uploaded_at"));
                return att;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── US-16: Archive Card ───────────────────────────────────────────────────
    public boolean archiveCard(int cardId) {
        String sql = "UPDATE cards SET is_archived = 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean unarchiveCard(int cardId) {
        String sql = "UPDATE cards SET is_archived = 0 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── Queries ───────────────────────────────────────────────────────────────
    public List<Card> getCardsForList(int listId, boolean includeArchived) {
        List<Card> list = new ArrayList<>();
        String sql = "SELECT * FROM cards WHERE list_id = ?" +
                     (includeArchived ? "" : " AND is_archived = 0") + " ORDER BY position ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, listId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { list.add(mapCard(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Card getCardById(int cardId) {
        String sql = "SELECT * FROM cards WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapCard(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── US-13: Search Cards ───────────────────────────────────────────────────
    public List<Card> searchCards(int boardId, String keyword) {
        List<Card> list = new ArrayList<>();
        String sql = "SELECT c.* FROM cards c JOIN lists l ON c.list_id = l.id " +
                     "WHERE l.board_id = ? AND c.is_archived = 0 AND " +
                     "(c.title LIKE ? OR c.description LIKE ? OR c.labels LIKE ?) ORDER BY c.created_at DESC";
        String kw = "%" + keyword + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            ps.setString(2, kw); ps.setString(3, kw); ps.setString(4, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { list.add(mapCard(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── US-14: Filter Cards ───────────────────────────────────────────────────
    /**
     * Flexible filter — any param may be null to skip.
     * @param boardId   required
     * @param priority  "low" | "medium" | "high" | "critical" | null
     * @param label     partial label match | null
     * @param assignedUserId  filter by assigned user | 0 to skip
     * @param overdue   true = due_date < today | false = skip
     */
    public List<Card> filterCards(int boardId, String priority, String label, int assignedUserId, boolean overdue) {
        StringBuilder sql = new StringBuilder(
            "SELECT DISTINCT c.* FROM cards c JOIN lists l ON c.list_id = l.id ");
        if (assignedUserId > 0) sql.append("JOIN card_members cm ON c.id = cm.card_id ");
        sql.append("WHERE l.board_id = ? AND c.is_archived = 0 ");
        if (priority != null && !priority.isEmpty()) sql.append("AND c.priority = ? ");
        if (label    != null && !label.isEmpty())    sql.append("AND c.labels LIKE ? ");
        if (assignedUserId > 0)                      sql.append("AND cm.user_id = ? ");
        if (overdue)                                 sql.append("AND c.due_date < CURDATE() AND c.due_date IS NOT NULL ");
        sql.append("ORDER BY c.position ASC");

        List<Card> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, boardId);
            if (priority != null && !priority.isEmpty()) ps.setString(idx++, priority);
            if (label    != null && !label.isEmpty())    ps.setString(idx++, "%" + label + "%");
            if (assignedUserId > 0)                      ps.setInt(idx++, assignedUserId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { list.add(mapCard(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Returns all cards across all lists for a board (used by dashboard stats). */
    public List<Card> getAllCardsForBoard(int boardId) {
        List<Card> list = new ArrayList<>();
        String sql = "SELECT c.* FROM cards c JOIN lists l ON c.list_id = l.id WHERE l.board_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { list.add(mapCard(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private int getMaxCardPosition(int listId) {
        String sql = "SELECT COALESCE(MAX(position), 0) FROM cards WHERE list_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, listId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int getMaxChecklistPosition(int cardId) {
        String sql = "SELECT COALESCE(MAX(position), 0) FROM checklist_items WHERE card_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cardId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Card mapCard(ResultSet rs) throws SQLException {
        Card card = new Card();
        card.setId(rs.getInt("id"));
        card.setListId(rs.getInt("list_id"));
        card.setTitle(rs.getString("title"));
        card.setDescription(rs.getString("description"));
        card.setPosition(rs.getInt("position"));
        card.setDueDate(rs.getString("due_date"));
        card.setPriority(rs.getString("priority"));
        card.setLabels(rs.getString("labels"));
        card.setArchived(rs.getInt("is_archived") == 1);
        card.setCreatedBy(rs.getInt("created_by"));
        card.setCreatedAt(rs.getString("created_at"));
        return card;
    }
}
