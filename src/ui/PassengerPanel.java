package ui;

import dao.PassengerDAOImpl;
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

/**
 * PassengerPanel - Module 2: Passenger Management
 * CRUD: Add, View, Update, Delete, Search
 */
public class PassengerPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private PassengerDAOImpl dao;

    private JTextField txtCode, txtFirst, txtLast, txtCnic, txtPhone, txtEmail;
    private JTextField txtNationality, txtPassport, txtDob, txtAddress;
    private JComboBox<String> cmbGender;
    private JTextField txtSearch;

    private int selectedId = -1;

    private static final String[] COLUMNS = {
        "ID","Code","First Name","Last Name","CNIC","Phone",
        "Email","Nationality","Passport","DOB","Gender"
    };

    public PassengerPanel() {
        dao = new PassengerDAOImpl();
        initUI();
        loadData();
    }

    private void initUI() {
        setBackground(UIStyle.bg());
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        JLabel title = UIStyle.createLabel("👤  Passenger Management", UIStyle.FONT_TITLE, UIStyle.text());
        JLabel sub   = UIStyle.createLabel("Module 2 — Register and manage passengers", UIStyle.FONT_BODY, UIStyle.textMuted());
        JPanel tb = new JPanel(new GridLayout(2,1,0,3)); tb.setOpaque(false);
        tb.add(title); tb.add(sub);
        header.add(tb, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setOpaque(false); split.setBorder(null);
        split.setDividerSize(6); split.setDividerLocation(310);
        split.setResizeWeight(0.40);
        split.setTopComponent(buildFormPanel());
        split.setBottomComponent(buildTablePanel());
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));
        JLabel fTitle = UIStyle.createLabel("Passenger Details", UIStyle.FONT_HEADING, UIStyle.text());
        fTitle.setBorder(new EmptyBorder(0, 0, 8, 0));

        JPanel grid = new JPanel(new GridLayout(4, 6, 10, 10));
        grid.setOpaque(false);

        txtCode        = addField(grid, "Passenger Code *");
        txtFirst       = addField(grid, "First Name *");
        txtLast        = addField(grid, "Last Name *");
        txtCnic        = addField(grid, "CNIC (13 digits) *");
        txtPhone       = addField(grid, "Phone (11 digits) *");
        txtEmail       = addField(grid, "Email");
        txtNationality = addField(grid, "Nationality *");
        txtPassport    = addField(grid, "Passport No.");
        txtDob         = addField(grid, "Date of Birth (YYYY-MM-DD) *");

        JPanel genderBlock = new JPanel(new BorderLayout(0,4)); genderBlock.setOpaque(false);
        genderBlock.add(UIStyle.createLabel("Gender *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbGender = UIStyle.createComboBox(new String[]{"MALE","FEMALE","OTHER"});
        genderBlock.add(cmbGender, BorderLayout.CENTER);
        grid.add(genderBlock);

        txtAddress = addField(grid, "Address");
        grid.add(new JLabel()); // filler

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        JButton btnAdd    = UIStyle.createAccentButton("+ Add Passenger");
        JButton btnUpdate = UIStyle.createWarningButton("✏ Update");
        JButton btnDelete = UIStyle.createDangerButton("🗑 Delete");
        JButton btnClear  = UIStyle.createButton("✕ Clear", UIStyle.textMuted());
        btnAdd.addActionListener(e -> addPassenger());
        btnUpdate.addActionListener(e -> updatePassenger());
        btnDelete.addActionListener(e -> deletePassenger());
        btnClear.addActionListener(e -> clearForm());
        btnRow.add(btnAdd); btnRow.add(btnUpdate); btnRow.add(btnDelete); btnRow.add(btnClear);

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
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JPanel searchBar = new JPanel(new BorderLayout(10,0));
        searchBar.setOpaque(false);
        searchBar.setBorder(new EmptyBorder(8,0,8,0));
        txtSearch = UIStyle.createSearchField();
        txtSearch.setPreferredSize(new Dimension(320, 36));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { searchPassengers(); }
        });
        JButton btnRefresh = UIStyle.createButton("↻ Refresh", UIStyle.accent());
        btnRefresh.addActionListener(e -> loadData());
        searchBar.add(UIStyle.createLabel("All Passengers", UIStyle.FONT_SUBHEAD, UIStyle.text()), BorderLayout.WEST);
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

    private void loadData() {
        new SwingWorker<List<Passenger>, Void>() {
            @Override protected List<Passenger> doInBackground() throws Exception { return dao.getAllPassengers(); }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception ex) { ErrorHandler.handleException(PassengerPanel.this, ex, "loading passengers"); }
            }
        }.execute();
    }

    private void populateTable(List<Passenger> list) {
        tableModel.setRowCount(0);
        for (Passenger p : list) {
            tableModel.addRow(new Object[]{
                p.getPassengerId(), p.getPassengerCode(), p.getFirstName(), p.getLastName(),
                p.getCnic(), p.getPhone(), p.getEmail(), p.getNationality(),
                p.getPassportNumber(), p.getDateOfBirth(), p.getGender()
            });
        }
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        txtCode.setText(str(tableModel.getValueAt(row, 1)));
        txtFirst.setText(str(tableModel.getValueAt(row, 2)));
        txtLast.setText(str(tableModel.getValueAt(row, 3)));
        txtCnic.setText(str(tableModel.getValueAt(row, 4)));
        txtPhone.setText(str(tableModel.getValueAt(row, 5)));
        txtEmail.setText(str(tableModel.getValueAt(row, 6)));
        txtNationality.setText(str(tableModel.getValueAt(row, 7)));
        txtPassport.setText(str(tableModel.getValueAt(row, 8)));
        txtDob.setText(str(tableModel.getValueAt(row, 9)));
        cmbGender.setSelectedItem(tableModel.getValueAt(row, 10));
    }

    private String str(Object o) { return o != null ? o.toString() : ""; }

    private void addPassenger() {
        String err = InputValidator.validatePassenger(
            txtCode.getText(), txtFirst.getText(), txtLast.getText(),
            txtCnic.getText(), txtPhone.getText(), txtEmail.getText(),
            txtNationality.getText(), txtDob.getText(), str(cmbGender.getSelectedItem()));
        if (err != null) { InputValidator.showError(this, err); return; }
        try {
            if (dao.cnicExists(txtCnic.getText().trim(), 0))
            { ErrorHandler.showError(this, "A passenger with this CNIC already exists."); return; }
            dao.addPassenger(buildFromForm());
            ErrorHandler.showSuccess(this, "Passenger added successfully!");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "adding passenger"); }
    }

    private void updatePassenger() {
        if (selectedId < 0) { ErrorHandler.showWarning(this, "Please select a passenger."); return; }
        String err = InputValidator.validatePassenger(
            txtCode.getText(), txtFirst.getText(), txtLast.getText(),
            txtCnic.getText(), txtPhone.getText(), txtEmail.getText(),
            txtNationality.getText(), txtDob.getText(), str(cmbGender.getSelectedItem()));
        if (err != null) { InputValidator.showError(this, err); return; }
        try {
            if (dao.cnicExists(txtCnic.getText().trim(), selectedId))
            { ErrorHandler.showError(this, "Another passenger already has this CNIC."); return; }
            Passenger p = buildFromForm();
            p.setPassengerId(selectedId);
            dao.updatePassenger(p);
            ErrorHandler.showSuccess(this, "Passenger updated!");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "updating passenger"); }
    }

    private void deletePassenger() {
        if (selectedId < 0) { ErrorHandler.showWarning(this, "Please select a passenger."); return; }
        if (!ErrorHandler.showConfirm(this, "Delete this passenger? Their bookings will also be affected.")) return;
        try {
            dao.deletePassenger(selectedId);
            ErrorHandler.showSuccess(this, "Passenger deleted.");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "deleting passenger"); }
    }

    private void searchPassengers() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty() || kw.startsWith("🔍")) { loadData(); return; }
        try { populateTable(dao.searchPassengers(kw)); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "searching passengers"); }
    }

    private Passenger buildFromForm() {
        Passenger p = new Passenger();
        p.setPassengerCode(txtCode.getText().trim());
        p.setFirstName(txtFirst.getText().trim());
        p.setLastName(txtLast.getText().trim());
        p.setCnic(txtCnic.getText().trim());
        p.setPhone(txtPhone.getText().trim());
        p.setEmail(txtEmail.getText().trim());
        p.setNationality(txtNationality.getText().trim());
        p.setPassportNumber(txtPassport.getText().trim());
        p.setDateOfBirth(txtDob.getText().trim());
        p.setGender(str(cmbGender.getSelectedItem()));
        p.setAddress(txtAddress.getText().trim());
        return p;
    }

    private void clearForm() {
        selectedId = -1;
        txtCode.setText(""); txtFirst.setText(""); txtLast.setText("");
        txtCnic.setText(""); txtPhone.setText(""); txtEmail.setText("");
        txtNationality.setText(""); txtPassport.setText(""); txtDob.setText(""); txtAddress.setText("");
        cmbGender.setSelectedIndex(0);
        table.clearSelection();
    }
}
