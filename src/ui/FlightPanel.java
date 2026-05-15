package ui;

import dao.FlightDAOImpl;
import models.Flight;
import utils.ErrorHandler;
import utils.InputValidator;
import utils.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * FlightPanel - Module 1: Flight Scheduling & Staff Admin
 * CRUD: Add, View (JTable), Update, Delete, Search
 */
public class FlightPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private FlightDAOImpl dao;

    // Form fields
    private JTextField txtFlightNo, txtOrigin, txtDestination, txtDate;
    private JTextField txtDepTime, txtArrTime, txtTotalSeats, txtPrice, txtAircraft;
    private JComboBox<String> cmbStatus;
    private JTextField txtSearch;

    private int selectedFlightId = -1;

    private static final String[] COLUMNS = {
        "ID", "Flight #", "Origin", "Destination", "Date",
        "Dep. Time", "Arr. Time", "Status", "Seats", "Avail.", "Price (PKR)", "Aircraft"
    };

    public FlightPanel() {
        dao = new FlightDAOImpl();
        initUI();
        loadData();
    }

    private void initUI() {
        setBackground(UIStyle.bg());
        setLayout(new BorderLayout(0, 0));
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel title = UIStyle.createLabel("✈  Flight Management", UIStyle.FONT_TITLE, UIStyle.text());
        JLabel subtitle = UIStyle.createLabel("Module 1 — Schedule and manage all flights",
                UIStyle.FONT_BODY, UIStyle.textMuted());
        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);
        header.add(titleBlock, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // Split: form (top) + table (bottom)
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setOpaque(false);
        split.setBorder(null);
        split.setDividerSize(6);
        split.setDividerLocation(280);
        split.setResizeWeight(0.35);
        split.setBackground(UIStyle.bg());

        split.setTopComponent(buildFormPanel());
        split.setBottomComponent(buildTablePanel());

        add(split, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JLabel formTitle = UIStyle.createLabel("Flight Details", UIStyle.FONT_HEADING, UIStyle.text());
        formTitle.setBorder(new EmptyBorder(0, 0, 8, 0));

        // 3-column grid for fields
        JPanel fieldsGrid = new JPanel(new GridLayout(3, 6, 10, 10));
        fieldsGrid.setOpaque(false);

        txtFlightNo    = addFormField(fieldsGrid, "Flight Number *");
        txtOrigin      = addFormField(fieldsGrid, "Origin *");
        txtDestination = addFormField(fieldsGrid, "Destination *");
        txtDate        = addFormField(fieldsGrid, "Date (YYYY-MM-DD) *");
        txtDepTime     = addFormField(fieldsGrid, "Departure (HH:MM) *");
        txtArrTime     = addFormField(fieldsGrid, "Arrival (HH:MM) *");
        txtTotalSeats  = addFormField(fieldsGrid, "Total Seats *");
        txtPrice       = addFormField(fieldsGrid, "Price (PKR) *");
        txtAircraft    = addFormField(fieldsGrid, "Aircraft Type *");

        // Status combo
        JPanel statusBlock = new JPanel(new BorderLayout(0, 4));
        statusBlock.setOpaque(false);
        JLabel statusLbl = UIStyle.createLabel("Status *", UIStyle.FONT_SUBHEAD, UIStyle.text());
        cmbStatus = UIStyle.createComboBox(new String[]{"SCHEDULED", "DELAYED", "CANCELLED", "COMPLETED"});
        statusBlock.add(statusLbl, BorderLayout.NORTH);
        statusBlock.add(cmbStatus, BorderLayout.CENTER);
        fieldsGrid.add(statusBlock);

        // Fill remaining cells
        for (int i = 0; i < 2; i++) fieldsGrid.add(new JLabel());

        // Buttons row
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);

        JButton btnAdd    = UIStyle.createAccentButton("+ Add Flight");
        JButton btnUpdate = UIStyle.createWarningButton("✏ Update");
        JButton btnDelete = UIStyle.createDangerButton("🗑 Delete");
        JButton btnClear  = UIStyle.createButton("✕ Clear", UIStyle.textMuted());

        btnAdd.addActionListener(e -> addFlight());
        btnUpdate.addActionListener(e -> updateFlight());
        btnDelete.addActionListener(e -> deleteFlight());
        btnClear.addActionListener(e -> clearForm());

        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnClear);

        card.add(formTitle, BorderLayout.NORTH);
        card.add(fieldsGrid, BorderLayout.CENTER);
        card.add(btnRow, BorderLayout.SOUTH);
        return card;
    }

    private JTextField addFormField(JPanel grid, String label) {
        JPanel block = new JPanel(new BorderLayout(0, 4));
        block.setOpaque(false);
        block.add(UIStyle.createLabel(label, UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        JTextField tf = UIStyle.createTextField();
        block.add(tf, BorderLayout.CENTER);
        grid.add(block);
        return tf;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        // Search + refresh bar
        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);
        searchBar.setBorder(new EmptyBorder(8, 0, 8, 0));

        txtSearch = UIStyle.createSearchField();
        txtSearch.setPreferredSize(new Dimension(320, 36));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { searchFlights(); }
        });

        JButton btnRefresh = UIStyle.createButton("↻ Refresh", UIStyle.accent());
        btnRefresh.addActionListener(e -> loadData());

        JLabel tableTitle = UIStyle.createLabel("All Flights", UIStyle.FONT_SUBHEAD, UIStyle.text());
        searchBar.add(tableTitle, BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(btnRefresh, BorderLayout.EAST);

        table = UIStyle.createStyledTable(COLUMNS);
        tableModel = (DefaultTableModel) table.getModel();

        // Hide ID column
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });

        JScrollPane scrollPane = UIStyle.createScrollPane(table);

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void loadData() {
        SwingWorker<List<Flight>, Void> worker = new SwingWorker<>() {
            @Override protected List<Flight> doInBackground() throws Exception {
                return dao.getAllFlights();
            }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception e) { ErrorHandler.handleException(FlightPanel.this, e, "loading flights"); }
            }
        };
        worker.execute();
    }

    private void populateTable(List<Flight> flights) {
        tableModel.setRowCount(0);
        for (Flight f : flights) {
            tableModel.addRow(new Object[]{
                f.getFlightId(), f.getFlightNumber(), f.getOrigin(), f.getDestination(),
                f.getDepartureDate(), f.getDepartureTime(), f.getArrivalTime(),
                f.getStatus(), f.getTotalSeats(), f.getAvailableSeats(),
                String.format("%.2f", f.getTicketPrice()), f.getAircraftType()
            });
        }
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedFlightId = (int) tableModel.getValueAt(row, 0);
        txtFlightNo.setText((String) tableModel.getValueAt(row, 1));
        txtOrigin.setText((String) tableModel.getValueAt(row, 2));
        txtDestination.setText((String) tableModel.getValueAt(row, 3));
        Object dateObj = tableModel.getValueAt(row, 4);
        txtDate.setText(dateObj != null ? dateObj.toString() : "");
        Object depT = tableModel.getValueAt(row, 5);
        txtDepTime.setText(depT != null ? depT.toString().substring(0, 5) : "");
        Object arrT = tableModel.getValueAt(row, 6);
        txtArrTime.setText(arrT != null ? arrT.toString().substring(0, 5) : "");
        cmbStatus.setSelectedItem(tableModel.getValueAt(row, 7));
        txtTotalSeats.setText(tableModel.getValueAt(row, 8).toString());
        txtPrice.setText(tableModel.getValueAt(row, 10).toString().replace(",", ""));
        txtAircraft.setText((String) tableModel.getValueAt(row, 11));
    }

    private void addFlight() {
        String err = InputValidator.validateFlight(
            txtFlightNo.getText(), txtOrigin.getText(), txtDestination.getText(),
            txtDate.getText(), txtDepTime.getText(), txtArrTime.getText(),
            txtTotalSeats.getText(), txtPrice.getText(), txtAircraft.getText());
        if (err != null) { InputValidator.showError(this, err); return; }

        try {
            Flight f = buildFlightFromForm();
            dao.addFlight(f);
            ErrorHandler.showSuccess(this, "Flight added successfully!");
            clearForm(); loadData();
        } catch (Exception e) {
            if (e instanceof java.sql.SQLException) ErrorHandler.handleSQLException(this, (java.sql.SQLException) e);
            else ErrorHandler.handleException(this, e, "adding flight");
        }
    }

    private void updateFlight() {
        if (selectedFlightId < 0) { ErrorHandler.showWarning(this, "Please select a flight to update."); return; }
        String err = InputValidator.validateFlight(
            txtFlightNo.getText(), txtOrigin.getText(), txtDestination.getText(),
            txtDate.getText(), txtDepTime.getText(), txtArrTime.getText(),
            txtTotalSeats.getText(), txtPrice.getText(), txtAircraft.getText());
        if (err != null) { InputValidator.showError(this, err); return; }

        try {
            Flight f = buildFlightFromForm();
            f.setFlightId(selectedFlightId);
            f.setAvailableSeats(f.getTotalSeats()); // Adjust if needed
            dao.updateFlight(f);
            ErrorHandler.showSuccess(this, "Flight updated successfully!");
            clearForm(); loadData();
        } catch (Exception e) {
            if (e instanceof java.sql.SQLException) ErrorHandler.handleSQLException(this, (java.sql.SQLException) e);
            else ErrorHandler.handleException(this, e, "updating flight");
        }
    }

    private void deleteFlight() {
        if (selectedFlightId < 0) { ErrorHandler.showWarning(this, "Please select a flight to delete."); return; }
        if (!ErrorHandler.showConfirm(this, "Delete this flight? This may affect bookings.")) return;
        try {
            dao.deleteFlight(selectedFlightId);
            ErrorHandler.showSuccess(this, "Flight deleted.");
            clearForm(); loadData();
        } catch (Exception e) {
            if (e instanceof java.sql.SQLException) ErrorHandler.handleSQLException(this, (java.sql.SQLException) e);
            else ErrorHandler.handleException(this, e, "deleting flight");
        }
    }

    private void searchFlights() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty() || kw.startsWith("🔍")) { loadData(); return; }
        try {
            populateTable(dao.searchFlights(kw));
        } catch (Exception e) {
            ErrorHandler.handleException(this, e, "searching flights");
        }
    }

    private Flight buildFlightFromForm() throws Exception {
        Flight f = new Flight();
        f.setFlightNumber(txtFlightNo.getText().trim());
        f.setOrigin(txtOrigin.getText().trim());
        f.setDestination(txtDestination.getText().trim());
        f.setDepartureDate(Date.valueOf(txtDate.getText().trim()));
        f.setDepartureTime(Time.valueOf(txtDepTime.getText().trim() + ":00"));
        f.setArrivalTime(Time.valueOf(txtArrTime.getText().trim() + ":00"));
        f.setStatus((String) cmbStatus.getSelectedItem());
        int seats = Integer.parseInt(txtTotalSeats.getText().trim());
        f.setTotalSeats(seats);
        f.setAvailableSeats(seats);
        f.setTicketPrice(Double.parseDouble(txtPrice.getText().trim()));
        f.setAircraftType(txtAircraft.getText().trim());
        return f;
    }

    private void clearForm() {
        selectedFlightId = -1;
        txtFlightNo.setText(""); txtOrigin.setText(""); txtDestination.setText("");
        txtDate.setText(""); txtDepTime.setText(""); txtArrTime.setText("");
        txtTotalSeats.setText(""); txtPrice.setText(""); txtAircraft.setText("");
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }
}
