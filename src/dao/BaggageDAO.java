package dao;

import models.Baggage;
import java.sql.SQLException;
import java.util.List;

/**
 * BaggageDAO Interface - Module 3
 */
public interface BaggageDAO {
    void addBaggage(Baggage baggage) throws SQLException;
    void updateBaggage(Baggage baggage) throws SQLException;
    void deleteBaggage(int baggageId) throws SQLException;
    Baggage getBaggageById(int baggageId) throws SQLException;
    List<Baggage> getAllBaggage() throws SQLException;
    List<Baggage> searchBaggage(String keyword) throws SQLException;
    List<Baggage> getBaggageByBooking(int bookingId) throws SQLException;
    int getTotalBaggageItems() throws SQLException;
}
