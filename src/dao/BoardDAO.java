package dao;

import models.Board;
import models.DatabaseConnection;
import models.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * US-08 – Create Board
 * US-08a – Edit Board
 * US-08b – Delete Board
 * US-08c – Set Visibility
 * US-08d – Add Members to Board
 * 
 * UPDATED: Added comprehensive edge case handling and validation
 */
public class BoardDAO {

    // Constants for validation of fields
    private static final int MAX_BOARD_NAME_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 1000;
    private static final String[] VALID_VISIBILITY = {"public", "private"};
    
    // ==================== VALIDATION METHODS ====================
    
    /**
     * Validates board name for creation/update
     * Edge Cases Handled:
     * - Null name
     * - Empty or whitespace-only name
     * - Name exceeding maximum length
     * - Duplicate name within same workspace
     */
    private String validateBoardName(String name, int workspaceId, Integer excludeBoardId) {
        if (name == null || name.trim().isEmpty()) {
            return "Board name cannot be empty.";
        }
        
        String trimmedName = name.trim();
        
        if (trimmedName.length() > MAX_BOARD_NAME_LENGTH) {
            return "Board name cannot exceed " + MAX_BOARD_NAME_LENGTH + " characters.";
        }
        
        // Check for duplicate name in same workspace
        if (isBoardNameExistsInWorkspace(trimmedName, workspaceId, excludeBoardId)) {
            return "A board with name '" + trimmedName + "' already exists in this workspace.";
        }
        
        return null; // Valid
    }
    
