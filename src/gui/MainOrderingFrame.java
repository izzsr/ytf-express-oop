package gui;

import model.*;
import util.FileHandler;
import util.IconManager;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;

/*
 * Main Customer Ordering Form (Final Polished Version).
 * Uses only syllabus concepts:
 * - Containers/Layouts: JFrame, JPanel, BorderLayout, FlowLayout, GridLayout, CardLayout, JToolBar
 * - Controls: JMenuBar, JMenu, JMenuItem, JButton, JLabel, JTextField, JTextArea, JList, JComboBox, JRadioButton, JCheckBox, JOptionPane
 * - Added Features: ImageIcon food cards, app logo, toolbar icons, tooltips, audio beep, receipt preview
 * - Events: ActionListener, ItemListener, KeyListener, MouseListener
 * - Exceptions: try, multiple catch (specific -> general), throw/throws
 */
public class MainOrderingFrame extends JFrame implements ActionListener, ItemListener, KeyListener {

    // Cohesive brand color palette
    private static final Color BRAND_GREEN = new Color(28, 78, 66);
    private static final Color BRAND_EMERALD = new Color(39, 174, 96);
    private static final Color BG_LIGHT = new Color(246, 248, 250);
    private static final Color TOOLBAR_BG = new Color(241, 245, 248);

    private FileHandler fileHandler;
    private IconManager iconManager;
    private ArrayList<YTFItem> menuItems;
    private YTFBowl currentBowl;
    private KitchenDisplayFrame kitchenFrame;
    private int customerCounter = 1;
    private String activeCategory = "ALL";

    // Header badge
    private JLabel lblTicketBadge;

    // Menu Items (4 menus x 2 submenus)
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
        iconManager = new IconManager();
        menuItems = fileHandler.loadMenuFromCSV();
        kitchenFrame = new KitchenDisplayFrame(fileHandler, iconManager);
        currentBowl = new YTFBowl();

        setTitle("YTF Express: Yong Tau Foo Ordering System");
        setIconImage(iconManager.getAppLogoIcon(32).getImage());
        setSize(1160, 740);
        setMinimumSize(new Dimension(980, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(BG_LIGHT);

        createMenuBar();
        createHeaderAndTopToolBar();
        createMainWorkspace();
        highlightCategoryButton("ALL");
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

    // Brand Header Banner + Toolbar #1 stacked neatly at the top
    private void createHeaderAndTopToolBar() {
        JPanel northContainer = new JPanel(new BorderLayout());

        // --- Brand Header Banner ---
        JPanel headerPanel = new JPanel(new BorderLayout(12, 0));
        headerPanel.setBackground(BRAND_GREEN);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel lblLogo = new JLabel(iconManager.getAppLogoIcon(44));
        JPanel brandTextPanel = new JPanel(new GridLayout(2, 1));
        brandTextPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("YTF Express");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel lblSubtitle = new JLabel(
                "Fresh Custom Yong Tau Foo  |  Minimum 5 pieces per bowl  |  Bundle discounts at 8+ & 10+ pcs");
        lblSubtitle.setForeground(new Color(205, 232, 222));
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        brandTextPanel.add(lblTitle);
        brandTextPanel.add(lblSubtitle);

        lblTicketBadge = new JLabel("  Ticket: " + currentBowl.getBowlId() + "  ");
        lblTicketBadge.setOpaque(true);
        lblTicketBadge.setBackground(new Color(255, 244, 214));
        lblTicketBadge.setForeground(BRAND_GREEN);
        lblTicketBadge.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTicketBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 176, 80), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(lblTicketBadge);

        headerPanel.add(lblLogo, BorderLayout.WEST);
        headerPanel.add(brandTextPanel, BorderLayout.CENTER);
        headerPanel.add(badgeWrapper, BorderLayout.EAST);

        // --- Toolbar #1: Quick Search & Actions ---
        JToolBar topToolBar = new JToolBar();
        topToolBar.setFloatable(false);
        topToolBar.setBackground(TOOLBAR_BG);
        topToolBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 218, 224)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        JLabel lblSearch = new JLabel("Quick Search (Esc to clear): ");
        lblSearch.setFont(new Font("SansSerif", Font.BOLD, 12));
        topToolBar.add(lblSearch);

        txtSearch = new JTextField(18);
        txtSearch.setMaximumSize(new Dimension(210, 28));
        txtSearch.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSearch.addKeyListener(this); // KeyListener (Ch. 11)
        topToolBar.add(txtSearch);

        topToolBar.addSeparator(new Dimension(6, 0));
        btnClearSearch = createToolbarButton("Clear Search", iconManager.getActionIcon("CLEAR"));
        btnClearSearch.addActionListener(this);
        topToolBar.add(btnClearSearch);

        topToolBar.addSeparator(new Dimension(14, 0));
        btnKitchen = createToolbarButton("Kitchen Display", iconManager.getActionIcon("KITCHEN"));
        btnKitchen.addActionListener(this);
        topToolBar.add(btnKitchen);

        topToolBar.addSeparator(new Dimension(6, 0));
        btnReset = createToolbarButton("Clear Bowl", iconManager.getActionIcon("REMOVE"));
        btnReset.addActionListener(this);
        topToolBar.add(btnReset);

        northContainer.add(headerPanel, BorderLayout.NORTH);
        northContainer.add(topToolBar, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);
    }

