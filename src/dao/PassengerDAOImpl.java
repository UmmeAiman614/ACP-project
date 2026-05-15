package dao;

import db.DBConnection;
import models.Passenger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PassengerDAOImpl - Module 2: Passenger Booking
 */
public class PassengerDAOImpl implements PassengerDAO {

    @Override
    public void addPassenger(Passenger p) throws SQLException {
        String sql = "INSERT INTO passengers (passenger_code, first_name, last_name, cnic, phone, " +
                     "email, nationality, passport_number, date_of_birth, gender, address) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getPassengerCode());
            ps.setString(2, p.getFirstName());
            ps.setString(3, p.getLastName());
            ps.setString(4, p.getCnic());
            ps.setString(5, p.getPhone());
            ps.setString(6, p.getEmail());
            ps.setString(7, p.getNationality());
            ps.setString(8, p.getPassportNumber());
            ps.setString(9, p.getDateOfBirth());
            ps.setString(10, p.getGender());
            ps.setString(11, p.getAddress());
            ps.executeUpdate();
        }
    }

    @Override
    public void updatePassenger(Passenger p) throws SQLException {
        String sql = "UPDATE passengers SET passenger_code=?, first_name=?, last_name=?, cnic=?, " +
                     "phone=?, email=?, nationality=?, passport_number=?, date_of_birth=?, " +
                     "gender=?, address=? WHERE passenger_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getPassengerCode());
            ps.setString(2, p.getFirstName());
            ps.setString(3, p.getLastName());
            ps.setString(4, p.getCnic());
            ps.setString(5, p.getPhone());
            ps.setString(6, p.getEmail());
            ps.setString(7, p.getNationality());
            ps.setString(8, p.getPassportNumber());
            ps.setString(9, p.getDateOfBirth());
            ps.setString(10, p.getGender());
            ps.setString(11, p.getAddress());
            ps.setInt(12, p.getPassengerId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deletePassenger(int passengerId) throws SQLException {
        String sql = "DELETE FROM passengers WHERE passenger_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, passengerId);
            ps.executeUpdate();
        }
    }

    @Override
    public Passenger getPassengerById(int passengerId) throws SQLException {
        String sql = "SELECT * FROM passengers WHERE passenger_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, passengerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapPassenger(rs);
        }
        return null;
    }

    @Override
    public List<Passenger> getAllPassengers() throws SQLException {
        List<Passenger> list = new ArrayList<>();
        String sql = "SELECT * FROM passengers ORDER BY first_name";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapPassenger(rs));
        }
        return list;
    }

    @Override
    public List<Passenger> searchPassengers(String keyword) throws SQLException {
        List<Passenger> list = new ArrayList<>();
        String sql = "SELECT * FROM passengers WHERE passenger_code LIKE ? OR first_name LIKE ? " +
                     "OR last_name LIKE ? OR cnic LIKE ? OR phone LIKE ? OR email LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            for (int i = 1; i <= 6; i++) ps.setString(i, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapPassenger(rs));
        }
        return list;
    }

    @Override
    public int getTotalPassengers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM passengers";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    @Override
    public boolean cnicExists(String cnic, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM passengers WHERE cnic=? AND passenger_id != ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cnic);
            ps.setInt(2, excludeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        }
        return false;
    }

    private Passenger mapPassenger(ResultSet rs) throws SQLException {
        Passenger p = new Passenger();
        p.setPassengerId(rs.getInt("passenger_id"));
        p.setPassengerCode(rs.getString("passenger_code"));
        p.setFirstName(rs.getString("first_name"));
        p.setLastName(rs.getString("last_name"));
        p.setCnic(rs.getString("cnic"));
        p.setPhone(rs.getString("phone"));
        p.setEmail(rs.getString("email"));
        p.setNationality(rs.getString("nationality"));
        p.setPassportNumber(rs.getString("passport_number"));
        p.setDateOfBirth(rs.getString("date_of_birth"));
        p.setGender(rs.getString("gender"));
        p.setAddress(rs.getString("address"));
        return p;
    }
}
