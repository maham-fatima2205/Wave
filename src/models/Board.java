package models;

public class Board {
    private int id;
    private int workspaceId;
    private String name;
    private String description;
    private int ownerId;
    private String visibility;   // "public" | "private"
    private boolean archived;
    private String createdAt;

    public Board() {}

    public Board(int workspaceId, String name, String description, int ownerId, String visibility) {
        this.workspaceId = workspaceId;
        this.name        = name;
        this.description = description;
        this.ownerId     = ownerId;
        this.visibility  = visibility;
        this.archived    = false;
    }

    public int    getId()                      { return id; }
    public void   setId(int id)                { this.id = id; }

    public int    getWorkspaceId()             { return workspaceId; }
    public void   setWorkspaceId(int wid)      { this.workspaceId = wid; }

    public String getName()                    { return name; }
    public void   setName(String name)         { this.name = name; }

    public String getDescription()             { return description; }
    public void   setDescription(String d)     { this.description = d; }

    public int    getOwnerId()                 { return ownerId; }
    public void   setOwnerId(int oid)          { this.ownerId = oid; }

    public String getVisibility()              { return visibility; }
    public void   setVisibility(String v)      { this.visibility = v; }

    public boolean isArchived()                { return archived; }
    public void   setArchived(boolean a)       { this.archived = a; }

    public String getCreatedAt()               { return createdAt; }
    public void   setCreatedAt(String ca)      { this.createdAt = ca; }

    @Override public String toString()         { return name; }
}
