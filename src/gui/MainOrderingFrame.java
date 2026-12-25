package gui;

import model.*;
import util.FileHandler;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;

/*
 * MainOrderingFrame is the MAIN WINDOW where customers pick ingredients and place orders.
 * It uses JMenuBar, JToolBar, JTabbedPane, JTable, Mouse Events, Keyboard Events, and JOptionPane.
 */
public class MainOrderingFrame extends JFrame {
    private FileHandler fileHandler;
    private ArrayList<YTFItem> menuItems; // All food loaded from menu.csv
    private YTFBowl currentBowl; // The bowl currently being built
    private KitchenDisplayFrame kitchenFrame; // Link to the Kitchen Display window
    private int queueCounter = 101; // Starting ticket number (Q-101, Q-102...)

    // GUI Components (buttons, text boxes, labels, table)
    private JTextField txtSearch;
    private JTextField txtCustomerName;
    private JComboBox<String> cmbBroth;
    private JComboBox<String> cmbSpice;
    private JPanel gridAllPanel, gridStuffedPanel, gridFishBallPanel, gridVegPanel, gridNoodlePanel;
    private DefaultTableModel cartTableModel;
    private JTable cartTable;
    private JLabel lblTotalPieces, lblDiscount, lblGrandTotal, lblStatusHint;

    public MainOrderingFrame() {
        // Step 1: Load menu data and prepare the Kitchen window
        fileHandler = new FileHandler();
        menuItems = fileHandler.loadMenuFromCSV();
        kitchenFrame = new KitchenDisplayFrame(fileHandler);
        startNewBowl();

        // Step 2: Set up main window properties
        setTitle("YTF Express: Yong Tau Foo Ordering System");
        setSize(1080, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Close app when X is clicked
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout(10, 10));

        // Step 3: Build the Menu Bar, Toolbar, and Main Panels
        createMenuBar();
        createToolBar();
        createMainWorkspace();
        refreshCartUI();
    }

    // Creates a fresh empty bowl with the next queue ticket number
    private void startNewBowl() {
        String bowlId = "Q-" + queueCounter;
        currentBowl = new YTFBowl(bowlId, "Clear Soup", "Mild");
    }

