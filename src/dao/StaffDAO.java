package dao;

import models.Staff;
import java.sql.SQLException;
import java.util.List;

/**
 * StaffDAO Interface - Module 1
 */
public interface StaffDAO {
    void addStaff(Staff staff) throws SQLException;
    void updateStaff(Staff staff) throws SQLException;
    void deleteStaff(int staffId) throws SQLException;
    Staff getStaffById(int staffId) throws SQLException;
    Staff getStaffByCodeAndPassword(String staffCode, String password) throws SQLException;
    List<Staff> getAllStaff() throws SQLException;
    List<Staff> searchStaff(String keyword) throws SQLException;
    int getTotalStaff() throws SQLException;
}
