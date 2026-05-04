package models;

public class WorkspaceMember {
    private int id;
    private int workspaceId;
    private int userId;
    private String role; // "owner", "admin", "member"
    private String status; // "pending", "active"
    private String joinedAt;

    // Associated user info (for display)
    private String username;
    private String email;
    private String fullName;

    public WorkspaceMember() {}

    public WorkspaceMember(int workspaceId, int userId, String role) {
        this.workspaceId = workspaceId;
        this.userId = userId;
        this.role = role;
        this.status = "active";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getWorkspaceId() { return workspaceId; }
    public void setWorkspaceId(int workspaceId) { this.workspaceId = workspaceId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getJoinedAt() { return joinedAt; }
    public void setJoinedAt(String joinedAt) { this.joinedAt = joinedAt; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
}
