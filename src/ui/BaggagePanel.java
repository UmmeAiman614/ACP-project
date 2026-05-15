package ui;

import dao.BaggageDAOImpl;
import dao.BookingDAOImpl;
import models.Baggage;
import models.Booking;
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
 * BaggagePanel - Module 3: Baggage Logistics
 * References Module 2 (Bookings). CRUD: Add, View, Update, Delete, Search.
 */
public class BaggagePanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private BaggageDAOImpl dao;
    private BookingDAOImpl bookingDao;

    private JTextField txtTag, txtWeight, txtExtraCharge;
    private JComboBox<String> cmbBooking, cmbType, cmbStatus;
    private JTextArea txtDesc;
    private JTextField txtSearch;

    private List<Booking> bookingList;
    private int selectedId = -1;

    private static final String[] COLUMNS = {
        "ID", "Baggage Tag", "Booking Ref", "Passenger", "Flight",
        "Weight (kg)", "Type", "Status", "Extra Charge (PKR)"
    };

    // Free allowance per class (kg)
    private static final double FREE_CARRY_ON = 7.0;
    private static final double FREE_CHECKED  = 23.0;
    private static final double RATE_PER_KG   = 500.0;

    public BaggagePanel() {
        dao        = new BaggageDAOImpl();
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
        JLabel title = UIStyle.createLabel("🧳  Baggage Logistics", UIStyle.FONT_TITLE, UIStyle.text());
        JLabel sub   = UIStyle.createLabel(
                "Module 3 — Track and manage passenger baggage (links to Bookings)",
                UIStyle.FONT_BODY, UIStyle.textMuted());
        JPanel tb = new JPanel(new GridLayout(2, 1, 0, 3)); tb.setOpaque(false);
        tb.add(title); tb.add(sub);
        header.add(tb, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setOpaque(false); split.setBorder(null);
        split.setDividerSize(6); split.setDividerLocation(300);
        split.setResizeWeight(0.38);
        split.setTopComponent(buildFormPanel());
        split.setBottomComponent(buildTablePanel());
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));
        JLabel fTitle = UIStyle.createLabel("Baggage Details", UIStyle.FONT_HEADING, UIStyle.text());
        fTitle.setBorder(new EmptyBorder(0, 0, 8, 0));

        JPanel grid = new JPanel(new GridLayout(3, 6, 10, 10));
        grid.setOpaque(false);

        // Auto-generated tag
        JPanel tagBlock = new JPanel(new BorderLayout(0, 4)); tagBlock.setOpaque(false);
        tagBlock.add(UIStyle.createLabel("Baggage Tag (Auto)", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        txtTag = UIStyle.createTextField();
        txtTag.setText(generateTag());
        txtTag.setEditable(false);
        txtTag.setForeground(UIStyle.accent());
        tagBlock.add(txtTag, BorderLayout.CENTER);
        grid.add(tagBlock);

        // Booking combo
        JPanel bBlock = new JPanel(new BorderLayout(0, 4)); bBlock.setOpaque(false);
        bBlock.add(UIStyle.createLabel("Booking Reference *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbBooking = new JComboBox<>();
        cmbBooking.setBackground(UIStyle.inputBg());
        cmbBooking.setForeground(UIStyle.text());
        cmbBooking.setFont(UIStyle.FONT_BODY);
        bBlock.add(cmbBooking, BorderLayout.CENTER);
        grid.add(bBlock);

        txtWeight = addFieldWithListener(grid, "Weight (kg) *");

        // Baggage type combo
        JPanel typeBlock = new JPanel(new BorderLayout(0, 4)); typeBlock.setOpaque(false);
        typeBlock.add(UIStyle.createLabel("Baggage Type *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbType = UIStyle.createComboBox(new String[]{"CARRY_ON", "CHECKED", "OVERSIZED"});
        cmbType.addActionListener(e -> recalcCharge());
        typeBlock.add(cmbType, BorderLayout.CENTER);
        grid.add(typeBlock);

        // Status combo
        JPanel statusBlock = new JPanel(new BorderLayout(0, 4)); statusBlock.setOpaque(false);
        statusBlock.add(UIStyle.createLabel("Status *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbStatus = UIStyle.createComboBox(new String[]{
            "CHECKED_IN", "LOADED", "IN_TRANSIT", "ARRIVED", "LOST", "DAMAGED"
        });
        statusBlock.add(cmbStatus, BorderLayout.CENTER);
        grid.add(statusBlock);

        // Extra charge (auto-calculated)
        JPanel chargeBlock = new JPanel(new BorderLayout(0, 4)); chargeBlock.setOpaque(false);
        chargeBlock.add(UIStyle.createLabel("Extra Charge (PKR)", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        txtExtraCharge = UIStyle.createTextField();
        txtExtraCharge.setText("0.00");
        txtExtraCharge.setEditable(false);
        txtExtraCharge.setForeground(UIStyle.warning());
        chargeBlock.add(txtExtraCharge, BorderLayout.CENTER);
        grid.add(chargeBlock);

        // Description
        JPanel descBlock = new JPanel(new BorderLayout(0, 4)); descBlock.setOpaque(false);
        descBlock.add(UIStyle.createLabel("Description", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        txtDesc = UIStyle.createTextArea(2, 10);
        JScrollPane descScroll = new JScrollPane(txtDesc);
        descScroll.setBackground(UIStyle.inputBg());
        descScroll.getViewport().setBackground(UIStyle.inputBg());
        descScroll.setBorder(BorderFactory.createLineBorder(UIStyle.border()));
        descBlock.add(descScroll, BorderLayout.CENTER);
        grid.add(descBlock);

        // Charge info label
        JLabel chargeInfo = UIStyle.createLabel(
            "  ℹ Carry-On free up to 7kg | Checked free up to 23kg | Extra: PKR 500/kg",
            UIStyle.FONT_SMALL, UIStyle.textMuted());
        grid.add(chargeInfo);

        // fill remaining
        for (int i = 0; i < 4; i++) grid.add(new JLabel());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        JButton btnAdd    = UIStyle.createAccentButton("+ Add Baggage");
        JButton btnUpdate = UIStyle.createWarningButton("✏ Update");
        JButton btnDelete = UIStyle.createDangerButton("🗑 Delete");
        JButton btnClear  = UIStyle.createButton("✕ Clear", UIStyle.textMuted());
        JButton btnNewTag = UIStyle.createButton("🔄 New Tag", UIStyle.accent2());

        btnAdd.addActionListener(e -> addBaggage());
        btnUpdate.addActionListener(e -> updateBaggage());
        btnDelete.addActionListener(e -> deleteBaggage());
        btnClear.addActionListener(e -> clearForm());
        btnNewTag.addActionListener(e -> txtTag.setText(generateTag()));

        btnRow.add(btnAdd); btnRow.add(btnUpdate); btnRow.add(btnDelete);
        btnRow.add(btnClear); btnRow.add(btnNewTag);

        card.add(fTitle, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);
        card.add(btnRow, BorderLayout.SOUTH);
        return card;
    }

    private JTextField addFieldWithListener(JPanel grid, String label) {
        JPanel block = new JPanel(new BorderLayout(0, 4)); block.setOpaque(false);
        block.add(UIStyle.createLabel(label, UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        JTextField tf = UIStyle.createTextField();
        tf.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { recalcCharge(); }
        });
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
            @Override public void keyReleased(KeyEvent e) { searchBaggage(); }
        });
        JButton btnRefresh = UIStyle.createButton("↻ Refresh", UIStyle.accent());
        btnRefresh.addActionListener(e -> loadData());
        searchBar.add(UIStyle.createLabel("All Baggage Records", UIStyle.FONT_SUBHEAD, UIStyle.text()), BorderLayout.WEST);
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
        SwingWorker<List<Booking>, Void> w = new SwingWorker<>() {
            @Override protected List<Booking> doInBackground() throws Exception {
                return bookingDao.getAllBookings();
            }
            @Override protected void done() {
                try {
                    bookingList = get();
                    cmbBooking.removeAllItems();
                    cmbBooking.addItem("-- Select Booking --");
                    for (Booking b : bookingList)
                        cmbBooking.addItem(b.getBookingReference() + " | " + b.getPassengerName());
                } catch (Exception ex) {
                    ErrorHandler.handleException(BaggagePanel.this, ex, "loading bookings");
                }
            }
        };
        w.execute();
    }

    private void loadData() {
        new SwingWorker<List<Baggage>, Void>() {
            @Override protected List<Baggage> doInBackground() throws Exception {
                return dao.getAllBaggage();
            }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception ex) {
                    ErrorHandler.handleException(BaggagePanel.this, ex, "loading baggage");
                }
            }
        }.execute();
    }

    private void populateTable(List<Baggage> list) {
        tableModel.setRowCount(0);
        for (Baggage bg : list) {
            tableModel.addRow(new Object[]{
                bg.getBaggageId(), bg.getBaggageTag(), bg.getBookingReference(),
                bg.getPassengerName(), bg.getFlightNumber(),
                String.format("%.1f", bg.getWeightKg()), bg.getBaggageType(),
                bg.getStatus(), String.format("%.2f", bg.getExtraCharge())
            });
        }
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        txtTag.setText(str(tableModel.getValueAt(row, 1)));
        txtWeight.setText(str(tableModel.getValueAt(row, 5)));
        cmbType.setSelectedItem(tableModel.getValueAt(row, 6));
        cmbStatus.setSelectedItem(tableModel.getValueAt(row, 7));
        txtExtraCharge.setText(str(tableModel.getValueAt(row, 8)));
    }

    private void recalcCharge() {
        try {
            double weight = Double.parseDouble(txtWeight.getText().trim());
            String type   = str(cmbType.getSelectedItem());
            double freeLimit = type.equals("CARRY_ON") ? FREE_CARRY_ON : FREE_CHECKED;
            if (type.equals("OVERSIZED")) {
                txtExtraCharge.setText(String.format("%.2f", weight * RATE_PER_KG));
            } else {
                double extra = Math.max(0, weight - freeLimit);
                txtExtraCharge.setText(String.format("%.2f", extra * RATE_PER_KG));
            }
        } catch (NumberFormatException ignored) {
            txtExtraCharge.setText("0.00");
        }
    }

    private void addBaggage() {
        String bookingSel = cmbBooking.getSelectedIndex() <= 0 ? "" : str(cmbBooking.getSelectedItem());
        String err = InputValidator.validateBaggage(
            txtTag.getText(), bookingSel, txtWeight.getText(), str(cmbType.getSelectedItem()));
        if (err != null) { InputValidator.showError(this, err); return; }
        int bIdx = cmbBooking.getSelectedIndex() - 1;
        if (bIdx < 0 || bIdx >= bookingList.size()) {
            ErrorHandler.showError(this, "Invalid booking selection.");
            return;
        }
        try {
            Baggage bg = buildFromForm(bookingList.get(bIdx).getBookingId());
            dao.addBaggage(bg);
            ErrorHandler.showSuccess(this, "Baggage record added! Tag: " + bg.getBaggageTag());
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "adding baggage"); }
    }

    private void updateBaggage() {
        if (selectedId < 0) { ErrorHandler.showWarning(this, "Please select a baggage record."); return; }
        int bIdx = cmbBooking.getSelectedIndex() - 1;
        int bookingId = (bIdx >= 0 && bookingList != null && bIdx < bookingList.size())
            ? bookingList.get(bIdx).getBookingId() : -1;
        try {
            Baggage bg = buildFromForm(bookingId > 0 ? bookingId : selectedId);
            bg.setBaggageId(selectedId);
            dao.updateBaggage(bg);
            ErrorHandler.showSuccess(this, "Baggage updated!");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "updating baggage"); }
    }

    private void deleteBaggage() {
        if (selectedId < 0) { ErrorHandler.showWarning(this, "Please select a baggage record."); return; }
        if (!ErrorHandler.showConfirm(this, "Delete this baggage record permanently?")) return;
        try {
            dao.deleteBaggage(selectedId);
            ErrorHandler.showSuccess(this, "Baggage record deleted.");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "deleting baggage"); }
    }

    private void searchBaggage() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty() || kw.startsWith("🔍")) { loadData(); return; }
        try { populateTable(dao.searchBaggage(kw)); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "searching baggage"); }
    }

    private Baggage buildFromForm(int bookingId) {
        Baggage bg = new Baggage();
        bg.setBaggageTag(txtTag.getText().trim());
        bg.setBookingId(bookingId);
        try { bg.setWeightKg(Double.parseDouble(txtWeight.getText().trim())); } catch (Exception ignored) {}
        bg.setBaggageType(str(cmbType.getSelectedItem()));
        bg.setStatus(str(cmbStatus.getSelectedItem()));
        try { bg.setExtraCharge(Double.parseDouble(txtExtraCharge.getText().trim())); } catch (Exception ignored) {}
        bg.setDescription(txtDesc.getText().trim());
        return bg;
    }

    private String generateTag() {
        return "BG-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private String str(Object o) { return o != null ? o.toString() : ""; }

    private void clearForm() {
        selectedId = -1;
        txtTag.setText(generateTag());
        cmbBooking.setSelectedIndex(0);
        txtWeight.setText(""); txtExtraCharge.setText("0.00"); txtDesc.setText("");
        cmbType.setSelectedIndex(0); cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }
}
