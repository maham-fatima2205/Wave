package models;

public class TaskList {
    private int id;
    private int boardId;
    private String name;
    private int position;
    private boolean archived;
    private String createdAt;

    public TaskList() {}

    public TaskList(int boardId, String name, int position) {
        this.boardId  = boardId;
        this.name     = name;
        this.position = position;
    }

    public int    getId()                 { return id; }
    public void   setId(int id)           { this.id = id; }

    public int    getBoardId()            { return boardId; }
    public void   setBoardId(int bid)     { this.boardId = bid; }

    public String getName()               { return name; }
    public void   setName(String name)    { this.name = name; }

    public int    getPosition()           { return position; }
    public void   setPosition(int pos)    { this.position = pos; }

    public boolean isArchived()           { return archived; }
    public void   setArchived(boolean a)  { this.archived = a; }

    public String getCreatedAt()          { return createdAt; }
    public void   setCreatedAt(String ca) { this.createdAt = ca; }

    @Override public String toString()    { return name; }
}
