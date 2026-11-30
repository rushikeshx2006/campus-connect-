package model;

/**
 * Model class representing a reported Lost or Found Item in CampusConnect.
 */
public class Item {

    private int itemId;
    private String itemType;       // 'Lost' or 'Found'
    private String itemName;
    private String category;       // 'Electronics', 'Documents & IDs', etc.
    private String description;
    private String location;
    private String itemDate;       // YYYY-MM-DD
    private String reportedBy;
    private String status;         // 'Lost', 'Found', 'Returned', 'Resolved'
    private int userId;
    private String createdAt;

    // Default Constructor
    public Item() {
    }

    // Constructor for Reporting (without ID)
    public Item(String itemType, String itemName, String category, String description, 
                String location, String itemDate, String reportedBy, String status, int userId) {
        this.itemType = itemType;
        this.itemName = itemName;
        this.category = category;
        this.description = description;
        this.location = location;
        this.itemDate = itemDate;
        this.reportedBy = reportedBy;
        this.status = status;
        this.userId = userId;
    }

    // Full Parameterized Constructor
    public Item(int itemId, String itemType, String itemName, String category, String description, 
                String location, String itemDate, String reportedBy, String status, int userId, String createdAt) {
        this.itemId = itemId;
        this.itemType = itemType;
        this.itemName = itemName;
        this.category = category;
        this.description = description;
        this.location = location;
        this.itemDate = itemDate;
        this.reportedBy = reportedBy;
        this.status = status;
        this.userId = userId;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getItemDate() {
        return itemDate;
    }

    public void setItemDate(String itemDate) {
        this.itemDate = itemDate;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Item{" +
                "itemId=" + itemId +
                ", itemType='" + itemType + '\'' +
                ", itemName='" + itemName + '\'' +
                ", category='" + category + '\'' +
                ", location='" + location + '\'' +
                ", itemDate='" + itemDate + '\'' +
                ", reportedBy='" + reportedBy + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
