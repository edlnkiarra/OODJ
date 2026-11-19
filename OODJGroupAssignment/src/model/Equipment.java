package model;

public class Equipment {
    private String equipmentId;
    private String name;
    private String category;
    private int stockQuantity;
    private String condition;

    public Equipment(String equipmentId, String name, String category, int stockQuantity, String condition) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.condition = condition;
    }

    public String getEquipmentId() { return equipmentId; }
    public void setEquipmentId(String equipmentId) { this.equipmentId = equipmentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String toFileString() {
        return equipmentId + "|" + name + "|" + category + "|" + stockQuantity + "|" + condition;
    }
}
