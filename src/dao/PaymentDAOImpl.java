package dao;

import db.DBConnection;
import models.Payment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PaymentDAOImpl - Module 3: Transaction & Baggage Logistics
 */
public class PaymentDAOImpl implements PaymentDAO {

    @Override
    public void addPayment(Payment pay) throws SQLException {
        String sql = "INSERT INTO payments (transaction_id, booking_id, amount, payment_method, " +
                     "payment_status, payment_date, card_last_four, notes) VALUES (?, ?, ?, ?, ?, NOW(), ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pay.getTransactionId());
            ps.setInt(2, pay.getBookingId());
            ps.setDouble(3, pay.getAmount());
            ps.setString(4, pay.getPaymentMethod());
            ps.setString(5, pay.getPaymentStatus());
            ps.setString(6, pay.getCardLastFour());
            ps.setString(7, pay.getNotes());
            ps.executeUpdate();
        }
    }

    @Override
    public void updatePayment(Payment pay) throws SQLException {
        String sql = "UPDATE payments SET transaction_id=?, booking_id=?, amount=?, payment_method=?, " +
                     "payment_status=?, card_last_four=?, notes=? WHERE payment_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pay.getTransactionId());
            ps.setInt(2, pay.getBookingId());
            ps.setDouble(3, pay.getAmount());
            ps.setString(4, pay.getPaymentMethod());
            ps.setString(5, pay.getPaymentStatus());
            ps.setString(6, pay.getCardLastFour());
            ps.setString(7, pay.getNotes());
            ps.setInt(8, pay.getPaymentId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deletePayment(int paymentId) throws SQLException {
        String sql = "DELETE FROM payments WHERE payment_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            ps.executeUpdate();
        }
    }

    @Override
    public Payment getPaymentById(int paymentId) throws SQLException {
        String sql = "SELECT pay.*, b.booking_reference, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number FROM payments pay JOIN bookings b ON pay.booking_id=b.booking_id " +
                     "JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id WHERE pay.payment_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapPayment(rs);
        }
        return null;
    }

    @Override
    public Payment getPaymentByBookingId(int bookingId) throws SQLException {
        String sql = "SELECT pay.*, b.booking_reference, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number FROM payments pay JOIN bookings b ON pay.booking_id=b.booking_id " +
                     "JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id WHERE pay.booking_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapPayment(rs);
        }
        return null;
    }

    @Override
    public List<Payment> getAllPayments() throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT pay.*, b.booking_reference, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number FROM payments pay JOIN bookings b ON pay.booking_id=b.booking_id " +
                     "JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id ORDER BY pay.payment_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapPayment(rs));
        }
        return list;
    }

    @Override
    public List<Payment> searchPayments(String keyword) throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT pay.*, b.booking_reference, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number FROM payments pay JOIN bookings b ON pay.booking_id=b.booking_id " +
                     "JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id " +
                     "WHERE pay.transaction_id LIKE ? OR b.booking_reference LIKE ? " +
                     "OR pay.payment_method LIKE ? OR pay.payment_status LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            for (int i = 1; i <= 4; i++) ps.setString(i, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapPayment(rs));
        }
        return list;
    }

    @Override
    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM payments WHERE payment_status='PAID'";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        }
        return 0.0;
    }

    @Override
    public int getTotalTransactions() throws SQLException {
        String sql = "SELECT COUNT(*) FROM payments";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Payment mapPayment(ResultSet rs) throws SQLException {
        Payment pay = new Payment();
        pay.setPaymentId(rs.getInt("payment_id"));
        pay.setTransactionId(rs.getString("transaction_id"));
        pay.setBookingId(rs.getInt("booking_id"));
        pay.setAmount(rs.getDouble("amount"));
        pay.setPaymentMethod(rs.getString("payment_method"));
        pay.setPaymentStatus(rs.getString("payment_status"));
        pay.setPaymentDate(rs.getTimestamp("payment_date"));
        pay.setCardLastFour(rs.getString("card_last_four"));
        pay.setNotes(rs.getString("notes"));
        try { pay.setBookingReference(rs.getString("booking_reference")); } catch (SQLException ignored) {}
        try { pay.setPassengerName(rs.getString("passenger_name")); } catch (SQLException ignored) {}
        try { pay.setFlightNumber(rs.getString("flight_number")); } catch (SQLException ignored) {}
        return pay;
    }
}
