package models;

public class ActivityLog {
    private int id;
    private int boardId;
    private int userId;
    private String action;
    private String createdAt;

    // Transient
    private String username;
    private String fullName;

    public ActivityLog() {}

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }

    public int    getBoardId()               { return boardId; }
    public void   setBoardId(int bid)        { this.boardId = bid; }

    public int    getUserId()                { return userId; }
    public void   setUserId(int uid)         { this.userId = uid; }

    public String getAction()                { return action; }
    public void   setAction(String a)        { this.action = a; }

    public String getCreatedAt()             { return createdAt; }
    public void   setCreatedAt(String ca)    { this.createdAt = ca; }

    public String getUsername()              { return username; }
    public void   setUsername(String u)      { this.username = u; }

    public String getFullName()              { return fullName; }
    public void   setFullName(String fn)     { this.fullName = fn; }
}
