package model;

// INHERITANCE (Ch. 12): StuffedItem is-a YTFItem.
public class StuffedItem extends YTFItem {

    private String fillingType;
    private boolean isFried;

    public StuffedItem(String itemId, String itemName, double unitPrice, int stockQty,
            String fillingType, boolean isFried) {
        super(itemId, itemName, unitPrice, stockQty);
        this.fillingType = fillingType;
        this.isFried = isFried;
    }

    // Fried stuffed items add RM 0.30
    @Override
    public double calculateItemPrice() {
        if (isFried) {
            return getUnitPrice() + 0.30;
        } else {
            return getUnitPrice();
        }
    }

    // Fresh stuffed paste takes longer to boil (150s) than pre-fried (90s)
    @Override
    public int getCookingTimeSec() {
        if (isFried) {
            return 90;
        } else {
            return 150;
        }
    }

    @Override
    public String getCategory() {
        return "Stuffed";
    }

    @Override
    public String toString() {
        return super.toString() + " [" + getCategory() + "]";
    }

    public String getFillingType() {
        return fillingType;
    }

    public boolean isFried() {
        return isFried;
    }
}