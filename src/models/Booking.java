package models;

import java.sql.Timestamp;

/**
 * Booking Model - Module 2: Passenger Booking (references Module 1 - Flight)
 */
public class Booking {

    private int bookingId;
    private String bookingReference;
    private int passengerId;
    private int flightId;
    private String seatNumber;
    private String seatClass; // ECONOMY, BUSINESS, FIRST
    private String bookingStatus; // CONFIRMED, PENDING, CANCELLED, CHECKED_IN
    private Timestamp bookingDate;
    private double baseFare;
    private double taxAmount;
    private double totalAmount;
    private String specialRequests;

    // Join fields for display
    private String passengerName;
    private String flightNumber;
    private String origin;
    private String destination;
    private String departureDate;

    public Booking() {}

    public Booking(int bookingId, String bookingReference, int passengerId, int flightId,
                   String seatNumber, String seatClass, String bookingStatus,
                   Timestamp bookingDate, double baseFare, double taxAmount,
                   double totalAmount, String specialRequests) {
        this.bookingId = bookingId;
        this.bookingReference = bookingReference;
        this.passengerId = passengerId;
        this.flightId = flightId;
        this.seatNumber = seatNumber;
        this.seatClass = seatClass;
        this.bookingStatus = bookingStatus;
        this.bookingDate = bookingDate;
        this.baseFare = baseFare;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
        this.specialRequests = specialRequests;
    }

    // Getters and Setters
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public String getBookingReference() { return bookingReference; }
    public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }

    public int getPassengerId() { return passengerId; }
    public void setPassengerId(int passengerId) { this.passengerId = passengerId; }

    public int getFlightId() { return flightId; }
    public void setFlightId(int flightId) { this.flightId = flightId; }

    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }

    public String getSeatClass() { return seatClass; }
    public void setSeatClass(String seatClass) { this.seatClass = seatClass; }

    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

    public Timestamp getBookingDate() { return bookingDate; }
    public void setBookingDate(Timestamp bookingDate) { this.bookingDate = bookingDate; }

    public double getBaseFare() { return baseFare; }
    public void setBaseFare(double baseFare) { this.baseFare = baseFare; }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getDepartureDate() { return departureDate; }
    public void setDepartureDate(String departureDate) { this.departureDate = departureDate; }

    @Override
    public String toString() {
        return bookingReference + " - " + passengerName;
    }
}
