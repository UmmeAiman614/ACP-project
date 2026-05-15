package models;

/**
 * Staff Model - Module 1: Flight Scheduling & Staff Admin
 */
public class Staff {

    private int staffId;
    private String staffCode;
    private String firstName;
    private String lastName;
    private String cnic;
    private String phone;
    private String email;
    private String role; // PILOT, CO_PILOT, FLIGHT_ATTENDANT, GROUND_CREW, ADMIN
    private String department;
    private double salary;
    private String status; // ACTIVE, INACTIVE, ON_LEAVE
    private String password;

    public Staff() {}

    public Staff(int staffId, String staffCode, String firstName, String lastName,
                 String cnic, String phone, String email, String role,
                 String department, double salary, String status, String password) {
        this.staffId = staffId;
        this.staffCode = staffCode;
        this.firstName = firstName;
        this.lastName = lastName;
        this.cnic = cnic;
        this.phone = phone;
        this.email = email;
        this.role = role;
        this.department = department;
        this.salary = salary;
        this.status = status;
        this.password = password;
    }

    // Getters and Setters
    public int getStaffId() { return staffId; }
    public void setStaffId(int staffId) { this.staffId = staffId; }

    public String getStaffCode() { return staffCode; }
    public void setStaffCode(String staffCode) { this.staffCode = staffCode; }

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

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return staffCode + " - " + getFullName() + " (" + role + ")";
    }
}
