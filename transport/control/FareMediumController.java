package transport.control;

import transport.core.*;
import transport.ui.ListFareMediumWindow;
import transport.ui.MainMenu;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Controller class for handling fare media operations within the transportation system.
 * This class implements the Controller component of the MVC (Model-View-Controller) pattern,
 * separating business logic from UI components for better maintainability and testability.
 *
 * The class provides methods for creating, validating, finding, and managing different
 * types of fare media (like tickets and navigation cards) used in the public transport system.
 * It also handles persistence operations through the FileManager class.
 *
 * Enhanced with comprehensive error handling, validation, and logging capabilities
 * to improve system robustness and facilitate debugging.
 *

 * @version 2.1
 */
public class FareMediumController {
    // Logger instance for this class to record operations and errors
    private static final Logger LOGGER = Logger.getLogger(FareMediumController.class.getName());

    /**
     * Creates a new fare medium for a user based on the specified fare type.
     * This method handles the business logic for initializing different types of fare media
     * and adds them to the system's collection of fare media.
     *
     * @param user The user who will own the fare medium; must not be null
     * @param fareType The type of fare medium ("Ticket" or "Navigation Card"); must not be null or empty
     * @return The newly created fare medium instance
     * @throws IllegalArgumentException If the user is null, fare type is invalid, or if the user
     *         doesn't qualify for the selected fare medium type
     */
    public static FareMedium createFareMedium(User user, String fareType) throws IllegalArgumentException {
        // Input validation - ensure user object is provided
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        // Input validation - ensure fare type is specified
        if (fareType == null || fareType.trim().isEmpty()) {
            throw new IllegalArgumentException("Fare medium type cannot be empty");
        }

        FareMedium medium;

        try {
            // Create appropriate fare medium based on the specified type
            if (fareType.equals("Ticket")) {
                // Create a standard ticket
                medium = new Ticket();
                LOGGER.info("Created new ticket with ID: " + medium.getId());
            } else if (fareType.equals("Navigation Card")) {
                // Create a navigation card linked to the specified user
                medium = new NavigationCard(user);
                LOGGER.info("Created new navigation card with ID: " + medium.getId() +
                        " for user: " + user.getName() + " " + user.getSurname());
            } else {
                // Handle unsupported fare medium type
                throw new IllegalArgumentException("Unknown fare medium type: " + fareType);
            }

            // Initialize the fare media list if needed
            if (ListFareMediumWindow.fareMedia == null) {
                ListFareMediumWindow.fareMedia = new ArrayList<>();
            }

            // Add the newly created fare medium to the collection
            ListFareMediumWindow.fareMedia.add(medium);

            // Ensure user is in the system's user collection if not already present
            if (MainMenu.users == null) {
                MainMenu.users = new ArrayList<>();
            }
            if (!MainMenu.users.contains(user)) {
                MainMenu.users.add(user);
            }

            return medium;
        } catch (IllegalArgumentException e) {
            // Log and rethrow validation errors
            LOGGER.log(Level.WARNING, "Failed to create fare medium: " + e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            // Log and wrap unexpected errors
            LOGGER.log(Level.SEVERE, "Unexpected error creating fare medium", e);
            throw new RuntimeException("Failed to create fare medium: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves all fare media sorted by purchase date in descending order (most recent first).
     * This is useful for displaying fare media in chronological order in the UI.
     *
     * @return A sorted list of fare media, or an empty list if none exist
     */
    public static List<FareMedium> getAllFareMediaSorted() {
        // Return empty list if no fare media exist
        if (ListFareMediumWindow.fareMedia == null || ListFareMediumWindow.fareMedia.isEmpty()) {
            return new ArrayList<>();
        }

        // Use Java 8 streams to sort fare media by purchase date in descending order
        return ListFareMediumWindow.fareMedia.stream()
                .sorted(Comparator.comparing(FareMedium::getPurchaseDate).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Finds a specific fare medium by its unique identifier.
     * Uses Java 8 Stream API for efficient filtering of the collection.
     *
     * @param id The unique identifier of the fare medium to find
     * @return An Optional containing the found fare medium, or empty if no match is found
     */
    public static Optional<FareMedium> findFareMediumById(int id) {
        // Check if collection is initialized
        if (ListFareMediumWindow.fareMedia == null) {
            return Optional.empty();
        }

        // Use streams to find the first fare medium matching the ID
        return ListFareMediumWindow.fareMedia.stream()
                .filter(m -> m.getId() == id)
                .findFirst();
    }

    /**
     * Validates a fare medium to determine if it can be used for transport.
     * This method checks if the medium exists and if it's still valid based on its
     * expiration date and other criteria defined in the specific fare medium type.
     *
     * @param id The ID of the fare medium to validate
     * @return A ValidationResult object containing the status (VALID, INVALID, NOT_FOUND, ERROR)
     *         and the fare medium if found
     */
    public static ValidationResult validateFareMedium(int id) {
        try {
            // Attempt to find the fare medium by ID
            Optional<FareMedium> medium = findFareMediumById(id);

            if (medium.isPresent()) {
                // Check if the fare medium is valid according to its own validation rules
                boolean isValid = medium.get().isValid();
                ValidationStatus status = isValid ? ValidationStatus.VALID : ValidationStatus.INVALID;
                LOGGER.info("Validated fare medium with ID: " + id + " - Status: " + status);
                return new ValidationResult(status, medium.get());
            } else {
                // Handle case where fare medium ID doesn't exist
                LOGGER.warning("Fare medium with ID: " + id + " not found during validation");
                return new ValidationResult(ValidationStatus.NOT_FOUND, null);
            }
        } catch (Exception e) {
            // Handle and log any unexpected errors during validation
            LOGGER.log(Level.SEVERE, "Error during fare medium validation for ID: " + id, e);
            return new ValidationResult(ValidationStatus.ERROR, null);
        }
    }

    /**
     * Persists all fare media to storage using the FileManager.
     * This method should be called whenever fare media data changes
     * to ensure data is not lost between system restarts.
     *
     * @return true if the save operation was successful, false otherwise
     */
    public static boolean saveFareMedia() {
        try {
            // Initialize the collection if it doesn't exist
            if (ListFareMediumWindow.fareMedia == null) {
                ListFareMediumWindow.fareMedia = new ArrayList<>();
            }

            // Attempt to save the fare media using the FileManager
            boolean result = FileManager.saveFareMedia(ListFareMediumWindow.fareMedia);
            if (result) {
                // Log successful save operation
                LOGGER.info("Successfully saved " + ListFareMediumWindow.fareMedia.size() + " fare media items");
            } else {
                // Log failed save operation
                LOGGER.warning("Failed to save fare media");
            }
            return result;
        } catch (Exception e) {
            // Log any exceptions during save operation
            LOGGER.log(Level.SEVERE, "Error saving fare media", e);
            return false;
        }
    }

    /**
     * Loads all fare media from persistent storage using the FileManager.
     * This method also updates the FareMedium ID counter to ensure new IDs don't conflict
     * with existing ones.
     *
     * @return true if the load operation was successful, false otherwise
     */
    public static boolean loadFareMedia() {
        try {
            // Attempt to load fare media from storage
            ArrayList<FareMedium> loaded = FileManager.loadFareMedia();
            if (loaded != null) {
                // Update the application's fare media collection with loaded data
                ListFareMediumWindow.fareMedia = loaded;

                // Calculate the highest ID in use to prevent ID conflicts when creating new fare media
                int maxId = 0;
                if (!loaded.isEmpty()) {
                    // Find the maximum ID using Java 8 streams
                    maxId = loaded.stream().mapToInt(FareMedium::getId).max().orElse(0);
                    // Update the static ID counter in FareMedium class to start after the highest existing ID
                    FareMedium.setCounter(maxId + 1);
                }
                LOGGER.info("Successfully loaded " + loaded.size() + " fare media items. Next ID set to: " + (maxId + 1));
                return true;
            }
            LOGGER.warning("Failed to load fare media");
            return false;
        } catch (Exception e) {
            // Log any exceptions during load operation
            LOGGER.log(Level.SEVERE, "Error loading fare media", e);
            return false;
        }
    }

    /**
     * Updates an existing fare medium with new details.
     * This method finds the existing fare medium by ID and replaces it with the updated version.
     *
     * @param medium The updated fare medium object with changes
     * @return true if the update was successful, false if the fare medium wasn't found or an error occurred
     */
    public static boolean updateFareMedium(FareMedium medium) {
        // Validate input
        if (medium == null) {
            return false;
        }

        try {
            // Find the existing fare medium by ID
            Optional<FareMedium> existingMedium = findFareMediumById(medium.getId());
            if (existingMedium.isPresent()) {
                // Replace the existing fare medium with the updated one
                int index = ListFareMediumWindow.fareMedia.indexOf(existingMedium.get());
                ListFareMediumWindow.fareMedia.set(index, medium);
                LOGGER.info("Updated fare medium with ID: " + medium.getId());
                return true;
            }
            return false;
        } catch (Exception e) {
            // Log any exceptions during update operation
            LOGGER.log(Level.SEVERE, "Error updating fare medium with ID: " + medium.getId(), e);
            return false;
        }
    }

    /**
     * Inner class representing the result of a fare medium validation operation.
     * Encapsulates the validation status, the fare medium being validated (if found),
     * and a human-readable message explaining the validation result.
     */
    public static class ValidationResult {
        private ValidationStatus status; // The status of validation
        private FareMedium fareMedium;   // The fare medium that was validated (if found)
        private String message;          // Human-readable explanation of the validation result

        /**
         * Creates a validation result with auto-generated message based on status.
         *
         * @param status The validation status
         * @param fareMedium The fare medium being validated (can be null for NOT_FOUND or ERROR)
         */
        public ValidationResult(ValidationStatus status, FareMedium fareMedium) {
            this.status = status;
            this.fareMedium = fareMedium;
            this.message = generateStatusMessage(status);
        }

        /**
         * Creates a validation result with a custom message.
         *
         * @param status The validation status
         * @param fareMedium The fare medium being validated (can be null for NOT_FOUND or ERROR)
         * @param message Custom validation message
         */
        public ValidationResult(ValidationStatus status, FareMedium fareMedium, String message) {
            this.status = status;
            this.fareMedium = fareMedium;
            this.message = message;
        }

        /**
         * @return The validation status
         */
        public ValidationStatus getStatus() {
            return status;
        }

        /**
         * @return The fare medium if found, or null
         */
        public FareMedium getFareMedium() {
            return fareMedium;
        }

        /**
         * @return Human-readable message explaining the validation result
         */
        public String getMessage() {
            return message;
        }

        /**
         * Generates a standard message based on the validation status.
         *
         * @param status The validation status
         * @return A descriptive message explaining the status
         */
        private String generateStatusMessage(ValidationStatus status) {
            switch (status) {
                case VALID:
                    return "The fare medium is valid and can be used for transport.";
                case INVALID:
                    return "The fare medium has expired or is no longer valid.";
                case NOT_FOUND:
                    return "No fare medium with this ID was found in the system.";
                case ERROR:
                    return "An error occurred during validation. Please try again.";
                default:
                    return "Unknown validation status.";
            }
        }
    }

    /**
     * Enum defining possible statuses for fare medium validation.
     * These statuses represent the different outcomes that can occur
     * when validating a fare medium.
     */
    public enum ValidationStatus {
        /** The fare medium exists and is valid for use */
        VALID,
        /** The fare medium exists but is not valid (e.g., expired) */
        INVALID,
        /** No fare medium with the specified ID was found */
        NOT_FOUND,
        /** An error occurred during the validation process */
        ERROR
    }
}