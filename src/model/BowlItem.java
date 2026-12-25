package model;

/*
 * BowlItem represents ONE line inside a customer's bowl order.
 * Example: "3 x Bursting Fish Ball"
 * ASSOCIATION: BowlItem holds a YTFItem object inside it.
 */
public class BowlItem {
    private YTFItem item; // Which food item was picked
    private int quantity; // How many pieces of that item

    public BowlItem(YTFItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    // Calculates subtotal for this item = (item price) x (quantity)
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
}