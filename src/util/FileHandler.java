package util;

import model.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Date;

/*
 * FileHandler reads and writes local .csv / .txt files instead of a database.
 * Ch. 16 & 17: Uses explicit try, multiple catch (specific -> general), and finally.
 */
public class FileHandler {
    private String menuFilePath;
    private String orderLogPath;
    private String receiptFolderPath;

    public FileHandler() {
        this.menuFilePath = "data/menu.csv";
        this.orderLogPath = "data/orders_log.csv";
        this.receiptFolderPath = "receipts";
        ensureDirectoriesAndDefaultMenu();
    }

    // Creates 'data/' and 'receipts/' folders and sample menu.csv if missing
    private void ensureDirectoriesAndDefaultMenu() {
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        File receiptDir = new File(receiptFolderPath);
        if (!receiptDir.exists()) {
            receiptDir.mkdirs();
        }

        File menuFile = new File(menuFilePath);
        if (!menuFile.exists()) {
            BufferedWriter bw = null;
            try {
                bw = new BufferedWriter(new FileWriter(menuFile));
                bw.write("Category,ItemID,ItemName,UnitPrice,StockQty,Attr1,Attr2\n");
                bw.write("Stuffed,ST01,Stuffed Tauhu Pok,1.50,30,Fish Paste,false\n");
                bw.write("Stuffed,ST02,Stuffed Brinjal,1.60,25,Fish Paste,true\n");
                bw.write("Stuffed,ST03,Stuffed Red Chili,1.60,20,Fish Paste,false\n");
                bw.write("Stuffed,ST04,Fried Wantan,1.20,40,Minced Meat,true\n");
                bw.write("FishBall,FB01,Bursting Fish Ball,1.30,50,Bouncy,false\n");
                bw.write("FishBall,FB02,Jumbo Lobster Ball,2.00,25,Chewy,true\n");
                bw.write("FishBall,FB03,Cheese Tofu,1.50,35,Soft,false\n");
                bw.write("FishBall,FB04,Fuzhou Fish Ball,1.80,30,Bouncy,true\n");
                bw.write("Vegetable,VG01,Kangkung,1.00,40,true,true\n");
                bw.write("Vegetable,VG02,Bok Choy,1.00,35,true,true\n");
                bw.write("Vegetable,VG03,Sweet Corn,1.20,25,false,true\n");
                bw.write("Vegetable,VG04,White Radish,1.10,30,false,false\n");
                bw.write("Noodle,ND01,Yellow Mee,1.80,45,Yellow Mee,false\n");
                bw.write("Noodle,ND02,Kuey Teow,1.80,40,Kuey Teow,false\n");
                bw.write("Noodle,ND03,Bihun (Extra),1.80,35,Bihun,true\n");
            } catch (IOException e) {
                System.err.println("Error creating default menu: " + e.getMessage());
            } finally {
                // ALWAYS close the writer inside finally (Ch. 16-17)
                if (bw != null) {
                    try {
                        bw.close();
                    } catch (IOException e) {
                        System.err.println("Error closing menu writer: " + e.getMessage());
                    }
                }
            }
        }
    }

