package com.laba.finance;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.Vector;

public class Main {
    private static final String DB_URL = "jdbc:sqlite:finance_tracker.db";
    private static final int USER_ID = 1;

    private static final Color NAVY = new Color(25, 35, 52);
    private static final Color NAVY_LIGHT = new Color(37, 51, 72);
    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(37, 47, 62);
    private static final Color MUTED = new Color(119, 130, 146);
    private static final Color GREEN = new Color(27, 145, 104);
    private static final Color RED = new Color(213, 83, 83);
    private static final Color BLUE = new Color(66, 112, 220);

    private JFrame frame;
    private JLabel incomeValue, expenseValue, balanceValue;
    private JLabel incomeChange, expenseChange, balanceCaption;
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private CardLayout contentLayout;
    private JPanel contentPanel;
    private JButton dashboardNav, transactionsNav;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                Database.initialize();
                new Main().showWindow();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "The application could not start:\n" + ex.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void showWindow() {
        frame = new JFrame("Pennywise | Personal Finance");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1120, 720);
        frame.setMinimumSize(new Dimension(900, 620));
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BACKGROUND);
        frame.setLayout(new BorderLayout());

        frame.add(createSidebar(), BorderLayout.WEST);

        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setBackground(BACKGROUND);
        contentPanel.add(createDashboardPanel(), "dashboard");
        contentPanel.add(createTransactionsPanel(), "transactions");
        frame.add(contentPanel, BorderLayout.CENTER);

        refreshAll();
        showPage("dashboard");
        frame.setVisible(true);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBorder(new EmptyBorder(25, 16, 22, 16));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("◈  pennywise");
        brand.setForeground(WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 23));
        brand.setBorder(new EmptyBorder(3, 7, 4, 0));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("PERSONAL FINANCE");
        subtitle.setForeground(new Color(155, 169, 190));
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        subtitle.setBorder(new EmptyBorder(8, 9, 36, 0));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel menuLabel = new JLabel("WORKSPACE");
        menuLabel.setForeground(new Color(130, 147, 171));
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        menuLabel.setBorder(new EmptyBorder(0, 9, 10, 0));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        dashboardNav = navButton("▦   Overview");
        transactionsNav = navButton("⇄   Transactions");
        dashboardNav.addActionListener(e -> showPage("dashboard"));
        transactionsNav.addActionListener(e -> showPage("transactions"));

        sidebar.add(brand);
        sidebar.add(subtitle);
        sidebar.add(menuLabel);
        sidebar.add(dashboardNav);
        sidebar.add(Box.createVerticalStrut(7));
        sidebar.add(transactionsNav);
        sidebar.add(Box.createVerticalGlue());

        JPanel profile = new JPanel(new BorderLayout(9, 0));
        profile.setOpaque(false);
        profile.setBorder(new EmptyBorder(14, 7, 0, 2));
        JLabel avatar = new JLabel("U", SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(67, 91, 126));
        avatar.setForeground(WHITE);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 15));
        avatar.setPreferredSize(new Dimension(36, 36));
        JLabel profileText = new JLabel("<html><b style='color:white'>My account</b><br><span style='color:#9BAAC0;font-size:10px'>Personal workspace</span></html>");
        profile.add(avatar, BorderLayout.WEST);
        profile.add(profileText, BorderLayout.CENTER);
        sidebar.add(profile);

        return sidebar;
    }

    private JButton navButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        button.setPreferredSize(new Dimension(190, 43));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(new Color(204, 214, 228));
        button.setBackground(NAVY);
        button.setBorder(new EmptyBorder(0, 12, 0, 8));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void showPage(String page) {
        contentLayout.show(contentPanel, page);
        styleNav(dashboardNav, page.equals("dashboard"));
        styleNav(transactionsNav, page.equals("transactions"));
    }

    private void styleNav(JButton button, boolean selected) {
        button.setBackground(selected ? NAVY_LIGHT : NAVY);
        button.setForeground(selected ? WHITE : new Color(190, 202, 219));
    }

    private JPanel createDashboardPanel() {
        JPanel page = pageShell();
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = heading("Good to see you");
        JLabel description = subheading("Here is a snapshot of your finances.");
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(title);
        titles.add(Box.createVerticalStrut(5));
        titles.add(description);

        JButton add = primaryButton("+  Add transaction");
        add.addActionListener(e -> addTransaction());
        top.add(titles, BorderLayout.WEST);
        top.add(add, BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(1, 3, 17, 0));
        cards.setOpaque(false);
        incomeValue = new JLabel("$0.00");
        expenseValue = new JLabel("$0.00");
        balanceValue = new JLabel("$0.00");
        incomeChange = new JLabel("Money received");
        expenseChange = new JLabel("Money spent");
        balanceCaption = new JLabel("Income minus expenses");
        cards.add(statCard("TOTAL INCOME", incomeValue, incomeChange, GREEN, "↗"));
        cards.add(statCard("TOTAL EXPENSES", expenseValue, expenseChange, RED, "↘"));
        cards.add(statCard("AVAILABLE BALANCE", balanceValue, balanceCaption, BLUE, "＝"));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        JLabel recentTitle = new JLabel("Recent transactions");
        recentTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        recentTitle.setForeground(TEXT);
        JButton viewAll = textButton("View all  →");
        viewAll.addActionListener(e -> showPage("transactions"));
        recentHeader.add(recentTitle, BorderLayout.WEST);
        recentHeader.add(viewAll, BorderLayout.EAST);

        JPanel recentCard = new JPanel(new BorderLayout(0, 12));
        recentCard.setBackground(WHITE);
        recentCard.setBorder(new EmptyBorder(18, 20, 15, 20));
        recentCard.add(recentHeader, BorderLayout.NORTH);
        JTable recentTable = buildTable();
        recentTable.setPreferredScrollableViewportSize(new Dimension(650, 190));
        recentCard.add(new JScrollPane(recentTable), BorderLayout.CENTER);

        page.add(top, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 22));
        center.setOpaque(false);
        center.add(cards, BorderLayout.NORTH);
        center.add(recentCard, BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private JPanel statCard(String label, JLabel value, JLabel note, Color accent, String symbol) {
        JPanel card = new JPanel(new BorderLayout(0, 13));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(232, 236, 242)),
                new EmptyBorder(18, 19, 18, 19)));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel name = new JLabel(label);
        name.setForeground(MUTED);
        name.setFont(new Font("SansSerif", Font.BOLD, 10));
        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25));
        icon.setForeground(accent);
        icon.setFont(new Font("SansSerif", Font.BOLD, 18));
        icon.setPreferredSize(new Dimension(34, 34));
        top.add(name, BorderLayout.WEST);
        top.add(icon, BorderLayout.EAST);

        value.setForeground(TEXT);
        value.setFont(new Font("SansSerif", Font.BOLD, 27));
        note.setForeground(MUTED);
        note.setFont(new Font("SansSerif", Font.PLAIN, 11));

        card.add(top, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(note, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createTransactionsPanel() {
        JPanel page = pageShell();
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(heading("Transactions"));
        titles.add(Box.createVerticalStrut(5));
        titles.add(subheading("Keep track of the money coming in and going out."));
        JButton add = primaryButton("+  Add transaction");
        add.addActionListener(e -> addTransaction());
        top.add(titles, BorderLayout.WEST);
        top.add(add, BorderLayout.EAST);

        JPanel tableCard = new JPanel(new BorderLayout(0, 14));
        tableCard.setBackground(WHITE);
        tableCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel label = new JLabel("All transactions");
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(TEXT);
        JButton delete = secondaryButton("Delete selected");
        delete.addActionListener(e -> deleteSelectedTransaction());
        tableHeader.add(label, BorderLayout.WEST);
        tableHeader.add(delete, BorderLayout.EAST);

        transactionTable = buildTable();
        tableModel = (DefaultTableModel) transactionTable.getModel();
        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(transactionTable), BorderLayout.CENTER);

        page.add(top, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel pageShell() {
        JPanel panel = new JPanel(new BorderLayout(0, 25));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(30, 32, 28, 32));
        return panel;
    }

    private JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 25));
        label.setForeground(TEXT);
        return label;
    }

    private JLabel subheading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(MUTED);
        return label;
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(BLUE);
        button.setForeground(WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 17, 12, 17));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(WHITE);
        button.setForeground(TEXT);
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 234)),
                new EmptyBorder(8, 12, 8, 12)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton textButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(BLUE);
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JTable buildTable() {
        String[] columns = {"ID", "TYPE", "AMOUNT", "CATEGORY", "DATE", "DESCRIPTION"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(38);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setGridColor(new Color(238, 241, 245));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(231, 238, 252));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 10));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBackground(new Color(249, 250, 252));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(232, 236, 242)));
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        renderer.setHorizontalAlignment(SwingConstants.LEFT);
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);
        return table;
    }

    private void addTransaction() {
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"EXPENSE", "INCOME"});
        JTextField amountField = new JTextField();
        JComboBox<CategoryChoice> categoryBox = new JComboBox<>();
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JTextField descriptionField = new JTextField();

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT id, name FROM categories ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) categoryBox.addItem(new CategoryChoice(rs.getInt("id"), rs.getString("name")));
        } catch (SQLException ex) {
            showError(ex);
            return;
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        form.setBorder(new EmptyBorder(12, 12, 8, 12));
        form.add(formLabel("Transaction type")); form.add(typeBox);
        form.add(formLabel("Amount ($)")); form.add(amountField);
        form.add(formLabel("Category")); form.add(categoryBox);
        form.add(formLabel("Date (YYYY-MM-DD)")); form.add(dateField);
        form.add(formLabel("Description")); form.add(descriptionField);

        int result = JOptionPane.showConfirmDialog(frame, form, "Add a transaction",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0)
                throw new IllegalArgumentException("Enter an amount greater than zero.");
            LocalDate.parse(dateField.getText().trim());
            CategoryChoice category = (CategoryChoice) categoryBox.getSelectedItem();
            if (category == null) throw new IllegalArgumentException("Please select a category.");

            try (Connection conn = Database.connect();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO transactions(user_id, category_id, type, amount, transaction_date, description) VALUES(?,?,?,?,?,?)")) {
                ps.setInt(1, USER_ID);
                ps.setInt(2, category.id);
                ps.setString(3, (String) typeBox.getSelectedItem());
                ps.setBigDecimal(4, amount);
                ps.setString(5, dateField.getText().trim());
                ps.setString(6, descriptionField.getText().trim());
                ps.executeUpdate();
            }
            refreshAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Please check your entries.\n" + ex.getMessage(),
                    "Could not add transaction", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JLabel formLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        return label;
    }

    private void deleteSelectedTransaction() {
        if (transactionTable == null || transactionTable.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(frame, "Select a transaction first.");
            return;
        }
        int row = transactionTable.convertRowIndexToModel(transactionTable.getSelectedRow());
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(frame, "Delete this transaction?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM transactions WHERE id = ? AND user_id = ?")) {
            ps.setInt(1, id);
            ps.setInt(2, USER_ID);
            ps.executeUpdate();
            refreshAll();
        } catch (SQLException ex) { showError(ex); }
    }

    private void refreshAll() {
        refreshDashboard();
        refreshTransactions();
    }

    private void refreshDashboard() {
        String sql = """
                SELECT
                  COALESCE(SUM(CASE WHEN type='INCOME' THEN amount ELSE 0 END), 0) AS income,
                  COALESCE(SUM(CASE WHEN type='EXPENSE' THEN amount ELSE 0 END), 0) AS expenses
                FROM transactions WHERE user_id = ?
                """;
        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, USER_ID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal income = rs.getBigDecimal("income");
                    BigDecimal expenses = rs.getBigDecimal("expenses");
                    incomeValue.setText(money(income));
                    expenseValue.setText(money(expenses));
                    balanceValue.setText(money(income.subtract(expenses)));
                }
            }
        } catch (SQLException ex) { showError(ex); }

        if (contentPanel != null && contentPanel.getComponentCount() > 0) {
            JTable recent = findRecentTable();
            if (recent != null) fillTable(recent);
        }
    }

    private JTable findRecentTable() {
        return findTable(contentPanel);
    }

    private JTable findTable(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JTable table) return table;
            if (component instanceof Container child) {
                JTable found = findTable(child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void refreshTransactions() {
        if (tableModel != null) fillTable(transactionTable);
    }

    private void fillTable(JTable table) {
        if (table == null) return;
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        String sql = """
                SELECT t.id, t.type, t.amount, c.name AS category,
                       t.transaction_date, t.description
                FROM transactions t
                JOIN categories c ON c.id = t.category_id
                WHERE t.user_id = ?
                ORDER BY t.transaction_date DESC, t.id DESC
                """;
        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, USER_ID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("id"));
                    row.add(rs.getString("type"));
                    row.add(money(rs.getBigDecimal("amount")));
                    row.add(rs.getString("category"));
                    row.add(rs.getString("transaction_date"));
                    row.add(rs.getString("description"));
                    model.addRow(row);
                }
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private String money(BigDecimal amount) {
        return String.format("$%,.2f", amount);
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
    }

    private record CategoryChoice(int id, String name) {
        @Override public String toString() { return name; }
    }

    static class Database {
        static Connection connect() throws SQLException {
            Connection conn = DriverManager.getConnection(DB_URL);
            try (Statement st = conn.createStatement()) { st.execute("PRAGMA foreign_keys = ON"); }
            return conn;
        }

        static void initialize() throws SQLException {
            try (Connection conn = connect(); Statement st = conn.createStatement()) {
                st.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT NOT NULL UNIQUE
                    )
                    """);
                st.execute("""
                    CREATE TABLE IF NOT EXISTS categories (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL UNIQUE,
                        category_type TEXT NOT NULL CHECK(category_type IN ('INCOME','EXPENSE'))
                    )
                    """);
                st.execute("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        user_id INTEGER NOT NULL,
                        category_id INTEGER NOT NULL,
                        type TEXT NOT NULL CHECK(type IN ('INCOME','EXPENSE')),
                        amount NUMERIC NOT NULL CHECK(amount > 0),
                        transaction_date TEXT NOT NULL,
                        description TEXT,
                        FOREIGN KEY(user_id) REFERENCES users(id),
                        FOREIGN KEY(category_id) REFERENCES categories(id)
                    )
                    """);
                st.execute("""
                    CREATE TABLE IF NOT EXISTS savings_goals (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        user_id INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        target_amount NUMERIC NOT NULL CHECK(target_amount > 0),
                        current_amount NUMERIC NOT NULL DEFAULT 0 CHECK(current_amount >= 0),
                        target_date TEXT,
                        FOREIGN KEY(user_id) REFERENCES users(id)
                    )
                    """);
                st.execute("INSERT OR IGNORE INTO users(id, username) VALUES(1, 'local-user')");
                st.execute("""
                    INSERT OR IGNORE INTO categories(name, category_type) VALUES
                    ('Food', 'EXPENSE'), ('Transportation', 'EXPENSE'),
                    ('Entertainment', 'EXPENSE'), ('Education', 'EXPENSE'),
                    ('Shopping', 'EXPENSE'), ('Other Expense', 'EXPENSE'),
                    ('Salary', 'INCOME'), ('Gift', 'INCOME'), ('Other Income', 'INCOME')
                    """);
            }
        }
    }
}
