package dao;

import db.DBConnection;
import models.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BookingDAOImpl - Module 2: Passenger Booking (references Module 1 - Flight)
 */
public class BookingDAOImpl implements BookingDAO {

    @Override
    public void addBooking(Booking b) throws SQLException {
        String sql = "INSERT INTO bookings (booking_reference, passenger_id, flight_id, seat_number, " +
                     "seat_class, booking_status, booking_date, base_fare, tax_amount, total_amount, " +
                     "special_requests) VALUES (?, ?, ?, ?, ?, ?, NOW(), ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getBookingReference());
            ps.setInt(2, b.getPassengerId());
            ps.setInt(3, b.getFlightId());
            ps.setString(4, b.getSeatNumber());
            ps.setString(5, b.getSeatClass());
            ps.setString(6, b.getBookingStatus());
            ps.setDouble(7, b.getBaseFare());
            ps.setDouble(8, b.getTaxAmount());
            ps.setDouble(9, b.getTotalAmount());
            ps.setString(10, b.getSpecialRequests());
            ps.executeUpdate();
        }
    }

    @Override
    public void updateBooking(Booking b) throws SQLException {
        String sql = "UPDATE bookings SET booking_reference=?, passenger_id=?, flight_id=?, " +
                     "seat_number=?, seat_class=?, booking_status=?, base_fare=?, tax_amount=?, " +
                     "total_amount=?, special_requests=? WHERE booking_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getBookingReference());
            ps.setInt(2, b.getPassengerId());
            ps.setInt(3, b.getFlightId());
            ps.setString(4, b.getSeatNumber());
            ps.setString(5, b.getSeatClass());
            ps.setString(6, b.getBookingStatus());
            ps.setDouble(7, b.getBaseFare());
            ps.setDouble(8, b.getTaxAmount());
            ps.setDouble(9, b.getTotalAmount());
            ps.setString(10, b.getSpecialRequests());
            ps.setInt(11, b.getBookingId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteBooking(int bookingId) throws SQLException {
        String sql = "DELETE FROM bookings WHERE booking_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.executeUpdate();
        }
    }

    @Override
    public Booking getBookingById(int bookingId) throws SQLException {
        String sql = "SELECT b.*, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number, f.origin, f.destination, f.departure_date " +
                     "FROM bookings b JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id WHERE b.booking_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBooking(rs);
        }
        return null;
    }

    @Override
    public List<Booking> getAllBookings() throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number, f.origin, f.destination, f.departure_date " +
                     "FROM bookings b JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id ORDER BY b.booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapBooking(rs));
        }
        return list;
    }

    @Override
    public List<Booking> searchBookings(String keyword) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number, f.origin, f.destination, f.departure_date " +
                     "FROM bookings b JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id " +
                     "WHERE b.booking_reference LIKE ? OR p.first_name LIKE ? OR p.last_name LIKE ? " +
                     "OR f.flight_number LIKE ? OR b.booking_status LIKE ? OR b.seat_number LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            for (int i = 1; i <= 6; i++) ps.setString(i, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBooking(rs));
        }
        return list;
    }

    @Override
    public List<Booking> getBookingsByPassenger(int passengerId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number, f.origin, f.destination, f.departure_date " +
                     "FROM bookings b JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id WHERE b.passenger_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, passengerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBooking(rs));
        }
        return list;
    }

    @Override
    public List<Booking> getBookingsByFlight(int flightId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
                     "f.flight_number, f.origin, f.destination, f.departure_date " +
                     "FROM bookings b JOIN passengers p ON b.passenger_id=p.passenger_id " +
                     "JOIN flights f ON b.flight_id=f.flight_id WHERE b.flight_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBooking(rs));
        }
        return list;
    }

    @Override
    public int getTotalBookings() throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    @Override
    public int getConfirmedBookings() throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE booking_status='CONFIRMED'";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    @Override
    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount),0) FROM bookings WHERE booking_status='CONFIRMED'";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        }
        return 0.0;
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setBookingReference(rs.getString("booking_reference"));
        b.setPassengerId(rs.getInt("passenger_id"));
        b.setFlightId(rs.getInt("flight_id"));
        b.setSeatNumber(rs.getString("seat_number"));
        b.setSeatClass(rs.getString("seat_class"));
        b.setBookingStatus(rs.getString("booking_status"));
        b.setBookingDate(rs.getTimestamp("booking_date"));
        b.setBaseFare(rs.getDouble("base_fare"));
        b.setTaxAmount(rs.getDouble("tax_amount"));
        b.setTotalAmount(rs.getDouble("total_amount"));
        b.setSpecialRequests(rs.getString("special_requests"));
        try { b.setPassengerName(rs.getString("passenger_name")); } catch (SQLException ignored) {}
        try { b.setFlightNumber(rs.getString("flight_number")); } catch (SQLException ignored) {}
        try { b.setOrigin(rs.getString("origin")); } catch (SQLException ignored) {}
        try { b.setDestination(rs.getString("destination")); } catch (SQLException ignored) {}
        try { b.setDepartureDate(rs.getString("departure_date")); } catch (SQLException ignored) {}
        return b;
    }
}
