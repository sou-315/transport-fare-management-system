package transport.core;

import javafx.scene.control.Alert;
import transport.ui.ListComplaintsWindow;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Represents a suspendable entity in the transportation system.
 * This includes buses, trains, and stations that can be suspended
 * when they receive too many complaints.
 */
public class Suspendable implements Serializable {

    // Constants
    private static final int SUSPENSION_THRESHOLD = 3; // Suspend at 3 or more complaints

    // Static collections to track all suspendable entities
    private static List<Suspendable> allSuspendables = new ArrayList<>();
    private static Map<String, Map<String, Integer>> complaintCountMap = new HashMap<>();

    // Instance fields
    private String type;        // "BUS" or "TRAIN" or "STATION"
    private String id;          // Identifier like "Bus1" or "Station2"
    private String status;      // "ACTIVE" or "SUSPENDED"
    private int complaintCount; // Number of complaints for this entity

    /**
     * Creates a new Suspendable entity.
     *
     * @param type The type of entity (BUS, TRAIN, STATION)
     * @param id The identifier for this entity
     */
    public Suspendable(String type, String id) {
        this.type = type.toUpperCase();
        this.id = id;
        this.status = "ACTIVE";
        this.complaintCount = 0;

        // Initialize in tracking map if needed
        if (!complaintCountMap.containsKey(this.type)) {
            complaintCountMap.put(this.type, new HashMap<>());
        }
        complaintCountMap.get(this.type).put(this.id, 0);

        // Add to collection of all suspendables
        allSuspendables.add(this);
    }


    /**
     * Gets the type of this suspendable entity.
     *
     * @return The type (BUS, TRAIN, STATION)
     */
    public String getType() {
        return type;
    }

    /**
     * Gets the ID of this suspendable entity.
     *
     * @return The entity ID
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the status of this suspendable entity.
     *
     * @return The status (ACTIVE or SUSPENDED)
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status of this suspendable entity.
     *
     * @param status The new status
     */
    public void setStatus(String status) {
        this.status = status.toUpperCase();
    }

    /**
     * Gets the complaint count for this entity.
     *
     * @return The number of complaints
     */
    public int getComplaintCount() {
        return complaintCount;
    }

    /**
     * Registers a complaint against this entity and checks if it should be suspended.
     *
     * @return true if the entity was suspended as a result of this complaint
     */
    public boolean registerComplaint() {
        complaintCount++;

        // Debug output to verify counts
        System.out.println("Registering complaint for " + type + " " + id +
                " - New count: " + complaintCount);

        // Update the count in the tracking map
        if (complaintCountMap.containsKey(type)) {
            complaintCountMap.get(type).put(id, complaintCount);
        } else {
            Map<String, Integer> newMap = new HashMap<>();
            newMap.put(id, complaintCount);
            complaintCountMap.put(type, newMap);
        }

        // Check if we need to suspend
        if (complaintCount >= SUSPENSION_THRESHOLD) {
            if (!status.equals("SUSPENDED")) {
                System.out.println("SUSPENDING " + type + " " + id +
                        " due to " + complaintCount + " complaints");
                setStatus("SUSPENDED");
                showSuspensionAlert();
                return true;
            }
        }
        return false;
    }

    /**
     * Registers a complaint for a specific type and ID.
     * Creates the entity if it doesn't exist yet.
     *
     * @param type The type of entity (BUS, TRAIN, STATION)
     * @param id The entity ID
     * @return The Suspendable entity that received the complaint
     */
    public static Suspendable registerComplaintFor(String type, String id) {
        if (type == null || id == null || type.isEmpty() || id.isEmpty()) {
            return null;
        }

        type = type.toUpperCase();

        // Find or create the entity
        Suspendable entity = findOrCreate(type, id);

        // Register the complaint
        entity.registerComplaint();

        return entity;
    }

