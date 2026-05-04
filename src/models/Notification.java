package models;

public class Notification {
    private int id;
    private int userId;
    private String message;
    private boolean read;
    private String createdAt;

    public Notification() {}

    public int    getId()                 { return id; }
    public void   setId(int id)           { this.id = id; }

    public int    getUserId()             { return userId; }
    public void   setUserId(int uid)      { this.userId = uid; }

    public String getMessage()            { return message; }
    public void   setMessage(String m)    { this.message = m; }

    public boolean isRead()               { return read; }
    public void   setRead(boolean r)      { this.read = r; }

    public String getCreatedAt()          { return createdAt; }
    public void   setCreatedAt(String ca) { this.createdAt = ca; }
}
