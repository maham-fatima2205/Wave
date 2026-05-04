package models;

public class Attachment {
    private int id;
    private int cardId;
    private int userId;
    private String fileName;
    private String filePath;
    private long fileSize;
    private String uploadedAt;

    // Transient
    private String username;

    public Attachment() {}

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }

    public int    getCardId()                { return cardId; }
    public void   setCardId(int cid)         { this.cardId = cid; }

    public int    getUserId()                { return userId; }
    public void   setUserId(int uid)         { this.userId = uid; }

    public String getFileName()              { return fileName; }
    public void   setFileName(String fn)     { this.fileName = fn; }

    public String getFilePath()              { return filePath; }
    public void   setFilePath(String fp)     { this.filePath = fp; }

    public long   getFileSize()              { return fileSize; }
    public void   setFileSize(long fs)       { this.fileSize = fs; }

    public String getUploadedAt()            { return uploadedAt; }
    public void   setUploadedAt(String ua)   { this.uploadedAt = ua; }

    public String getUsername()              { return username; }
    public void   setUsername(String u)      { this.username = u; }

    /** Human-readable file size, e.g. "1.2 MB" */
    public String getFormattedSize() {
        if (fileSize < 1024)            return fileSize + " B";
        if (fileSize < 1024 * 1024)     return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.1f GB", fileSize / (1024.0 * 1024 * 1024));
    }
}