    // Creates the top menu bar (4 menus, each with 2 submenu items as required by
    // rubric)
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // --- Menu 1: File ---
        JMenu fileMenu = new JMenu("File");
        JMenuItem miNewOrder = new JMenuItem("New Bowl Order");
        miNewOrder.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK)); // Ctrl+N shortcut
        miNewOrder.addActionListener(e -> resetOrderWithConfirm());

        JMenuItem miExit = new JMenuItem("Exit");
        miExit.addActionListener(e -> System.exit(0));
        fileMenu.add(miNewOrder);
        fileMenu.add(miExit);

        // --- Menu 2: Menu View ---
        JMenu viewMenu = new JMenu("Menu View");
        JMenuItem miReloadCsv = new JMenuItem("Reload Menu from CSV");
        miReloadCsv.addActionListener(e -> {
            menuItems = fileHandler.loadMenuFromCSV();
            populateAllIngredientTabs("");
            JOptionPane.showMessageDialog(this, "Menu reloaded from data/menu.csv!");
        });

        JMenuItem miClearSearch = new JMenuItem("Clear Search Filter");
        miClearSearch.addActionListener(e -> {
            txtSearch.setText("");
            populateAllIngredientTabs("");
        });
        viewMenu.add(miReloadCsv);
        viewMenu.add(miClearSearch);

        // --- Menu 3: Kitchen ---
        JMenu kitchenMenu = new JMenu("Kitchen");
        JMenuItem miOpenKitchen = new JMenuItem("Open Kitchen Display");
        miOpenKitchen.addActionListener(e -> kitchenFrame.setVisible(true));

        JMenuItem miRefreshKitchen = new JMenuItem("Refresh Kitchen Queue");
        miRefreshKitchen.addActionListener(e -> {
            kitchenFrame.refreshTable();
            kitchenFrame.setVisible(true);
        });
        kitchenMenu.add(miOpenKitchen);
        kitchenMenu.add(miRefreshKitchen);

        // --- Menu 4: Help ---
        JMenu helpMenu = new JMenu("Help");
        JMenuItem miRules = new JMenuItem("Ordering Rules");
        miRules.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "1. Pick at least 5 pieces per bowl.\n2. Pick 8+ pieces for RM0.80 off, or 10+ pieces for RM1.50 off.\n3. Curry Laksa & Tomyam add RM1.50.",
                "YTF Express Rules", JOptionPane.INFORMATION_MESSAGE));

        JMenuItem miAbout = new JMenuItem("About System");
        miAbout.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "YTF Express v0.5 (Lab Progress Prototype)\nUTeM - Object Oriented Programming",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(miRules);
        helpMenu.add(miAbout);

        // Add all 4 menus to the Menu Bar
        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(kitchenMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    // Creates the quick-access Toolbar below the Menu Bar
    private void createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(new Color(245, 247, 250));

        toolBar.add(new JLabel(" Quick Search: "));
        txtSearch = new JTextField(16);
        txtSearch.setMaximumSize(new Dimension(200, 28));

        // KEYBOARD EVENT HANDLING: Runs every time the user types and releases a key
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                // Filter the ingredient buttons using whatever text is typed
                populateAllIngredientTabs(txtSearch.getText().trim().toLowerCase());
            }
        });
        toolBar.add(txtSearch);

        toolBar.addSeparator();
        JButton btnKitchen = new JButton("Open Kitchen Display");
        btnKitchen.addActionListener(e -> kitchenFrame.setVisible(true));
        toolBar.add(btnKitchen);

        toolBar.addSeparator();
        JButton btnReset = new JButton("Clear Current Bowl");
        btnReset.addActionListener(e -> resetOrderWithConfirm());
        toolBar.add(btnReset);

        add(toolBar, BorderLayout.NORTH); // Put toolbar at the top
    }

    // Builds the Left Side (Ingredient Tabs) and Right Side (Order Cart & Checkout)
    private void createMainWorkspace() {
        // --- LEFT SIDE: Tabbed Ingredient Picker ---
        JTabbedPane tabbedPane = new JTabbedPane();
        gridAllPanel = createGridContainer();
        gridStuffedPanel = createGridContainer();
        gridFishBallPanel = createGridContainer();
        gridVegPanel = createGridContainer();
        gridNoodlePanel = createGridContainer();

        // Each tab is wrapped in a JScrollPane so it can scroll vertically
        tabbedPane.addTab("All Items", new JScrollPane(gridAllPanel));
        tabbedPane.addTab("Stuffed", new JScrollPane(gridStuffedPanel));
        tabbedPane.addTab("Fish Balls", new JScrollPane(gridFishBallPanel));
        tabbedPane.addTab("Vegetables", new JScrollPane(gridVegPanel));
        tabbedPane.addTab("Noodles", new JScrollPane(gridNoodlePanel));

        populateAllIngredientTabs(""); // Fill tabs with buttons

        // --- RIGHT SIDE: Bowl Summary & Customization ---
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setPreferredSize(new Dimension(410, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 12));

        // Top Box: Customer Name, Broth Dropdown, Spice Dropdown
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 6, 6));
        formPanel.setBorder(BorderFactory.createTitledBorder("Bowl Customization (" + currentBowl.getBowlId() + ")"));

        txtCustomerName = new JTextField("Walk-in Guest");
        cmbBroth = new JComboBox<>(
                new String[] { "Clear Soup", "Curry Laksa (+RM1.50)", "Tomyam (+RM1.50)", "Dry Sweet & Chili Sauce" });
        cmbSpice = new JComboBox<>(new String[] { "Mild", "Medium", "Extra Spicy" });

        // Update price immediately when user changes broth
        cmbBroth.addActionListener(e -> {
            currentBowl.setBrothType((String) cmbBroth.getSelectedItem());
            refreshCartUI();
        });
        cmbSpice.addActionListener(e -> currentBowl.setSpiceLevel((String) cmbSpice.getSelectedItem()));

        formPanel.add(new JLabel("Customer Name:"));
        formPanel.add(txtCustomerName);
        formPanel.add(new JLabel("Broth / Sauce:"));
        formPanel.add(cmbBroth);
        formPanel.add(new JLabel("Spice Level:"));
        formPanel.add(cmbSpice);

        // Middle Box: Cart Table showing picked ingredients
        cartTableModel = new DefaultTableModel(new String[] { "Ingredient", "Qty", "Subtotal (RM)" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        cartTable = new JTable(cartTableModel);
        cartTable.setRowHeight(24);
        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setBorder(BorderFactory.createTitledBorder("Picked Ingredients"));

        // Bottom Box: Piece count, discount, grand total, and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(6, 6));
        JPanel summaryPanel = new JPanel(new GridLayout(4, 1, 3, 3));
        lblTotalPieces = new JLabel("Total Pieces: 0 (Min 5 required)");
        lblDiscount = new JLabel("Bundle Discount: RM 0.00");
        lblGrandTotal = new JLabel("Grand Total: RM 0.00");
        lblGrandTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblStatusHint = new JLabel("Click items on the left to add to bowl.");
        lblStatusHint.setForeground(Color.DARK_GRAY);

        summaryPanel.add(lblTotalPieces);
        summaryPanel.add(lblDiscount);
        summaryPanel.add(lblGrandTotal);
        summaryPanel.add(lblStatusHint);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        JButton btnRemove = new JButton("Remove Selected");
        btnRemove.addActionListener(e -> removeSelectedFromCart());

        JButton btnCheckout = new JButton("Place Order");
        btnCheckout.setBackground(new Color(39, 174, 96)); // Green button
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnCheckout.addActionListener(e -> handleCheckout());

        btnPanel.add(btnRemove);
        btnPanel.add(btnCheckout);

        bottomPanel.add(summaryPanel, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        rightPanel.add(formPanel, BorderLayout.NORTH);
        rightPanel.add(cartScroll, BorderLayout.CENTER);
        rightPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(tabbedPane, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }

    // Helper method: creates a 3-column grid panel for the ingredient buttons
    private JPanel createGridContainer() {
        JPanel panel = new JPanel(new GridLayout(0, 3, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(250, 250, 252));
        return panel;
    }

    // Fills all 5 tabs with clickable food buttons (filtered by search keyword)
    private void populateAllIngredientTabs(String keyword) {
        gridAllPanel.removeAll();
        gridStuffedPanel.removeAll();
        gridFishBallPanel.removeAll();
        gridVegPanel.removeAll();
        gridNoodlePanel.removeAll();

        for (YTFItem item : menuItems) {
            // If user typed something in Search, skip items that don't match
            if (!keyword.isEmpty() && !item.getItemName().toLowerCase().contains(keyword)) {
                continue;
            }
            // Add button to "All Items" tab
            gridAllPanel.add(createItemButton(item));

            // Also add a button to its matching category tab
            switch (item.getCategory()) {
                case "Stuffed":
                    gridStuffedPanel.add(createItemButton(item));
                    break;
                case "FishBall":
                    gridFishBallPanel.add(createItemButton(item));
                    break;
                case "Vegetable":
                    gridVegPanel.add(createItemButton(item));
                    break;
                case "Noodle":
                    gridNoodlePanel.add(createItemButton(item));
                    break;
            }
        }
        revalidate(); // Refresh layout
        repaint(); // Redraw screen
    }

    // Creates one colorful clickable button for a food item
    private JButton createItemButton(YTFItem item) {
        // HTML lets us display 3 neat centered lines inside a Swing button
        String html = String.format(
                "<html><center><b>%s</b><br><font color='#555555'>[%s]</font><br>RM %.2f | Stock: %d</center></html>",
                item.getItemName(), item.getCategory(), item.calculateItemPrice(), item.getStockQty());
        JButton btn = new JButton(html);
        btn.setPreferredSize(new Dimension(160, 90));
        Color baseColor = getCategoryColor(item.getCategory());
        btn.setBackground(baseColor);
        btn.setFocusPainted(false);

        // MOUSE EVENT HANDLING: Darkens the button when mouse hovers over it
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(baseColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(baseColor);
            }
        });

        // When clicked, add 1 piece of this item to the customer's bowl
        btn.addActionListener(e -> addItemToBowl(item));
        return btn;
    }

    // Returns a soft pastel color for each food category
    private Color getCategoryColor(String category) {
        switch (category) {
            case "Stuffed":
                return new Color(255, 235, 210); // Light orange
            case "FishBall":
                return new Color(220, 240, 255); // Light blue
            case "Vegetable":
                return new Color(220, 248, 225); // Light green
            case "Noodle":
                return new Color(252, 243, 207); // Light yellow
            default:
                return Color.WHITE;
        }
    }

    // Adds 1 unit of an item into the bowl and reduces stock
    private void addItemToBowl(YTFItem item) {
        try {
            if (!item.isAvailable()) {
                throw new IllegalStateException(item.getItemName() + " is out of stock!");
            }
            item.reduceStock(1);
            currentBowl.addBowlItem(new BowlItem(item, 1));
            populateAllIngredientTabs(txtSearch.getText().trim().toLowerCase()); // Refresh stock text
            refreshCartUI();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stock Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Removes the selected row from the cart table and returns stock back
    private void removeSelectedFromCart() {
        try {
            int row = cartTable.getSelectedRow();
            if (row == -1) {
                throw new IllegalArgumentException("Select an item in the bowl table to remove.");
            }
            BowlItem removed = currentBowl.getItems().get(row);
            // Put the stock back!
            removed.getItem().setStockQty(removed.getItem().getStockQty() + removed.getQuantity());
            currentBowl.removeBowlItem(row);
            populateAllIngredientTabs(txtSearch.getText().trim().toLowerCase());
            refreshCartUI();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Remove Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Updates the cart table, piece counter, discount, and grand total labels
    private void refreshCartUI() {
        cartTableModel.setRowCount(0); // Clear table first
        for (BowlItem bi : currentBowl.getItems()) {
            cartTableModel.addRow(new Object[] {
                    bi.getItem().getItemName(),
                    bi.getQuantity(),
                    String.format("%.2f", bi.getSubTotal())
            });
        }
        int pieces = currentBowl.getTotalPieces();
        lblTotalPieces.setText("Total Pieces: " + pieces + (pieces < 5 ? " (Min 5 required)" : " (OK)"));
        // Show red text if < 5 pieces, green text if >= 5 pieces
        lblTotalPieces.setForeground(pieces < 5 ? new Color(192, 57, 43) : new Color(39, 174, 96));
        lblDiscount.setText(String.format("Bundle Discount: -RM %.2f", currentBowl.computeBundleDisc()));
        lblGrandTotal.setText(String.format("Grand Total: RM %.2f", currentBowl.calculateTotalBowlPrice()));
    }

    // Runs when user clicks "Place Order"
    private void handleCheckout() {
        try {
            String custName = txtCustomerName.getText().trim();
            if (custName.isEmpty()) {
                throw new IllegalArgumentException("Please enter customer name.");
            }
            currentBowl.setBrothType((String) cmbBroth.getSelectedItem());
            currentBowl.setSpiceLevel((String) cmbSpice.getSelectedItem());

            // Create Customer and check minimum 5-piece validation
            Customer customer = new Customer("C-" + queueCounter, custName, currentBowl.getBowlId());
            customer.placeOrder(currentBowl); // Throws error if < 5 pieces!

            // Ask user to confirm the order in a Yes/No popup dialog
            int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("Confirm order %s for %s?\nPieces: %d\nTotal: RM %.2f",
                            currentBowl.getBowlId(), custName, currentBowl.getTotalPieces(),
                            currentBowl.calculateTotalBowlPrice()),
                    "Confirm YTF Order", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // Save .txt receipt and send the bowl to the Kitchen Display window
                fileHandler.saveReceiptToTxt(currentBowl, customer);
                kitchenFrame.addOrder(currentBowl);
                kitchenFrame.setVisible(true);

                JOptionPane.showMessageDialog(this,
                        "Order placed! Ticket: " + currentBowl.getBowlId() +
                                "\nReceipt saved to receipts/Receipt_" + currentBowl.getBowlId() + ".txt",
                        "Order Confirmed", JOptionPane.INFORMATION_MESSAGE);

                // Prepare next ticket number and reset bowl for next customer
                queueCounter++;
                startNewBowl();
                refreshCartUI();
            }
        } catch (IllegalStateException | IllegalArgumentException | IOException ex) {
            // Shows error popup if name is empty, pieces < 5, or file saving fails
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Checkout Validation", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Clears current bowl after asking confirmation
    private void resetOrderWithConfirm() {
        int res = JOptionPane.showConfirmDialog(this, "Clear current bowl items?", "Reset Bowl",
                JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            // Return all picked items back to stock
            for (BowlItem bi : currentBowl.getItems()) {
                bi.getItem().setStockQty(bi.getItem().getStockQty() + bi.getQuantity());
            }
            startNewBowl();
            populateAllIngredientTabs(txtSearch.getText().trim().toLowerCase());
            refreshCartUI();
        }
    }
}