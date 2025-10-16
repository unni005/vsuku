package ui;

import db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MenuWindow extends JFrame {
    private DefaultTableModel tableModel;
    private JTable menuTable;

    public MenuWindow() {
        setTitle("🍽️ Menu Management");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Price"}, 0);
        menuTable = new JTable(tableModel);
        loadMenuItems();

        JButton addButton = new JButton("➕ Add Item");
        JButton updateButton = new JButton("✏️ Update Item");
        JButton deleteButton = new JButton("🗑️ Delete Item");

        addButton.addActionListener(e -> openAddItemDialog());
        updateButton.addActionListener(e -> openUpdateItemDialog());
        deleteButton.addActionListener(e -> deleteSelectedItem());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(addButton);
        bottomPanel.add(updateButton);
        bottomPanel.add(deleteButton);

        add(new JScrollPane(menuTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    // Load all menu items
    private void loadMenuItems() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM menu")) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Add new menu item
    private void openAddItemDialog() {
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();

        Object[] fields = {
                "Item Name:", nameField,
                "Item Price:", priceField
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Add Menu Item", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            double price;
            try {
                price = Double.parseDouble(priceField.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid price entered!");
                return;
            }

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Item name cannot be empty!");
                return;
            }

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT OR IGNORE INTO menu (name, price) VALUES (?, ?)")) {
                ps.setString(1, name);
                ps.setDouble(2, price);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Item added successfully!");
                loadMenuItems();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error adding item: " + ex.getMessage());
            }
        }
    }

    // Update selected item
    private void openUpdateItemDialog() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to update!");
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String currentName = (String) tableModel.getValueAt(selectedRow, 1);
        double currentPrice = (double) tableModel.getValueAt(selectedRow, 2);

        JTextField nameField = new JTextField(currentName);
        JTextField priceField = new JTextField(String.valueOf(currentPrice));

        Object[] fields = {
                "Update Name:", nameField,
                "Update Price:", priceField
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Update Menu Item", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String newName = nameField.getText().trim();
            double newPrice;
            try {
                newPrice = Double.parseDouble(priceField.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid price entered!");
                return;
            }

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE menu SET name=?, price=? WHERE id=?")) {
                ps.setString(1, newName);
                ps.setDouble(2, newPrice);
                ps.setInt(3, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Item updated successfully!");
                loadMenuItems();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error updating item: " + ex.getMessage());
            }
        }
    }

    // Delete selected item
    private void deleteSelectedItem() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete!");
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete \"" + name + "\"?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM menu WHERE id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "🗑️ Item deleted successfully!");
                loadMenuItems();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting item: " + ex.getMessage());
            }
        }
    }
}
