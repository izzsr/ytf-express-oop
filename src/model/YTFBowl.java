package model;

import java.util.ArrayList;

/*
 * YTFBowl represents the customer's whole Yong Tau Foo bowl.
 * COMPOSITION: A YTFBowl owns a list (ArrayList) of BowlItem objects.
 */
public class YTFBowl {
    private String bowlId; // Unique ticket number, e.g. "Q-101"
    private String brothType; // Soup or sauce chosen
    private String status; // "Waiting", "Boiling/Blanching", or "Ready for Pickup"
    private String spiceLevel; // "Mild", "Medium", or "Extra Spicy"
    private ArrayList<BowlItem> items; // Dynamic list storing all picked ingredients

    public YTFBowl(String bowlId, String brothType, String spiceLevel) {
        this.bowlId = bowlId;
        this.brothType = brothType;
        this.spiceLevel = spiceLevel;
        this.status = "Waiting"; // Every new order starts as "Waiting"
        this.items = new ArrayList<>(); // Start with an empty list
    }

    // Adds a picked ingredient into the bowl.
    // If the customer already picked this item before, just add +1 to its quantity!
    public void addBowlItem(BowlItem newItem) {
        for (BowlItem existing : items) {
            if (existing.getItem().getItemId().equals(newItem.getItem().getItemId())) {
                existing.setQuantity(existing.getQuantity() + newItem.getQuantity());
                return; // Stop here because we already updated the existing row
            }
        }
        // If it's a brand new item not in the bowl yet, add it to the list
        items.add(newItem);
    }

    // Removes an item row from the bowl using its row position (index)
    public void removeBowlItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
        }
    }

    // Counts the total number of food pieces inside the bowl
    public int getTotalPieces() {
        int total = 0;
        for (BowlItem bi : items) { // Loop through every item in the bowl
            total += bi.getQuantity();
        }
        return total;
    }

    // Business Rule: Returns true ONLY if the customer picked at least 5 pieces
    public boolean validateMinPieces() {
        return getTotalPieces() >= 5;
    }

    // Gives a bundle discount if customer buys many pieces
    public double computeBundleDisc() {
        int totalPieces = getTotalPieces();
        if (totalPieces >= 10) {
            return 1.50; // RM 1.50 off for 10 or more pieces
        } else if (totalPieces >= 8) {
            return 0.80; // RM 0.80 off for 8-9 pieces
        }
        return 0.0; // No discount if less than 8 pieces
    }

    // Special soup bases (Curry Laksa or Tomyam) add RM 1.50 extra
    public double getBrothSurcharge() {
        if (brothType != null && (brothType.contains("Curry") || brothType.contains("Tomyam"))) {
            return 1.50;
        }
        return 0.0;
    }

    // Calculates the final bill: (All items) + (Broth surcharge) - (Discount)
    public double calculateTotalBowlPrice() {
        double sum = 0.0;
        for (BowlItem bi : items) {
            sum += bi.getSubTotal();
        }
        double total = sum + getBrothSurcharge() - computeBundleDisc();
        return Math.max(total, 0.0); // Make sure total can never be negative
    }

    // Finds the LONGEST cooking time among all items in the bowl.
    // Because everything boils together, the bowl is ready when the slowest item is
    // cooked!
    public int getEstimatedCookingTimeSec() {
        int maxSec = 0;
        for (BowlItem bi : items) {
            int sec = bi.getItem().getCookingTimeSec(); // Polymorphism happens here!
            if (sec > maxSec) {
                maxSec = sec;
            }
        }
        return maxSec;
    }

    // Updates kitchen preparation status
    public void updateStatus(String status) {
        this.status = status;
    }

    // Getters & Setters
    public String getBowlId() {
        return bowlId;
    }

    public String getBrothType() {
        return brothType;
    }

    public void setBrothType(String brothType) {
        this.brothType = brothType;
    }

    public String getStatus() {
        return status;
    }

    public String getSpiceLevel() {
        return spiceLevel;
    }

    public void setSpiceLevel(String spiceLevel) {
        this.spiceLevel = spiceLevel;
    }

    public ArrayList<BowlItem> getItems() {
        return items;
    }
}