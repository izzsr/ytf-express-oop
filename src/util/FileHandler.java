package util;

import model.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/*
 * FileHandler handles reading and writing local files (.csv and .txt).
 * We use this instead of a database (as required by the project instructions).
 */
public class FileHandler {
    private String menuFilePath;
    private String orderLogPath;
    private String receiptFolderPath;

    public FileHandler() {
        this.menuFilePath = "data/menu.csv";
        this.orderLogPath = "data/orders_log.csv";
        this.receiptFolderPath = "receipts";

        // Automatically create folders and sample menu file if they don't exist yet
        ensureDirectoriesAndDefaultMenu();
    }

    // Makes sure 'data/' and 'receipts/' folders exist so the program never crashes
    private void ensureDirectoriesAndDefaultMenu() {
        File dataDir = new File("data");
        if (!dataDir.exists())
            dataDir.mkdirs(); // Create 'data' folder

        File receiptDir = new File(receiptFolderPath);
        if (!receiptDir.exists())
            receiptDir.mkdirs(); // Create 'receipts' folder

        File menuFile = new File(menuFilePath);
        // If menu.csv is missing, create a default one automatically
        if (!menuFile.exists()) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(menuFile))) {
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
            }
        }
    }

    // Reads data/menu.csv line by line and turns each line into a Java object
    public ArrayList<YTFItem> loadMenuFromCSV() {
        ArrayList<YTFItem> list = new ArrayList<>();

        // EXCEPTION HANDLING (try-catch): Protects against missing files or bad numbers
        try (BufferedReader br = new BufferedReader(new FileReader(menuFilePath))) {
            String line = br.readLine(); // Read and skip the first title/header line

            // Keep reading until the end of the file (null)
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue; // Skip blank lines

                // Split the line wherever there is a comma ','
                String[] parts = line.split(",");
                if (parts.length < 7)
                    continue; // Skip broken lines

                // Read each column from the CSV line
                String category = parts[0].trim();
                String id = parts[1].trim();
                String name = parts[2].trim();
                double price = Double.parseDouble(parts[3].trim()); // Convert text to decimal
                int stock = Integer.parseInt(parts[4].trim()); // Convert text to whole number

                // Create the matching child class based on the Category column
                switch (category) {
                    case "Stuffed":
                        list.add(new StuffedItem(id, name, price, stock, parts[5].trim(),
                                Boolean.parseBoolean(parts[6].trim())));
                        break;
                    case "FishBall":
                        list.add(new FishBallItem(id, name, price, stock, parts[5].trim(),
                                Boolean.parseBoolean(parts[6].trim())));
                        break;
                    case "Vegetable":
                        list.add(new VegetableItem(id, name, price, stock, Boolean.parseBoolean(parts[5].trim()),
                                Boolean.parseBoolean(parts[6].trim())));
                        break;
                    case "Noodle":
                        list.add(new NoodleBase(id, name, price, stock, parts[5].trim(),
                                Boolean.parseBoolean(parts[6].trim())));
                        break;
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Failed to load menu CSV: " + e.getMessage());
        }
        return list;
    }

    // Saves a nicely formatted receipt into a .txt file inside the 'receipts/'
    // folder
    public void saveReceiptToTxt(YTFBowl bowl, Customer customer) throws IOException {
        String fileName = receiptFolderPath + "/Receipt_" + bowl.getBowlId() + ".txt";

        // BufferedWriter writes text to the file
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            bw.write("========================================\n");
            bw.write("       YTF EXPRESS - ORDER RECEIPT      \n");
            bw.write("========================================\n");
            bw.write("Ticket / Bowl ID : " + bowl.getBowlId() + "\n");
            bw.write("Customer         : " + customer.getName() + " (" + customer.getTableOrQueueNo() + ")\n");
            bw.write("Broth / Sauce    : " + bowl.getBrothType() + "\n");
            bw.write("Spice Level      : " + bowl.getSpiceLevel() + "\n");
            bw.write("Date/Time        : "
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n");
            bw.write("----------------------------------------\n");

            // Loop through every item in the bowl and print it on the receipt
            for (BowlItem bi : bowl.getItems()) {
                bw.write(String.format("%-22s x%-3d RM %6.2f\n",
                        bi.getItem().getItemName(), bi.getQuantity(), bi.getSubTotal()));
            }

            bw.write("----------------------------------------\n");
            bw.write(String.format("Total Pieces     : %d\n", bowl.getTotalPieces()));
            bw.write(String.format("Broth Surcharge  : RM %.2f\n", bowl.getBrothSurcharge()));
            bw.write(String.format("Bundle Discount  : -RM %.2f\n", bowl.computeBundleDisc()));
            bw.write(String.format("GRAND TOTAL      : RM %.2f\n", bowl.calculateTotalBowlPrice()));
            bw.write("Est. Cook Time   : " + bowl.getEstimatedCookingTimeSec() + " sec\n");
            bw.write("========================================\n");
        }
    }

    // Saves completed orders to 'data/orders_log.csv' for sales record keeping
    public void logOrderToCSV(YTFBowl bowl) throws IOException {
        File logFile = new File(orderLogPath);
        boolean writeHeader = !logFile.exists(); // Only write column titles if file is brand new

        // 'true' in FileWriter means APPEND (add to bottom without erasing old orders)
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(logFile, true))) {
            if (writeHeader) {
                bw.write("BowlID,Broth,Spice,Pieces,TotalRM,Status,Timestamp\n");
            }
            bw.write(String.format("%s,%s,%s,%d,%.2f,%s,%s\n",
                    bowl.getBowlId(),
                    bowl.getBrothType(),
                    bowl.getSpiceLevel(),
                    bowl.getTotalPieces(),
                    bowl.calculateTotalBowlPrice(),
                    bowl.getStatus(),
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        }
    }
}