package dao;

import models.Payment;
import java.sql.SQLException;
import java.util.List;

/**
 * PaymentDAO Interface - Module 3
 */
public interface PaymentDAO {
    void addPayment(Payment payment) throws SQLException;
    void updatePayment(Payment payment) throws SQLException;
    void deletePayment(int paymentId) throws SQLException;
    Payment getPaymentById(int paymentId) throws SQLException;
    Payment getPaymentByBookingId(int bookingId) throws SQLException;
    List<Payment> getAllPayments() throws SQLException;
    List<Payment> searchPayments(String keyword) throws SQLException;
    double getTotalRevenue() throws SQLException;
    int getTotalTransactions() throws SQLException;
}
