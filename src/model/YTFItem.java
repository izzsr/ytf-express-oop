package model;

/*
 * YTFItem is an ABSTRACT CLASS (a parent blueprint).
 * "Abstract" means you cannot create a plain YTFItem directly.
 * Instead, specific food types (StuffedItem, FishBallItem, VegetableItem, NoodleBase)
 * will INHERIT from this class.
 */
public abstract class YTFItem {

    // ENCAPSULATION: Variables are set to 'private' so other classes cannot
    // accidentally change them directly. They must use getters/setters below.
    private String itemId;
    private String itemName;
    private double unitPrice;
    private int stockQty;

    // CONSTRUCTOR: Runs automatically when a new food item is created.
    // It sets the starting ID, name, price, and stock quantity.
    public YTFItem(String itemId, String itemName, double unitPrice, int stockQty) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.stockQty = stockQty;
    }

    // Checks if this food item still has stock left (more than 0).
    public boolean isAvailable() {
        return stockQty > 0;
    }

    // Reduces the stock when a customer picks this item.
    // If customer asks for more than what is in stock, it throws an error (Exception).
    public void reduceStock(int qty) throws IllegalArgumentException {
        if (qty > stockQty) {
            throw new IllegalArgumentException("Not enough stock for " + itemName);
        }
        this.stockQty -= qty; // Subtract qty from stockQty
    }

    // ABSTRACT METHODS: No code inside {} here!
    // This forces every child class (Stuffed, FishBall, etc.) to write its OWN
    // formula for calculating price, cooking time, and category name.
    // (This enables POLYMORPHISM).
    public abstract double calculateItemPrice();

    public abstract int getCookingTimeSec();

    public abstract String getCategory();

    // GETTERS & SETTERS: Safe methods to read or update the private variables.
    public String getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public double getUnitPrice() { return unitPrice; }
    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }

    // Controls how this item looks if printed as text.
    @Override
    public String toString() {
        return itemName + String.format(" (RM %.2f)", calculateItemPrice());
    }
}