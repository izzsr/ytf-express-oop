package gui;

import model.YTFBowl;
import util.FileHandler;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

/*
 * KitchenDisplayFrame is our SECOND FORM (a separate window for kitchen staff).
 * 'extends JFrame' turns this class into a desktop GUI window.
 */
public class KitchenDisplayFrame extends JFrame {
    private ArrayList<YTFBowl> activeOrders; // List of orders currently in the kitchen
    private DefaultTableModel tableModel; // Holds the rows & columns data for the table
    private JTable orderTable; // The visual table shown on screen
    private FileHandler fileHandler;

    public KitchenDisplayFrame(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.activeOrders = new ArrayList<>();

        // Basic window settings
        setTitle("YTF Express - Kitchen & Blanching Display");
        setSize(760, 420);
        setLocationRelativeTo(null); // Center the window on screen
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE); // Hide instead of closing whole app
        setLayout(new BorderLayout(10, 10)); // Divide window into North, South, Center

        initUI(); // Build all buttons and tables
    }

    private void initUI() {
        // 1. TOP HEADER BAR
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(44, 62, 80)); // Dark blue-grey color
        JLabel title = new JLabel("  Kitchen Queue & Blanching Monitor");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(title, BorderLayout.WEST);

        // 2. BOTTOM TOOLBAR (with action buttons for kitchen staff)
        JToolBar kitchenToolBar = new JToolBar();
        kitchenToolBar.setFloatable(false); // Lock toolbar in place

        JButton btnBoil = new JButton("Set: Boiling/Blanching");
        JButton btnReady = new JButton("Set: Ready for Pickup");
        JButton btnRefresh = new JButton("Refresh");

        // EVENT HANDLING: Tell each button what to do when clicked
        btnBoil.addActionListener(e -> updateSelectedStatus("Boiling/Blanching"));
        btnReady.addActionListener(e -> updateSelectedStatus("Ready for Pickup"));
        btnRefresh.addActionListener(e -> refreshTable());

        kitchenToolBar.add(btnBoil);
        kitchenToolBar.addSeparator();
        kitchenToolBar.add(btnReady);
        kitchenToolBar.addSeparator();
        kitchenToolBar.add(btnRefresh);

        add(topPanel, BorderLayout.NORTH);
        add(kitchenToolBar, BorderLayout.SOUTH);

        // 3. CENTER TABLE (displays active orders)
        String[] columns = { "Ticket ID", "Broth / Sauce", "Spice", "Pieces", "Est. Cook (s)", "Status" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Stop users from typing directly inside the table cells
            }
        };
        orderTable = new JTable(tableModel);
        orderTable.setRowHeight(26);
        orderTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        // Put table inside a JScrollPane so it can scroll if there are many orders
        add(new JScrollPane(orderTable), BorderLayout.CENTER);
    }

    // Called by MainOrderingFrame whenever a customer places a new order
    public void addOrder(YTFBowl bowl) {
        activeOrders.add(bowl);
        refreshTable();
    }

    // Clears and redraws all rows in the kitchen table
    public void refreshTable() {
        tableModel.setRowCount(0); // Clear old rows
        for (YTFBowl b : activeOrders) {
            tableModel.addRow(new Object[] {
                    b.getBowlId(),
                    b.getBrothType(),
                    b.getSpiceLevel(),
                    b.getTotalPieces(),
                    b.getEstimatedCookingTimeSec() + "s",
                    b.getStatus()
            });
        }
    }

    // Changes the status of the row that the staff clicked on
    private void updateSelectedStatus(String newStatus) {
        try {
            int row = orderTable.getSelectedRow(); // Find which row is highlighted
            if (row == -1) { // -1 means no row was clicked
                throw new IllegalArgumentException("Please select an order row first.");
            }

            YTFBowl selected = activeOrders.get(row);
            selected.updateStatus(newStatus);
            refreshTable();

            // If food is ready, play a beep sound, save to CSV log, and show a popup
            if ("Ready for Pickup".equals(newStatus)) {
                Toolkit.getDefaultToolkit().beep(); // Audio alert
                fileHandler.logOrderToCSV(selected);
                JOptionPane.showMessageDialog(this,
                        "Ticket " + selected.getBowlId() + " is READY FOR PICKUP!\nOrder logged to CSV.",
                        "Kitchen Notification", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException | IOException ex) {
            // Show warning popup if no row was selected or file saving failed
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kitchen Alert", JOptionPane.WARNING_MESSAGE);
        }
    }
}