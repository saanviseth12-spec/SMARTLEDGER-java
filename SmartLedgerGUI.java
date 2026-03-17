import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class SmartLedgerGUI extends JFrame {

    private BusinessManager bm;
    private Ledger currentLedger;

    // ── Colors ──────────────────────────────────────────────────────────
    private static final Color BG        = new Color(245, 247, 250);
    private static final Color WHITE     = Color.WHITE;
    private static final Color PRIMARY   = new Color(37, 99, 235);
    private static final Color SUCCESS   = new Color(22, 163, 74);
    private static final Color DANGER    = new Color(220, 38, 38);
    private static final Color AMBER     = new Color(217, 119, 6);
    private static final Color TEXT      = new Color(30, 30, 40);
    private static final Color MUTED     = new Color(100, 110, 130);
    private static final Color BORDER    = new Color(220, 225, 235);
    private static final Color ROW_ALT   = new Color(248, 250, 252);
    private static final Color HEADER_BG = new Color(37, 99, 235);

    // ── UI Components ────────────────────────────────────────────────────
    private JLabel shopLabel;
    private JLabel balanceLabel;
    private JLabel incomeLabel;
    private JLabel expenseLabel;
    private DefaultTableModel tableModel;
    private JTable txTable;
    private JComboBox<String> businessCombo;

    public SmartLedgerGUI() {
        bm = new BusinessManager();

        if (!bm.hasBusinesses()) {
            String name = JOptionPane.showInputDialog(null,
                "Welcome to Smart Ledger!\nEnter your first business name:",
                "Smart Ledger", JOptionPane.PLAIN_MESSAGE);
            if (name == null || name.trim().isEmpty()) name = "My Shop";
            currentLedger = bm.createBusiness(name.trim());
        } else {
            currentLedger = bm.loadBusiness(0);
        }

        buildUI();
        refreshAll();
        setVisible(true);
    }

    // ════════════════════════════════════════════════════════════════════
    //  BUILD UI
    // ════════════════════════════════════════════════════════════════════
    private void buildUI() {
        setTitle("Smart Ledger");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 640);
        setMinimumSize(new Dimension(800, 560));
        setLocationRelativeTo(null);
        setBackground(BG);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);

        root.add(buildTopBar(),    BorderLayout.NORTH);
        root.add(buildSidebar(),   BorderLayout.WEST);
        root.add(buildMainPanel(), BorderLayout.CENTER);

        setContentPane(root);
    }

    // ── TOP BAR ──────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PRIMARY);
        bar.setPreferredSize(new Dimension(0, 52));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel title = new JLabel("Smart Ledger");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(WHITE);

        shopLabel = new JLabel();
        shopLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        shopLabel.setForeground(new Color(180, 210, 255));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(title);
        left.add(shopLabel);
        bar.add(left, BorderLayout.WEST);

        // Business selector
        businessCombo = new JComboBox<>();
        businessCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        businessCombo.setPreferredSize(new Dimension(180, 28));
        refreshBusinessCombo();
        businessCombo.addActionListener(e -> {
            int idx = businessCombo.getSelectedIndex();
            if (idx >= 0) {
                currentLedger = bm.loadBusiness(idx);
                refreshAll();
            }
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(new JLabel("{{ ") {{ setForeground(new Color(180,210,255)); setFont(new Font("Arial",Font.PLAIN,12)); }});
        right.add(businessCombo);
        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    // ── SIDEBAR ──────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(WHITE);
        side.setPreferredSize(new Dimension(200, 0));
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));

        side.add(Box.createVerticalStrut(20));
        side.add(sideBtn("+ Add Income",  SUCCESS, e -> showAddDialog("CREDIT")));
        side.add(Box.createVerticalStrut(8));
        side.add(sideBtn("- Add Expense", DANGER,  e -> showAddDialog("DEBIT")));
        side.add(Box.createVerticalStrut(24));
        side.add(sideDivider("BUSINESSES"));
        side.add(Box.createVerticalStrut(8));
        side.add(sideBtn("New Business",  PRIMARY, e -> addBusiness()));
        side.add(Box.createVerticalStrut(8));
        side.add(sideBtn("Delete Business", new Color(150,60,60), e -> deleteBusiness()));
        side.add(Box.createVerticalGlue());
        side.add(sideDivider("FILTER"));
        side.add(Box.createVerticalStrut(8));
        side.add(sideBtn("All",      MUTED,   e -> filterTable("ALL")));
        side.add(Box.createVerticalStrut(6));
        side.add(sideBtn("Income",   SUCCESS, e -> filterTable("CREDIT")));
        side.add(Box.createVerticalStrut(6));
        side.add(sideBtn("Expenses", DANGER,  e -> filterTable("DEBIT")));
        side.add(Box.createVerticalStrut(20));

        return side;
    }

    private JButton sideBtn(String text, Color color, ActionListener al) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setForeground(color);
        btn.setBackground(WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, color),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(180, 38));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(ROW_ALT); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(WHITE); }
        });
        btn.addActionListener(al);
        return btn;
    }

    private JLabel sideDivider(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.BOLD, 10));
        lbl.setForeground(MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 16, 2, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    // ── MAIN PANEL ───────────────────────────────────────────────────────
    private JPanel buildMainPanel() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBackground(BG);
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        main.add(buildSummaryCards(), BorderLayout.NORTH);
        main.add(buildTablePanel(),   BorderLayout.CENTER);

        return main;
    }

    // ── SUMMARY CARDS ────────────────────────────────────────────────────
    private JPanel buildSummaryCards() {
        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 90));

        balanceLabel  = new JLabel("Rs. 0.00");
        incomeLabel   = new JLabel("Rs. 0.00");
        expenseLabel  = new JLabel("Rs. 0.00");

        cards.add(summaryCard("Net Balance",    balanceLabel, PRIMARY));
        cards.add(summaryCard("Total Income",   incomeLabel,  SUCCESS));
        cards.add(summaryCard("Total Expenses", expenseLabel, DANGER));

        return cards;
    }

    private JPanel summaryCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
            )
        ));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Arial", Font.PLAIN, 12));
        lbl.setForeground(MUTED);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 20));
        valueLabel.setForeground(accent);

        card.add(lbl,        BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // ── TABLE PANEL ──────────────────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createLineBorder(BORDER, 1));

        // Table header label
        JLabel hdr = new JLabel("  Transaction History");
        hdr.setFont(new Font("Arial", Font.BOLD, 13));
        hdr.setForeground(WHITE);
        hdr.setOpaque(true);
        hdr.setBackground(HEADER_BG);
        hdr.setPreferredSize(new Dimension(0, 36));
        panel.add(hdr, BorderLayout.NORTH);

        String[] cols = {"Date & Time", "Type", "Category", "Description", "Amount (Rs.)"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        txTable = new JTable(tableModel);
        txTable.setFont(new Font("Arial", Font.PLAIN, 13));
        txTable.setRowHeight(32);
        txTable.setGridColor(BORDER);
        txTable.setShowVerticalLines(false);
        txTable.setIntercellSpacing(new Dimension(0, 0));
        txTable.setSelectionBackground(new Color(219, 234, 254));
        txTable.setSelectionForeground(TEXT);

        // Column widths
        txTable.getColumnModel().getColumn(0).setPreferredWidth(130);
        txTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        txTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        txTable.getColumnModel().getColumn(3).setPreferredWidth(260);
        txTable.getColumnModel().getColumn(4).setPreferredWidth(110);

        // Header style
        JTableHeader th = txTable.getTableHeader();
        th.setFont(new Font("Arial", Font.BOLD, 12));
        th.setBackground(new Color(241, 245, 249));
        th.setForeground(MUTED);
        th.setReorderingAllowed(false);

        // Alternating rows + color for type
        txTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setFont(new Font("Arial", Font.PLAIN, 13));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!sel) {
                    setBackground(row % 2 == 0 ? WHITE : ROW_ALT);
                    String type = (String) t.getValueAt(row, 1);
                    if (col == 1) {
                        setForeground("CREDIT".equals(type) ? SUCCESS : DANGER);
                        setFont(new Font("Arial", Font.BOLD, 12));
                    } else if (col == 4) {
                        setForeground("CREDIT".equals(type) ? SUCCESS : DANGER);
                        setHorizontalAlignment(SwingConstants.RIGHT);
                    } else {
                        setForeground(TEXT);
                        setHorizontalAlignment(SwingConstants.LEFT);
                    }
                }
                return this;
            }
        });

        panel.add(new JScrollPane(txTable), BorderLayout.CENTER);
        return panel;
    }

    // ════════════════════════════════════════════════════════════════════
    //  ACTIONS
    // ════════════════════════════════════════════════════════════════════
    private void showAddDialog(String type) {
        String title = type.equals("CREDIT") ? "Add Income" : "Add Expense";
        Color  color = type.equals("CREDIT") ? SUCCESS : DANGER;

        String[] cats = type.equals("CREDIT")
            ? new String[]{"Sales", "Service", "Investment", "Loan", "Other Income"}
            : new String[]{"Purchase", "Rent/Utility", "Salary", "Transport", "Other Expense"};

        JDialog dlg = new JDialog(this, title, true);
        dlg.setSize(380, 260);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        // Header
        JLabel hdr = new JLabel("  " + title);
        hdr.setFont(new Font("Arial", Font.BOLD, 14));
        hdr.setForeground(WHITE);
        hdr.setOpaque(true);
        hdr.setBackground(color);
        hdr.setPreferredSize(new Dimension(0, 40));
        dlg.add(hdr, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        form.setBackground(WHITE);

        JComboBox<String> catBox = new JComboBox<>(cats);
        JTextField descField    = new JTextField();
        JTextField amtField     = new JTextField();

        form.add(label("Category:")); form.add(catBox);
        form.add(label("Description:")); form.add(descField);
        form.add(label("Amount (Rs.):")); form.add(amtField);
        dlg.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btns.setBackground(WHITE);
        JButton cancel = new JButton("Cancel");
        JButton save   = new JButton("Save");
        save.setBackground(color);
        save.setForeground(Color.BLACK);
        save.setFont(new Font("Arial", Font.BOLD, 13));
        save.setFocusPainted(false);
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            try {
                double amt = Double.parseDouble(amtField.getText().trim());
                if (amt <= 0) throw new NumberFormatException();
                String desc = descField.getText().trim();
                if (desc.isEmpty()) desc = "No description";
                String cat = (String) catBox.getSelectedItem();
                if (type.equals("CREDIT")) currentLedger.addCredit(desc, amt, cat);
                else                        currentLedger.addDebit(desc, amt, cat);
                dlg.dispose();
                refreshAll();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg,
                    "Please enter a valid amount greater than 0.",
                    "Invalid Amount", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(cancel); btns.add(save);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void addBusiness() {
        String name = JOptionPane.showInputDialog(this,
            "Enter new business name:", "New Business", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) return;
        if (bm.exists(name.trim())) {
            JOptionPane.showMessageDialog(this, "A business with that name already exists.",
                "Duplicate", JOptionPane.WARNING_MESSAGE);
            return;
        }
        currentLedger = bm.createBusiness(name.trim());
        refreshBusinessCombo();
        refreshAll();
    }

    private void deleteBusiness() {
        List<String> names = bm.getBusinessNames();
        if (names.isEmpty()) return;
        String[] arr = names.toArray(new String[0]);
        String chosen = (String) JOptionPane.showInputDialog(this,
            "Select business to delete:", "Delete Business",
            JOptionPane.WARNING_MESSAGE, null, arr, arr[0]);
        if (chosen == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete [" + chosen + "] and ALL its data?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        int idx = names.indexOf(chosen);
        boolean wasActive = chosen.equals(currentLedger.getShopName());
        bm.deleteBusiness(idx);

        if (wasActive) {
            if (bm.hasBusinesses()) currentLedger = bm.loadBusiness(0);
            else {
                String newName = JOptionPane.showInputDialog(this,
                    "No businesses left. Enter a new business name:",
                    "New Business", JOptionPane.PLAIN_MESSAGE);
                if (newName == null || newName.trim().isEmpty()) newName = "My Shop";
                currentLedger = bm.createBusiness(newName.trim());
            }
        }
        refreshBusinessCombo();
        refreshAll();
    }

    private void filterTable(String type) {
        tableModel.setRowCount(0);
        // re-read from ledger by re-calling refreshTable with filter
        refreshTable(type);
    }

    // ════════════════════════════════════════════════════════════════════
    //  REFRESH
    // ════════════════════════════════════════════════════════════════════
    private void refreshAll() {
        shopLabel.setText("  /  " + currentLedger.getShopName());
        double bal  = currentLedger.getBalance();
        double inc  = currentLedger.getTotalIncome();
        double exp  = currentLedger.getTotalExpenses();
        balanceLabel.setText("Rs. " + String.format("%.2f", bal));
        incomeLabel.setText("Rs. "  + String.format("%.2f", inc));
        expenseLabel.setText("Rs. " + String.format("%.2f", exp));
        balanceLabel.setForeground(bal < 0 ? DANGER : PRIMARY);
        refreshTable("ALL");
        // sync combo
        refreshBusinessCombo();
    }

    private void refreshTable(String filter) {
        tableModel.setRowCount(0);
        // Access transactions via Ledger's print method is private, so we re-use saveToFile trick
        // Instead, expose via a public method — we call the existing ones
        java.io.File f = new java.io.File(
            "shop_" + currentLedger.getShopName().replaceAll("[^a-zA-Z0-9]","_") + ".txt");
        if (!f.exists()) return;
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(f))) {
            String line; boolean first = true;
            while ((line = r.readLine()) != null) {
                if (first) { first = false; continue; }
                Transaction t = Transaction.fromFileString(line);
                if (t == null) continue;
                if (!filter.equals("ALL") && !t.getType().equals(filter)) continue;
                String sign = t.getType().equals("CREDIT") ? "+" : "-";
                tableModel.addRow(new Object[]{
                    t.getDate(), t.getType(), t.getCategory(),
                    t.getDescription(), sign + String.format("%.2f", t.getAmount())
                });
            }
        } catch (Exception e) { /* silent */ }
    }

    private void refreshBusinessCombo() {
        ActionListener[] listeners = businessCombo.getActionListeners();
        for (ActionListener l : listeners) businessCombo.removeActionListener(l);

        businessCombo.removeAllItems();
        for (String n : bm.getBusinessNames()) businessCombo.addItem(n);
        businessCombo.setSelectedItem(currentLedger.getShopName());

        for (ActionListener l : listeners) businessCombo.addActionListener(l);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.PLAIN, 13));
        l.setForeground(MUTED);
        return l;
    }

    // ════════════════════════════════════════════════════════════════════
    //  MAIN
    // ════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(SmartLedgerGUI::new);
    }
}
