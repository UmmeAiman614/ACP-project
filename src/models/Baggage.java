package models;

/**
 * Baggage Model - Module 3: Transaction & Baggage Logistics (references Module 2)
 */
public class Baggage {

    private int baggageId;
    private String baggageTag;
    private int bookingId;
    private double weightKg;
    private String baggageType; // CARRY_ON, CHECKED, OVERSIZED
    private String status; // CHECKED_IN, LOADED, IN_TRANSIT, ARRIVED, LOST, DAMAGED
    private double extraCharge;
    private String description;

    // Join fields for display
    private String bookingReference;
    private String passengerName;
    private String flightNumber;

    public Baggage() {}

    public Baggage(int baggageId, String baggageTag, int bookingId, double weightKg,
                   String baggageType, String status, double extraCharge, String description) {
        this.baggageId = baggageId;
        this.baggageTag = baggageTag;
        this.bookingId = bookingId;
        this.weightKg = weightKg;
        this.baggageType = baggageType;
        this.status = status;
        this.extraCharge = extraCharge;
        this.description = description;
    }

    // Getters and Setters
    public int getBaggageId() { return baggageId; }
    public void setBaggageId(int baggageId) { this.baggageId = baggageId; }

    public String getBaggageTag() { return baggageTag; }
    public void setBaggageTag(String baggageTag) { this.baggageTag = baggageTag; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }

    public String getBaggageType() { return baggageType; }
    public void setBaggageType(String baggageType) { this.baggageType = baggageType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getExtraCharge() { return extraCharge; }
    public void setExtraCharge(double extraCharge) { this.extraCharge = extraCharge; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBookingReference() { return bookingReference; }
    public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    @Override
    public String toString() {
        return baggageTag + " (" + baggageType + ")";
    }
}
