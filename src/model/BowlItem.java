package model;

/*
 * BowlItem represents ONE item row inside a customer's bowl.
 * ASSOCIATION (Ch. 5 & 7): BowlItem holds a YTFItem reference.
 */
public class BowlItem {
    private YTFItem item;
    private int quantity;

    public BowlItem(YTFItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    // Polymorphism: calls calculateItemPrice() of the actual subclass
    public double getSubTotal() {
        return item.calculateItemPrice() * quantity;
    }

    public YTFItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Formats how each item row looks inside Swing JList
    @Override
    public String toString() {
        return String.format("%s   x%d   (RM %.2f)", item.getItemName(), quantity, getSubTotal());
    }
}