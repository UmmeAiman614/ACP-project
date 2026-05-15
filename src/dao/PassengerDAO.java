package dao;

import models.Passenger;
import java.sql.SQLException;
import java.util.List;

/**
 * PassengerDAO Interface - Module 2
 */
public interface PassengerDAO {
    void addPassenger(Passenger passenger) throws SQLException;
    void updatePassenger(Passenger passenger) throws SQLException;
    void deletePassenger(int passengerId) throws SQLException;
    Passenger getPassengerById(int passengerId) throws SQLException;
    List<Passenger> getAllPassengers() throws SQLException;
    List<Passenger> searchPassengers(String keyword) throws SQLException;
    int getTotalPassengers() throws SQLException;
    boolean cnicExists(String cnic, int excludeId) throws SQLException;
}
