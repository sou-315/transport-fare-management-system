package transport.control;

import transport.core.*;
import transport.ui.MainMenu;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller class for user management operations.
 * Follows the MVC (Model-View-Controller) pattern by separating business logic from UI components.
 * Handles creation, retrieval, and persistent storage operations for different types of users.
 * Works with the MainMenu class to maintain the application's user database.
 */
public class UserController {

    /**
     * Creates a new passenger user with validation.
     * After validation, the passenger is added to the central users collection in MainMenu.
     *
     * @param name The passenger's name
     * @param surname The passenger's surname
     * @param age The passenger's age
     * @param disabled Whether the passenger has disability status (for accessibility features)
     * @return The created Passenger object
     * @throws IllegalArgumentException If input validation fails
     */
    public static Passenger createPassenger(String name, String surname, int age, boolean disabled)
            throws IllegalArgumentException {

        // Validate name and surname using the helper method
        validateUserBasicInfo(name, surname);

        // Age validation with reasonable human age limits
        if (age <= 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 1 and 120");
        }

        // Create the passenger object after validation passes
        Passenger passenger = new Passenger(name, surname, age, disabled);
        // Add to the central collection of users maintained by MainMenu
        MainMenu.users.add(passenger);

        return passenger;
    }

    /**
     * Creates a new employee user with validation.
     * After validation, the employee is added to the central users collection in MainMenu.
     *
     * @param name The employee's name
     * @param surname The employee's surname
     * @param id The employee's ID (must be unique in the system)
     * @param role The employee's role or position within the organization
     * @return The created Employee object
     * @throws IllegalArgumentException If input validation fails
     */
    public static Employee createEmployee(String name, String surname, String id, String role)
            throws IllegalArgumentException {

        // Validate name and surname using the helper method
        validateUserBasicInfo(name, surname);

        // Specific employee attribute validation
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID cannot be empty");
        }

        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee role cannot be empty");
        }

        // Create the employee object after validation passes
        Employee employee = new Employee(name, surname, id, role);
        // Add to the central collection of users maintained by MainMenu
        MainMenu.users.add(employee);

        return employee;
    }

    /**
     * Gets all users stored in the application.
     * Returns a new ArrayList to prevent direct modification of the central user collection,
     * implementing defensive copying.
     *
     * @return List of all users (passengers and employees)
     */
    public static List<User> getAllUsers() {
        // Return a copy of the list to prevent external modification of the original list
        return new ArrayList<>(MainMenu.users);
    }

    /**
     * Saves all users to persistent storage using the FileManager utility.
     * This operation persists the current state of all users to disk.
     *
     * @return true if saving was successful, false otherwise
     */
    public static boolean saveUsers() {
        // Delegate the actual file operations to the FileManager utility class
        return FileManager.saveUsers(MainMenu.users);
    }

    /**
     * Loads users from persistent storage using the FileManager utility.
     * If loading is successful, replaces the current users list with the loaded data.
     *
     * @return true if loading was successful, false otherwise
     */
    public static boolean loadUsers() {
        // Attempt to load users from the file system
        ArrayList<User> loaded = FileManager.loadUsers();
        // If loading was successful (not null), update the application's user collection
        if (loaded != null) {
            MainMenu.users = loaded;
            return true;
        }
        // Return false if loading failed
        return false;
    }

    /**
     * Validates basic user information common to all user types.
     * This helper method centralizes validation logic to avoid code duplication.
     *
     * @param name The user's name
     * @param surname The user's surname
     * @throws IllegalArgumentException If validation fails (empty or null values)
     */
    private static void validateUserBasicInfo(String name, String surname) throws IllegalArgumentException {
        // Check for null or empty name (after trimming whitespace)
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        // Check for null or empty surname (after trimming whitespace)
        if (surname == null || surname.trim().isEmpty()) {
            throw new IllegalArgumentException("Surname cannot be empty");
        }

        // Note: Additional validation rules could be added here in the future
        // (e.g., character restrictions, length constraints, etc.)
    }
}