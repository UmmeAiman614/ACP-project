package models;

import java.sql.Timestamp;

/**
 * Payment Model - Module 3: Transaction & Baggage Logistics (references Module 2)
 */
public class Payment {

    private int paymentId;
    private String transactionId;
    private int bookingId;
    private double amount;
    private String paymentMethod; // CASH, CREDIT_CARD, DEBIT_CARD, BANK_TRANSFER, ONLINE
    private String paymentStatus; // PAID, PENDING, REFUNDED, FAILED
    private Timestamp paymentDate;
    private String cardLastFour;
    private String notes;

    // Join fields for display
    private String bookingReference;
    private String passengerName;
    private String flightNumber;

    public Payment() {}

    public Payment(int paymentId, String transactionId, int bookingId, double amount,
                   String paymentMethod, String paymentStatus, Timestamp paymentDate,
                   String cardLastFour, String notes) {
        this.paymentId = paymentId;
        this.transactionId = transactionId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.paymentDate = paymentDate;
        this.cardLastFour = cardLastFour;
        this.notes = notes;
    }

    // Getters and Setters
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }

    public String getCardLastFour() { return cardLastFour; }
    public void setCardLastFour(String cardLastFour) { this.cardLastFour = cardLastFour; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getBookingReference() { return bookingReference; }
    public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    @Override
    public String toString() {
        return transactionId + " - PKR " + amount;
    }
}
