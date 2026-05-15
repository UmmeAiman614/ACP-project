package dao;

import models.Flight;
import java.sql.SQLException;
import java.util.List;

/**
 * FlightDAO Interface - Module 1
 */
public interface FlightDAO {
    void addFlight(Flight flight) throws SQLException;
    void updateFlight(Flight flight) throws SQLException;
    void deleteFlight(int flightId) throws SQLException;
    Flight getFlightById(int flightId) throws SQLException;
    List<Flight> getAllFlights() throws SQLException;
    List<Flight> searchFlights(String keyword) throws SQLException;
    List<Flight> getFlightsByStatus(String status) throws SQLException;
    boolean isSeatAvailable(int flightId, String seatNumber) throws SQLException;
    void decrementAvailableSeats(int flightId) throws SQLException;
    void incrementAvailableSeats(int flightId) throws SQLException;
    int getTotalFlights() throws SQLException;
    int getScheduledFlights() throws SQLException;
}
