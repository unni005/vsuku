package ui;

import javax.swing.*;
import java.awt.*;
import db.DBInitializer;

public class Dashboard extends JFrame {

    public Dashboard() {
        setTitle(" Restaurant Dashboard");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());



        // ===== Header =====
        JLabel header = new JLabel(" My Restaurant", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 30));
        header.setOpaque(true);
        header.setBackground(new Color(52, 152, 219));
        header.setForeground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(header, BorderLayout.NORTH);

        // ===== Center area =====
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setLayout(new BorderLayout());

        JLabel welcome = new JLabel("  Welcome to My Restaurant System ", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        welcome.setForeground(new Color(44, 62, 80));
        mainPanel.add(welcome, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // ===== Right-side panel (buttons) =====
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(new Color(236, 240, 241));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));

        JLabel sidebarTitle = new JLabel("Dashboard Menu");
        sidebarTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sidebarTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebarTitle.setForeground(new Color(44, 62, 80));
        rightPanel.add(sidebarTitle);
        rightPanel.add(Box.createVerticalStrut(20));

        JButton viewMenuBtn = createSideButton("🍽️ View Menu", new Color(46, 204, 113));
        JButton billingBtn = createSideButton("💵 Billing", new Color(231, 76, 60));
        JButton reportsBtn = createSideButton("📊 Reports", new Color(241, 196, 15));

        // Add actions for each button
        viewMenuBtn.addActionListener(e -> new MenuWindow());
        billingBtn.addActionListener(e -> new BillingWindow());
        reportsBtn.addActionListener(e -> new ReportsWindow());

        // Add buttons with spacing
        rightPanel.add(viewMenuBtn);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(billingBtn);
        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(reportsBtn);
        rightPanel.add(Box.createVerticalGlue());

        add(rightPanel, BorderLayout.EAST);

        // ===== Footer =====
        JLabel footer = new JLabel("© 2025 My Restaurant - All Rights Reserved", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        footer.setForeground(new Color(100, 100, 100));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JButton createSideButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(180, 40));
        button.setMaximumSize(new Dimension(200, 45));
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setBorderPainted(false);
        return button;
    }


}