    /**
     * Processes all complaints in the system and updates suspension status for all entities.
     * Should be called when loading complaints from storage.
     */
    public static void processAllComplaints() {
        // Reset counts
        complaintCountMap.clear();
        for (Suspendable entity : allSuspendables) {
            entity.complaintCount = 0;
            entity.status = "ACTIVE";
        }

        // Process each complaint
        for (Complaint complaint : ListComplaintsWindow.complaints) {
            processComplaint(complaint);
        }

        // Check all entities for suspension status based on updated counts
        for (Suspendable entity : allSuspendables) {
            if (entity.complaintCount >= SUSPENSION_THRESHOLD && !entity.status.equals("SUSPENDED")) {
                entity.setStatus("SUSPENDED");
                // Show suspension alert for each newly suspended entity
                entity.showSuspensionAlert();
            }
        }

        // Debug output - can be removed in production
        System.out.println("Processed " + ListComplaintsWindow.complaints.size() + " complaints");
        for (Suspendable entity : allSuspendables) {
            System.out.println(entity.toString());
        }
    }

    /**
     * Processes a single complaint and updates relevant entities.
     *
     * @param complaint The complaint to process
     */
    public static void processComplaint(Complaint complaint) {
        if (complaint == null) {
            return;
        }

        // Process transport method complaint (BUS or TRAIN)
        String transportMethod = complaint.getTransportMethod();
        if (transportMethod != null && !transportMethod.isEmpty()) {
            String type;

            // More reliable type extraction
            if (transportMethod.toLowerCase().startsWith("bus")) {
                type = "BUS";
            } else if (transportMethod.toLowerCase().startsWith("train")) {
                type = "TRAIN";
            } else {
                // Default to original behavior for other cases
                String[] parts = transportMethod.split("(?=[0-9])");
                if (parts.length >= 1) {
                    type = parts[0].trim().toUpperCase();
                } else {
                    type = "UNKNOWN";
                }
            }

            // Only register if we have a valid type
            if (type.equals("BUS") || type.equals("TRAIN")) {
                registerComplaintFor(type, transportMethod);
            }
        }

        // Process station complaint
        String station = complaint.getStation();
        if (station != null && !station.isEmpty()) {
            registerComplaintFor("STATION", station);
        }
    }

    /**
     * Find a suspendable entity by type and ID, or create it if it doesn't exist.
     *
     * @param type The entity type
     * @param id The entity ID
     * @return The existing or newly created entity
     */
    private static Suspendable findOrCreate(String type, String id) {
        // Look for existing entity
        for (Suspendable entity : allSuspendables) {
            if (entity.type.equals(type) && entity.id.equals(id)) {
                return entity;
            }
        }

        // Create new if not found
        return new Suspendable(type, id);
    }

    /**
     * Shows an alert that this entity has been suspended.
     */
    private void showSuspensionAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Service Suspended");
        alert.setHeaderText("Service Suspension Notice");
        alert.setContentText(type + " " + id + " has been SUSPENDED due to excessive complaints (" +
                complaintCount + " complaints received). " +
                "This service will be unavailable until maintenance and review are complete.");
        alert.show();
    }

    /**
     * Gets all suspended entities of a specific type.
     *
     * @param type The type to filter by, or null for all types
     * @return List of suspended entities
     */
    public static List<Suspendable> getSuspendedEntities(String type) {
        return allSuspendables.stream()
                .filter(e -> type == null || e.type.equals(type.toUpperCase()))
                .filter(e -> e.status.equals("SUSPENDED"))
                .collect(Collectors.toList());
    }

    /**
     * Force a check of all entities against the suspension threshold.
     * This method is useful when you want to ensure the suspension status
     * is properly applied based on current complaint counts.
     */
    public static void enforceSuspensionThreshold() {
        for (Suspendable entity : allSuspendables) {
            if (entity.complaintCount >= SUSPENSION_THRESHOLD && !entity.status.equals("SUSPENDED")) {
                entity.setStatus("SUSPENDED");
                entity.showSuspensionAlert();
            }
        }
    }

    /**
     * Returns a string representation of this entity.
     *
     * @return String representation
     */
    @Override
    public String toString() {
        return type + " " + id + " - Status: " + status +
                " (Complaints: " + complaintCount + ")";
    }
}