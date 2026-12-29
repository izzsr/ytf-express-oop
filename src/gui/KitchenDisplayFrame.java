package gui;

import model.BowlItem;
import model.YTFBowl;
import util.FileHandler;
import util.IconManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;

/*
 * Secondary Form (Kitchen Display) with polished brand theme, icons,
 * live status counters, and Swing components from Ch. 10 & Ch. 11.
 */
public class KitchenDisplayFrame extends JFrame implements ActionListener, MouseListener {

    private static final Color BRAND_DARK = new Color(28, 78, 66);
    private static final Color CREAM_BG = new Color(255, 253, 248);

    private ArrayList<YTFBowl> activeOrders;
    private DefaultListModel<String> orderListModel;
    private JList<String> orderList;
    private JTextArea txtOrderDetails;
    private JLabel lblWaitingCount, lblBoilingCount, lblReadyCount;
    private JButton btnBoil, btnReady, btnDetails, btnRefresh;
    private FileHandler fileHandler;
    private IconManager iconManager;

    public KitchenDisplayFrame(FileHandler fileHandler, IconManager iconManager) {
        this.fileHandler = fileHandler;
        this.iconManager = iconManager;
        this.activeOrders = new ArrayList<YTFBowl>();

        setTitle("YTF Express - Kitchen & Blanching Display");
        setIconImage(iconManager.getAppLogoIcon(32).getImage());
        setSize(860, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(new Color(246, 248, 250));

        initUI();
        updateStatusCounts();
    }

    private void initUI() {
        // 1. Header Banner + Live Status Counter Strip (NORTH)
        JPanel northWrapper = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
        headerPanel.setBackground(BRAND_DARK);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel lblLogo = new JLabel(iconManager.getAppLogoIcon(38));
        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Kitchen Queue & Blanching Monitor");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        JLabel subtitle = new JLabel("Track boiling times and notify customers when ready");
        subtitle.setForeground(new Color(205, 232, 222));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        titleBox.add(title);
        titleBox.add(subtitle);

        headerPanel.add(lblLogo, BorderLayout.WEST);
        headerPanel.add(titleBox, BorderLayout.CENTER);

        // Live status summary counters strip
        JPanel statsStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        statsStrip.setBackground(new Color(238, 242, 245));
        statsStrip.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 218, 224)));

        lblWaitingCount = createBadgeLabel("Waiting: 0", new Color(211, 120, 48), new Color(255, 240, 222));
        lblBoilingCount = createBadgeLabel("Boiling: 0", new Color(41, 128, 185), new Color(225, 242, 255));
        lblReadyCount = createBadgeLabel("Ready: 0", new Color(39, 174, 96), new Color(224, 247, 232));

        statsStrip.add(lblWaitingCount);
        statsStrip.add(lblBoilingCount);
        statsStrip.add(lblReadyCount);

        northWrapper.add(headerPanel, BorderLayout.NORTH);
        northWrapper.add(statsStrip, BorderLayout.SOUTH);

        // 2. Active Orders List (CENTER)
        orderListModel = new DefaultListModel<String>();
        orderList = new JList<String>(orderListModel);
        orderList.setFont(new Font("Monospaced", Font.PLAIN, 13));
        orderList.setFixedCellHeight(28);
        orderList.setSelectionBackground(new Color(214, 236, 228));
        orderList.setSelectionForeground(new Color(20, 50, 42));
        orderList.addMouseListener(this);

        JScrollPane listScroll = new JScrollPane(orderList);
        listScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 8, 0, 0),
                BorderFactory.createTitledBorder("Active Bowl Tickets (Click a row to inspect)")));

        // 3. Order Details Panel (EAST)
        txtOrderDetails = new JTextArea(14, 28);
        txtOrderDetails.setEditable(false);
        txtOrderDetails.setBackground(CREAM_BG);
        txtOrderDetails.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtOrderDetails.setMargin(new Insets(10, 10, 10, 10));
        txtOrderDetails.setText("No ticket selected yet.\n\nOrders placed from the main\nwindow will appear here.");

        JScrollPane detailScroll = new JScrollPane(txtOrderDetails);
        detailScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 0, 8),
                BorderFactory.createTitledBorder("Ticket Details")));

        // 4. Kitchen Toolbar (SOUTH) -> Toolbar #3 for Rubric (> 2 Toolbars)
        JToolBar kitchenToolBar = new JToolBar();
        kitchenToolBar.setFloatable(false);
        kitchenToolBar.setBackground(new Color(242, 245, 247));
        kitchenToolBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 218, 224)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        btnBoil = createStyledButton("Set: Boiling/Blanching", iconManager.getActionIcon("BOIL"),
                new Color(255, 242, 228));
        btnReady = createStyledButton("Set: Ready for Pickup", iconManager.getActionIcon("READY"),
                new Color(228, 248, 235));
        btnDetails = createStyledButton("View Details", iconManager.getActionIcon("DETAILS"), Color.WHITE);
        btnRefresh = createStyledButton("Refresh", iconManager.getActionIcon("REFRESH"), Color.WHITE);

        btnBoil.addActionListener(this);
        btnReady.addActionListener(this);
        btnDetails.addActionListener(this);
        btnRefresh.addActionListener(this);

        kitchenToolBar.add(btnBoil);
        kitchenToolBar.addSeparator(new Dimension(8, 0));
        kitchenToolBar.add(btnReady);
        kitchenToolBar.addSeparator(new Dimension(8, 0));
        kitchenToolBar.add(btnDetails);
        kitchenToolBar.addSeparator(new Dimension(8, 0));
        kitchenToolBar.add(btnRefresh);

        add(northWrapper, BorderLayout.NORTH);
        add(listScroll, BorderLayout.CENTER);
        add(detailScroll, BorderLayout.EAST);
        add(kitchenToolBar, BorderLayout.SOUTH);
    }

    private JLabel createBadgeLabel(String text, Color fg, Color bg) {
        JLabel lbl = new JLabel("  " + text + "  ");
        lbl.setOpaque(true);
        lbl.setForeground(fg);
        lbl.setBackground(bg);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setBorder(BorderFactory.createLineBorder(fg, 1));
        return lbl;
    }

    private JButton createStyledButton(String text, ImageIcon icon, Color bg) {
        JButton btn = new JButton(text, icon);
        btn.setBackground(bg);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }

    public void addOrder(YTFBowl bowl) {
        activeOrders.add(bowl);
        refreshList();
        int lastIndex = activeOrders.size() - 1;
        orderList.setSelectedIndex(lastIndex);
        showSelectedOrderDetails();
    }

    public void refreshList() {
        orderListModel.clear();
        for (int i = 0; i < activeOrders.size(); i++) {
            YTFBowl b = activeOrders.get(i);
            String broth = b.getBrothType();
            if (broth.length() > 18) {
                broth = broth.substring(0, 18);
            }
            String rowText = String.format(" %-6s | %-18s | %2d pcs | %3ds | %s",
                    b.getBowlId(),
                    broth,
                    b.getTotalPieces(),
                    b.getEstimatedCookingTimeSec(),
                    b.getStatus());
            orderListModel.addElement(rowText);
        }
        updateStatusCounts();
    }

    private void updateStatusCounts() {
        int waiting = 0;
        int boiling = 0;
        int ready = 0;

        for (YTFBowl b : activeOrders) {
            if ("Waiting".equals(b.getStatus())) {
                waiting++;
            } else if ("Boiling/Blanching".equals(b.getStatus())) {
                boiling++;
            } else if ("Ready for Pickup".equals(b.getStatus())) {
                ready++;
            }
        }
        lblWaitingCount.setText("  Waiting: " + waiting + "  ");
        lblBoilingCount.setText("  Boiling: " + boiling + "  ");
        lblReadyCount.setText("  Ready: " + ready + "  ");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == btnBoil) {
            updateSelectedStatus("Boiling/Blanching");
        } else if (source == btnReady) {
            updateSelectedStatus("Ready for Pickup");
        } else if (source == btnDetails) {
            showSelectedOrderDetails();
        } else if (source == btnRefresh) {
            refreshList();
        }
    }

    private void showSelectedOrderDetails() {
        int index = orderList.getSelectedIndex();
        if (index == -1) {
            txtOrderDetails.setText("No ticket selected.");
            return;
        }
        YTFBowl b = activeOrders.get(index);
        String text = "";
        text += "Ticket ID   : " + b.getBowlId() + "\n";
        text += "Status      : " + b.getStatus() + "\n";
        text += "Broth/Sauce : " + b.getBrothType() + "\n";
        text += "Spice       : " + b.getSpiceLevel() + "\n";
        text += "Takeaway    : " + (b.isTakeaway() ? "Yes (+RM0.50)" : "No (Dine-in)") + "\n";
        text += "Est. Boil   : " + b.getEstimatedCookingTimeSec() + " sec\n";
        if (!b.getNotes().isEmpty()) {
            text += "Remarks     : " + b.getNotes() + "\n";
        }
        text += "----------------------------\n";
        text += "Ingredients:\n";
        for (BowlItem bi : b.getItems()) {
            text += String.format("- %s x%d (%ds)\n",
                    bi.getItem().getItemName(),
                    bi.getQuantity(),
                    bi.getItem().getCookingTimeSec());
        }
        txtOrderDetails.setText(text);
    }

    private void updateSelectedStatus(String newStatus) {
        try {
            int index = orderList.getSelectedIndex();
            if (index == -1) {
                throw new IllegalArgumentException("Please select an order ticket first.");
            }
            YTFBowl selected = activeOrders.get(index);
            selected.updateStatus(newStatus);
            refreshList();
            orderList.setSelectedIndex(index);
            showSelectedOrderDetails();

            if ("Ready for Pickup".equals(newStatus)) {
                Toolkit.getDefaultToolkit().beep(); // Audio notification
                fileHandler.logOrderToCSV(selected);
                JOptionPane.showMessageDialog(this,
                        "Ticket " + selected.getBowlId()
                                + " is READY FOR PICKUP!\nOrder logged to data/orders_log.csv.",
                        "Kitchen Notification", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Selection Required", JOptionPane.WARNING_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not log order to CSV: " + e.getMessage(), "File Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + e.getMessage(), "Kitchen Alert",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getSource() == orderList) {
            showSelectedOrderDetails();
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }
}