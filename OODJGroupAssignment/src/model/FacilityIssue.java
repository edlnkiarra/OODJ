package model;

public class FacilityIssue {
    private String issueId;
    private String id; // ID Instructor
    private String locationOrItem;
    private String description;
    private String status;
    private String reportedDate; // Format: yyyy-MM-dd

    public FacilityIssue(String issueId, String id, String locationOrItem,
                         String description, String status, String reportedDate) {
        this.issueId = issueId;
        this.id = id;
        this.locationOrItem = locationOrItem;
        this.description = description;
        this.status = status;
        this.reportedDate = reportedDate;
    }

    public String getIssueId() { return issueId; }
    public void setIssueId(String issueId) { this.issueId = issueId; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLocationOrItem() { return locationOrItem; }
    public void setLocationOrItem(String locationOrItem) { this.locationOrItem = locationOrItem; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReportedDate() { return reportedDate; }
    public void setReportedDate(String reportedDate) { this.reportedDate = reportedDate; }

    public String toFileString() {
        return issueId + "|" + id + "|" + locationOrItem + "|" + description + "|" + status + "|" + reportedDate;
    }
}
