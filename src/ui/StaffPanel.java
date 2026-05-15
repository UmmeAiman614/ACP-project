package ui;

import dao.StaffDAOImpl;
import models.Staff;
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
 * StaffPanel - Module 1: Staff Administration
 * CRUD: Add, View, Update, Delete, Search
 */
public class StaffPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private StaffDAOImpl dao;

    private JTextField txtCode, txtFirst, txtLast, txtCnic, txtPhone, txtEmail;
    private JTextField txtDept, txtSalary, txtPassword;
    private JComboBox<String> cmbRole, cmbStatus;
    private JTextField txtSearch;

    private int selectedStaffId = -1;

    private static final String[] COLUMNS = {
        "ID", "Code", "First Name", "Last Name", "CNIC", "Phone", "Email",
        "Role", "Department", "Salary", "Status"
    };

    public StaffPanel() {
        dao = new StaffDAOImpl();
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
        JLabel title = UIStyle.createLabel("👔  Staff Administration", UIStyle.FONT_TITLE, UIStyle.text());
        JLabel sub = UIStyle.createLabel("Module 1 — Manage airline staff records", UIStyle.FONT_BODY, UIStyle.textMuted());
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
        JLabel fTitle = UIStyle.createLabel("Staff Details", UIStyle.FONT_HEADING, UIStyle.text());
        fTitle.setBorder(new EmptyBorder(0, 0, 8, 0));

        JPanel grid = new JPanel(new GridLayout(4, 6, 10, 10));
        grid.setOpaque(false);

        txtCode     = addField(grid, "Staff Code *");
        txtFirst    = addField(grid, "First Name *");
        txtLast     = addField(grid, "Last Name *");
        txtCnic     = addField(grid, "CNIC (13 digits) *");
        txtPhone    = addField(grid, "Phone (11 digits) *");
        txtEmail    = addField(grid, "Email");

        JPanel roleBlock = new JPanel(new BorderLayout(0,4)); roleBlock.setOpaque(false);
        roleBlock.add(UIStyle.createLabel("Role *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbRole = UIStyle.createComboBox(new String[]{"ADMIN", "PILOT", "CO_PILOT", "FLIGHT_ATTENDANT", "GROUND_CREW"});
        roleBlock.add(cmbRole, BorderLayout.CENTER);
        grid.add(roleBlock);

        txtDept     = addField(grid, "Department *");
        txtSalary   = addField(grid, "Salary (PKR) *");

        JPanel statusBlock = new JPanel(new BorderLayout(0,4)); statusBlock.setOpaque(false);
        statusBlock.add(UIStyle.createLabel("Status *", UIStyle.FONT_SMALL, UIStyle.textMuted()), BorderLayout.NORTH);
        cmbStatus = UIStyle.createComboBox(new String[]{"ACTIVE","INACTIVE","ON_LEAVE"});
        statusBlock.add(cmbStatus, BorderLayout.CENTER);
        grid.add(statusBlock);

        txtPassword = addField(grid, "Password *");
        // fill remaining
        for (int i = 0; i < 1; i++) grid.add(new JLabel());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        JButton btnAdd    = UIStyle.createAccentButton("+ Add Staff");
        JButton btnUpdate = UIStyle.createWarningButton("✏ Update");
        JButton btnDelete = UIStyle.createDangerButton("🗑 Delete");
        JButton btnClear  = UIStyle.createButton("✕ Clear", UIStyle.textMuted());
        btnAdd.addActionListener(e -> addStaff());
        btnUpdate.addActionListener(e -> updateStaff());
        btnDelete.addActionListener(e -> deleteStaff());
        btnClear.addActionListener(e -> clearForm());
        btnRow.add(btnAdd); btnRow.add(btnUpdate); btnRow.add(btnDelete); btnRow.add(btnClear);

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
            @Override public void keyReleased(KeyEvent e) { searchStaff(); }
        });
        JButton btnRefresh = UIStyle.createButton("↻ Refresh", UIStyle.accent());
        btnRefresh.addActionListener(e -> loadData());
        JLabel tTitle = UIStyle.createLabel("All Staff Members", UIStyle.FONT_SUBHEAD, UIStyle.text());
        searchBar.add(tTitle, BorderLayout.WEST);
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
        SwingWorker<List<Staff>, Void> w = new SwingWorker<>() {
            @Override protected List<Staff> doInBackground() throws Exception { return dao.getAllStaff(); }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception ex) { ErrorHandler.handleException(StaffPanel.this, ex, "loading staff"); }
            }
        };
        w.execute();
    }

    private void populateTable(List<Staff> list) {
        tableModel.setRowCount(0);
        for (Staff s : list) {
            tableModel.addRow(new Object[]{
                s.getStaffId(), s.getStaffCode(), s.getFirstName(), s.getLastName(),
                s.getCnic(), s.getPhone(), s.getEmail(), s.getRole(),
                s.getDepartment(), String.format("%.2f", s.getSalary()), s.getStatus()
            });
        }
    }

    private void populateForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedStaffId = (int) tableModel.getValueAt(row, 0);
        txtCode.setText((String) tableModel.getValueAt(row, 1));
        txtFirst.setText((String) tableModel.getValueAt(row, 2));
        txtLast.setText((String) tableModel.getValueAt(row, 3));
        txtCnic.setText((String) tableModel.getValueAt(row, 4));
        txtPhone.setText((String) tableModel.getValueAt(row, 5));
        txtEmail.setText((String) tableModel.getValueAt(row, 6));
        cmbRole.setSelectedItem(tableModel.getValueAt(row, 7));
        txtDept.setText((String) tableModel.getValueAt(row, 8));
        txtSalary.setText(tableModel.getValueAt(row, 9).toString().replace(",", ""));
        cmbStatus.setSelectedItem(tableModel.getValueAt(row, 10));
    }

    private void addStaff() {
        String err = InputValidator.validateStaff(
            txtCode.getText(), txtFirst.getText(), txtLast.getText(),
            txtCnic.getText(), txtPhone.getText(), txtEmail.getText(),
            (String) cmbRole.getSelectedItem(), txtDept.getText(), txtSalary.getText());
        if (err != null) { InputValidator.showError(this, err); return; }
        if (txtPassword.getText().trim().isEmpty()) { InputValidator.showError(this, "Password is required."); return; }
        try {
            Staff s = buildFromForm();
            dao.addStaff(s);
            ErrorHandler.showSuccess(this, "Staff member added successfully!");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "adding staff"); }
    }

    private void updateStaff() {
        if (selectedStaffId < 0) { ErrorHandler.showWarning(this, "Please select a staff member to update."); return; }
        String err = InputValidator.validateStaff(
            txtCode.getText(), txtFirst.getText(), txtLast.getText(),
            txtCnic.getText(), txtPhone.getText(), txtEmail.getText(),
            (String) cmbRole.getSelectedItem(), txtDept.getText(), txtSalary.getText());
        if (err != null) { InputValidator.showError(this, err); return; }
        try {
            Staff s = buildFromForm();
            s.setStaffId(selectedStaffId);
            dao.updateStaff(s);
            ErrorHandler.showSuccess(this, "Staff updated successfully!");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "updating staff"); }
    }

    private void deleteStaff() {
        if (selectedStaffId < 0) { ErrorHandler.showWarning(this, "Please select a staff member."); return; }
        if (!ErrorHandler.showConfirm(this, "Delete this staff member permanently?")) return;
        try {
            dao.deleteStaff(selectedStaffId);
            ErrorHandler.showSuccess(this, "Staff deleted.");
            clearForm(); loadData();
        } catch (java.sql.SQLException ex) { ErrorHandler.handleSQLException(this, ex); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "deleting staff"); }
    }

    private void searchStaff() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty() || kw.startsWith("🔍")) { loadData(); return; }
        try { populateTable(dao.searchStaff(kw)); }
        catch (Exception ex) { ErrorHandler.handleException(this, ex, "searching staff"); }
    }

    private Staff buildFromForm() {
        Staff s = new Staff();
        s.setStaffCode(txtCode.getText().trim());
        s.setFirstName(txtFirst.getText().trim());
        s.setLastName(txtLast.getText().trim());
        s.setCnic(txtCnic.getText().trim());
        s.setPhone(txtPhone.getText().trim());
        s.setEmail(txtEmail.getText().trim());
        s.setRole((String) cmbRole.getSelectedItem());
        s.setDepartment(txtDept.getText().trim());
        s.setSalary(Double.parseDouble(txtSalary.getText().trim()));
        s.setStatus((String) cmbStatus.getSelectedItem());
        s.setPassword(txtPassword.getText().trim());
        return s;
    }

    private void clearForm() {
        selectedStaffId = -1;
        txtCode.setText(""); txtFirst.setText(""); txtLast.setText("");
        txtCnic.setText(""); txtPhone.setText(""); txtEmail.setText("");
        txtDept.setText(""); txtSalary.setText(""); txtPassword.setText("");
        cmbRole.setSelectedIndex(0); cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }
}
