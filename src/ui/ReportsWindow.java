
package ui;

import db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportsWindow extends JFrame {
    private DefaultTableModel tableModel;
    private JTable billTable;
    private JComboBox<String> filterBox;

    public ReportsWindow() {
        setTitle("📊 Reports - Daily / Weekly / Monthly Bills");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Top panel with filter
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Filter: "));
        filterBox = new JComboBox<>(new String[]{"Today", "This Week", "This Month"});
        JButton filterBtn = new JButton("Apply");
        filterBtn.addActionListener(e -> loadBills());
        topPanel.add(filterBox);
        topPanel.add(filterBtn);

        JButton viewDetailsBtn = new JButton("View Details");
        viewDetailsBtn.addActionListener(e -> showOrderDetails());
        topPanel.add(viewDetailsBtn);

        JButton deleteBtn = new JButton("🗑️ Delete Report");
        deleteBtn.addActionListener(e -> deleteSelectedReport());
        topPanel.add(deleteBtn);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Order ID", "Date", "Total"}, 0);
        billTable = new JTable(tableModel);
        add(new JScrollPane(billTable), BorderLayout.CENTER);

        loadBills();
        setVisible(true);
    }

    private void loadBills() {
        tableModel.setRowCount(0);

        String filter = (String) filterBox.getSelectedItem();
        String query = "SELECT * FROM orders WHERE 1=1";

        switch (filter) {
            case "Today":
                query += " AND date(date) = date('now')";
                break;
            case "This Week":
                query += " AND strftime('%W', date) = strftime('%W', 'now')";
                break;
            case "This Month":
                query += " AND strftime('%m', date) = strftime('%m', 'now')";
                break;
        }

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("date"),
                        rs.getDouble("total")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading bills: " + e.getMessage());
        }
    }

    private void showOrderDetails() {
        int selectedRow = billTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bill first!");
            return;
        }

        int orderId = (int) tableModel.getValueAt(selectedRow, 0);
        DefaultTableModel detailsModel = new DefaultTableModel(new String[]{"Item", "Qty", "Price", "Subtotal"}, 0);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT m.name, oi.quantity, m.price, oi.subtotal " +
                             "FROM order_items oi JOIN menu m ON oi.menu_id = m.id " +
                             "WHERE oi.order_id = ?"
             )) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                detailsModel.addRow(new Object[]{
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getDouble("subtotal")
                });
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        JTable detailsTable = new JTable(detailsModel);
        JOptionPane.showMessageDialog(this, new JScrollPane(detailsTable),
                "Bill Details (Order #" + orderId + ")", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedReport() {
        int selectedRow = billTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a report to delete!");
            return;
        }

        int orderId = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Order #" + orderId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false); // Transaction start

                // Delete related order items first
                try (PreparedStatement psItems = conn.prepareStatement("DELETE FROM order_items WHERE order_id = ?")) {
                    psItems.setInt(1, orderId);
                    psItems.executeUpdate();
                }

                // Delete the main order
                try (PreparedStatement psOrder = conn.prepareStatement("DELETE FROM orders WHERE id = ?")) {
                    psOrder.setInt(1, orderId);
                    psOrder.executeUpdate();
                }

                conn.commit(); // Commit transaction
                JOptionPane.showMessageDialog(this, "🗑️ Report deleted successfully!");
                loadBills();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting report: " + ex.getMessage());
            }
        }
    }
}
