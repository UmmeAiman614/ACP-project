package dao;

import db.DBConnection;
import models.Flight;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * FlightDAOImpl - Module 1: Flight Scheduling & Staff Admin
 */
public class FlightDAOImpl implements FlightDAO {

    @Override
    public void addFlight(Flight flight) throws SQLException {
        String sql = "INSERT INTO flights (flight_number, origin, destination, departure_date, " +
                     "departure_time, arrival_time, status, total_seats, available_seats, " +
                     "ticket_price, aircraft_type) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, flight.getFlightNumber());
            ps.setString(2, flight.getOrigin());
            ps.setString(3, flight.getDestination());
            ps.setDate(4, flight.getDepartureDate());
            ps.setTime(5, flight.getDepartureTime());
            ps.setTime(6, flight.getArrivalTime());
            ps.setString(7, flight.getStatus());
            ps.setInt(8, flight.getTotalSeats());
            ps.setInt(9, flight.getAvailableSeats());
            ps.setDouble(10, flight.getTicketPrice());
            ps.setString(11, flight.getAircraftType());
            ps.executeUpdate();
        }
    }

    @Override
    public void updateFlight(Flight flight) throws SQLException {
        String sql = "UPDATE flights SET flight_number=?, origin=?, destination=?, departure_date=?, " +
                     "departure_time=?, arrival_time=?, status=?, total_seats=?, available_seats=?, " +
                     "ticket_price=?, aircraft_type=? WHERE flight_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, flight.getFlightNumber());
            ps.setString(2, flight.getOrigin());
            ps.setString(3, flight.getDestination());
            ps.setDate(4, flight.getDepartureDate());
            ps.setTime(5, flight.getDepartureTime());
            ps.setTime(6, flight.getArrivalTime());
            ps.setString(7, flight.getStatus());
            ps.setInt(8, flight.getTotalSeats());
            ps.setInt(9, flight.getAvailableSeats());
            ps.setDouble(10, flight.getTicketPrice());
            ps.setString(11, flight.getAircraftType());
            ps.setInt(12, flight.getFlightId());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteFlight(int flightId) throws SQLException {
        String sql = "DELETE FROM flights WHERE flight_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            ps.executeUpdate();
        }
    }

    @Override
    public Flight getFlightById(int flightId) throws SQLException {
        String sql = "SELECT * FROM flights WHERE flight_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapFlight(rs);
        }
        return null;
    }

    @Override
    public List<Flight> getAllFlights() throws SQLException {
        List<Flight> list = new ArrayList<>();
        String sql = "SELECT * FROM flights ORDER BY departure_date DESC, departure_time DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapFlight(rs));
        }
        return list;
    }

    @Override
    public List<Flight> searchFlights(String keyword) throws SQLException {
        List<Flight> list = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE flight_number LIKE ? OR origin LIKE ? " +
                     "OR destination LIKE ? OR status LIKE ? OR aircraft_type LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            for (int i = 1; i <= 5; i++) ps.setString(i, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapFlight(rs));
        }
        return list;
    }

    @Override
    public List<Flight> getFlightsByStatus(String status) throws SQLException {
        List<Flight> list = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE status=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapFlight(rs));
        }
        return list;
    }

    @Override
    public boolean isSeatAvailable(int flightId, String seatNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE flight_id=? AND seat_number=? AND booking_status != 'CANCELLED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            ps.setString(2, seatNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) == 0;
        }
        return false;
    }

    @Override
    public void decrementAvailableSeats(int flightId) throws SQLException {
        String sql = "UPDATE flights SET available_seats = available_seats - 1 WHERE flight_id=? AND available_seats > 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            ps.executeUpdate();
        }
    }

    @Override
    public void incrementAvailableSeats(int flightId) throws SQLException {
        String sql = "UPDATE flights SET available_seats = available_seats + 1 WHERE flight_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            ps.executeUpdate();
        }
    }

    @Override
    public int getTotalFlights() throws SQLException {
        String sql = "SELECT COUNT(*) FROM flights";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    @Override
    public int getScheduledFlights() throws SQLException {
        String sql = "SELECT COUNT(*) FROM flights WHERE status='SCHEDULED'";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Flight mapFlight(ResultSet rs) throws SQLException {
        Flight f = new Flight();
        f.setFlightId(rs.getInt("flight_id"));
        f.setFlightNumber(rs.getString("flight_number"));
        f.setOrigin(rs.getString("origin"));
        f.setDestination(rs.getString("destination"));
        f.setDepartureDate(rs.getDate("departure_date"));
        f.setDepartureTime(rs.getTime("departure_time"));
        f.setArrivalTime(rs.getTime("arrival_time"));
        f.setStatus(rs.getString("status"));
        f.setTotalSeats(rs.getInt("total_seats"));
        f.setAvailableSeats(rs.getInt("available_seats"));
        f.setTicketPrice(rs.getDouble("ticket_price"));
        f.setAircraftType(rs.getString("aircraft_type"));
        return f;
    }
}
