package transport.core;

/**
 * Represents a passenger in the transport system.
 * This class extends the base User class to include passenger-specific attributes
 * such as age and disability status, which may affect fare calculations and
 * accessibility requirements.
 */
public class Passenger extends User {
    // Passenger-specific attributes
    private int age;       // Age of the passenger in years
    private boolean disabled;  // Indicates whether the passenger has disability status
    // (used for special accommodations and fare discounts)

    /**
     * Constructs a new Passenger instance with specified attributes.
     * Delegates the name and surname initialization to the parent User class
     * while initializing passenger-specific fields.
     *
     * @param name The passenger's first name
     * @param surname The passenger's last name
     * @param age The passenger's age in years
     * @param disabled The passenger's disability status - true if the passenger
     *                requires special accommodations or qualifies for accessibility services
     */
    public Passenger(String name, String surname, int age, boolean disabled) {
        // Initialize name and surname via the parent class constructor
        super(name, surname);
        // Initialize passenger-specific attributes
        this.age = age;
        this.disabled = disabled;
    }

    /**
     * Returns the passenger's age.
     * Age may be used for calculating age-based fare discounts
     * (e.g., child, adult, or senior fares).
     *
     * @return The passenger's age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Returns the passenger's disability status.
     * This status may entitle the passenger to special accommodations,
     * priority seating, or discounted fares.
     *
     * @return true if the passenger has disability status, false otherwise
     */
    public boolean isDisabled() {
        return disabled;
    }

    /**
     * Returns the user type as "Passenger".
     * This method overrides the abstract method from the User parent class
     * to identify this specific user type in the system.
     *
     * @return The String "Passenger" as the user type identifier
     */
    @Override
    public String getType() {
        return "Passenger";
    }
}