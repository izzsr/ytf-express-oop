package model;

// INHERITANCE: VegetableItem is a child class of YTFItem.
public class VegetableItem extends YTFItem {

    // Extra variables specific to vegetables
    private boolean isLeafy; // e.g., Kangkung = true, Corn = false
    private boolean isFreshCut;

    public VegetableItem(String itemId, String itemName, double unitPrice, int stockQty,
            boolean isLeafy, boolean isFreshCut) {
        super(itemId, itemName, unitPrice, stockQty); // Pass common info to parent
        this.isLeafy = isLeafy;
        this.isFreshCut = isFreshCut;
    }

    // POLYMORPHISM: Vegetables just use the normal unit price.
    @Override
    public double calculateItemPrice() {
        return getUnitPrice();
    }

    // POLYMORPHISM: Leafy veggies cook fast (45 sec), hard veggies like corn take
    // longer (90 sec).
    @Override
    public int getCookingTimeSec() {
        return isLeafy ? 45 : 90;
    }

    @Override
    public String getCategory() {
        return "Vegetable";
    }

    public boolean isLeafy() {
        return isLeafy;
    }

    public boolean isFreshCut() {
        return isFreshCut;
    }
}