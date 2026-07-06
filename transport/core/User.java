/**
 * This package contains core classes for the transport system.
 */
package transport.core;

import java.io.Serializable;

/**
 * Abstract base class representing a user in the transport system.
 * This class provides common functionality for all types of users in the system
 * and serves as a foundation for specific user types.
 *
 * Implements Serializable to allow object persistence and transfer across networks.
 *
 * @version 1.0
 */
public abstract class User implements Serializable {
    /**
     * The first name of the user.
     */
    protected String name;

    /**
     * The last name/surname of the user.
     */
    protected String surname;

    /**
     * Constructor to initialize a new User with basic identification information.
     *
     * @param name The first name of the user
     * @param surname The last name/surname of the user
     */
    public User(String name, String surname) {
        this.name = name;
        this.surname = surname;
    }

    /**
     * Gets the first name of the user.
     *
     * @return The user's first name as a String
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the last name/surname of the user.
     *
     * @return The user's surname as a String
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Abstract method that must be implemented by subclasses to identify the type of user.
     * This method allows the system to distinguish between different types of users.
     *
     * @return A String representation of the user type
     */
    public abstract String getType();
}