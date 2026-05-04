package models;

import java.util.ArrayList;
import java.util.List;

public class Card {
    private int id;
    private int listId;
    private String title;
    private String description;
    private int position;
    private String dueDate;        // stored as "YYYY-MM-DD"
    private String priority;       // low | medium | high | critical
    private String labels;         // comma-separated
    private boolean archived;
    private int createdBy;
    private String createdAt;

    // Transient — populated by DAO joins
    private List<String> assignedUsernames = new ArrayList<>();
    private List<ChecklistItem> checklist  = new ArrayList<>();

    public Card() {}

    public Card(int listId, String title, String description, int position, int createdBy) {
        this.listId      = listId;
        this.title       = title;
        this.description = description;
        this.position    = position;
        this.priority    = "medium";
        this.createdBy   = createdBy;
    }

    public int    getId()                                    { return id; }
    public void   setId(int id)                              { this.id = id; }

    public int    getListId()                                { return listId; }
    public void   setListId(int lid)                         { this.listId = lid; }

    public String getTitle()                                 { return title; }
    public void   setTitle(String title)                     { this.title = title; }

    public String getDescription()                           { return description; }
    public void   setDescription(String d)                   { this.description = d; }

    public int    getPosition()                              { return position; }
    public void   setPosition(int pos)                       { this.position = pos; }

    public String getDueDate()                               { return dueDate; }
    public void   setDueDate(String dueDate)                 { this.dueDate = dueDate; }

    public String getPriority()                              { return priority; }
    public void   setPriority(String priority)               { this.priority = priority; }

    public String getLabels()                                { return labels; }
    public void   setLabels(String labels)                   { this.labels = labels; }

    public boolean isArchived()                              { return archived; }
    public void   setArchived(boolean a)                     { this.archived = a; }

    public int    getCreatedBy()                             { return createdBy; }
    public void   setCreatedBy(int cb)                       { this.createdBy = cb; }

    public String getCreatedAt()                             { return createdAt; }
    public void   setCreatedAt(String ca)                    { this.createdAt = ca; }

    public List<String>        getAssignedUsernames()        { return assignedUsernames; }
    public void setAssignedUsernames(List<String> u)         { this.assignedUsernames = u; }

    public List<ChecklistItem> getChecklist()                { return checklist; }
    public void setChecklist(List<ChecklistItem> cl)         { this.checklist = cl; }

    @Override public String toString()                       { return title; }
}