    // Loads all menu items from data/menu.csv into an ArrayList<YTFItem>
    public ArrayList<YTFItem> loadMenuFromCSV() {
        ArrayList<YTFItem> list = new ArrayList<YTFItem>();
        BufferedReader br = null;

        try {
            br = new BufferedReader(new FileReader(menuFilePath));
            String line = br.readLine(); // Skip header row

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 7) {
                    continue;
                }

                String category = parts[0].trim();
                String id = parts[1].trim();
                String name = parts[2].trim();
                double price = Double.parseDouble(parts[3].trim());
                int stock = Integer.parseInt(parts[4].trim());

                switch (category) {
                    case "Stuffed":
                        list.add(new StuffedItem(id, name, price, stock, parts[5].trim(), Boolean.parseBoolean(parts[6].trim())));
                        break;
                    case "FishBall":
                        list.add(new FishBallItem(id, name, price, stock, parts[5].trim(), Boolean.parseBoolean(parts[6].trim())));
                        break;
                    case "Vegetable":
                        list.add(new VegetableItem(id, name, price, stock, Boolean.parseBoolean(parts[5].trim()), Boolean.parseBoolean(parts[6].trim())));
                        break;
                    case "Noodle":
                        list.add(new NoodleBase(id, name, price, stock, parts[5].trim(), Boolean.parseBoolean(parts[6].trim())));
                        break;
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Menu file not found: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid number format in menu CSV: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error reading menu CSV: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error loading menu: " + e.getMessage());
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    System.err.println("Error closing menu reader: " + e.getMessage());
                }
            }
        }
        return list;
    }

    // Saves a customer's itemized receipt to receipts/Receipt_Q-xxx.txt
    public void saveReceiptToTxt(YTFBowl bowl, Customer customer) throws IOException {
        String fileName = receiptFolderPath + "/Receipt_" + bowl.getBowlId() + ".txt";
        BufferedWriter bw = null;
        Date now = new Date(); // Standard Java Date object (Ch. 5)

        try {
            bw = new BufferedWriter(new FileWriter(fileName));
            bw.write("========================================\n");
            bw.write("       YTF EXPRESS - ORDER RECEIPT      \n");
            bw.write("========================================\n");
            bw.write("Ticket / Bowl ID : " + bowl.getBowlId() + "\n");
            bw.write("Customer         : " + customer.getName() + " (" + customer.getTableOrQueueNo() + ")\n");
            bw.write("Broth / Sauce    : " + bowl.getBrothType() + "\n");
            bw.write("Spice Level      : " + bowl.getSpiceLevel() + "\n");
            bw.write("Takeaway         : " + (bowl.isTakeaway() ? "Yes (+RM0.50)" : "No (Dine-in)") + "\n");
            if (!bowl.getNotes().isEmpty()) {
                bw.write("Remarks          : " + bowl.getNotes() + "\n");
            }
            bw.write("Date/Time        : " + now.toString() + "\n");
            bw.write("----------------------------------------\n");

            for (BowlItem bi : bowl.getItems()) {
                bw.write(String.format("%-22s x%-3d RM %6.2f\n",
                        bi.getItem().getItemName(), bi.getQuantity(), bi.getSubTotal()));
            }

            bw.write("----------------------------------------\n");
            bw.write(String.format("Total Pieces     : %d\n", bowl.getTotalPieces()));
            bw.write(String.format("Broth Surcharge  : RM %.2f\n", bowl.getBrothSurcharge()));
            bw.write(String.format("Takeaway Fee     : RM %.2f\n", bowl.getTakeawayFee()));
            bw.write(String.format("Bundle Discount  : -RM %.2f\n", bowl.computeBundleDisc()));
            bw.write(String.format("GRAND TOTAL      : RM %.2f\n", bowl.calculateTotalBowlPrice()));
            bw.write("Est. Cook Time   : " + bowl.getEstimatedCookingTimeSec() + " sec\n");
            bw.write("========================================\n");
        } finally {
            if (bw != null) {
                bw.close();
            }
        }
    }

    // Appends completed order summary to data/orders_log.csv
    public void logOrderToCSV(YTFBowl bowl) throws IOException {
        File logFile = new File(orderLogPath);
        boolean writeHeader = !logFile.exists();
        BufferedWriter bw = null;
        Date now = new Date();

        try {
            // 'true' means append to bottom instead of overwriting old orders
            bw = new BufferedWriter(new FileWriter(logFile, true));
            if (writeHeader) {
                bw.write("BowlID,Broth,Spice,Pieces,Takeaway,TotalRM,Status,Timestamp\n");
            }
            bw.write(String.format("%s,%s,%s,%d,%b,%.2f,%s,%s\n",
                    bowl.getBowlId(),
                    bowl.getBrothType(),
                    bowl.getSpiceLevel(),
                    bowl.getTotalPieces(),
                    bowl.isTakeaway(),
                    bowl.calculateTotalBowlPrice(),
                    bowl.getStatus(),
                    now.toString()));
        } finally {
            if (bw != null) {
                bw.close();
            }
        }
    }
}