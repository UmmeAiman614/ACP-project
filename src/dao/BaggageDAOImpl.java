package dao;

import db.DBConnection;
import models.Baggage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BaggageDAOImpl - Module 3: Transaction & Baggage Logistics
 */
public class BaggageDAOImpl implements BaggageDAO {

    @Override
    public void addBaggage(Baggage bg) throws SQLException {
        String sql = "INSERT INTO baggage (baggage_tag, booking_id, weight_kg, baggage_type, " +
                     "status, extra_charge, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bg.getBaggageTag());
            ps.setInt(2, bg.getBookingId());
            ps.setDouble(3, bg.getWeightKg());
            ps.setString(4, bg.getBaggageType());
            ps.setString(5, bg.getStatus());
            ps.setDouble(6, bg.getExtraCharge());
            ps.setString(7, bg.getDescription());
            ps.executeUpdate();
        }
    }

    @Override
    public void updateBaggage(Baggage bg) throws SQLException {
        String sql = "UPDATE baggage SET baggage_tag=?, booking_id=?, weight_kg=?, baggage_type=?, " +
                     "status=?, extra_charge=?, description=? WHERE baggage_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bg.getBaggageTag());
            ps.setInt(2, bg.getBookingId());
            ps.setDouble(3, bg.getWeightKg());
            ps.setString(4, bg.getBaggageType());
            ps.setString(5, bg.getStatus());
            ps.setDouble(6, bg.getExtraCharge());
            ps.setString(7, bg.getDescription());
            ps.setInt(8, bg.getBaggageId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteBaggage(int baggageId) throws SQLException {
        String sql = "DELETE FROM baggage WHERE baggage_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, baggageId);
            ps.executeUpdate();
        }
    }

    @Override
    public Baggage getBaggageById(int baggageId) throws SQLException {
        String sql = "SELECT bg.*, b.booking_reference, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number FROM baggage bg JOIN bookings b ON bg.booking_id=b.booking_id " +
                     "JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id WHERE bg.baggage_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, baggageId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBaggage(rs);
        }
        return null;
    }

    @Override
    public List<Baggage> getAllBaggage() throws SQLException {
        List<Baggage> list = new ArrayList<>();
        String sql = "SELECT bg.*, b.booking_reference, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number FROM baggage bg JOIN bookings b ON bg.booking_id=b.booking_id " +
                     "JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id ORDER BY bg.baggage_id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapBaggage(rs));
        }
        return list;
    }

    @Override
    public List<Baggage> searchBaggage(String keyword) throws SQLException {
        List<Baggage> list = new ArrayList<>();
        String sql = "SELECT bg.*, b.booking_reference, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number FROM baggage bg JOIN bookings b ON bg.booking_id=b.booking_id " +
                     "JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id " +
                     "WHERE bg.baggage_tag LIKE ? OR b.booking_reference LIKE ? OR bg.status LIKE ? " +
                     "OR bg.baggage_type LIKE ? OR f.flight_number LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            for (int i = 1; i <= 5; i++) ps.setString(i, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBaggage(rs));
        }
        return list;
    }

    @Override
    public List<Baggage> getBaggageByBooking(int bookingId) throws SQLException {
        List<Baggage> list = new ArrayList<>();
        String sql = "SELECT bg.*, b.booking_reference, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number FROM baggage bg JOIN bookings b ON bg.booking_id=b.booking_id " +
                     "JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id WHERE bg.booking_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBaggage(rs));
        }
        return list;
    }

    @Override
    public int getTotalBaggageItems() throws SQLException {
        String sql = "SELECT COUNT(*) FROM baggage";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Baggage mapBaggage(ResultSet rs) throws SQLException {
        Baggage bg = new Baggage();
        bg.setBaggageId(rs.getInt("baggage_id"));
        bg.setBaggageTag(rs.getString("baggage_tag"));
        bg.setBookingId(rs.getInt("booking_id"));
        bg.setWeightKg(rs.getDouble("weight_kg"));
        bg.setBaggageType(rs.getString("baggage_type"));
        bg.setStatus(rs.getString("status"));
        bg.setExtraCharge(rs.getDouble("extra_charge"));
        bg.setDescription(rs.getString("description"));
        try { bg.setBookingReference(rs.getString("booking_reference")); } catch (SQLException ignored) {}
        try { bg.setPassengerName(rs.getString("passenger_name")); } catch (SQLException ignored) {}
        try { bg.setFlightNumber(rs.getString("flight_number")); } catch (SQLException ignored) {}
        return bg;
    }
}
