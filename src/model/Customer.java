package model;

import java.util.ArrayList;

/*
 * Customer represents the person ordering food.
 * ASSOCIATION (Ch. 5 & 7): One Customer can place one or more YTFBowl orders.
 */
public class Customer {
    private String customerId;
    private String name;
    private String tableOrQueueNo;
    private ArrayList<YTFBowl> bowls;

    // Constructor Overloading #1: Walk-in customer
    public Customer(String customerId, String tableOrQueueNo) {
        this(customerId, "Walk-in Guest", tableOrQueueNo);
    }

    // Constructor Overloading #2: Named customer
    public Customer(String customerId, String name, String tableOrQueueNo) {
        this.customerId = customerId;
        this.name = name;
        this.tableOrQueueNo = tableOrQueueNo;
        this.bowls = new ArrayList<YTFBowl>();
    }

    // Throws IllegalStateException if bowl has less than 5 pieces (Ch. 16-17)
    public void placeOrder(YTFBowl bowl) throws IllegalStateException {
        if (bowl == null || !bowl.validateMinPieces()) {
            throw new IllegalStateException("Minimum " + YTFBowl.MIN_PIECES + " pieces required per YTF bowl!");
        }
        bowls.add(bowl);
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getTableOrQueueNo() {
        return tableOrQueueNo;
    }

    public ArrayList<YTFBowl> getBowls() {
        return bowls;
    }
}