package ui;

import dao.BookingDAOImpl;
import dao.PaymentDAOImpl;
import models.Booking;
import models.Payment;
import utils.ErrorHandler;
import utils.InputValidator;
import utils.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.UUID;

/**
 * PaymentPanel - Module 3: Transaction Management
 * References Module 2 (Bookings). CRUD: Add, View, Update, Delete, Search.
 */
public class PaymentPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private PaymentDAOImpl dao;
    private BookingDAOImpl bookingDao;

    private JTextField txtTxnId, txtAmount, txtCardLast4, txtNotes;
    private JComboBox<String> cmbBooking, cmbMethod, cmbStatus;
    private JTextField txtSearch;

    private List<Booking> bookingList;
    private int selectedId = -1;

    private static final String[] COLUMNS = {
        "ID", "Transaction ID", "Booking Ref", "Passenger", "Flight",
        "Amount (PKR)", "Method", "Status", "Date"
    };

    public PaymentPanel() {
        dao        = new PaymentDAOImpl();
        bookingDao = new BookingDAOImpl();
        initUI();
        loadCombos();
        loadData();
    }

    private void initUI() {
        setBackground(UIStyle.bg());
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        JLabel title = UIStyle.createLabel("💳  Payment & Transactions", UIStyle.FONT_TITLE, UIStyle.text());
        JLabel sub   = UIStyle.createLabel(
                "Module 3 — Process and manage payment transactions (links to Bookings)",
                UIStyle.FONT_BODY, UIStyle.textMuted());
        JPanel tb = new JPanel(new GridLayout(2, 1, 0, 3)); tb.setOpaque(false);
        tb.add(title); tb.add(sub);
        header.add(tb, BorderLayout.WEST);

        // Revenue summary card
        JPanel revCard = UIStyle.createStatCard("💰", "Total Revenue", "PKR ...", UIStyle.success());
        revCard.setPreferredSize(new Dimension(220, 70));
        loadRevenueSummary(revCard);
        header.add(revCard, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setOpaque(false); split.setBorder(null);
        split.setDividerSize(6); split.setDividerLocation(280);
        split.setResizeWeight(0.36);
        split.setTopComponent(buildFormPanel());
        split.setBottomComponent(buildTablePanel());
        add(split, BorderLayout.CENTER);
    }

    private void loadRevenueSummary(JPanel revCard) {
        new SwingWorker<Double, Void>() {
            @Override protected Double doInBackground() throws Exception {
                return dao.getTotalRevenue();
            }
            @Override protected void done() {
                try {
                    double rev = get();
                    for (Component c : revCard.getComponents()) {
                        if (c instanceof JPanel inner) {
                            for (Component c2 : inner.getComponents()) {
                                if (c2 instanceof JLabel lbl && lbl.getFont().getSize() == 26) {
                                    lbl.setText(String.format("PKR %.0f", rev));
                                }
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private JPanel buildFormPanel() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));
        JLabel fTitle = UIStyle.createLabel("Transaction Details", UIStyle.FONT_HEADING, UIStyle.text());
        fTitle.setBorder(new EmptyBorder(0, 0, 8, 0));

        JPanel grid = new JPanel(new GridLayout(2, 6, 10, 10));
        grid.setOpaque(false);

        // Auto transaction ID
        JPanel txnBlock = new JPanel(new BorderLayout(0, 4)); txnBlock.setOpaque(false);
        txnBlock.add(UIStyle.createLabel("Transaction ID (Auto)", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        txtTxnId = UIStyle.createTextField();
        txtTxnId.setText(generateTxnId());
        txtTxnId.setEditable(false);
        txtTxnId.setForeground(UIStyle.accent());
        txnBlock.add(txtTxnId, BorderLayout.CENTER);
        grid.add(txnBlock);

        // Booking combo
        JPanel bBlock = new JPanel(new BorderLayout(0, 4)); bBlock.setOpaque(false);
        bBlock.add(UIStyle.createLabel("Booking Reference *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbBooking = new JComboBox<>();
        cmbBooking.setBackground(UIStyle.inputBg());
        cmbBooking.setForeground(UIStyle.text());
        cmbBooking.setFont(UIStyle.FONT_BODY);
        cmbBooking.addActionListener(e -> autoFillAmount());
        bBlock.add(cmbBooking, BorderLayout.CENTER);
        grid.add(bBlock);

        txtAmount = addField(grid, "Amount (PKR) *");

        // Payment method
        JPanel methodBlock = new JPanel(new BorderLayout(0, 4)); methodBlock.setOpaque(false);
        methodBlock.add(UIStyle.createLabel("Payment Method *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbMethod = UIStyle.createComboBox(new String[]{
            "CASH", "CREDIT_CARD", "DEBIT_CARD", "BANK_TRANSFER", "ONLINE"
        });
        cmbMethod.addActionListener(e -> toggleCardField());
        methodBlock.add(cmbMethod, BorderLayout.CENTER);
        grid.add(methodBlock);

        // Payment status
        JPanel statusBlock = new JPanel(new BorderLayout(0, 4)); statusBlock.setOpaque(false);
        statusBlock.add(UIStyle.createLabel("Status *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbStatus = UIStyle.createComboBox(new String[]{"PAID", "PENDING", "REFUNDED", "FAILED"});
        statusBlock.add(cmbStatus, BorderLayout.CENTER);
        grid.add(statusBlock);

        // Card last 4 (only for card payments)
        JPanel cardBlock = new JPanel(new BorderLayout(0, 4)); cardBlock.setOpaque(false);
        cardBlock.add(UIStyle.createLabel("Card Last 4 Digits", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        txtCardLast4 = UIStyle.createTextField();
        txtCardLast4.setEnabled(false);
        cardBlock.add(txtCardLast4, BorderLayout.CENTER);
        grid.add(cardBlock);

        txtNotes = addField(grid, "Notes");
        // fill row 2
        for (int i = 0; i < 5; i++) grid.add(new JLabel());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        JButton btnAdd    = UIStyle.createAccentButton("+ Record Payment");
        JButton btnUpdate = UIStyle.createWarningButton("✏ Update");
        JButton btnDelete = UIStyle.createDangerButton("🗑 Delete");
        JButton btnClear  = UIStyle.createButton("✕ Clear", UIStyle.textMuted());
        JButton btnNewTxn = UIStyle.createButton("🔄 New ID", UIStyle.accent2());

        btnAdd.addActionListener(e -> addPayment());
        btnUpdate.addActionListener(e -> updatePayment());
        btnDelete.addActionListener(e -> deletePayment());
        btnClear.addActionListener(e -> clearForm());
        btnNewTxn.addActionListener(e -> txtTxnId.setText(generateTxnId()));

        btnRow.add(btnAdd); btnRow.add(btnUpdate); btnRow.add(btnDelete);
        btnRow.add(btnClear); btnRow.add(btnNewTxn);

        card.add(fTitle, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);
        card.add(btnRow, BorderLayout.SOUTH);
        return card;
    }

    private JTextField addField(JPanel grid, String label) {
        JPanel block = new JPanel(new BorderLayout(0, 4)); block.setOpaque(false);
        block.add(UIStyle.createLabel(label, UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        JTextField tf = UIStyle.createTextField();
        block.add(tf, BorderLayout.CENTER);
        grid.add(block);
        return tf;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);
        searchBar.setBorder(new EmptyBorder(8, 0, 8, 0));
        txtSearch = UIStyle.createSearchField();
        txtSearch.setPreferredSize(new Dimension(320, 36));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { searchPayments(); }
        });
        JButton btnRefresh = UIStyle.createButton("↻ Refresh", UIStyle.accent());
        btnRefresh.addActionListener(e -> { loadData(); loadCombos(); });

        searchBar.add(UIStyle.createLabel("All Transactions", UIStyle.FONT_SUBHEAD, UIStyle.text()), BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(btnRefresh, BorderLayout.EAST);

        table = UIStyle.createStyledTable(COLUMNS);
        tableModel = (DefaultTableModel) table.getModel();
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(UIStyle.createScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadCombos() {
        new SwingWorker<List<Booking>, Void>() {
            @Override protected List<Booking> doInBackground() throws Exception {
                return bookingDao.getAllBookings();
            }
            @Override protected void done() {
                try {
                    bookingList = get();
                    cmbBooking.removeAllItems();
                    cmbBooking.addItem("-- Select Booking --");
                    for (Booking b : bookingList)
                        cmbBooking.addItem(b.getBookingReference() + " | " + b.getPassengerName()
                                + " | PKR " + String.format("%.2f", b.getTotalAmount()));
                } catch (Exception ex) {
                    ErrorHandler.handleException(PaymentPanel.this, ex, "loading bookings");
                }
            }
        }.execute();
    }

    private void loadData() {
        new SwingWorker<List<Payment>, Void>() {
            @Override protected List<Payment> doInBackground() throws Exception {
                return dao.getAllPayments();
            }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception ex) {
                    ErrorHandler.handleException(PaymentPanel.this, ex, "loading payments");
                }
            }
        }.execute();
    }

    private void populateTable(List<Payment> list) {
        tableModel.setRowCount(0);
        for (Payment p : list) {
            tableModel.addRow(new Object[]{
                p.getPaymentId(), p.getTransactionId(), p.getBookingReference(),
                p.getPassengerName(), p.getFlightNumber(),
                String.format("%.2f", p.getAmount()), p.getPaymentMethod(),
                p.getPaymentStatus(),
                p.getPaymentDate() != null ? p.getPaymentDate().toString().substring(0, 16) : ""
            });
        }
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        txtTxnId.setText(str(tableModel.getValueAt(row, 1)));
        txtAmount.setText(str(tableModel.getValueAt(row, 5)));
        cmbMethod.setSelectedItem(tableModel.getValueAt(row, 6));
        cmbStatus.setSelectedItem(tableModel.getValueAt(row, 7));
        toggleCardField();
    }

    private void autoFillAmount() {
        int idx = cmbBooking.getSelectedIndex() - 1;
        if (bookingList == null || idx < 0 || idx >= bookingList.size()) return;
        Booking b = bookingList.get(idx);
        txtAmount.setText(String.format("%.2f", b.getTotalAmount()));
    }

    private void toggleCardField() {
        String method = str(cmbMethod.getSelectedItem());
        boolean isCard = method.contains("CARD");
        txtCardLast4.setEnabled(isCard);
        if (!isCard) txtCardLast4.setText("");
    }

    private void addPayment() {
        String bookSel = cmbBooking.getSelectedIndex() <= 0 ? "" : str(cmbBooking.getSelectedItem());
        String err = InputValidator.validatePayment(
            txtTxnId.getText(), bookSel, txtAmount.getText(), str(cmbMethod.getSelectedItem()));
        if (err != null) { InputValidator.showError(this, err); return; }

        // Card last-4 validation if card payment
        String method = str(cmbMethod.getSelectedItem());
        if (method.contains("CARD") && !txtCardLast4.getText().trim().matches("\\d{4}")) {
            InputValidator.showError(this, "Card last 4 digits must be exactly 4 numeric digits.");
            return;
        }

        int bIdx = cmbBooking.getSelectedIndex() - 1;
        if (bIdx < 0 || bIdx >= bookingList.size()) {
            ErrorHandler.showError(this, "Invalid booking selection."); return;
        }
        try {
            Payment p = buildFromForm(bookingList.get(bIdx).getBookingId());
            dao.addPayment(p);
            ErrorHandler.showSuccess(this, "Payment recorded! TXN: " + p.getTransactionId());
            clearForm(); loadData(); loadCombos();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "recording payment"); }
    }

    private void updatePayment() {
        if (selectedId < 0) { ErrorHandler.showWarning(this, "Please select a payment."); return; }
        try {
            Payment existing = dao.getPaymentById(selectedId);
            if (existing == null) { ErrorHandler.showError(this, "Payment not found."); return; }
            try { existing.setAmount(Double.parseDouble(txtAmount.getText().trim())); } catch (Exception ignored) {}
            existing.setPaymentMethod(str(cmbMethod.getSelectedItem()));
            existing.setPaymentStatus(str(cmbStatus.getSelectedItem()));
            existing.setCardLastFour(txtCardLast4.getText().trim());
            existing.setNotes(txtNotes.getText().trim());
            dao.updatePayment(existing);
            ErrorHandler.showSuccess(this, "Payment updated!");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "updating payment"); }
    }

    private void deletePayment() {
        if (selectedId < 0) { ErrorHandler.showWarning(this, "Select a payment to delete."); return; }
        if (!ErrorHandler.showConfirm(this, "Delete this payment record permanently?")) return;
        try {
            dao.deletePayment(selectedId);
            ErrorHandler.showSuccess(this, "Payment deleted.");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "deleting payment"); }
    }

    private void searchPayments() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty() || kw.startsWith("🔍")) { loadData(); return; }
        try { populateTable(dao.searchPayments(kw)); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "searching payments"); }
    }

    private Payment buildFromForm(int bookingId) {
        Payment p = new Payment();
        p.setTransactionId(txtTxnId.getText().trim());
        p.setBookingId(bookingId);
        try { p.setAmount(Double.parseDouble(txtAmount.getText().trim())); } catch (Exception ignored) {}
        p.setPaymentMethod(str(cmbMethod.getSelectedItem()));
        p.setPaymentStatus(str(cmbStatus.getSelectedItem()));
        p.setCardLastFour(txtCardLast4.getText().trim());
        p.setNotes(txtNotes.getText().trim());
        return p;
    }

    private String generateTxnId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
    }

    private String str(Object o) { return o != null ? o.toString() : ""; }

    private void clearForm() {
        selectedId = -1;
        txtTxnId.setText(generateTxnId());
        cmbBooking.setSelectedIndex(0); cmbMethod.setSelectedIndex(0); cmbStatus.setSelectedIndex(0);
        txtAmount.setText(""); txtCardLast4.setText(""); txtNotes.setText("");
        txtCardLast4.setEnabled(false);
        table.clearSelection();
    }
}
