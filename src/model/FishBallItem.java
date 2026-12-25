package model;

// INHERITANCE: FishBallItem is a child class of YTFItem.
public class FishBallItem extends YTFItem {

    private String textureType; // e.g., "Bouncy", "Soft", "Chewy"
    private boolean isJumbo; // true if it's a big/jumbo ball

    public FishBallItem(String itemId, String itemName, double unitPrice, int stockQty,
            String textureType, boolean isJumbo) {
        super(itemId, itemName, unitPrice, stockQty);
        this.textureType = textureType;
        this.isJumbo = isJumbo;
    }

    // POLYMORPHISM: Jumbo balls cost RM 0.50 extra.
    @Override
    public double calculateItemPrice() {
        return isJumbo ? getUnitPrice() + 0.50 : getUnitPrice();
    }

    // POLYMORPHISM: Jumbo balls take 120 sec to cook through; normal ones take 80
    // sec.
    @Override
    public int getCookingTimeSec() {
        return isJumbo ? 120 : 80;
    }

    @Override
    public String getCategory() {
        return "FishBall";
    }

    public String getTextureType() {
        return textureType;
    }

    public boolean isJumbo() {
        return isJumbo;
    }
}