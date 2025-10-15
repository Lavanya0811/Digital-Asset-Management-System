package dam;
import java.util.Date;
import java.util.List;

public class Asset {
    private String name;
    private String type;
    private List<String> tags;
    private String filePath;
    private Date uploadDate;

    public Asset(String name, String type, List<String> tags, String filePath, Date uploadDate) {
        this.name = name;
        this.type = type;
        this.tags = tags;
        this.filePath = filePath;
        this.uploadDate = uploadDate;
    }

    public String getName() { return name; }
    public String getType() { return type; }
    public List<String> getTags() { return tags; }
    public String getFilePath() { return filePath; }
    public Date getUploadDate() { return uploadDate; }

    public void setName(String name) { this.name = name; }
    public void setTags(List<String> tags) { this.tags = tags; }
}
