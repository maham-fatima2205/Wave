package models;

public class ChecklistItem {
    private int id;
    private int cardId;
    private String description;
    private boolean complete;
    private int position;
    private String createdAt;

    public ChecklistItem() {}

    public ChecklistItem(int cardId, String description, int position) {
        this.cardId      = cardId;
        this.description = description;
        this.position    = position;
    }

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }

    public int    getCardId()                { return cardId; }
    public void   setCardId(int cid)         { this.cardId = cid; }

    public String getDescription()           { return description; }
    public void   setDescription(String d)   { this.description = d; }

    public boolean isComplete()              { return complete; }
    public void   setComplete(boolean c)     { this.complete = c; }

    public int    getPosition()              { return position; }
    public void   setPosition(int pos)       { this.position = pos; }

    public String getCreatedAt()             { return createdAt; }
    public void   setCreatedAt(String ca)    { this.createdAt = ca; }

    @Override public String toString()       { return description; }
}
