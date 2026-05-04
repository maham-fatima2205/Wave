package dao;

import models.DatabaseConnection;
import models.Workspace;
import models.WorkspaceMember;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkspaceDAO {

    // ── US-05: Create Workspace ───────────────────────────────────────────────
    public Workspace createWorkspace(String name, int ownerId) {
        String query = "INSERT INTO workspaces (name, owner_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setInt(2, ownerId);
            if (ps.executeUpdate() > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    addMemberDirect(newId, ownerId, "owner");
                    Workspace ws = new Workspace(name, ownerId);
                    ws.setId(newId);
                    return ws;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── US-05a: Rename Workspace ──────────────────────────────────────────────
    public boolean renameWorkspace(int workspaceId, int requesterId, String newName) {
        if (!isOwner(workspaceId, requesterId)) return false;
        String query = "UPDATE workspaces SET name = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, newName);
            ps.setInt(2, workspaceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-05b: Delete Workspace ──────────────────────────────────────────────
    public boolean deleteWorkspace(int workspaceId, int requesterId) {
        if (!isOwner(workspaceId, requesterId)) return false;
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM workspace_members WHERE workspace_id = ?")) {
                    ps.setInt(1, workspaceId); ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM workspaces WHERE id = ?")) {
                    ps.setInt(1, workspaceId); ps.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback(); e.printStackTrace();
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-06: Invite Member (creates pending record) ─────────────────────────
    public boolean inviteMember(int workspaceId, int adminId, String inviteeEmail) {
        if (!isAdmin(workspaceId, adminId)) return false;
        String lookup = "SELECT id FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(lookup)) {
            ps.setString(1, inviteeEmail);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int inviteeId = rs.getInt("id");
                if (isMember(workspaceId, inviteeId)) return false;
                String insert = "INSERT INTO workspace_members (workspace_id, user_id, role, status) VALUES (?, ?, 'member', 'pending')";
                try (PreparedStatement ps2 = conn.prepareStatement(insert)) {
                    ps2.setInt(1, workspaceId);
                    ps2.setInt(2, inviteeId);
                    return ps2.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-06a: Accept Invitation ─────────────────────────────────────────────
    public boolean acceptInvitation(int workspaceId, int userId) {
        String query = "UPDATE workspace_members SET status = 'active' WHERE workspace_id = ? AND user_id = ? AND status = 'pending'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, workspaceId); ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-06a: Decline Invitation ────────────────────────────────────────────
    public boolean declineInvitation(int workspaceId, int userId) {
        String query = "DELETE FROM workspace_members WHERE workspace_id = ? AND user_id = ? AND status = 'pending'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, workspaceId); ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-06b: Remove Member ─────────────────────────────────────────────────
    public boolean removeMember(int workspaceId, int adminId, int targetUserId) {
        if (!isAdmin(workspaceId, adminId)) return false;
        if (isOwner(workspaceId, targetUserId)) return false;
        String query = "DELETE FROM workspace_members WHERE workspace_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, workspaceId); ps.setInt(2, targetUserId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── US-07: Assign Role ────────────────────────────────────────────────────
    public boolean assignRole(int workspaceId, int adminId, int targetUserId, String newRole) {
        if (!isAdmin(workspaceId, adminId)) return false;
        if (isOwner(workspaceId, targetUserId)) return false;
        if (!newRole.equals("admin") && !newRole.equals("member")) return false;
        String query = "UPDATE workspace_members SET role = ? WHERE workspace_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, newRole); ps.setInt(2, workspaceId); ps.setInt(3, targetUserId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ── Queries ───────────────────────────────────────────────────────────────
    public List<Workspace> getWorkspacesForUser(int userId) {
        List<Workspace> list = new ArrayList<>();
        String query = "SELECT w.* FROM workspaces w JOIN workspace_members wm ON w.id = wm.workspace_id WHERE wm.user_id = ? AND wm.status = 'active'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Workspace ws = new Workspace();
                ws.setId(rs.getInt("id"));
                ws.setName(rs.getString("name"));
                ws.setOwnerId(rs.getInt("owner_id"));
                ws.setCreatedAt(rs.getString("created_at"));
                list.add(ws);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<WorkspaceMember> getMembersOfWorkspace(int workspaceId) {
        List<WorkspaceMember> list = new ArrayList<>();
        String query = "SELECT wm.*, u.username, u.email, u.full_name FROM workspace_members wm JOIN users u ON wm.user_id = u.id WHERE wm.workspace_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, workspaceId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                WorkspaceMember m = new WorkspaceMember();
                m.setId(rs.getInt("id"));
                m.setWorkspaceId(workspaceId);
                m.setUserId(rs.getInt("user_id"));
                m.setRole(rs.getString("role"));
                m.setStatus(rs.getString("status"));
                m.setJoinedAt(rs.getString("joined_at"));
                m.setUsername(rs.getString("username"));
                m.setEmail(rs.getString("email"));
                m.setFullName(rs.getString("full_name"));
                list.add(m);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Workspace> getPendingInvitations(int userId) {
        List<Workspace> list = new ArrayList<>();
        String query = "SELECT w.* FROM workspaces w JOIN workspace_members wm ON w.id = wm.workspace_id WHERE wm.user_id = ? AND wm.status = 'pending'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Workspace ws = new Workspace();
                ws.setId(rs.getInt("id")); ws.setName(rs.getString("name")); ws.setOwnerId(rs.getInt("owner_id"));
                list.add(ws);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private boolean addMemberDirect(int workspaceId, int userId, String role) {
        String query = "INSERT INTO workspace_members (workspace_id, user_id, role, status) VALUES (?, ?, ?, 'active')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, workspaceId); ps.setInt(2, userId); ps.setString(3, role);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean isOwner(int workspaceId, int userId) {
        return hasRole(workspaceId, userId, "owner");
    }

    public boolean isAdmin(int workspaceId, int userId) {
        return hasRole(workspaceId, userId, "owner") || hasRole(workspaceId, userId, "admin");
    }

    public boolean isMember(int workspaceId, int userId) {
        String query = "SELECT COUNT(*) FROM workspace_members WHERE workspace_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, workspaceId); ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private boolean hasRole(int workspaceId, int userId, String role) {
        String query = "SELECT COUNT(*) FROM workspace_members WHERE workspace_id = ? AND user_id = ? AND role = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, workspaceId); ps.setInt(2, userId); ps.setString(3, role);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}