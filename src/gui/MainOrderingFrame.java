package gui;

import model.*;
import util.FileHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;

/*
 * Main Customer Ordering Form.
 * Uses only OOP & Swing concepts covered in class:
 * - Containers/Layouts: JFrame, JPanel, BorderLayout, FlowLayout, GridLayout, CardLayout, JToolBar
 * - Controls: JMenuBar, JMenu, JMenuItem, JButton, JLabel, JTextField, JTextArea, JList, JComboBox, JRadioButton, JCheckBox, JOptionPane
 * - Event Delegation Model: ActionListener, ItemListener, KeyListener, MouseListener
 * - Exception Handling: try, multiple catch (specific -> general), throw/throws
 */
public class MainOrderingFrame extends JFrame implements ActionListener, ItemListener, KeyListener {

    private FileHandler fileHandler;
    private ArrayList<YTFItem> menuItems;
    private YTFBowl currentBowl;
    private KitchenDisplayFrame kitchenFrame;
    private int customerCounter = 1;

    // Menu Items
    private JMenuItem miNewOrder, miExit, miReloadCsv, miClearSearch, miOpenKitchen, miRefreshKitchen, miRules, miAbout;

    // Toolbar #1 (Quick Search & Actions)
    private JTextField txtSearch;
    private JButton btnClearSearch, btnKitchen, btnReset;

    // Toolbar #2 (Category Switcher for CardLayout)
    private JButton btnCatAll, btnCatStuffed, btnCatFishBall, btnCatVeg, btnCatNoodle;

    // CardLayout panels (Ch. 10)
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private JPanel gridAllPanel, gridStuffedPanel, gridFishBallPanel, gridVegPanel, gridNoodlePanel;

    // Right Order Form Panel
    private JPanel formPanel;
    private JTextField txtCustomerName;
    private JComboBox<String> cmbBroth;
    private JRadioButton rbMild, rbMedium, rbExtraSpicy;
    private ButtonGroup spiceGroup;
    private JCheckBox chkTakeaway;
    private JTextArea txtNote;

    // Cart JList (Ch. 10)
    private DefaultListModel<BowlItem> cartListModel;
    private JList<BowlItem> cartList;

    // Summary Labels & Action Buttons
    private JLabel lblTotalPieces, lblDiscount, lblFees, lblGrandTotal, lblStatusHint;
    private JButton btnEditQty, btnRemove, btnCheckout;

