package models;

import java.sql.Date;
import java.sql.Time;

/**
 * Flight Model - Module 1: Flight Scheduling & Staff Admin
 */
public class Flight {

    private int flightId;
    private String flightNumber;
    private String origin;
    private String destination;
    private Date departureDate;
    private Time departureTime;
    private Time arrivalTime;
    private String status; // SCHEDULED, DELAYED, CANCELLED, COMPLETED
    private int totalSeats;
    private int availableSeats;
    private double ticketPrice;
    private String aircraftType;

    public Flight() {}

    public Flight(int flightId, String flightNumber, String origin, String destination,
                  Date departureDate, Time departureTime, Time arrivalTime,
                  String status, int totalSeats, int availableSeats, double ticketPrice, String aircraftType) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureDate = departureDate;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.status = status;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.ticketPrice = ticketPrice;
        this.aircraftType = aircraftType;
    }

    // Getters and Setters
    public int getFlightId() { return flightId; }
    public void setFlightId(int flightId) { this.flightId = flightId; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public Date getDepartureDate() { return departureDate; }
    public void setDepartureDate(Date departureDate) { this.departureDate = departureDate; }

    public Time getDepartureTime() { return departureTime; }
    public void setDepartureTime(Time departureTime) { this.departureTime = departureTime; }

    public Time getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(Time arrivalTime) { this.arrivalTime = arrivalTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    public double getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(double ticketPrice) { this.ticketPrice = ticketPrice; }

    public String getAircraftType() { return aircraftType; }
    public void setAircraftType(String aircraftType) { this.aircraftType = aircraftType; }

    @Override
    public String toString() {
        return flightNumber + " | " + origin + " → " + destination;
    }
}
