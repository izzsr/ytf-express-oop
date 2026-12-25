package model;

// INHERITANCE (Ch. 12): NoodleBase is-a YTFItem.
public class NoodleBase extends YTFItem {

    private String noodleType;
    private boolean isExtraPortion;

    public NoodleBase(String itemId, String itemName, double unitPrice, int stockQty,
            String noodleType, boolean isExtraPortion) {
        super(itemId, itemName, unitPrice, stockQty); // Call parent constructor (Ch. 12)
        this.noodleType = noodleType;
        this.isExtraPortion = isExtraPortion;
    }

    // METHOD OVERRIDING (Ch. 13): Extra portion costs RM 1.00 more.
    @Override
    public double calculateItemPrice() {
        if (isExtraPortion) {
            return getUnitPrice() + 1.00;
        } else {
            return getUnitPrice();
        }
    }

    @Override
    public int getCookingTimeSec() {
        if (isExtraPortion) {
            return 110;
        } else {
            return 80;
        }
    }

    @Override
    public String getCategory() {
        return "Noodle";
    }

    @Override
    public String toString() {
        return super.toString() + " [" + getCategory() + "]";
    }

    public String getNoodleType() {
        return noodleType;
    }

    public boolean isExtraPortion() {
        return isExtraPortion;
    }
}