    public MainOrderingFrame() {
        fileHandler = new FileHandler();
        menuItems = fileHandler.loadMenuFromCSV();
        kitchenFrame = new KitchenDisplayFrame(fileHandler);
        currentBowl = new YTFBowl();

        setTitle("YTF Express: Yong Tau Foo Ordering System");
        setSize(1120, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        createMenuBar();
        createTopToolBar();
        createMainWorkspace();
        refreshCartUI();
    }

    // Menu Bar: 4 menus, each with 2 submenus (matches Rubric: >3 menus, 2 submenus
    // each)
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        miNewOrder = new JMenuItem("New / Clear Bowl");
        miNewOrder.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        miNewOrder.addActionListener(this);
        miExit = new JMenuItem("Exit");
        miExit.addActionListener(this);
        fileMenu.add(miNewOrder);
        fileMenu.add(miExit);

        JMenu viewMenu = new JMenu("Menu View");
        miReloadCsv = new JMenuItem("Reload Menu from CSV");
        miReloadCsv.addActionListener(this);
        miClearSearch = new JMenuItem("Clear Search Filter");
        miClearSearch.addActionListener(this);
        viewMenu.add(miReloadCsv);
        viewMenu.add(miClearSearch);

        JMenu kitchenMenu = new JMenu("Kitchen");
        miOpenKitchen = new JMenuItem("Open Kitchen Display");
        miOpenKitchen.addActionListener(this);
        miRefreshKitchen = new JMenuItem("Refresh Kitchen Queue");
        miRefreshKitchen.addActionListener(this);
        kitchenMenu.add(miOpenKitchen);
        kitchenMenu.add(miRefreshKitchen);

        JMenu helpMenu = new JMenu("Help");
        miRules = new JMenuItem("Ordering Rules");
        miRules.addActionListener(this);
        miAbout = new JMenuItem("About System");
        miAbout.addActionListener(this);
        helpMenu.add(miRules);
        helpMenu.add(miAbout);

        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(kitchenMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    // Toolbar #1: Search & Quick Actions
    private void createTopToolBar() {
        JToolBar topToolBar = new JToolBar();
        topToolBar.setFloatable(false);
        topToolBar.setBackground(new Color(245, 247, 250));

        topToolBar.add(new JLabel(" Quick Search (Esc to clear): "));
        txtSearch = new JTextField(16);
        txtSearch.setMaximumSize(new Dimension(200, 28));
        txtSearch.addKeyListener(this); // KeyListener (Ch. 11)
        topToolBar.add(txtSearch);

        btnClearSearch = new JButton("Clear Search");
        btnClearSearch.addActionListener(this);
        topToolBar.add(btnClearSearch);

        topToolBar.addSeparator();
        btnKitchen = new JButton("Open Kitchen Display");
        btnKitchen.addActionListener(this);
        topToolBar.add(btnKitchen);

        topToolBar.addSeparator();
        btnReset = new JButton("Clear Current Bowl");
        btnReset.addActionListener(this);
        topToolBar.add(btnReset);

        add(topToolBar, BorderLayout.NORTH);
    }

    private void createMainWorkspace() {
        // --- LEFT SIDE: Category Toolbar #2 + CardLayout Menu ---
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));

        JToolBar categoryToolBar = new JToolBar();
        categoryToolBar.setFloatable(false);
        categoryToolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 4));
        categoryToolBar.setBackground(new Color(235, 240, 245));

        btnCatAll = new JButton("All Items");
        btnCatStuffed = new JButton("Stuffed");
        btnCatFishBall = new JButton("Fish Balls");
        btnCatVeg = new JButton("Vegetables");
        btnCatNoodle = new JButton("Noodles");

        btnCatAll.addActionListener(this);
        btnCatStuffed.addActionListener(this);
        btnCatFishBall.addActionListener(this);
        btnCatVeg.addActionListener(this);
        btnCatNoodle.addActionListener(this);

        categoryToolBar.add(new JLabel("Category:"));
        categoryToolBar.add(btnCatAll);
        categoryToolBar.add(btnCatStuffed);
        categoryToolBar.add(btnCatFishBall);
        categoryToolBar.add(btnCatVeg);
        categoryToolBar.add(btnCatNoodle);

        // CardLayout container (Ch. 10 pp. 57-61)
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        gridAllPanel = createGridContainer();
        gridStuffedPanel = createGridContainer();
        gridFishBallPanel = createGridContainer();
        gridVegPanel = createGridContainer();
        gridNoodlePanel = createGridContainer();

        cardPanel.add(new JScrollPane(gridAllPanel), "ALL");
        cardPanel.add(new JScrollPane(gridStuffedPanel), "STUFFED");
        cardPanel.add(new JScrollPane(gridFishBallPanel), "FISHBALL");
        cardPanel.add(new JScrollPane(gridVegPanel), "VEG");
        cardPanel.add(new JScrollPane(gridNoodlePanel), "NOODLE");

        populateAllIngredientCards("");

        leftPanel.add(categoryToolBar, BorderLayout.NORTH);
        leftPanel.add(cardPanel, BorderLayout.CENTER);

        // --- RIGHT SIDE: Order Customization, Cart JList, & Checkout ---
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setPreferredSize(new Dimension(430, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(4, 6, 8, 12));

        // Top Form Panel
        formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Bowl Customization (" + currentBowl.getBowlId() + ")"));

        txtCustomerName = new JTextField("Walk-in Guest");

        cmbBroth = new JComboBox<String>(new String[] {
                "Clear Soup",
                "Curry Laksa (+RM1.50)",
                "Tomyam (+RM1.50)",
                "Dry Sweet & Chili Sauce"
        });
        cmbBroth.addItemListener(this); // ItemListener (Ch. 11)

        // RadioButtons for Spice Level (Ch. 10)
        JPanel spicePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rbMild = new JRadioButton("Mild", true);
        rbMedium = new JRadioButton("Medium");
        rbExtraSpicy = new JRadioButton("Spicy");
        spiceGroup = new ButtonGroup();
        spiceGroup.add(rbMild);
        spiceGroup.add(rbMedium);
        spiceGroup.add(rbExtraSpicy);
        rbMild.addItemListener(this);
        rbMedium.addItemListener(this);
        rbExtraSpicy.addItemListener(this);
        spicePanel.add(rbMild);
        spicePanel.add(rbMedium);
        spicePanel.add(rbExtraSpicy);

        // CheckBox for Takeaway (Ch. 10)
        chkTakeaway = new JCheckBox("Takeaway Box (+RM0.50)");
        chkTakeaway.addItemListener(this);

        // JTextArea for Optional Remarks (Ch. 10)
        txtNote = new JTextArea(2, 16);
        txtNote.setLineWrap(true);
        txtNote.setWrapStyleWord(true);
        JScrollPane noteScroll = new JScrollPane(txtNote);

        formPanel.add(new JLabel("Customer Name:"));
        formPanel.add(txtCustomerName);
        formPanel.add(new JLabel("Broth / Sauce:"));
        formPanel.add(cmbBroth);
        formPanel.add(new JLabel("Spice Level:"));
        formPanel.add(spicePanel);
        formPanel.add(new JLabel("Packaging:"));
        formPanel.add(chkTakeaway);
        formPanel.add(new JLabel("Remarks:"));
        formPanel.add(noteScroll);

        // Cart JList (Ch. 10 pp. 32-33)
        cartListModel = new DefaultListModel<BowlItem>();
        cartList = new JList<BowlItem>(cartListModel);
        cartList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane cartScroll = new JScrollPane(cartList);
        cartScroll.setBorder(BorderFactory.createTitledBorder("Picked Ingredients"));

        // Bottom Totals & Buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(6, 6));
        JPanel summaryPanel = new JPanel(new GridLayout(5, 1, 2, 2));

        lblTotalPieces = new JLabel("Total Pieces: 0 (Min 5 required)");
        lblFees = new JLabel("Broth / Takeaway Fee: RM 0.00");
        lblDiscount = new JLabel("Bundle Discount: -RM 0.00");
        lblGrandTotal = new JLabel("Grand Total: RM 0.00");
        lblGrandTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblStatusHint = new JLabel("Click food cards on the left to add to bowl.");
        lblStatusHint.setForeground(Color.DARK_GRAY);

        summaryPanel.add(lblTotalPieces);
        summaryPanel.add(lblFees);
        summaryPanel.add(lblDiscount);
        summaryPanel.add(lblGrandTotal);
        summaryPanel.add(lblStatusHint);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnEditQty = new JButton("Edit Qty");
        btnRemove = new JButton("Remove");
        btnCheckout = new JButton("Place Order");
        btnCheckout.setBackground(new Color(39, 174, 96));
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setFont(new Font("SansSerif", Font.BOLD, 13));

        btnEditQty.addActionListener(this);
        btnRemove.addActionListener(this);
        btnCheckout.addActionListener(this);

        btnPanel.add(btnEditQty);
        btnPanel.add(btnRemove);
        btnPanel.add(btnCheckout);

        bottomPanel.add(summaryPanel, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        rightPanel.add(formPanel, BorderLayout.NORTH);
        rightPanel.add(cartScroll, BorderLayout.CENTER);
        rightPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }

    private JPanel createGridContainer() {
        JPanel panel = new JPanel(new GridLayout(0, 3, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(250, 250, 252));
        return panel;
    }

    private void populateAllIngredientCards(String keyword) {
        gridAllPanel.removeAll();
        gridStuffedPanel.removeAll();
        gridFishBallPanel.removeAll();
        gridVegPanel.removeAll();
        gridNoodlePanel.removeAll();

        for (YTFItem item : menuItems) {
            if (!keyword.isEmpty() && !item.getItemName().toLowerCase().contains(keyword)) {
                continue;
            }
            gridAllPanel.add(createItemButton(item));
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
        revalidate();
        repaint();
    }

    private JButton createItemButton(YTFItem item) {
        String html = String.format(
                "<html><center><b>%s</b><br><font color='#555555'>[%s]</font><br>RM %.2f | Stock: %d</center></html>",
                item.getItemName(), item.getCategory(), item.calculateItemPrice(), item.getStockQty());
        JButton btn = new JButton(html);
        btn.setPreferredSize(new Dimension(160, 88));
        Color baseColor = getCategoryColor(item.getCategory());
        btn.setBackground(baseColor);
        btn.setFocusPainted(false);

        // ActionCommand stores item ID so actionPerformed() knows which food was
        // clicked
        btn.setActionCommand("ITEM:" + item.getItemId());
        btn.addActionListener(this);

        // MouseListener (Ch. 11) for hover color feedback
        btn.addMouseListener(new ItemHoverListener(btn, baseColor));
        return btn;
    }

    private Color getCategoryColor(String category) {
        switch (category) {
            case "Stuffed":
                return new Color(255, 235, 210);
            case "FishBall":
                return new Color(220, 240, 255);
            case "Vegetable":
                return new Color(220, 248, 225);
            case "Noodle":
                return new Color(252, 243, 207);
            default:
                return Color.WHITE;
        }
    }

    private YTFItem findItemById(String id) {
        for (YTFItem item : menuItems) {
            if (item.getItemId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    // ==================== EVENT HANDLERS (Ch. 11) ====================

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        String cmd = e.getActionCommand();

        // Check if user clicked a food ingredient button
        if (cmd != null && cmd.startsWith("ITEM:")) {
            String itemId = cmd.substring(5);
            YTFItem item = findItemById(itemId);
            if (item != null) {
                addItemToBowl(item);
            }
            return;
        }

        // Menu Bar actions
        if (source == miNewOrder || source == btnReset) {
            resetOrderWithConfirm();
        } else if (source == miExit) {
            System.exit(0);
        } else if (source == miReloadCsv) {
            menuItems = fileHandler.loadMenuFromCSV();
            populateAllIngredientCards(txtSearch.getText().trim().toLowerCase());
            JOptionPane.showMessageDialog(this, "Menu reloaded from data/menu.csv!");
        } else if (source == miClearSearch || source == btnClearSearch) {
            txtSearch.setText("");
            populateAllIngredientCards("");
        } else if (source == miOpenKitchen || source == btnKitchen) {
            kitchenFrame.setVisible(true);
        } else if (source == miRefreshKitchen) {
            kitchenFrame.refreshList();
            kitchenFrame.setVisible(true);
        } else if (source == miRules) {
            JOptionPane.showMessageDialog(this,
                    "1. Minimum " + YTFBowl.MIN_PIECES + " pieces per bowl.\n"
                            + "2. Pick 8+ pieces for RM0.80 off, 10+ pieces for RM1.50 off.\n"
                            + "3. Curry Laksa & Tomyam add RM1.50. Takeaway adds RM0.50.",
                    "YTF Express Rules", JOptionPane.INFORMATION_MESSAGE);
        } else if (source == miAbout) {
            JOptionPane.showMessageDialog(this,
                    "YTF Express Ordering System\nUTeM - Object Oriented Programming",
                    "About System", JOptionPane.INFORMATION_MESSAGE);
        }
        // Category Toolbar #2 -> CardLayout switches
        else if (source == btnCatAll) {
            cardLayout.show(cardPanel, "ALL");
        } else if (source == btnCatStuffed) {
            cardLayout.show(cardPanel, "STUFFED");
        } else if (source == btnCatFishBall) {
            cardLayout.show(cardPanel, "FISHBALL");
        } else if (source == btnCatVeg) {
            cardLayout.show(cardPanel, "VEG");
        } else if (source == btnCatNoodle) {
            cardLayout.show(cardPanel, "NOODLE");
        }
        // Cart buttons
        else if (source == btnEditQty) {
            editSelectedQuantity();
        } else if (source == btnRemove) {
            removeSelectedFromCart();
        } else if (source == btnCheckout) {
            handleCheckout();
        }
    }

    // ItemListener (Ch. 11 pp. 17-20): handles JComboBox, JRadioButton, JCheckBox
    @Override
    public void itemStateChanged(ItemEvent e) {
        if (currentBowl == null) {
            return;
        }
        Object source = e.getSource();
        if (source == cmbBroth && e.getStateChange() == ItemEvent.SELECTED) {
            currentBowl.setBrothType((String) cmbBroth.getSelectedItem());
        } else if (source == rbMild && rbMild.isSelected()) {
            currentBowl.setSpiceLevel("Mild");
        } else if (source == rbMedium && rbMedium.isSelected()) {
            currentBowl.setSpiceLevel("Medium");
        } else if (source == rbExtraSpicy && rbExtraSpicy.isSelected()) {
            currentBowl.setSpiceLevel("Extra Spicy");
        } else if (source == chkTakeaway) {
            currentBowl.setTakeaway(chkTakeaway.isSelected());
        }
        refreshCartUI();
    }

    // KeyListener (Ch. 11 pp. 27-32): live search and Escape shortcut
    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getSource() == txtSearch) {
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                txtSearch.setText("");
            }
            String keyword = txtSearch.getText().trim().toLowerCase();
            populateAllIngredientCards(keyword);
            if (!keyword.isEmpty()) {
                cardLayout.show(cardPanel, "ALL"); // Show matching results immediately
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
    }

    // ==================== BUSINESS METHODS ====================

    private void addItemToBowl(YTFItem item) {
        try {
            if (!item.isAvailable()) {
                throw new IllegalStateException(item.getItemName() + " is out of stock!");
            }
            item.reduceStock(1);
            currentBowl.addBowlItem(item); // Calls overloaded addBowlItem(YTFItem)
            populateAllIngredientCards(txtSearch.getText().trim().toLowerCase());
            refreshCartUI();
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Out of Stock", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Uses JOptionPane.showInputDialog (Ch. 3 p. 17)
    private void editSelectedQuantity() {
        try {
            int index = cartList.getSelectedIndex();
            if (index == -1) {
                throw new IllegalArgumentException("Please select an item in Picked Ingredients first.");
            }
            BowlItem selected = currentBowl.getItems().get(index);
            int maxAllowed = selected.getItem().getStockQty() + selected.getQuantity();

            String input = JOptionPane.showInputDialog(this,
                    "Enter new quantity for " + selected.getItem().getItemName()
                            + " (1 - " + maxAllowed + "):",
                    String.valueOf(selected.getQuantity()));

            if (input == null) {
                return; // User clicked Cancel
            }
            int newQty = Integer.parseInt(input.trim());
            if (newQty <= 0) {
                throw new IllegalArgumentException("Quantity must be at least 1.");
            }
            if (newQty > maxAllowed) {
                throw new IllegalArgumentException("Not enough stock! Maximum allowed: " + maxAllowed);
            }

            selected.getItem().setStockQty(maxAllowed - newQty);
            selected.setQuantity(newQty);
            populateAllIngredientCards(txtSearch.getText().trim().toLowerCase());
            refreshCartUI();
        } catch (NumberFormatException e) {
            // Specific exception MUST come before IllegalArgumentException (Ch. 16!)
            JOptionPane.showMessageDialog(this, "Please enter a valid whole number.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Edit Qty Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removeSelectedFromCart() {
        try {
            int index = cartList.getSelectedIndex();
            if (index == -1) {
                throw new IllegalArgumentException("Select an item in Picked Ingredients to remove.");
            }
            BowlItem removed = currentBowl.getItems().get(index);
            removed.getItem().setStockQty(removed.getItem().getStockQty() + removed.getQuantity());
            currentBowl.removeBowlItem(index);
            populateAllIngredientCards(txtSearch.getText().trim().toLowerCase());
            refreshCartUI();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Remove Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshCartUI() {
        cartListModel.clear();
        for (BowlItem bi : currentBowl.getItems()) {
            cartListModel.addElement(bi);
        }
        int pieces = currentBowl.getTotalPieces();
        lblTotalPieces
                .setText("Total Pieces: " + pieces + (pieces < YTFBowl.MIN_PIECES ? " (Min 5 required)" : " (OK)"));
        if (pieces < YTFBowl.MIN_PIECES) {
            lblTotalPieces.setForeground(new Color(192, 57, 43));
        } else {
            lblTotalPieces.setForeground(new Color(39, 174, 96));
        }
        double fees = currentBowl.getBrothSurcharge() + currentBowl.getTakeawayFee();
        lblFees.setText(String.format("Broth / Takeaway Fee: RM %.2f", fees));
        lblDiscount.setText(String.format("Bundle Discount: -RM %.2f", currentBowl.computeBundleDisc()));
        lblGrandTotal.setText(String.format("Grand Total: RM %.2f", currentBowl.calculateTotalBowlPrice()));
    }

    private void handleCheckout() {
        try {
            String custName = txtCustomerName.getText().trim();
            if (custName.isEmpty()) {
                throw new IllegalArgumentException("Please enter customer name.");
            }
            currentBowl.setBrothType((String) cmbBroth.getSelectedItem());
            currentBowl.setTakeaway(chkTakeaway.isSelected());
            currentBowl.setNotes(txtNote.getText().trim());

            Customer customer = new Customer("C-" + customerCounter, custName, currentBowl.getBowlId());
            customer.placeOrder(currentBowl); // Validates minimum 5 pieces

            // JOptionPane.showConfirmDialog (Ch. 3 p. 16)
            int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("Confirm order %s for %s?\nPieces: %d\nTotal: RM %.2f",
                            currentBowl.getBowlId(), custName, currentBowl.getTotalPieces(),
                            currentBowl.calculateTotalBowlPrice()),
                    "Confirm YTF Order", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                fileHandler.saveReceiptToTxt(currentBowl, customer);
                kitchenFrame.addOrder(currentBowl);

                // JOptionPane.showOptionDialog (Ch. 3 pp. 18-19)
                String[] options = { "Start New Order", "Open Kitchen Display" };
                int choice = JOptionPane.showOptionDialog(this,
                        "Order placed! Ticket: " + currentBowl.getBowlId()
                                + "\nReceipt saved to receipts/Receipt_" + currentBowl.getBowlId() + ".txt",
                        "Order Confirmed",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null, options, options[0]);

                if (choice == 1) {
                    kitchenFrame.setVisible(true);
                }

                // Prepare next bowl & reset form
                customerCounter++;
                currentBowl = new YTFBowl();
                resetFormControls();
                refreshCartUI();
            }
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Order Rule Error", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Input Validation", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to save receipt: " + e.getMessage(), "File Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + e.getMessage(), "System Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetOrderWithConfirm() {
        int res = JOptionPane.showConfirmDialog(this, "Clear all items in current bowl?", "Reset Bowl",
                JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            for (BowlItem bi : currentBowl.getItems()) {
                bi.getItem().setStockQty(bi.getItem().getStockQty() + bi.getQuantity());
            }
            currentBowl.clearItems();
            resetFormControls();
            populateAllIngredientCards(txtSearch.getText().trim().toLowerCase());
            refreshCartUI();
        }
    }

    private void resetFormControls() {
        formPanel.setBorder(BorderFactory.createTitledBorder("Bowl Customization (" + currentBowl.getBowlId() + ")"));
        cmbBroth.setSelectedIndex(0);
        rbMild.setSelected(true);
        chkTakeaway.setSelected(false);
        txtNote.setText("");
    }

    // Inner class implementing MouseListener (all 5 methods explicitly shown - Ch.
    // 11)
    private class ItemHoverListener implements MouseListener {
        private JButton button;
        private Color baseColor;

        public ItemHoverListener(JButton button, Color baseColor) {
            this.button = button;
            this.baseColor = baseColor;
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            button.setBackground(baseColor.darker());
        }

        @Override
        public void mouseExited(MouseEvent e) {
            button.setBackground(baseColor);
        }

        @Override
        public void mouseClicked(MouseEvent e) {
        }

        @Override
        public void mousePressed(MouseEvent e) {
        }

        @Override
        public void mouseReleased(MouseEvent e) {
        }
    }
}