package model;

import java.util.ArrayList;

/*
 * YTFBowl represents one complete Yong Tau Foo bowl order.
 * COMPOSITION (Ch. 5 & 7): YTFBowl contains an ArrayList<BowlItem> (Ch. 15).
 */
public class YTFBowl {

    // CONSTANTS (Ch. 2): 'final' values that never change during program run
    public static final int MIN_PIECES = 5;
    public static final int BUNDLE_TIER_1 = 8;
    public static final double BUNDLE_DISC_1 = 0.80;
    public static final int BUNDLE_TIER_2 = 10;
    public static final double BUNDLE_DISC_2 = 1.50;
    public static final double SPECIAL_BROTH_FEE = 1.50;
    public static final double TAKEAWAY_FEE = 0.50;

    // STATIC VARIABLE (Ch. 8): Shared by all bowls to auto-generate ticket numbers
    private static int nextQueueNo = 101;

    private String bowlId;
    private String brothType;
    private String status;
    private String spiceLevel;
    private boolean isTakeaway;
    private String notes;
    private ArrayList<BowlItem> items;

    // CONSTRUCTOR OVERLOADING #1 (Ch. 8): Default bowl
    public YTFBowl() {
        this("Clear Soup", "Mild");
    }

    // CONSTRUCTOR OVERLOADING #2: Custom broth & spice
    public YTFBowl(String brothType, String spiceLevel) {
        this.bowlId = "Q-" + nextQueueNo;
        nextQueueNo++; // Move ticket number up for the next bowl
        this.brothType = brothType;
        this.spiceLevel = spiceLevel;
        this.status = "Waiting";
        this.isTakeaway = false;
        this.notes = "";
        this.items = new ArrayList<BowlItem>();
    }

    // METHOD OVERLOADING #1 (Ch. 13): Add 1 piece directly from a YTFItem
    public void addBowlItem(YTFItem item) {
        addBowlItem(new BowlItem(item, 1));
    }

    // METHOD OVERLOADING #2: Add a BowlItem object (merges quantity if already
    // picked)
    public void addBowlItem(BowlItem newItem) {
        for (BowlItem existing : items) {
            if (existing.getItem().getItemId().equals(newItem.getItem().getItemId())) {
                existing.setQuantity(existing.getQuantity() + newItem.getQuantity());
                return;
            }
        }
        items.add(newItem);
    }

    public void removeBowlItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
        }
    }

    // Clears all items while keeping the same queue ticket ID
    public void clearItems() {
        items.clear();
    }

    public int getTotalPieces() {
        int total = 0;
        for (BowlItem bi : items) {
            total += bi.getQuantity();
        }
        return total;
    }

    public boolean validateMinPieces() {
        return getTotalPieces() >= MIN_PIECES;
    }

    public double computeBundleDisc() {
        int totalPieces = getTotalPieces();
        if (totalPieces >= BUNDLE_TIER_2) {
            return BUNDLE_DISC_2;
        } else if (totalPieces >= BUNDLE_TIER_1) {
            return BUNDLE_DISC_1;
        } else {
            return 0.0;
        }
    }

    public double getBrothSurcharge() {
        if (brothType != null && (brothType.contains("Curry") || brothType.contains("Tomyam"))) {
            return SPECIAL_BROTH_FEE;
        }
        return 0.0;
    }

    public double getTakeawayFee() {
        if (isTakeaway) {
            return TAKEAWAY_FEE;
        }
        return 0.0;
    }

    public double calculateTotalBowlPrice() {
        double sum = 0.0;
        for (BowlItem bi : items) {
            sum += bi.getSubTotal();
        }
        double total = sum + getBrothSurcharge() + getTakeawayFee() - computeBundleDisc();
        if (total < 0.0) {
            return 0.0;
        }
        return total;
    }

    // Finds the longest cooking time among all picked items (Dynamic Method
    // Dispatch)
    public int getEstimatedCookingTimeSec() {
        int maxSec = 0;
        for (BowlItem bi : items) {
            int sec = bi.getItem().getCookingTimeSec();
            if (sec > maxSec) {
                maxSec = sec;
            }
        }
        return maxSec;
    }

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

    public boolean isTakeaway() {
        return isTakeaway;
    }

    public void setTakeaway(boolean isTakeaway) {
        this.isTakeaway = isTakeaway;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public ArrayList<BowlItem> getItems() {
        return items;
    }
}