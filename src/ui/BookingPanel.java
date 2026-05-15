package ui;

import dao.*;
import models.Booking;
import models.Flight;
import models.Passenger;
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
 * BookingPanel - Module 2: Passenger Booking
 * References Module 1 (Flights). CRUD: Add, View, Update, Delete, Search.
 */
public class BookingPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private BookingDAOImpl dao;
    private FlightDAOImpl flightDao;
    private PassengerDAOImpl passengerDao;

    private JComboBox<String> cmbPassenger, cmbFlight;
    private JTextField txtSeatNo, txtBaseFare, txtTaxAmt, txtTotalAmt, txtRef;
    private JComboBox<String> cmbSeatClass, cmbStatus;
    private JTextArea txtSpecial;
    private JTextField txtSearch;

    private List<Passenger> passengerList;
    private List<Flight> flightList;
    private int selectedBookingId = -1;

    private static final String[] COLUMNS = {
        "ID", "Reference", "Passenger", "Flight", "Route",
        "Date", "Seat", "Class", "Status", "Total (PKR)"
    };

    public BookingPanel() {
        dao = new BookingDAOImpl();
        flightDao = new FlightDAOImpl();
        passengerDao = new PassengerDAOImpl();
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
        JLabel title = UIStyle.createLabel("📋  Booking Management", UIStyle.FONT_TITLE, UIStyle.text());
        JLabel sub   = UIStyle.createLabel("Module 2 — Create and manage passenger bookings (links to Flights)", UIStyle.FONT_BODY, UIStyle.textMuted());
        JPanel tb = new JPanel(new GridLayout(2,1,0,3)); tb.setOpaque(false);
        tb.add(title); tb.add(sub);
        header.add(tb, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setOpaque(false); split.setBorder(null);
        split.setDividerSize(6); split.setDividerLocation(330);
        split.setResizeWeight(0.42);
        split.setTopComponent(buildFormPanel());
        split.setBottomComponent(buildTablePanel());
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));
        JLabel fTitle = UIStyle.createLabel("Booking Details", UIStyle.FONT_HEADING, UIStyle.text());
        fTitle.setBorder(new EmptyBorder(0, 0, 8, 0));

        JPanel grid = new JPanel(new GridLayout(4, 6, 10, 10));
        grid.setOpaque(false);

        // Booking reference (auto-generated)
        JPanel refBlock = new JPanel(new BorderLayout(0,4)); refBlock.setOpaque(false);
        refBlock.add(UIStyle.createLabel("Booking Ref (Auto)", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        txtRef = UIStyle.createTextField();
        txtRef.setText(generateRef());
        txtRef.setEditable(false);
        txtRef.setForeground(UIStyle.accent());
        refBlock.add(txtRef, BorderLayout.CENTER);
        grid.add(refBlock);

        // Passenger combo
        JPanel pBlock = new JPanel(new BorderLayout(0,4)); pBlock.setOpaque(false);
        pBlock.add(UIStyle.createLabel("Passenger *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbPassenger = new JComboBox<>();
        cmbPassenger.setBackground(UIStyle.inputBg()); cmbPassenger.setForeground(UIStyle.text()); cmbPassenger.setFont(UIStyle.FONT_BODY);
        pBlock.add(cmbPassenger, BorderLayout.CENTER);
        grid.add(pBlock);

        // Flight combo
        JPanel fBlock = new JPanel(new BorderLayout(0,4)); fBlock.setOpaque(false);
        fBlock.add(UIStyle.createLabel("Flight *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbFlight = new JComboBox<>();
        cmbFlight.setBackground(UIStyle.inputBg()); cmbFlight.setForeground(UIStyle.text()); cmbFlight.setFont(UIStyle.FONT_BODY);
        cmbFlight.addActionListener(e -> autoFillFare());
        fBlock.add(cmbFlight, BorderLayout.CENTER);
        grid.add(fBlock);

        txtSeatNo  = addField(grid, "Seat No. (e.g. 12A) *");
        
        JPanel scBlock = new JPanel(new BorderLayout(0,4)); scBlock.setOpaque(false);
        scBlock.add(UIStyle.createLabel("Seat Class *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbSeatClass = UIStyle.createComboBox(new String[]{"ECONOMY","BUSINESS","FIRST"});
        cmbSeatClass.addActionListener(e -> recalcFare());
        scBlock.add(cmbSeatClass, BorderLayout.CENTER);
        grid.add(scBlock);

        txtBaseFare = addField(grid, "Base Fare (PKR) *");
        txtBaseFare.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { recalcFare(); }
        });
        txtTaxAmt   = addField(grid, "Tax (17%)");
        txtTaxAmt.setEditable(false); txtTaxAmt.setForeground(UIStyle.textMuted());
        txtTotalAmt = addField(grid, "Total Amount");
        txtTotalAmt.setEditable(false); txtTotalAmt.setForeground(UIStyle.accent());

        JPanel statusBlock = new JPanel(new BorderLayout(0,4)); statusBlock.setOpaque(false);
        statusBlock.add(UIStyle.createLabel("Status *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbStatus = UIStyle.createComboBox(new String[]{"CONFIRMED","PENDING","CANCELLED","CHECKED_IN"});
        statusBlock.add(cmbStatus, BorderLayout.CENTER);
        grid.add(statusBlock);

        JPanel specBlock = new JPanel(new BorderLayout(0,4)); specBlock.setOpaque(false);
        specBlock.add(UIStyle.createLabel("Special Requests", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        txtSpecial = UIStyle.createTextArea(2, 10);
        JScrollPane specScroll = new JScrollPane(txtSpecial);
        specScroll.setBackground(UIStyle.inputBg()); specScroll.getViewport().setBackground(UIStyle.inputBg());
        specScroll.setBorder(BorderFactory.createLineBorder(UIStyle.border()));
        specBlock.add(specScroll, BorderLayout.CENTER);
        grid.add(specBlock);

        // fill remaining
        for (int i = 0; i < 1; i++) grid.add(new JLabel());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        JButton btnAdd    = UIStyle.createAccentButton("+ Add Booking");
        JButton btnUpdate = UIStyle.createWarningButton("✏ Update");
        JButton btnDelete = UIStyle.createDangerButton("🗑 Cancel Booking");
        JButton btnClear  = UIStyle.createButton("✕ Clear", UIStyle.textMuted());
        JButton btnNew    = UIStyle.createButton("🔄 New Ref", UIStyle.accent2());
        btnAdd.addActionListener(e -> addBooking());
        btnUpdate.addActionListener(e -> updateBooking());
        btnDelete.addActionListener(e -> deleteBooking());
        btnClear.addActionListener(e -> clearForm());
        btnNew.addActionListener(e -> txtRef.setText(generateRef()));
        btnRow.add(btnAdd); btnRow.add(btnUpdate); btnRow.add(btnDelete);
        btnRow.add(btnClear); btnRow.add(btnNew);

        card.add(fTitle, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);
        card.add(btnRow, BorderLayout.SOUTH);
        return card;
    }

    private JTextField addField(JPanel grid, String label) {
        JPanel block = new JPanel(new BorderLayout(0,4)); block.setOpaque(false);
        block.add(UIStyle.createLabel(label, UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        JTextField tf = UIStyle.createTextField();
        block.add(tf, BorderLayout.CENTER);
        grid.add(block);
        return tf;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0,10));
        panel.setOpaque(false);
        JPanel searchBar = new JPanel(new BorderLayout(10,0));
        searchBar.setOpaque(false); searchBar.setBorder(new EmptyBorder(8,0,8,0));
        txtSearch = UIStyle.createSearchField();
        txtSearch.setPreferredSize(new Dimension(320, 36));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { searchBookings(); }
        });
        JButton btnRefresh = UIStyle.createButton("↻ Refresh", UIStyle.accent());
        btnRefresh.addActionListener(e -> loadData());
        searchBar.add(UIStyle.createLabel("All Bookings", UIStyle.FONT_SUBHEAD, UIStyle.text()), BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(btnRefresh, BorderLayout.EAST);

        table = UIStyle.createStyledTable(COLUMNS);
        tableModel = (DefaultTableModel) table.getModel();
        table.getColumnModel().getColumn(0).setMinWidth(0); table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(UIStyle.createScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadCombos() {
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                passengerList = passengerDao.getAllPassengers();
                flightList    = flightDao.getFlightsByStatus("SCHEDULED");
                return null;
            }
            @Override protected void done() {
                cmbPassenger.removeAllItems();
                cmbPassenger.addItem("-- Select Passenger --");
                for (Passenger p : passengerList) cmbPassenger.addItem(p.toString());
                cmbFlight.removeAllItems();
                cmbFlight.addItem("-- Select Flight --");
                for (Flight f : flightList) cmbFlight.addItem(f.toString());
            }
        };
        w.execute();
    }

    private void loadData() {
        new SwingWorker<List<Booking>, Void>() {
            @Override protected List<Booking> doInBackground() throws Exception { return dao.getAllBookings(); }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception ex) { ErrorHandler.handleException(BookingPanel.this, ex, "loading bookings"); }
            }
        }.execute();
    }

    private void populateTable(List<Booking> list) {
        tableModel.setRowCount(0);
        for (Booking b : list) {
            tableModel.addRow(new Object[]{
                b.getBookingId(), b.getBookingReference(), b.getPassengerName(), b.getFlightNumber(),
                b.getOrigin() + " → " + b.getDestination(), b.getDepartureDate(),
                b.getSeatNumber(), b.getSeatClass(), b.getBookingStatus(),
                String.format("%.2f", b.getTotalAmount())
            });
        }
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedBookingId = (int) tableModel.getValueAt(row, 0);
        txtRef.setText(str(tableModel.getValueAt(row, 1)));
        txtSeatNo.setText(str(tableModel.getValueAt(row, 6)));
        cmbSeatClass.setSelectedItem(tableModel.getValueAt(row, 7));
        cmbStatus.setSelectedItem(tableModel.getValueAt(row, 8));
        String total = str(tableModel.getValueAt(row, 9));
        txtTotalAmt.setText(total);
    }

    private void autoFillFare() {
        int idx = cmbFlight.getSelectedIndex();
        if (flightList == null || idx <= 0 || idx - 1 >= flightList.size()) return;
        Flight f = flightList.get(idx - 1);
        txtBaseFare.setText(String.format("%.2f", f.getTicketPrice()));
        recalcFare();
    }

    private void recalcFare() {
        try {
            double base = Double.parseDouble(txtBaseFare.getText().trim());
            String seatClass = (String) cmbSeatClass.getSelectedItem();
            double multiplier = switch (seatClass != null ? seatClass : "ECONOMY") {
                case "BUSINESS" -> 2.0;
                case "FIRST"    -> 3.5;
                default         -> 1.0;
            };
            double adjusted = base * multiplier;
            double tax = adjusted * 0.17;
            double total = adjusted + tax;
            txtTaxAmt.setText(String.format("%.2f", tax));
            txtTotalAmt.setText(String.format("%.2f", total));
        } catch (NumberFormatException ignored) {}
    }

    private void addBooking() {
        String passStr = cmbPassenger.getSelectedIndex() <= 0 ? "" : str(cmbPassenger.getSelectedItem());
        String fltStr  = cmbFlight.getSelectedIndex() <= 0 ? "" : str(cmbFlight.getSelectedItem());
        String err = InputValidator.validateBooking(passStr, fltStr, txtSeatNo.getText(),
                str(cmbSeatClass.getSelectedItem()), txtBaseFare.getText());
        if (err != null) { InputValidator.showError(this, err); return; }

        int passIdx = cmbPassenger.getSelectedIndex() - 1;
        int fltIdx  = cmbFlight.getSelectedIndex() - 1;
        if (passIdx < 0 || fltIdx < 0) { ErrorHandler.showError(this, "Select passenger and flight."); return; }

        try {
            Passenger p = passengerList.get(passIdx);
            Flight f    = flightList.get(fltIdx);
            String seat = txtSeatNo.getText().trim().toUpperCase();

            // Duplicate seat check
            if (!flightDao.isSeatAvailable(f.getFlightId(), seat)) {
                ErrorHandler.showError(this, "Seat " + seat + " is already taken on flight " + f.getFlightNumber() + "!");
                return;
            }

            Booking b = buildFromForm(p.getPassengerId(), f.getFlightId());
            dao.addBooking(b);
            flightDao.decrementAvailableSeats(f.getFlightId());
            ErrorHandler.showSuccess(this, "Booking confirmed! Ref: " + b.getBookingReference());
            clearForm(); loadData(); loadCombos();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "adding booking"); }
    }

    private void updateBooking() {
        if (selectedBookingId < 0) { ErrorHandler.showWarning(this, "Please select a booking."); return; }
        try {
            Booking existing = dao.getBookingById(selectedBookingId);
            if (existing == null) { ErrorHandler.showError(this, "Booking not found."); return; }
            existing.setSeatNumber(txtSeatNo.getText().trim().toUpperCase());
            existing.setSeatClass(str(cmbSeatClass.getSelectedItem()));
            existing.setBookingStatus(str(cmbStatus.getSelectedItem()));
            existing.setSpecialRequests(txtSpecial.getText().trim());
            try { existing.setTotalAmount(Double.parseDouble(txtTotalAmt.getText().trim())); } catch (Exception ignored) {}
            dao.updateBooking(existing);
            ErrorHandler.showSuccess(this, "Booking updated!");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "updating booking"); }
    }

    private void deleteBooking() {
        if (selectedBookingId < 0) { ErrorHandler.showWarning(this, "Select a booking to cancel/delete."); return; }
        if (!ErrorHandler.showConfirm(this, "Delete/cancel this booking? This will free the seat.")) return;
        try {
            Booking b = dao.getBookingById(selectedBookingId);
            dao.deleteBooking(selectedBookingId);
            if (b != null) flightDao.incrementAvailableSeats(b.getFlightId());
            ErrorHandler.showSuccess(this, "Booking deleted. Seat released.");
            clearForm(); loadData(); loadCombos();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "deleting booking"); }
    }

    private void searchBookings() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty() || kw.startsWith("🔍")) { loadData(); return; }
        try { populateTable(dao.searchBookings(kw)); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "searching bookings"); }
    }

    private Booking buildFromForm(int passengerId, int flightId) throws Exception {
        Booking b = new Booking();
        b.setBookingReference(txtRef.getText().trim());
        b.setPassengerId(passengerId);
        b.setFlightId(flightId);
        b.setSeatNumber(txtSeatNo.getText().trim().toUpperCase());
        b.setSeatClass(str(cmbSeatClass.getSelectedItem()));
        b.setBookingStatus(str(cmbStatus.getSelectedItem()));
        b.setBaseFare(Double.parseDouble(txtBaseFare.getText().trim()));
        b.setTaxAmount(Double.parseDouble(txtTaxAmt.getText().trim()));
        b.setTotalAmount(Double.parseDouble(txtTotalAmt.getText().trim()));
        b.setSpecialRequests(txtSpecial.getText().trim());
        return b;
    }

    private String generateRef() {
        return "SW-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String str(Object o) { return o != null ? o.toString() : ""; }

    private void clearForm() {
        selectedBookingId = -1;
        txtRef.setText(generateRef());
        cmbPassenger.setSelectedIndex(0); cmbFlight.setSelectedIndex(0);
        txtSeatNo.setText(""); txtBaseFare.setText(""); txtTaxAmt.setText(""); txtTotalAmt.setText("");
        cmbSeatClass.setSelectedIndex(0); cmbStatus.setSelectedIndex(0);
        txtSpecial.setText("");
        table.clearSelection();
    }
}
