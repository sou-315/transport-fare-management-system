package transport.core;

import java.time.LocalDate;

/**
 * Represents a complaint in the transportation system.
 * Provides functionality for storing and managing complaint data.
 */
public class Complaint {
    private static int counter = 1;
    private int id;
    private String type;
    private String reporter;
    private String description;
    private String priority;
    private String contactInfo;
    private String location;
    private String status;
    private String station;        // New field for station name
    private String transportMethod; // New field for transport method
    private LocalDate date;        // New field for complaint date

    /**
     * Creates a new complaint with auto-generated ID.
     *
     * @param type The type of complaint
     * @param reporter The name of the person reporting the complaint
     * @param description The description of the complaint
     */
    public Complaint(String type, String reporter, String description) {
        this.id = counter++;
        this.type = type;
        this.reporter = reporter;
        this.description = description;
        this.priority = "Medium";
        this.contactInfo = "";
        this.location = "";
        this.status = "Pending";
        this.station = "";
        this.transportMethod = "";
        this.date = LocalDate.now();
    }

    /**
     * Creates a complaint with a specific ID (used when loading from file).
     *
     * @param id The ID of the complaint
     * @param type The type of complaint
     * @param reporter The name of the person reporting the complaint
     * @param description The description of the complaint
     */
    public Complaint(int id, String type, String reporter, String description) {
        this.id = id;
        this.type = type;
        this.reporter = reporter;
        this.description = description;
        this.priority = "Medium";
        this.contactInfo = "";
        this.location = "";
        this.status = "Pending";
        this.station = "";
        this.transportMethod = "";
        this.date = LocalDate.now();
    }

    /**
     * Extended constructor with all fields
     */
    public Complaint(int id, String type, String reporter, String description,
                     String priority, String contactInfo, String location, String status,
                     String station, String transportMethod, LocalDate date) {
        this.id = id;
        this.type = type;
        this.reporter = reporter;
        this.description = description;
        this.priority = priority;
        this.contactInfo = contactInfo;
        this.location = location;
        this.status = status != null ? status : "Pending";
        this.station = station != null ? station : "";
        this.transportMethod = transportMethod != null ? transportMethod : "";
        this.date = date != null ? date : LocalDate.now();
    }

    /**
     * Sets the counter for generating new IDs.
     * Used when loading complaints from a file to ensure new IDs don't conflict.
     *
     * @param newCounter The new counter value
     */
    public static void setCounter(int newCounter) {
        counter = newCounter;
    }

    /**
     * Gets the ID of the complaint.
     *
     * @return The complaint ID
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the type of the complaint.
     *
     * @return The complaint type
     */
    public String getType() {
        return type;
    }

    /**
     * Gets the name of the reporter.
     *
     * @return The reporter's name
     */
    public String getReporter() {
        return reporter;
    }

    /**
     * Gets the description of the complaint.
     *
     * @return The complaint description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets the priority of the complaint.
     *
     * @return The complaint priority
     */
    public String getPriority() {
        return priority;
    }

    /**
     * Sets the priority of the complaint.
     *
     * @param priority The priority to set
     */
    public void setPriority(String priority) {
        this.priority = priority;
    }

    /**
     * Gets the contact information of the reporter.
     *
     * @return The contact information
     */
    public String getContactInfo() {
        return contactInfo;
    }

    /**
     * Sets the contact information of the reporter.
     *
     * @param contactInfo The contact information to set
     */
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    /**
     * Gets the location where the issue occurred.
     *
     * @return The location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Sets the location where the issue occurred.
     *
     * @param location The location to set
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Gets the status of the complaint.
     *
     * @return The complaint status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status of the complaint.
     *
     * @param status The status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets the station associated with this complaint.
     *
     * @return The station name
     */
    public String getStation() {
        return station;
    }

    /**
     * Sets the station associated with this complaint.
     *
     * @param station The station name to set
     */
    public void setStation(String station) {
        this.station = station;
    }

    /**
     * Gets the transport method associated with this complaint.
     *
     * @return The transport method
     */
    public String getTransportMethod() {
        return transportMethod;
    }

    /**
     * Sets the transport method associated with this complaint.
     *
     * @param transportMethod The transport method to set
     */
    public void setTransportMethod(String transportMethod) {
        this.transportMethod = transportMethod;
    }

    /**
     * Gets the date when the complaint was filed.
     *
     * @return The complaint date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Sets the date when the complaint was filed.
     *
     * @param date The date to set
     */
    public void setDate(LocalDate date) {
        this.date = date;
    }

    /**
     * Returns a string representation of the complaint.
     *
     * @return String representation of the complaint
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Complaint #").append(id)
                .append(" - ").append(type)
                .append(" (").append(priority).append(")")
                .append(" - Reported by: ").append(reporter);

        if (station != null && !station.isEmpty()) {
            sb.append(" - Station: ").append(station);
        }

        if (transportMethod != null && !transportMethod.isEmpty()) {
            sb.append(" - Transport: ").append(transportMethod);
        }

        return sb.toString();
    }
}