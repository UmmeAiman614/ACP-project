package models;

/**
 * Passenger Model - Module 2: Passenger Booking
 */
public class Passenger {

    private int passengerId;
    private String passengerCode;
    private String firstName;
    private String lastName;
    private String cnic;
    private String phone;
    private String email;
    private String nationality;
    private String passportNumber;
    private String dateOfBirth;
    private String gender;
    private String address;

    public Passenger() {}

    public Passenger(int passengerId, String passengerCode, String firstName, String lastName,
                     String cnic, String phone, String email, String nationality,
                     String passportNumber, String dateOfBirth, String gender, String address) {
        this.passengerId = passengerId;
        this.passengerCode = passengerCode;
        this.firstName = firstName;
        this.lastName = lastName;
        this.cnic = cnic;
        this.phone = phone;
        this.email = email;
        this.nationality = nationality;
        this.passportNumber = passportNumber;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.address = address;
    }

    // Getters and Setters
    public int getPassengerId() { return passengerId; }
    public void setPassengerId(int passengerId) { this.passengerId = passengerId; }

    public String getPassengerCode() { return passengerCode; }
    public void setPassengerCode(String passengerCode) { this.passengerCode = passengerCode; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() { return firstName + " " + lastName; }

    public String getCnic() { return cnic; }
    public void setCnic(String cnic) { this.cnic = cnic; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getPassportNumber() { return passportNumber; }
    public void setPassportNumber(String passportNumber) { this.passportNumber = passportNumber; }

    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() {
        return passengerCode + " - " + getFullName();
    }
}
