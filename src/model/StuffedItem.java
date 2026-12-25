package model;

// INHERITANCE: StuffedItem is a child class of YTFItem (e.g., Stuffed Tauhu Pok, Brinjal).
public class StuffedItem extends YTFItem {

    private String fillingType; // e.g., "Fish Paste" or "Minced Meat"
    private boolean isFried; // true if pre-fried, false if fresh

    public StuffedItem(String itemId, String itemName, double unitPrice, int stockQty,
            String fillingType, boolean isFried) {
        super(itemId, itemName, unitPrice, stockQty);
        this.fillingType = fillingType;
        this.isFried = isFried;
    }

    // POLYMORPHISM: Fried stuffed items cost RM 0.30 extra.
    @Override
    public double calculateItemPrice() {
        return isFried ? getUnitPrice() + 0.30 : getUnitPrice();
    }

    // POLYMORPHISM: Fresh stuffed items need 150 sec to cook the raw fish paste
    // inside!
    // Pre-fried ones only need 90 sec to heat up.
    @Override
    public int getCookingTimeSec() {
        return isFried ? 90 : 150;
    }

    @Override
    public String getCategory() {
        return "Stuffed";
    }

    public String getFillingType() {
        return fillingType;
    }

    public boolean isFried() {
        return isFried;
    }
}