package models;

public class Comment {
    private int id;
    private int cardId;
    private int userId;
    private String content;
    private String createdAt;

    // Transient
    private String username;
    private String fullName;

    public Comment() {}

    public Comment(int cardId, int userId, String content) {
        this.cardId  = cardId;
        this.userId  = userId;
        this.content = content;
    }

    public int    getId()               { return id; }
    public void   setId(int id)         { this.id = id; }

    public int    getCardId()           { return cardId; }
    public void   setCardId(int cid)    { this.cardId = cid; }

    public int    getUserId()           { return userId; }
    public void   setUserId(int uid)    { this.userId = uid; }

    public String getContent()          { return content; }
    public void   setContent(String c)  { this.content = c; }

    public String getCreatedAt()        { return createdAt; }
    public void   setCreatedAt(String ca){ this.createdAt = ca; }

    public String getUsername()         { return username; }
    public void   setUsername(String u) { this.username = u; }

    public String getFullName()         { return fullName; }
    public void   setFullName(String fn){ this.fullName = fn; }
}
