package dao;

import models.Booking;
import java.sql.SQLException;
import java.util.List;

/**
 * BookingDAO Interface - Module 2
 */
public interface BookingDAO {
    void addBooking(Booking booking) throws SQLException;
    void updateBooking(Booking booking) throws SQLException;
    void deleteBooking(int bookingId) throws SQLException;
    Booking getBookingById(int bookingId) throws SQLException;
    List<Booking> getAllBookings() throws SQLException;
    List<Booking> searchBookings(String keyword) throws SQLException;
    List<Booking> getBookingsByPassenger(int passengerId) throws SQLException;
    List<Booking> getBookingsByFlight(int flightId) throws SQLException;
    int getTotalBookings() throws SQLException;
    int getConfirmedBookings() throws SQLException;
    double getTotalRevenue() throws SQLException;
}
