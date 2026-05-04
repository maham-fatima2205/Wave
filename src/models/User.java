package models;

public class User {
    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private String fullName;
    private String role;
    private String createdAt;

    public User() {}

    public User(String username, String email, String passwordHash, String fullName) {
        this.username     = username;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.fullName     = fullName;
        this.role         = "member";
    }

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public String getUsername()             { return username; }
    public void setUsername(String u)       { this.username = u; }

    public String getEmail()                { return email; }
    public void setEmail(String e)          { this.email = e; }

    public String getPasswordHash()         { return passwordHash; }
    public void setPasswordHash(String ph)  { this.passwordHash = ph; }

    public String getFullName()             { return fullName; }
    public void setFullName(String fn)      { this.fullName = fn; }

    public String getRole()                 { return role; }
    public void setRole(String role)        { this.role = role; }

    public String getCreatedAt()            { return createdAt; }
    public void setCreatedAt(String ca)     { this.createdAt = ca; }
}
