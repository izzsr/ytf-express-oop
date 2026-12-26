package model;

// INHERITANCE (Ch. 12): FishBallItem is-a YTFItem.
public class FishBallItem extends YTFItem {

    private String textureType;
    private boolean isJumbo;

    public FishBallItem(String itemId, String itemName, double unitPrice, int stockQty,
            String textureType, boolean isJumbo) {
        super(itemId, itemName, unitPrice, stockQty);
        this.textureType = textureType;
        this.isJumbo = isJumbo;
    }

    // Jumbo fish balls add RM 0.50
    @Override
    public double calculateItemPrice() {
        if (isJumbo) {
            return getUnitPrice() + 0.50;
        } else {
            return getUnitPrice();
        }
    }

    @Override
    public int getCookingTimeSec() {
        if (isJumbo) {
            return 120;
        } else {
            return 80;
        }
    }

    @Override
    public String getCategory() {
        return "FishBall";
    }

    @Override
    public String toString() {
        return super.toString() + " [" + getCategory() + "]";
    }

    public String getTextureType() {
        return textureType;
    }

    public boolean isJumbo() {
        return isJumbo;
    }
}