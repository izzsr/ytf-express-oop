package model;

// INHERITANCE: 'extends YTFItem' means NoodleBase is a child of YTFItem.
// It automatically gets itemId, itemName, unitPrice, and stockQty from YTFItem.
public class NoodleBase extends YTFItem {

    // Extra variables that ONLY noodles have
    private String noodleType;
    private boolean isExtraPortion;

    // Constructor
    public NoodleBase(String itemId, String itemName, double unitPrice, int stockQty,
            String noodleType, boolean isExtraPortion) {
        // 'super(...)' sends the first 4 values up to the parent (YTFItem) constructor
        super(itemId, itemName, unitPrice, stockQty);
        this.noodleType = noodleType;
        this.isExtraPortion = isExtraPortion;
    }

    // POLYMORPHISM (@Override): Noodles have their own price rule.
    // If it is an extra portion, add RM 1.00 to the normal price.
    @Override
    public double calculateItemPrice() {
        if (isExtraPortion) {
            return getUnitPrice() + 1.00;
        } else {
            return getUnitPrice();
        }
    }

    // POLYMORPHISM: Noodles take 110 seconds to cook if extra portion, otherwise 80
    // seconds.
    @Override
    public int getCookingTimeSec() {
        return isExtraPortion ? 110 : 80;
    }

    @Override
    public String getCategory() {
        return "Noodle";
    }

    // Getters for noodle-specific variables
    public String getNoodleType() {
        return noodleType;
    }

    public boolean isExtraPortion() {
        return isExtraPortion;
    }
}