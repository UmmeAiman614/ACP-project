package utils;

import javax.swing.*;
import java.util.regex.Pattern;

/**
 * InputValidator - Centralized Input Validation Utility
 * Handles: Empty fields, CNIC (13 digits), Phone (11 digits), Email, Numeric checks
 */
public class InputValidator {

    private static final Pattern CNIC_PATTERN    = Pattern.compile("^\\d{13}$");
    private static final Pattern PHONE_PATTERN   = Pattern.compile("^\\d{11}$");
    private static final Pattern EMAIL_PATTERN   = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$");
    private static final Pattern NUMERIC_PATTERN = Pattern.compile("^\\d+(\\.\\d+)?$");

    /** Check if a field is empty or blank */
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /** Validate CNIC: exactly 13 digits */
    public static boolean isValidCNIC(String cnic) {
        return cnic != null && CNIC_PATTERN.matcher(cnic.trim()).matches();
    }

    /** Validate Phone: exactly 11 digits */
    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /** Validate Email format */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /** Validate numeric (int or double) */
    public static boolean isNumeric(String value) {
        return value != null && NUMERIC_PATTERN.matcher(value.trim()).matches();
    }

    /** Validate positive integer */
    public static boolean isPositiveInt(String value) {
        try {
            return Integer.parseInt(value.trim()) > 0;
        } catch (NumberFormatException e) { return false; }
    }

    /** Validate positive double */
    public static boolean isPositiveDouble(String value) {
        try {
            return Double.parseDouble(value.trim()) > 0;
        } catch (NumberFormatException e) { return false; }
    }

    /** Validate seat number format (e.g., 12A, 3B) */
    public static boolean isValidSeatNumber(String seat) {
        return seat != null && seat.trim().matches("^\\d{1,2}[A-F]$");
    }

    // ==========================================
    // COMPOSITE VALIDATORS FOR EACH MODULE
    // ==========================================

    /** Validate all required flight fields. Returns error message or null if valid. */
    public static String validateFlight(String flightNo, String origin, String destination,
                                        String date, String depTime, String arrTime,
                                        String totalSeats, String price, String aircraft) {
        if (isEmpty(flightNo))      return "Flight number is required.";
        if (isEmpty(origin))        return "Origin is required.";
        if (isEmpty(destination))   return "Destination is required.";
        if (origin.trim().equalsIgnoreCase(destination.trim()))
                                    return "Origin and destination cannot be the same.";
        if (isEmpty(date))          return "Departure date is required.";
        if (isEmpty(depTime))       return "Departure time is required.";
        if (isEmpty(arrTime))       return "Arrival time is required.";
        if (isEmpty(totalSeats))    return "Total seats is required.";
        if (!isPositiveInt(totalSeats)) return "Total seats must be a positive integer.";
        if (isEmpty(price))         return "Ticket price is required.";
        if (!isPositiveDouble(price)) return "Ticket price must be a positive number.";
        if (isEmpty(aircraft))      return "Aircraft type is required.";
        return null;
    }

    /** Validate staff fields */
    public static String validateStaff(String code, String firstName, String lastName,
                                       String cnic, String phone, String email,
                                       String role, String dept, String salary) {
        if (isEmpty(code))       return "Staff code is required.";
        if (isEmpty(firstName))  return "First name is required.";
        if (isEmpty(lastName))   return "Last name is required.";
        if (isEmpty(cnic))       return "CNIC is required.";
        if (!isValidCNIC(cnic))  return "CNIC must be exactly 13 digits (no dashes).";
        if (isEmpty(phone))      return "Phone number is required.";
        if (!isValidPhone(phone)) return "Phone must be exactly 11 digits.";
        if (!isEmpty(email) && !isValidEmail(email)) return "Invalid email format.";
        if (isEmpty(role))       return "Role is required.";
        if (isEmpty(dept))       return "Department is required.";
        if (isEmpty(salary))     return "Salary is required.";
        if (!isPositiveDouble(salary)) return "Salary must be a positive number.";
        return null;
    }

    /** Validate passenger fields */
    public static String validatePassenger(String code, String firstName, String lastName,
                                           String cnic, String phone, String email,
                                           String nationality, String dob, String gender) {
        if (isEmpty(code))       return "Passenger code is required.";
        if (isEmpty(firstName))  return "First name is required.";
        if (isEmpty(lastName))   return "Last name is required.";
        if (isEmpty(cnic))       return "CNIC is required.";
        if (!isValidCNIC(cnic))  return "CNIC must be exactly 13 digits (no dashes).";
        if (isEmpty(phone))      return "Phone number is required.";
        if (!isValidPhone(phone)) return "Phone must be exactly 11 digits.";
        if (!isEmpty(email) && !isValidEmail(email)) return "Invalid email format.";
        if (isEmpty(nationality)) return "Nationality is required.";
        if (isEmpty(dob))         return "Date of birth is required.";
        if (isEmpty(gender))      return "Gender is required.";
        return null;
    }

    /** Validate booking fields */
    public static String validateBooking(String passengerSel, String flightSel,
                                         String seatNo, String seatClass, String baseFare) {
        if (isEmpty(passengerSel) || passengerSel.equals("-- Select Passenger --"))
                                 return "Please select a passenger.";
        if (isEmpty(flightSel) || flightSel.equals("-- Select Flight --"))
                                 return "Please select a flight.";
        if (isEmpty(seatNo))     return "Seat number is required.";
        if (!isValidSeatNumber(seatNo)) return "Invalid seat format. Use e.g. 12A, 3B (rows 1-50, A-F).";
        if (isEmpty(seatClass))  return "Seat class is required.";
        if (isEmpty(baseFare))   return "Base fare is required.";
        if (!isPositiveDouble(baseFare)) return "Base fare must be a positive number.";
        return null;
    }

    /** Validate baggage fields */
    public static String validateBaggage(String tag, String bookingSel, String weight, String type) {
        if (isEmpty(tag))        return "Baggage tag is required.";
        if (isEmpty(bookingSel) || bookingSel.equals("-- Select Booking --"))
                                 return "Please select a booking.";
        if (isEmpty(weight))     return "Weight is required.";
        if (!isPositiveDouble(weight)) return "Weight must be a positive number.";
        if (isEmpty(type))       return "Baggage type is required.";
        return null;
    }

    /** Validate payment fields */
    public static String validatePayment(String txnId, String bookingSel, String amount, String method) {
        if (isEmpty(txnId))      return "Transaction ID is required.";
        if (isEmpty(bookingSel) || bookingSel.equals("-- Select Booking --"))
                                 return "Please select a booking.";
        if (isEmpty(amount))     return "Amount is required.";
        if (!isPositiveDouble(amount)) return "Amount must be a positive number.";
        if (isEmpty(method))     return "Payment method is required.";
        return null;
    }

    /** Show validation error in a styled dialog */
    public static void showError(java.awt.Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validation Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
