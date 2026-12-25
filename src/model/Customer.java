package model;

import java.util.ArrayList;

/*
 * Customer represents the person ordering the food.
 * ASSOCIATION: A Customer can place one or more YTFBowl orders.
 */
public class Customer {
    private String customerId;
    private String name;
    private String tableOrQueueNo;
    private ArrayList<YTFBowl> bowls; // Stores bowls ordered by this customer

    public Customer(String customerId, String name, String tableOrQueueNo) {
        this.customerId = customerId;
        this.name = name;
        this.tableOrQueueNo = tableOrQueueNo;
        this.bowls = new ArrayList<>();
    }

    // Places the order ONLY if the bowl passes the minimum 5-piece rule.
    // If less than 5 pieces, it throws an error (Exception) to stop checkout.
    public void placeOrder(YTFBowl bowl) throws IllegalStateException {
        if (bowl == null || !bowl.validateMinPieces()) {
            throw new IllegalStateException("Minimum 5 pieces required per YTF bowl!");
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