    private JButton createToolbarButton(String text, ImageIcon icon) {
        JButton btn = new JButton(text, icon);
        btn.setBackground(Color.WHITE);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return btn;
    }

    private void createMainWorkspace() {
        // --- LEFT SIDE: Category Toolbar #2 + CardLayout Menu ---
        JPanel leftPanel = new JPanel(new BorderLayout(0, 0));
        leftPanel.setBackground(BG_LIGHT);

        JToolBar categoryToolBar = new JToolBar();
        categoryToolBar.setFloatable(false);
        categoryToolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 6));
        categoryToolBar.setBackground(new Color(233, 239, 243));
        categoryToolBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 218, 224)));

        JLabel lblCat = new JLabel(" Category: ");
        lblCat.setFont(new Font("SansSerif", Font.BOLD, 12));
        categoryToolBar.add(lblCat);

        btnCatAll = createCategoryButton("All Items");
        btnCatStuffed = createCategoryButton("Stuffed");
        btnCatFishBall = createCategoryButton("Fish Balls");
        btnCatVeg = createCategoryButton("Vegetables");
        btnCatNoodle = createCategoryButton("Noodles");

        categoryToolBar.add(btnCatAll);
        categoryToolBar.add(btnCatStuffed);
        categoryToolBar.add(btnCatFishBall);
        categoryToolBar.add(btnCatVeg);
        categoryToolBar.add(btnCatNoodle);

        // CardLayout container (Ch. 10)
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        gridAllPanel = createGridContainer();
        gridStuffedPanel = createGridContainer();
        gridFishBallPanel = createGridContainer();
        gridVegPanel = createGridContainer();
        gridNoodlePanel = createGridContainer();

        cardPanel.add(wrapGridInScroll(gridAllPanel), "ALL");
        cardPanel.add(wrapGridInScroll(gridStuffedPanel), "STUFFED");
        cardPanel.add(wrapGridInScroll(gridFishBallPanel), "FISHBALL");
        cardPanel.add(wrapGridInScroll(gridVegPanel), "VEG");
        cardPanel.add(wrapGridInScroll(gridNoodlePanel), "NOODLE");

        populateAllIngredientCards("");

        leftPanel.add(categoryToolBar, BorderLayout.NORTH);
        leftPanel.add(cardPanel, BorderLayout.CENTER);

        // --- RIGHT SIDE: Order Customization, Cart JList, & Checkout ---
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setPreferredSize(new Dimension(435, 0));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(210, 218, 224)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        // Top Form Panel
        formPanel = new JPanel(new GridLayout(5, 2, 6, 6));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(createSectionBorder("Bowl Customization (" + currentBowl.getBowlId() + ")"));

        txtCustomerName = new JTextField("Walk-in Guest");
        txtCustomerName.setFont(new Font("SansSerif", Font.PLAIN, 13));

        cmbBroth = new JComboBox<String>(new String[] {
                "Clear Soup",
                "Curry Laksa (+RM1.50)",
                "Tomyam (+RM1.50)",
                "Dry Sweet & Chili Sauce"
        });
        cmbBroth.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cmbBroth.addItemListener(this);

        JPanel spicePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        spicePanel.setBackground(Color.WHITE);
        rbMild = new JRadioButton("Mild", true);
        rbMedium = new JRadioButton("Med");
        rbExtraSpicy = new JRadioButton("Spicy");
        rbMild.setBackground(Color.WHITE);
        rbMedium.setBackground(Color.WHITE);
        rbExtraSpicy.setBackground(Color.WHITE);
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

        chkTakeaway = new JCheckBox("Takeaway Box (+RM0.50)");
        chkTakeaway.setBackground(Color.WHITE);
        chkTakeaway.addItemListener(this);

        txtNote = new JTextArea(2, 16);
        txtNote.setLineWrap(true);
        txtNote.setWrapStyleWord(true);
        txtNote.setFont(new Font("SansSerif", Font.PLAIN, 12));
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

        // Cart JList
        cartListModel = new DefaultListModel<BowlItem>();
        cartList = new JList<BowlItem>(cartListModel);
        cartList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        cartList.setFixedCellHeight(24);
        cartList.setBackground(new Color(255, 253, 248));
        cartList.setSelectionBackground(new Color(214, 236, 228));
        cartList.setSelectionForeground(new Color(20, 50, 42));

        JScrollPane cartScroll = new JScrollPane(cartList);
        cartScroll.setBorder(createSectionBorder("Picked Ingredients"));

        // Bottom Totals & Action Buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBackground(Color.WHITE);

        JPanel summaryPanel = new JPanel(new GridLayout(5, 1, 2, 3));
        summaryPanel.setBackground(new Color(246, 249, 248));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 222, 215), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        lblTotalPieces = new JLabel("Total Pieces: 0 / 5 min");
        lblTotalPieces.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblFees = new JLabel("Broth / Takeaway Fee: RM 0.00");
        lblFees.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDiscount = new JLabel("Bundle Discount: -RM 0.00");
        lblDiscount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblGrandTotal = new JLabel("Grand Total: RM 0.00");
        lblGrandTotal.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblGrandTotal.setForeground(BRAND_GREEN);
        lblStatusHint = new JLabel("Hover cards to inspect cooking time.");
        lblStatusHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblStatusHint.setForeground(new Color(100, 110, 118));

        summaryPanel.add(lblTotalPieces);
        summaryPanel.add(lblFees);
        summaryPanel.add(lblDiscount);
        summaryPanel.add(lblGrandTotal);
        summaryPanel.add(lblStatusHint);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setBackground(Color.WHITE);

        btnEditQty = createToolbarButton("Edit Qty", iconManager.getActionIcon("EDIT"));
        btnRemove = createToolbarButton("Remove", iconManager.getActionIcon("REMOVE"));
        btnCheckout = new JButton("Place Order", iconManager.getActionIcon("CHECKOUT"));
        btnCheckout.setBackground(BRAND_EMERALD);
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setOpaque(true);
        btnCheckout.setFocusPainted(false);
        btnCheckout.setCursor(new Cursor(Cursor.HAND_CURSOR));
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

    private JButton createCategoryButton(String text) {
        JButton btn = new JButton(text);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.addActionListener(this);
        return btn;
    }

    private void highlightCategoryButton(String categoryKey) {
        activeCategory = categoryKey;
        JButton[] buttons = { btnCatAll, btnCatStuffed, btnCatFishBall, btnCatVeg, btnCatNoodle };
        String[] keys = { "ALL", "STUFFED", "FISHBALL", "VEG", "NOODLE" };

        for (int i = 0; i < buttons.length; i++) {
            if (keys[i].equals(categoryKey)) {
                buttons[i].setBackground(BRAND_GREEN);
                buttons[i].setForeground(Color.WHITE);
            } else {
                buttons[i].setBackground(Color.WHITE);
                buttons[i].setForeground(new Color(45, 55, 65));
            }
        }
    }

    private Border createSectionBorder(String title) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 224), 1), title);
        tb.setTitleFont(new Font("SansSerif", Font.BOLD, 12));
        tb.setTitleColor(BRAND_GREEN);
        return BorderFactory.createCompoundBorder(tb, BorderFactory.createEmptyBorder(4, 6, 6, 6));
    }

    private JScrollPane wrapGridInScroll(JPanel gridPanel) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_LIGHT);
        wrapper.add(gridPanel, BorderLayout.NORTH); // Keeps cards neat at top (never stretched tall!)
        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel createGridContainer() {
        JPanel panel = new JPanel(new GridLayout(0, 3, 12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(BG_LIGHT);
        return panel;
    }

    private void populateAllIngredientCards(String keyword) {
        gridAllPanel.removeAll();
        gridStuffedPanel.removeAll();
        gridFishBallPanel.removeAll();
        gridVegPanel.removeAll();
        gridNoodlePanel.removeAll();

        int shownCount = 0;
        for (YTFItem item : menuItems) {
            if (!keyword.isEmpty() && !item.getItemName().toLowerCase().contains(keyword)) {
                continue;
            }
            shownCount++;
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

        if (shownCount == 0) {
            JLabel lblEmpty = new JLabel("No ingredients match \"" + keyword + "\". Press Esc to reset.",
                    SwingConstants.CENTER);
            lblEmpty.setForeground(new Color(120, 130, 140));
            lblEmpty.setFont(new Font("SansSerif", Font.ITALIC, 13));
            gridAllPanel.add(lblEmpty);
        }

        revalidate();
        repaint();
    }

    private JButton createItemButton(YTFItem item) {
        // Color-coded stock text
        String stockHtml;
        if (item.getStockQty() <= 0) {
            stockHtml = "<font color='#C0392B'><b>OUT OF STOCK</b></font>";
        } else if (item.getStockQty() <= 5) {
            stockHtml = "<font color='#D35400'><b>Low: " + item.getStockQty() + "</b></font>";
        } else {
            stockHtml = "<font color='#55606B'>Stock: " + item.getStockQty() + "</font>";
        }

        String html = String.format(
                "<html><center><b>%s</b><br><font color='#1C4E42'><b>RM %.2f</b></font> &nbsp;|&nbsp; %s</center></html>",
                item.getItemName(), item.calculateItemPrice(), stockHtml);

        // Attach ImageIcon (real photo from images/ OR custom-drawn fallback!)
        ImageIcon icon = iconManager.getItemIcon(item.getItemId(), item.getCategory());
        JButton btn = new JButton(html, icon);
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        btn.setIconTextGap(6);
        btn.setPreferredSize(new Dimension(170, 122));

        Color baseColor = item.isAvailable() ? getCategoryColor(item.getCategory()) : new Color(230, 232, 236);
        Color borderColor = item.isAvailable() ? getCategoryBorderColor(item.getCategory()) : new Color(190, 195, 200);

        btn.setBackground(baseColor);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(item.isAvailable() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1),
                BorderFactory.createEmptyBorder(8, 6, 8, 6)));

        // Tooltip displays polymorphic cooking time & subclass detail!
        btn.setToolTipText(buildItemTooltip(item));

        btn.setActionCommand("ITEM:" + item.getItemId());
        btn.addActionListener(this);
        btn.addMouseListener(new ItemHoverListener(btn, baseColor, borderColor, item.isAvailable()));
        return btn;
    }

    private String buildItemTooltip(YTFItem item) {
        String extra = "";
        if (item instanceof StuffedItem) {
            StuffedItem s = (StuffedItem) item;
            extra = "Filling: " + s.getFillingType() + (s.isFried() ? " (Fried +RM0.30)" : " (Fresh)");
        } else if (item instanceof FishBallItem) {
            FishBallItem f = (FishBallItem) item;
            extra = "Texture: " + f.getTextureType() + (f.isJumbo() ? " (Jumbo +RM0.50)" : " (Regular)");
        } else if (item instanceof VegetableItem) {
            VegetableItem v = (VegetableItem) item;
            extra = v.isLeafy() ? "Leafy Vegetable (Quick blanch)" : "Firm Vegetable";
        } else if (item instanceof NoodleBase) {
            NoodleBase n = (NoodleBase) item;
            extra = "Type: " + n.getNoodleType() + (n.isExtraPortion() ? " (Extra +RM1.00)" : " (Regular)");
        }
        return item.getCategory() + "  |  Est. Cook: " + item.getCookingTimeSec() + "s  |  " + extra;
    }

    private Color getCategoryColor(String category) {
        switch (category) {
            case "Stuffed":
                return new Color(255, 240, 222);
            case "FishBall":
                return new Color(226, 243, 255);
            case "Vegetable":
                return new Color(228, 248, 232);
            case "Noodle":
                return new Color(255, 246, 214);
            default:
                return Color.WHITE;
        }
    }

    private Color getCategoryBorderColor(String category) {
        switch (category) {
            case "Stuffed":
                return new Color(230, 178, 120);
            case "FishBall":
                return new Color(130, 188, 232);
            case "Vegetable":
                return new Color(122, 200, 138);
            case "Noodle":
                return new Color(224, 194, 98);
            default:
                return new Color(200, 205, 210);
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

        if (cmd != null && cmd.startsWith("ITEM:")) {
            YTFItem item = findItemById(cmd.substring(5));
            if (item != null) {
                addItemToBowl(item);
            }
            return;
        }

        if (source == miNewOrder || source == btnReset) {
            resetOrderWithConfirm();
        } else if (source == miExit) {
            System.exit(0);
        } else if (source == miReloadCsv) {
            menuItems = fileHandler.loadMenuFromCSV();
            populateAllIngredientCards(txtSearch.getText().trim().toLowerCase());
            JOptionPane.showMessageDialog(this, "Menu reloaded from data/menu.csv!", "Menu Reloaded",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if (source == miClearSearch || source == btnClearSearch) {
            txtSearch.setText("");
            populateAllIngredientCards("");
            cardLayout.show(cardPanel, activeCategory);
        } else if (source == miOpenKitchen || source == btnKitchen) {
            kitchenFrame.setVisible(true);
        } else if (source == miRefreshKitchen) {
            kitchenFrame.refreshList();
            kitchenFrame.setVisible(true);
        } else if (source == miRules) {
            JOptionPane.showMessageDialog(this,
                    "1. Minimum " + YTFBowl.MIN_PIECES + " pieces per bowl.\n"
                            + "2. Pick 8+ pieces for RM0.80 off, 10+ pieces for RM1.50 off.\n"
                            + "3. Curry Laksa & Tomyam add RM1.50.\n"
                            + "4. Takeaway box adds RM0.50.",
                    "YTF Express Rules", JOptionPane.INFORMATION_MESSAGE);
        } else if (source == miAbout) {
            JOptionPane.showMessageDialog(this,
                    "YTF Express: Yong Tau Foo Ordering System\n"
                            + "Final Build  •  UTeM Object Oriented Programming\n"
                            + "Drop custom photos named <ID>.png (e.g., ST01.png) into images/ anytime!",
                    "About YTF Express", JOptionPane.INFORMATION_MESSAGE, iconManager.getAppLogoIcon(48));
        } else if (source == btnCatAll) {
            cardLayout.show(cardPanel, "ALL");
            highlightCategoryButton("ALL");
        } else if (source == btnCatStuffed) {
            cardLayout.show(cardPanel, "STUFFED");
            highlightCategoryButton("STUFFED");
        } else if (source == btnCatFishBall) {
            cardLayout.show(cardPanel, "FISHBALL");
            highlightCategoryButton("FISHBALL");
        } else if (source == btnCatVeg) {
            cardLayout.show(cardPanel, "VEG");
            highlightCategoryButton("VEG");
        } else if (source == btnCatNoodle) {
            cardLayout.show(cardPanel, "NOODLE");
            highlightCategoryButton("NOODLE");
        } else if (source == btnEditQty) {
            editSelectedQuantity();
        } else if (source == btnRemove) {
            removeSelectedFromCart();
        } else if (source == btnCheckout) {
            handleCheckout();
        }
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
        if (currentBowl == null || cartListModel == null) {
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

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getSource() == txtSearch) {
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                txtSearch.setText("");
            }
            String keyword = txtSearch.getText().trim().toLowerCase();
            populateAllIngredientCards(keyword);
            if (!keyword.isEmpty()) {
                cardLayout.show(cardPanel, "ALL");
                highlightCategoryButton("ALL");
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
            currentBowl.addBowlItem(item);
            populateAllIngredientCards(txtSearch.getText().trim().toLowerCase());
            refreshCartUI();
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Out of Stock", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
        }
    }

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
                return;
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
        if (pieces < YTFBowl.MIN_PIECES) {
            lblTotalPieces.setText("Total Pieces: " + pieces + " / " + YTFBowl.MIN_PIECES + " min required");
            lblTotalPieces.setForeground(new Color(192, 57, 43));
            lblStatusHint.setText("Add " + (YTFBowl.MIN_PIECES - pieces) + " more piece(s) to checkout.");
        } else if (pieces >= YTFBowl.BUNDLE_TIER_2) {
            lblTotalPieces.setText("Total Pieces: " + pieces + " (Best Bundle Discount!)");
            lblTotalPieces.setForeground(BRAND_EMERALD);
            lblStatusHint.setText("RM1.50 bundle discount applied!");
        } else if (pieces >= YTFBowl.BUNDLE_TIER_1) {
            lblTotalPieces.setText("Total Pieces: " + pieces + " (Bundle Discount Active!)");
            lblTotalPieces.setForeground(BRAND_EMERALD);
            lblStatusHint.setText("Add " + (YTFBowl.BUNDLE_TIER_2 - pieces) + " more for RM1.50 off!");
        } else {
            lblTotalPieces.setText("Total Pieces: " + pieces + " (Ready to order!)");
            lblTotalPieces.setForeground(BRAND_EMERALD);
            lblStatusHint.setText("Add " + (YTFBowl.BUNDLE_TIER_1 - pieces) + " more for RM0.80 off.");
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
            customer.placeOrder(currentBowl);

            int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("Confirm order %s for %s?\nPieces: %d\nEst. Cook Time: %d sec\nTotal: RM %.2f",
                            currentBowl.getBowlId(), custName, currentBowl.getTotalPieces(),
                            currentBowl.getEstimatedCookingTimeSec(), currentBowl.calculateTotalBowlPrice()),
                    "Confirm YTF Order", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                fileHandler.saveReceiptToTxt(currentBowl, customer);
                kitchenFrame.addOrder(currentBowl);
                Toolkit.getDefaultToolkit().beep(); // Gentle checkout confirmation sound

                // Polished scrollable Receipt Preview Dialog
                JTextArea previewArea = new JTextArea(fileHandler.formatReceiptText(currentBowl, customer), 18, 42);
                previewArea.setEditable(false);
                previewArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                previewArea.setBackground(new Color(255, 253, 248));
                previewArea.setMargin(new Insets(10, 10, 10, 10));
                JScrollPane previewScroll = new JScrollPane(previewArea);

                String[] options = { "Start New Order", "Open Kitchen Display" };
                int choice = JOptionPane.showOptionDialog(this,
                        previewScroll,
                        "Order Confirmed  •  Saved to receipts/Receipt_" + currentBowl.getBowlId() + ".txt",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        iconManager.getAppLogoIcon(40),
                        options, options[0]);

                if (choice == 1) {
                    kitchenFrame.setVisible(true);
                }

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
        lblTicketBadge.setText("  Ticket: " + currentBowl.getBowlId() + "  ");
        formPanel.setBorder(createSectionBorder("Bowl Customization (" + currentBowl.getBowlId() + ")"));
        cmbBroth.setSelectedIndex(0);
        rbMild.setSelected(true);
        chkTakeaway.setSelected(false);
        txtNote.setText("");
    }

    // Inner class implementing MouseListener (all 5 methods shown - Ch. 11)
    private class ItemHoverListener implements MouseListener {
        private JButton button;
        private Color baseColor;
        private Color borderColor;
        private boolean available;

        public ItemHoverListener(JButton button, Color baseColor, Color borderColor, boolean available) {
            this.button = button;
            this.baseColor = baseColor;
            this.borderColor = borderColor;
            this.available = available;
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            if (!available) {
                return;
            }
            button.setBackground(baseColor.darker());
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BRAND_GREEN, 2),
                    BorderFactory.createEmptyBorder(7, 5, 7, 5)));
        }

        @Override
        public void mouseExited(MouseEvent e) {
            button.setBackground(baseColor);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(borderColor, 1),
                    BorderFactory.createEmptyBorder(8, 6, 8, 6)));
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