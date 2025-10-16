
package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BillingWindow extends JFrame {
    private JComboBox<String> itemBox;
    private JTextField quantityField;
    private DefaultTableModel billModel;
    private JLabel totalLabel;

    public BillingWindow() {
        setTitle("💵 Billing System");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Load menu items
        itemBox = new JComboBox<>();
        loadMenuItems();

        quantityField = new JTextField("1", 5);
        JButton addButton = new JButton("Add to Bill");
        addButton.addActionListener(e -> addToBill());

        JButton saveBillBtn = new JButton("💾 Save Bill");
        saveBillBtn.addActionListener(e -> saveBillToDatabase());

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Select Item:"));
        topPanel.add(itemBox);
        topPanel.add(new JLabel("Qty:"));
        topPanel.add(quantityField);
        topPanel.add(addButton);
        topPanel.add(saveBillBtn);

        billModel = new DefaultTableModel(new String[]{"Item", "Qty", "Price", "Total"}, 0);
        JTable billTable = new JTable(billModel);

        totalLabel = new JLabel("Total: ₹0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(totalLabel, BorderLayout.WEST);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(billTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void loadMenuItems() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name FROM menu")) {
            while (rs.next()) {
                itemBox.addItem(rs.getString("name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addToBill() {
        String itemName = (String) itemBox.getSelectedItem();
        int qty;
        try {
            qty = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid quantity!");
            return;
        }

        double price = 0;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT price FROM menu WHERE name=?")) {
            ps.setString(1, itemName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                price = rs.getDouble("price");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        boolean found = false;
        for (int i = 0; i < billModel.getRowCount(); i++) {
            if (billModel.getValueAt(i, 0).equals(itemName)) {
                int existingQty = (int) billModel.getValueAt(i, 1);
                int newQty = existingQty + qty;
                double newTotal = price * newQty;
                billModel.setValueAt(newQty, i, 1);
                billModel.setValueAt(newTotal, i, 3);
                found = true;
                break;
            }
        }

        if (!found) {
            double total = price * qty;
            billModel.addRow(new Object[]{itemName, qty, price, total});
        }

        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (int i = 0; i < billModel.getRowCount(); i++) {
            total += (double) billModel.getValueAt(i, 3);
        }
        totalLabel.setText("Total: ₹" + String.format("%.2f", total));
    }

    private int getMenuIdByName(Connection conn, String name) throws SQLException {
        PreparedStatement ps = conn.prepareStatement("SELECT id FROM menu WHERE name=?");
        ps.setString(1, name);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getInt("id") : -1;
    }

    private void saveBillToDatabase() {
        double totalAmount = 0;
        for (int i = 0; i < billModel.getRowCount(); i++) {
            totalAmount += (double) billModel.getValueAt(i, 3);
        }

        if (billModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No items in the bill!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            PreparedStatement orderStmt = conn.prepareStatement(
                    "INSERT INTO orders (date, total) VALUES (datetime('now'), ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            orderStmt.setDouble(1, totalAmount);
            orderStmt.executeUpdate();

            ResultSet rs = orderStmt.getGeneratedKeys();
            int orderId = rs.next() ? rs.getInt(1) : -1;

            PreparedStatement itemStmt = conn.prepareStatement(
                    "INSERT INTO order_items (order_id, menu_id, quantity, subtotal) VALUES (?, ?, ?, ?)"
            );

            for (int i = 0; i < billModel.getRowCount(); i++) {
                String name = (String) billModel.getValueAt(i, 0);
                int qty = (int) billModel.getValueAt(i, 1);
                double subtotal = (double) billModel.getValueAt(i, 3);
                int menuId = getMenuIdByName(conn, name);

                itemStmt.setInt(1, orderId);
                itemStmt.setInt(2, menuId);
                itemStmt.setInt(3, qty);
                itemStmt.setDouble(4, subtotal);
                itemStmt.addBatch();
            }

            itemStmt.executeBatch();
            conn.commit();

            JOptionPane.showMessageDialog(this, "✅ Bill saved successfully!");
            billModel.setRowCount(0);
            updateTotal();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving bill: " + e.getMessage());
        }
    }
}