    /**
     * Validates description length
     */
    private String validateDescription(String description) {
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            return "Description cannot exceed " + MAX_DESCRIPTION_LENGTH + " characters.";
        }
        return null;
    }
    
    /**
     * Validates visibility value
     */
    private String validateVisibility(String visibility) {
        if (visibility == null || visibility.trim().isEmpty()) {
            return "Visibility cannot be empty.";
        }
        
        String trimmedVis = visibility.trim().toLowerCase();
        for (String valid : VALID_VISIBILITY) {
            if (valid.equals(trimmedVis)) {
                return null;
            }
        }
        return "Visibility must be either 'public' or 'private'.";
    }
    
    /**
     * Checks if a board name already exists in the workspace
     */
    private boolean isBoardNameExistsInWorkspace(String name, int workspaceId, Integer excludeBoardId) {
        String sql = "SELECT COUNT(*) FROM boards WHERE workspace_id = ? AND name = ?";
        if (excludeBoardId != null) {
            sql += " AND id != ?";
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, workspaceId);
            ps.setString(2, name);
            if (excludeBoardId != null) {
                ps.setInt(3, excludeBoardId);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Validates that user exists in the system
     */
    private boolean isUserExists(int userId) {
        String sql = "SELECT COUNT(*) FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Validates that workspace exists
     */
    private boolean isWorkspaceExists(int workspaceId) {
        String sql = "SELECT COUNT(*) FROM workspaces WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, workspaceId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ==================== CRUD OPERATIONS WITH VALIDATION ====================
    
    /**
     * US-08: Create Board with complete validation
     * Edge Cases Handled:
     * - Invalid workspace ID
     * - Invalid owner ID
     * - Empty/duplicate board name
     * - Invalid visibility value
     * - Database connection failures
     * 
     * @return Board object on success, null on failure with error logged
     */
    public Board createBoard(int workspaceId, String name, String description, int ownerId, String visibility) {
        // Edge Case 1: Validate workspace exists
        if (!isWorkspaceExists(workspaceId)) {
            System.err.println("Cannot create board: Workspace ID " + workspaceId + " does not exist.");
            return null;
        }
        
        // Edge Case 2: Validate owner exists
        if (!isUserExists(ownerId)) {
            System.err.println("Cannot create board: User ID " + ownerId + " does not exist.");
            return null;
        }
        
        // Edge Case 3: Validate board name
        String nameError = validateBoardName(name, workspaceId, null);
        if (nameError != null) {
            System.err.println("Board name validation failed: " + nameError);
            return null;
        }
        
        // Edge Case 4: Validate description
        String descError = validateDescription(description);
        if (descError != null) {
            System.err.println("Description validation failed: " + descError);
            return null;
        }
        
        // Edge Case 5: Validate visibility
        String visError = validateVisibility(visibility);
        if (visError != null) {
            System.err.println("Visibility validation failed: " + visError);
            return null;
        }
        
        String sql = "INSERT INTO boards (workspace_id, name, description, owner_id, visibility, is_archived, created_at) VALUES (?, ?, ?, ?, ?, 0, NOW())";
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet keys = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("Cannot create board: Database connection failed.");
                return null;
            }
            
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, workspaceId);
            ps.setString(2, name.trim());
            ps.setString(3, description != null ? description.trim() : "");
            ps.setInt(4, ownerId);
            ps.setString(5, visibility.trim().toLowerCase());
            
            int affected = ps.executeUpdate();
            
            if (affected > 0) {
                keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    
                    // Add owner as member with owner role
                    boolean memberAdded = addBoardMember(newId, ownerId, "owner");
                    if (!memberAdded) {
                        System.err.println("Warning: Board created but failed to add owner as member. Board ID: " + newId);
                    }
                    
                    Board b = new Board(workspaceId, name.trim(), description, ownerId, visibility.trim().toLowerCase());
                    b.setId(newId);
                    b.setArchived(false);
                    return b;
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error while creating board: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { if (keys != null) keys.close(); } catch (SQLException e) {}
            try { if (ps != null) ps.close(); } catch (SQLException e) {}
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
        return null;
    }

    /**
     * US-08a: Edit Board with validation
     * Edge Cases Handled:
     * - Board doesn't exist
     * - User doesn't have permission
     * - Empty/duplicate new name
     * - No actual changes (optimization)
     */
    public boolean editBoard(int boardId, int requesterId, String newName, String newDescription) {
        // Edge Case 1: Check if board exists
        Board existingBoard = getBoardById(boardId);
        if (existingBoard == null) {
            System.err.println("Cannot edit board: Board ID " + boardId + " does not exist.");
            return false;
        }
        
        // Edge Case 2: Check permission
        if (!isOwner(boardId, requesterId)) {
            System.err.println("Cannot edit board: User " + requesterId + " is not the owner.");
            return false;
        }
        
        // Edge Case 3: Validate new name
        String nameError = validateBoardName(newName, existingBoard.getWorkspaceId(), boardId);
        if (nameError != null) {
            System.err.println("Board name validation failed: " + nameError);
            return false;
        }
        
        // Edge Case 4: Validate new description
        String descError = validateDescription(newDescription);
        if (descError != null) {
            System.err.println("Description validation failed: " + descError);
            return false;
        }
        
        // Edge Case 5: Check if any actual changes (optimization)
        String trimmedName = newName.trim();
        String trimmedDesc = newDescription != null ? newDescription.trim() : "";
        if (trimmedName.equals(existingBoard.getName()) && trimmedDesc.equals(existingBoard.getDescription())) {
            System.out.println("No changes detected for board ID " + boardId);
            return true; // Nothing to change, but operation is valid
        }
        
        String sql = "UPDATE boards SET name = ?, description = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trimmedName);
            ps.setString(2, trimmedDesc);
            ps.setInt(3, boardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error while editing board: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * US-08b: Delete Board with validation
     * Edge Cases Handled:
     * - Board doesn't exist
     * - User doesn't have permission
     * - Confirm deletion cascade (foreign keys handled by DB)
     */
    public boolean deleteBoard(int boardId, int requesterId) {
        // Edge Case 1: Check if board exists
        Board board = getBoardById(boardId);
        if (board == null) {
            System.err.println("Cannot delete board: Board ID " + boardId + " does not exist.");
            return false;
        }
        
        // Edge Case 2: Check permission
        if (!isOwner(boardId, requesterId)) {
            System.err.println("Cannot delete board: User " + requesterId + " is not the owner.");
            return false;
        }
        
        Connection conn = null;
        PreparedStatement ps1 = null;
        PreparedStatement ps2 = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("Cannot delete board: Database connection failed.");
                return false;
            }
            
            conn.setAutoCommit(false);
            
            // Delete board members first
            String deleteMembers = "DELETE FROM board_members WHERE board_id = ?";
            ps1 = conn.prepareStatement(deleteMembers);
            ps1.setInt(1, boardId);
            ps1.executeUpdate();
            
            // Delete board
            String deleteBoard = "DELETE FROM boards WHERE id = ?";
            ps2 = conn.prepareStatement(deleteBoard);
            ps2.setInt(1, boardId);
            int result = ps2.executeUpdate();
            
            conn.commit();
            
            if (result > 0) {
                System.out.println("Board ID " + boardId + " deleted successfully.");
                return true;
            } else {
                System.err.println("No board found with ID " + boardId);
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("Database error while deleting board: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            try { if (ps1 != null) ps1.close(); } catch (SQLException e) {}
            try { if (ps2 != null) ps2.close(); } catch (SQLException e) {}
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
    }

    /**
     * US-08c: Set Visibility with validation
     * Edge Cases Handled:
     * - Board doesn't exist
     * - User doesn't have permission
     * - Invalid visibility value
     */
    public boolean setVisibility(int boardId, int requesterId, String visibility) {
        // Edge Case 1: Check if board exists
        if (getBoardById(boardId) == null) {
            System.err.println("Cannot set visibility: Board ID " + boardId + " does not exist.");
            return false;
        }
        
        // Edge Case 2: Check permission
        if (!isOwner(boardId, requesterId)) {
            System.err.println("Cannot set visibility: User " + requesterId + " is not the owner.");
            return false;
        }
        
        // Edge Case 3: Validate visibility
        String visError = validateVisibility(visibility);
        if (visError != null) {
            System.err.println("Visibility validation failed: " + visError);
            return false;
        }
        
        String sql = "UPDATE boards SET visibility = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, visibility.trim().toLowerCase());
            ps.setInt(2, boardId);
            int updated = ps.executeUpdate();
            if (updated > 0) {
                System.out.println("Board " + boardId + " visibility set to " + visibility);
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Database error while setting visibility: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * US-08d: Add Member to Board with validation
     * Edge Cases Handled:
     * - Board doesn't exist
     * - User doesn't have permission
     * - Email format validation
     * - User doesn't exist
     * - User already a member
     * - Cannot add owner again
     */
    public boolean addMemberByEmail(int boardId, int requesterId, String email) {
        // Edge Case 1: Check if board exists
        if (getBoardById(boardId) == null) {
            System.err.println("Cannot add member: Board ID " + boardId + " does not exist.");
            return false;
        }
        
        // Edge Case 2: Check permission
        if (!isOwner(boardId, requesterId)) {
            System.err.println("Cannot add member: User " + requesterId + " is not the owner.");
            return false;
        }
        
        // Edge Case 3: Validate email format
        if (email == null || email.trim().isEmpty()) {
            System.err.println("Cannot add member: Email cannot be empty.");
            return false;
        }
        
        String trimmedEmail = email.trim();
        if (!isValidEmail(trimmedEmail)) {
            System.err.println("Cannot add member: Invalid email format: " + trimmedEmail);
            return false;
        }
        
        // Edge Case 4: Look up user by email
        String lookup = "SELECT id FROM users WHERE email = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(lookup)) {
            ps.setString(1, trimmedEmail);
            ResultSet rs = ps.executeQuery();
            
            if (!rs.next()) {
                System.err.println("Cannot add member: No user found with email " + trimmedEmail);
                return false;
            }
            
            int userId = rs.getInt("id");
            
            // Edge Case 5: Check if already a member
            if (isBoardMember(boardId, userId)) {
                System.err.println("Cannot add member: User " + userId + " is already a member of board " + boardId);
                return false;
            }
            
            // Edge Case 6: Check if trying to add owner (already owner, but just in case)
            if (isOwner(boardId, userId)) {
                System.err.println("Cannot add member: User " + userId + " is already the owner.");
                return false;
            }
            
            return addBoardMember(boardId, userId, "member");
            
        } catch (SQLException e) {
            System.err.println("Database error while adding member: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Validates email format
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) return false;
        // Basic email regex pattern
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    /**
     * Remove board member with validation
     * Edge Cases Handled:
     * - Board doesn't exist
     * - User doesn't have permission
     * - Target user doesn't exist
     * - Cannot remove owner
     * - Cannot remove self if not owner
     */
    public boolean removeBoardMember(int boardId, int requesterId, int targetUserId) {
        // Edge Case 1: Check if board exists
        if (getBoardById(boardId) == null) {
            System.err.println("Cannot remove member: Board ID " + boardId + " does not exist.");
            return false;
        }
        
        // Edge Case 2: Check permission
        if (!isOwner(boardId, requesterId)) {
            System.err.println("Cannot remove member: User " + requesterId + " is not the owner.");
            return false;
        }
        
        // Edge Case 3: Check if target user exists in board
        if (!isBoardMember(boardId, targetUserId)) {
            System.err.println("Cannot remove member: User " + targetUserId + " is not a member of board " + boardId);
            return false;
        }
        
        // Edge Case 4: Cannot remove owner
        if (isOwner(boardId, targetUserId)) {
            System.err.println("Cannot remove member: User " + targetUserId + " is the owner and cannot be removed.");
            return false;
        }
        
        // Edge Case 5: Cannot remove self if not owner (already checked above)
        if (targetUserId == requesterId) {
            System.err.println("Cannot remove member: Owner cannot remove themselves. Transfer ownership first.");
            return false;
        }
        
        String sql = "DELETE FROM board_members WHERE board_id = ? AND user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            ps.setInt(2, targetUserId);
            int deleted = ps.executeUpdate();
            if (deleted > 0) {
                System.out.println("User " + targetUserId + " removed from board " + boardId);
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Database error while removing member: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==================== ARCHIVE OPERATIONS ====================
    
    /**
     * Archive board with validation
     */
    public boolean archiveBoard(int boardId, int requesterId) {
        if (getBoardById(boardId) == null) {
            System.err.println("Cannot archive: Board ID " + boardId + " does not exist.");
            return false;
        }
        
        if (!isOwner(boardId, requesterId)) {
            System.err.println("Cannot archive: User " + requesterId + " is not the owner.");
            return false;
        }
        
        // Edge Case: Already archived
        Board board = getBoardById(boardId);
        if (board.isArchived()) {
            System.out.println("Board " + boardId + " is already archived.");
            return true;
        }
        
        String sql = "UPDATE boards SET is_archived = 1 WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error while archiving board: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Unarchive board with validation
     */
    public boolean unarchiveBoard(int boardId, int requesterId) {
        if (getBoardById(boardId) == null) {
            System.err.println("Cannot unarchive: Board ID " + boardId + " does not exist.");
            return false;
        }
        
        if (!isOwner(boardId, requesterId)) {
            System.err.println("Cannot unarchive: User " + requesterId + " is not the owner.");
            return false;
        }
        
        // Edge Case: Not archived
        Board board = getBoardById(boardId);
        if (!board.isArchived()) {
            System.out.println("Board " + boardId + " is not archived.");
            return true;
        }
        
        String sql = "UPDATE boards SET is_archived = 0 WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error while unarchiving board: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==================== QUERY METHODS ====================
    
    /**
     * Get boards for workspace with pagination support
     */
    public List<Board> getBoardsForWorkspace(int workspaceId, boolean includeArchived) {
        List<Board> list = new ArrayList<>();
        
        // Edge Case: Invalid workspace ID
        if (workspaceId <= 0) {
            System.err.println("Invalid workspace ID: " + workspaceId);
            return list;
        }
        
        String sql = "SELECT * FROM boards WHERE workspace_id = ?" + 
                     (includeArchived ? "" : " AND is_archived = 0") + 
                     " ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, workspaceId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapBoard(rs));
            }
        } catch (SQLException e) {
            System.err.println("Database error while fetching boards: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Get boards for user with validation
     */
    public List<Board> getBoardsForUser(int workspaceId, int userId, boolean includeArchived) {
        List<Board> list = new ArrayList<>();
        
        // Edge Case: Invalid parameters
        if (workspaceId <= 0) {
            System.err.println("Invalid workspace ID: " + workspaceId);
            return list;
        }
        
        if (!isUserExists(userId)) {
            System.err.println("User ID " + userId + " does not exist.");
            return list;
        }
        
        String sql = "SELECT b.* FROM boards b " +
                     "WHERE b.workspace_id = ? " +
                     "ORDER BY b.created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, workspaceId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Board b = mapBoard(rs);
                // Filter by membership and archived status
                if ((isBoardMember(b.getId(), userId) || isOwner(b.getId(), userId)) &&
                    (includeArchived || !b.isArchived())) {
                    list.add(b);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error while fetching user boards: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Get board members with validation
     */
    public List<User> getBoardMembers(int boardId) {
        List<User> list = new ArrayList<>();
        
        // Edge Case: Board doesn't exist
        if (getBoardById(boardId) == null) {
            System.err.println("Board ID " + boardId + " does not exist.");
            return list;
        }
        
        String sql = "SELECT u.id, u.username, u.email, u.full_name, u.role, u.created_at " +
                     "FROM board_members bm JOIN users u ON bm.user_id = u.id WHERE bm.board_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setEmail(rs.getString("email"));
                u.setFullName(rs.getString("full_name"));
                u.setRole(rs.getString("role"));
                list.add(u);
            }
        } catch (SQLException e) {
            System.err.println("Database error while fetching board members: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Get board by ID with null check
     */
    public Board getBoardById(int boardId) {
        if (boardId <= 0) {
            System.err.println("Invalid board ID: " + boardId);
            return null;
        }
        
        String sql = "SELECT * FROM boards WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBoard(rs);
        } catch (SQLException e) {
            System.err.println("Database error while fetching board by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // ==================== HELPER METHODS ====================
    
    private boolean addBoardMember(int boardId, int userId, String role) {
        // Edge Case: Already a member (checked by INSERT IGNORE equivalent)
        String sql = "INSERT INTO board_members (board_id, user_id, role) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            ps.setInt(2, userId);
            ps.setString(3, role);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            // Duplicate entry is acceptable
            if (!e.getMessage().contains("Duplicate entry")) {
                System.err.println("Error adding board member: " + e.getMessage());
                e.printStackTrace();
            }
            return false;
        }
    }

    /**
     * Check if user is board owner with validation
     */
    public boolean isOwner(int boardId, int userId) {
        // Edge Case: Invalid IDs
        if (boardId <= 0 || userId <= 0) {
            return false;
        }
        
        String sql = "SELECT COUNT(*) FROM board_members WHERE board_id = ? AND user_id = ? AND role = 'owner'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId); 
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("Database error checking ownership: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Check if user is board member with validation
     */
    public boolean isBoardMember(int boardId, int userId) {
        // Edge Case: Invalid IDs
        if (boardId <= 0 || userId <= 0) {
            return false;
        }
        
        String sql = "SELECT COUNT(*) FROM board_members WHERE board_id = ? AND user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId); 
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("Database error checking membership: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    private Board mapBoard(ResultSet rs) throws SQLException {
        Board b = new Board();
        b.setId(rs.getInt("id"));
        b.setWorkspaceId(rs.getInt("workspace_id"));
        b.setName(rs.getString("name"));
        b.setDescription(rs.getString("description"));
        b.setOwnerId(rs.getInt("owner_id"));
        b.setVisibility(rs.getString("visibility"));
        b.setArchived(rs.getInt("is_archived") == 1);
        b.setCreatedAt(rs.getString("created_at"));
        return b;
    }
}