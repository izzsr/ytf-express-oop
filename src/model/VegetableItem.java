package model;

// INHERITANCE (Ch. 12): VegetableItem is-a YTFItem.
public class VegetableItem extends YTFItem {

    private boolean isLeafy;
    private boolean isFreshCut;

    public VegetableItem(String itemId, String itemName, double unitPrice, int stockQty,
            boolean isLeafy, boolean isFreshCut) {
        super(itemId, itemName, unitPrice, stockQty);
        this.isLeafy = isLeafy;
        this.isFreshCut = isFreshCut;
    }

    @Override
    public double calculateItemPrice() {
        return getUnitPrice();
    }

    // Leafy veggies cook faster (45s) than hard veggies like corn/radish (90s)
    @Override
    public int getCookingTimeSec() {
        if (isLeafy) {
            return 45;
        } else {
            return 90;
        }
    }

    @Override
    public String getCategory() {
        return "Vegetable";
    }

    @Override
    public String toString() {
        return super.toString() + " [" + getCategory() + "]";
    }

    public boolean isLeafy() {
        return isLeafy;
    }

    public boolean isFreshCut() {
        return isFreshCut;
    }
}