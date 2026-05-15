package dao;

import db.DBConnection;
import models.Staff;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * StaffDAOImpl - Module 1: Flight Scheduling & Staff Admin
 */
public class StaffDAOImpl implements StaffDAO {

    @Override
    public void addStaff(Staff staff) throws SQLException {
        String sql = "INSERT INTO staff (staff_code, first_name, last_name, cnic, phone, email, " +
                     "role, department, salary, status, password) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.getStaffCode());
            ps.setString(2, staff.getFirstName());
            ps.setString(3, staff.getLastName());
            ps.setString(4, staff.getCnic());
            ps.setString(5, staff.getPhone());
            ps.setString(6, staff.getEmail());
            ps.setString(7, staff.getRole());
            ps.setString(8, staff.getDepartment());
            ps.setDouble(9, staff.getSalary());
            ps.setString(10, staff.getStatus());
            ps.setString(11, staff.getPassword());
            ps.executeUpdate();
        }
    }

    @Override
    public void updateStaff(Staff staff) throws SQLException {
        String sql = "UPDATE staff SET staff_code=?, first_name=?, last_name=?, cnic=?, phone=?, " +
                     "email=?, role=?, department=?, salary=?, status=? WHERE staff_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.getStaffCode());
            ps.setString(2, staff.getFirstName());
            ps.setString(3, staff.getLastName());
            ps.setString(4, staff.getCnic());
            ps.setString(5, staff.getPhone());
            ps.setString(6, staff.getEmail());
            ps.setString(7, staff.getRole());
            ps.setString(8, staff.getDepartment());
            ps.setDouble(9, staff.getSalary());
            ps.setString(10, staff.getStatus());
            ps.setInt(11, staff.getStaffId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteStaff(int staffId) throws SQLException {
        String sql = "DELETE FROM staff WHERE staff_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            ps.executeUpdate();
        }
    }

    @Override
    public Staff getStaffById(int staffId) throws SQLException {
        String sql = "SELECT * FROM staff WHERE staff_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapStaff(rs);
        }
        return null;
    }

    @Override
    public Staff getStaffByCodeAndPassword(String staffCode, String password) throws SQLException {
        String sql = "SELECT * FROM staff WHERE staff_code=? AND password=? AND status='ACTIVE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffCode);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapStaff(rs);
        }
        return null;
    }

    @Override
    public List<Staff> getAllStaff() throws SQLException {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT * FROM staff ORDER BY first_name";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapStaff(rs));
        }
        return list;
    }

    @Override
    public List<Staff> searchStaff(String keyword) throws SQLException {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT * FROM staff WHERE staff_code LIKE ? OR first_name LIKE ? " +
                     "OR last_name LIKE ? OR cnic LIKE ? OR role LIKE ? OR department LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            for (int i = 1; i <= 6; i++) ps.setString(i, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapStaff(rs));
        }
        return list;
    }

    @Override
    public int getTotalStaff() throws SQLException {
        String sql = "SELECT COUNT(*) FROM staff WHERE status='ACTIVE'";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Staff mapStaff(ResultSet rs) throws SQLException {
        Staff s = new Staff();
        s.setStaffId(rs.getInt("staff_id"));
        s.setStaffCode(rs.getString("staff_code"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        s.setCnic(rs.getString("cnic"));
        s.setPhone(rs.getString("phone"));
        s.setEmail(rs.getString("email"));
        s.setRole(rs.getString("role"));
        s.setDepartment(rs.getString("department"));
        s.setSalary(rs.getDouble("salary"));
        s.setStatus(rs.getString("status"));
        s.setPassword(rs.getString("password"));
        return s;
    }
}
