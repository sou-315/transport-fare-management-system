package transport.control;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import transport.core.Complaint;
import transport.core.FileManager;
import transport.core.Suspendable;
import transport.ui.ListComplaintsWindow;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller class for complaint management operations.
 * Follows the MVC pattern by separating business logic from UI components.
 * This class handles all complaint-related operations including registration,
 * filtering, threshold monitoring, and persistence operations.
 */
public class ComplaintController {

    /**
     * Registers a new complaint in the system after validation.
     *
     * @param type The type of the complaint (e.g., "Delay", "Service", "Staff")
     * @param reporter The name of the person reporting the complaint
     * @param description The detailed description of the complaint
     * @param station Optional station where the issue occurred
     * @param transportMethod Optional transport method (bus or train with ID)
     * @return The created Complaint object if registration was successful
     * @throws IllegalArgumentException If any of the input parameters are invalid or empty
     */
    public static Complaint registerComplaint(String type, String reporter, String description,
                                              String station, String transportMethod)
            throws IllegalArgumentException {

        // Validate that complaint type is not null or empty
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Complaint type cannot be empty");
        }

        // Validate that reporter name is not null or empty
        if (reporter == null || reporter.trim().isEmpty()) {
            throw new IllegalArgumentException("Reporter name cannot be empty");
        }

        // Validate that complaint description is not null or empty
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty");
        }

        // After validation, create a new Complaint object
        Complaint complaint = new Complaint(type, reporter, description);

        // Set additional fields if provided
        if (station != null && !station.trim().isEmpty()) {
            complaint.setStation(station);
        }

        if (transportMethod != null && !transportMethod.trim().isEmpty()) {
            complaint.setTransportMethod(transportMethod);
        }

        // Add the new complaint to the shared collection in ListComplaintsWindow
        ListComplaintsWindow.complaints.add(complaint);

        // Process the complaint for suspension tracking
        Suspendable.processComplaint(complaint);

        // Automatically save all complaints to persistent storage after adding a new one
        FileManager.saveComplaints(ListComplaintsWindow.complaints);

        // Return the newly created complaint object
        return complaint;
    }

    /**
     * Simplified version of registerComplaint without station and transport method
     */
    public static Complaint registerComplaint(String type, String reporter, String description)
            throws IllegalArgumentException {
        return registerComplaint(type, reporter, description, null, null);
    }

    /**
     * Retrieves all registered complaints from the system.
     * Returns a defensive copy to prevent external modification of the original collection.
     *
     * @return A new ArrayList containing all complaints in the system
     */
    public static List<Complaint> getAllComplaints() {
        return new ArrayList<>(ListComplaintsWindow.complaints);
    }

    /**
     * Filters complaints by their type and returns matching ones.
     * Uses Java streams for efficient filtering.
     *
     * @param type The complaint type to filter by
     * @return List containing only complaints of the specified type
     */
    public static List<Complaint> getComplaintsByType(String type) {
        return ListComplaintsWindow.complaints.stream()
                .filter(c -> c.getType().equals(type))
                .collect(Collectors.toList());
    }

    /**
     * Get complaints for a specific transport method (e.g., "Bus1", "Train5")
     *
     * @param transportMethod The transport method to filter by
     * @return List of complaints for that transport method
     */
    public static List<Complaint> getComplaintsByTransport(String transportMethod) {
        return ListComplaintsWindow.complaints.stream()
                .filter(c -> transportMethod.equals(c.getTransportMethod()))
                .collect(Collectors.toList());
    }

    /**
     * Get complaints for a specific station
     *
     * @param station The station to filter by
     * @return List of complaints for that station
     */
    public static List<Complaint> getComplaintsByStation(String station) {
        return ListComplaintsWindow.complaints.stream()
                .filter(c -> station.equals(c.getStation()))
                .collect(Collectors.toList());
    }


    /**
     * Persists all complaints to a file using the FileManager.
     * This allows complaints to be retrieved later when the application restarts.
     *
     * @return true if the save operation was successful, false otherwise
     */
    public static boolean saveComplaints() {
        return FileManager.saveComplaints(ListComplaintsWindow.complaints);
    }

    /**
     * Loads all previously saved complaints from a file using the FileManager.
     * Updates the shared complaints collection if loading was successful.
     * Also processes all complaints for suspension tracking.
     *
     * @return true if complaints were successfully loaded, false if load failed or no complaints exist
     */
    public static boolean loadComplaints() {
        ArrayList<Complaint> loaded = FileManager.loadComplaints();
        if (loaded != null && !loaded.isEmpty()) {
            ListComplaintsWindow.complaints = loaded;

            // Process all loaded complaints for suspension tracking
            Suspendable.processAllComplaints();

            return true;
        }
        return false;
    }

    /**
     * Gets a list of all suspended transport services.
     *
     * @return List of suspended services (buses and trains)
     */
    public static List<Suspendable> getSuspendedTransports() {
        List<Suspendable> result = new ArrayList<>();
        result.addAll(Suspendable.getSuspendedEntities("BUS"));
        result.addAll(Suspendable.getSuspendedEntities("TRAIN"));
        return result;
    }

    /**
     * Gets a list of all suspended stations.
     *
     * @return List of suspended stations
     */
    public static List<Suspendable> getSuspendedStations() {
        return Suspendable.getSuspendedEntities("STATION");
    }
}