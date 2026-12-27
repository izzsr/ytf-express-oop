package gui;

import model.BowlItem;
import model.YTFBowl;
import util.FileHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;

/*
 * Secondary Form (Kitchen Display) using Swing components from Ch. 10 & Ch. 11:
 * JFrame, JPanel, JToolBar, JList, JTextArea, JButton, ActionListener, MouseListener.
 */
public class KitchenDisplayFrame extends JFrame implements ActionListener, MouseListener {

    private ArrayList<YTFBowl> activeOrders;
    private DefaultListModel<String> orderListModel;
    private JList<String> orderList;
    private JTextArea txtOrderDetails;
    private JButton btnBoil, btnReady, btnDetails, btnRefresh;
    private FileHandler fileHandler;

    public KitchenDisplayFrame(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.activeOrders = new ArrayList<YTFBowl>();

        setTitle("YTF Express - Kitchen & Blanching Display");
        setSize(820, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        initUI();
    }

    private void initUI() {
        // 1. Header Panel (NORTH)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(44, 62, 80));
        JLabel title = new JLabel("  Kitchen Queue & Blanching Monitor");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(title, BorderLayout.WEST);

        // 2. Active Orders List (CENTER) using JList (Ch. 10)
        orderListModel = new DefaultListModel<String>();
        orderList = new JList<String>(orderListModel);
        orderList.setFont(new Font("Monospaced", Font.PLAIN, 13));
        orderList.addMouseListener(this); // Mouse click shows order details
        JScrollPane listScroll = new JScrollPane(orderList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Active Bowl Tickets (Click to inspect)"));

        // 3. Order Details Box (EAST) using JTextArea (Ch. 10)
        txtOrderDetails = new JTextArea(14, 26);
        txtOrderDetails.setEditable(false);
        txtOrderDetails.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtOrderDetails.setText("Select a ticket on the left\nto view ingredients & cooking time.");
        JScrollPane detailScroll = new JScrollPane(txtOrderDetails);
        detailScroll.setBorder(BorderFactory.createTitledBorder("Ticket Details"));

        // 4. Kitchen Toolbar (SOUTH) -> Toolbar #3 for Rubric (> 2 Toolbars)
        JToolBar kitchenToolBar = new JToolBar();
        kitchenToolBar.setFloatable(false);

        btnBoil = new JButton("Set: Boiling/Blanching");
        btnReady = new JButton("Set: Ready for Pickup");
        btnDetails = new JButton("View Details");
        btnRefresh = new JButton("Refresh");

        btnBoil.addActionListener(this);
        btnReady.addActionListener(this);
        btnDetails.addActionListener(this);
        btnRefresh.addActionListener(this);

        kitchenToolBar.add(btnBoil);
        kitchenToolBar.addSeparator();
        kitchenToolBar.add(btnReady);
        kitchenToolBar.addSeparator();
        kitchenToolBar.add(btnDetails);
        kitchenToolBar.addSeparator();
        kitchenToolBar.add(btnRefresh);

        add(topPanel, BorderLayout.NORTH);
        add(listScroll, BorderLayout.CENTER);
        add(detailScroll, BorderLayout.EAST);
        add(kitchenToolBar, BorderLayout.SOUTH);
    }

    public void addOrder(YTFBowl bowl) {
        activeOrders.add(bowl);
        refreshList();
    }

    public void refreshList() {
        orderListModel.clear();
        for (int i = 0; i < activeOrders.size(); i++) {
            YTFBowl b = activeOrders.get(i);
            String rowText = String.format("%-6s | %-18s | %2d pcs | %3ds | %s",
                    b.getBowlId(),
                    b.getBrothType().length() > 18 ? b.getBrothType().substring(0, 18) : b.getBrothType(),
                    b.getTotalPieces(),
                    b.getEstimatedCookingTimeSec(),
                    b.getStatus());
            orderListModel.addElement(rowText);
        }
    }

    // Event Delegation Model (Ch. 11): handles all button clicks in this window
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
        text += "Takeaway    : " + (b.isTakeaway() ? "Yes" : "No") + "\n";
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
                Toolkit.getDefaultToolkit().beep(); // Audio alert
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

    // MOUSE LISTENER METHODS (Ch. 11)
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