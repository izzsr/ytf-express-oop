package model;

/*
 * YTFItem is an ABSTRACT CLASS (parent blueprint).
 * Ch. 14: You cannot create a plain YTFItem directly; child classes must extend it.
 */
public abstract class YTFItem {

    // ENCAPSULATION (Ch. 8 & 9): 'private' hides data safely inside the class.
    private String itemId;
    private String itemName;
    private double unitPrice;
    private int stockQty;

    // Parameterized Constructor
    public YTFItem(String itemId, String itemName, double unitPrice, int stockQty) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.unitPrice = unitPrice;
        this.stockQty = stockQty;
    }

    // Checks if stock is still available
    public boolean isAvailable() {
        return stockQty > 0;
    }

    // Reduces stock and throws an exception if requested qty is too high (Ch.
    // 16-17)
    public void reduceStock(int qty) throws IllegalArgumentException {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be more than 0.");
        }
        if (qty > stockQty) {
            throw new IllegalArgumentException("Not enough stock for " + itemName);
        }
        this.stockQty = this.stockQty - qty;
    }

    // ABSTRACT METHODS (Ch. 14): Child classes MUST override all 3 methods below.
    public abstract double calculateItemPrice();

    public abstract int getCookingTimeSec();

    public abstract String getCategory();

    // Getters and Setters
    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getStockQty() {
        return stockQty;
    }

    public void setStockQty(int stockQty) {
        this.stockQty = stockQty;
    }

    // Default text representation (child classes can reuse this with
    // super.toString())
    @Override
    public String toString() {
        return itemName + String.format(" (RM %.2f)", calculateItemPrice());
    }
}