
package transport.core;

/**
 * Represents an employee in the transport system.
 * This class extends the base User class to include employee-specific attributes
 * such as employee ID and role within the organization.
 */
public class Employee extends User {
    // Employee-specific attributes
    private String id;    // Unique identifier for the employee in the system
    private String role;  // Employee's job role or position description

    /**
     * Constructs a new Employee instance with specified attributes.
     * Delegates the name and surname initialization to the parent User class
     * while initializing employee-specific fields.
     *
     * @param name The employee's first name
     * @param surname The employee's last name
     * @param id The employee's unique identifier/staff number
     * @param role The employee's role or position within the organization
     */
    public Employee(String name, String surname, String id, String role) {
        // Initialize name and surname via the parent class constructor
        super(name, surname);
        // Initialize employee-specific attributes
        this.id = id;
        this.role = role;
    }

    /**
     * Returns the employee's unique identifier.
     * This ID is typically used for authentication and tracking in the system.
     *
     * @return The employee's ID as a String
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the employee's role or position.
     * The role describes the employee's job function (e.g., "Driver", "Conductor", "Station Manager").
     *
     * @return The employee's role as a String
     */
    public String getRole() {
        return role;
    }

    /**
     * Returns the user type as "Employee".
     * This method overrides the abstract method from the User parent class
     * to identify this specific user type in the system.
     *
     * @return The String "Employee" as the user type identifier
     */
    @Override
    public String getType() {
        return "Employee";
    }
}