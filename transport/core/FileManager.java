package transport.core;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles data persistence for the ESI-RUN application using text files (.txt).
 * Provides methods to save and load fare media and users from files.
 * Enhanced with better error handling, backup mechanisms, and data validation.
 * Data is stored in table-like formats for better readability and maintenance.
 */
public class FileManager {
    private static final Logger LOGGER = Logger.getLogger(FileManager.class.getName());

    private static final String FARE_MEDIA_FILE = "fareMedia.txt";
    private static final String USERS_FILE = "users.txt";
    private static final String COMPLAINTS_FILE = "complaints.txt";
    private static final String BACKUP_EXTENSION = ".bak";

    private static final String DATA_DIRECTORY = "data";

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Column separators for table-like format
    private static final String COLUMN_SEPARATOR = "|";
    private static final String LINE_SEPARATOR = "+";
    private static final String HEADER_SEPARATOR = "=";

    // Initialize data directory
    static {
        File directory = new File(DATA_DIRECTORY);
        if (!directory.exists()) {
            if (directory.mkdir()) {
                LOGGER.info("Created data directory: " + DATA_DIRECTORY);
            } else {
                LOGGER.warning("Failed to create data directory: " + DATA_DIRECTORY);
            }
        }
    }

    /**
     * Gets the full file path including the data directory
     * @param filename The base filename
     * @return The full file path
     */
    private static String getFilePath(String filename) {
        return DATA_DIRECTORY + File.separator + filename;
    }

    /**
     * Creates a backup of the specified file
     * @param filename The file to backup
     * @return true if successful, false otherwise
     */
    private static boolean createBackup(String filename) {
        File sourceFile = new File(getFilePath(filename));
        if (!sourceFile.exists()) {
            return false;
        }

        File backupFile = new File(getFilePath(filename + BACKUP_EXTENSION));

        try (FileInputStream in = new FileInputStream(sourceFile);
             FileOutputStream out = new FileOutputStream(backupFile)) {

            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to create backup for " + filename, e);
            return false;
        }
    }

    /**
     * Pad a string to a specific width for table formatting
     * @param s The string to pad
     * @param width The desired width
     * @return The padded string
     */
    private static String padString(String s, int width) {
        if (s == null) s = "";
        return String.format("%-" + width + "s", s);
    }

    /**
     * Create a header separator line for the table
     * @param columnWidths Array of column widths
     * @return The separator line
     */
    private static String createSeparatorLine(int[] columnWidths) {
        StringBuilder sb = new StringBuilder();
        sb.append(LINE_SEPARATOR);

        for (int width : columnWidths) {
            sb.append(String.join("", java.util.Collections.nCopies(width + 2, HEADER_SEPARATOR)));
            sb.append(LINE_SEPARATOR);
        }

        return sb.toString();
    }

    /**
     * Format a row for the table
     * @param values The column values
     * @param columnWidths Array of column widths
     * @return The formatted row
     */
    private static String formatRow(String[] values, int[] columnWidths) {
        StringBuilder sb = new StringBuilder();
        sb.append(COLUMN_SEPARATOR);

        for (int i = 0; i < values.length; i++) {
            String value = values[i] != null ? values[i] : "";
            sb.append(" ").append(padString(value, columnWidths[i])).append(" ");
            sb.append(COLUMN_SEPARATOR);
        }

        return sb.toString();
    }

    /**
     * Saves the list of fare media to a text file in a table-like format.
     * @param fareMedia The list of fare media to save
     * @return true if successful, false otherwise
     */
    public static boolean saveFareMedia(ArrayList<FareMedium> fareMedia) {
        // Create backup of existing file
        createBackup(FARE_MEDIA_FILE);

        // Define column names and widths
        String[] columnNames = {"ID", "TYPE", "PRICE", "PURCHASE_DATE", "ADDITIONAL_INFO"};
        int[] columnWidths = {5, 15, 10, 20, 50};

        try (PrintWriter writer = new PrintWriter(new FileWriter(getFilePath(FARE_MEDIA_FILE)))) {
            // Write table header
            writer.println(createSeparatorLine(columnWidths));
            writer.println(formatRow(columnNames, columnWidths));
            writer.println(createSeparatorLine(columnWidths));

            // Write each fare medium
            for (FareMedium medium : fareMedia) {
                String[] rowData = new String[5];

                rowData[0] = String.valueOf(medium.getId());
                rowData[1] = medium.getType();
                rowData[2] = String.format("%.2f", medium.getPrice());
                rowData[3] = medium.getPurchaseDate().format(DATE_TIME_FORMATTER);

                // Add type-specific information
                StringBuilder additionalInfo = new StringBuilder();

                if (medium instanceof Ticket) {
                    Ticket ticket = (Ticket) medium;
                    additionalInfo.append(ticket.getDate().format(DATE_FORMATTER));
                } else if (medium instanceof NavigationCard) {
                    NavigationCard card = (NavigationCard) medium;
                    additionalInfo.append(card.getCardType()).append(" | ");
                    additionalInfo.append(card.getExpiry().format(DATE_TIME_FORMATTER)).append(" | ");

                    User owner = card.getOwner();
                    if (owner != null) {
                        additionalInfo.append(owner.getName()).append(" ").append(owner.getSurname());
                    } else {
                        additionalInfo.append("Unknown User");
                    }
                }

                rowData[4] = additionalInfo.toString();
                writer.println(formatRow(rowData, columnWidths));
            }

            // Write table footer
            writer.println(createSeparatorLine(columnWidths));

            LOGGER.info("Successfully saved " + fareMedia.size() + " fare media items to " + FARE_MEDIA_FILE);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error saving fare media: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Loads the list of fare media from a table-formatted text file.
     * @return The list of fare media, or an empty list if an error occurred
     */
    public static ArrayList<FareMedium> loadFareMedia() {
        ArrayList<FareMedium> fareMedia = new ArrayList<>();
        File file = new File(getFilePath(FARE_MEDIA_FILE));

        if (!file.exists()) {
            LOGGER.info("Fare media file does not exist. Creating a new list.");
            return fareMedia;
        }

        Map<String, User> userCache = new HashMap<>();
        try {
            // Load users first to populate the user cache
            ArrayList<User> users = loadUsers();
            for (User user : users) {
                String key = user.getName() + " " + user.getSurname();
                userCache.put(key, user);
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to load users for user cache. Continuing with fare media load.", e);
        }

        try (Scanner scanner = new Scanner(file)) {
            // Skip header (first three lines)
            for (int i = 0; i < 3 && scanner.hasNextLine(); i++) {
                scanner.nextLine();
            }

            int lineNumber = 3;
            int maxId = 0;

            // Read each data row
            while (scanner.hasNextLine()) {
                lineNumber++;
                String line = scanner.nextLine();

                // Skip separator lines and empty lines
                if (line.trim().isEmpty() || line.startsWith(LINE_SEPARATOR)) {
                    continue;
                }

                try {
                    // Split by the column separator and trim whitespace
                    String[] parts = line.split("\\" + COLUMN_SEPARATOR);
                    if (parts.length < 6) { // We expect at least 6 parts (including empty ones at start/end)
                        LOGGER.warning("Skipping malformed line " + lineNumber + ": " + line);
                        continue;
                    }

                    // Extract and trim each field
                    String idStr = parts[1].trim();
                    String type = parts[2].trim();
                    String priceStr = parts[3].trim();
                    String purchaseDateStr = parts[4].trim();
                    String additionalInfo = parts[5].trim();

                    // Parse the data
                    int id = Integer.parseInt(idStr);
                    maxId = Math.max(maxId, id);
                    double price = Double.parseDouble(priceStr);
                    LocalDateTime purchaseDate = LocalDateTime.parse(purchaseDateStr, DATE_TIME_FORMATTER);

                    FareMedium medium;

                    // Create appropriate fare medium based on type
                    if (type.startsWith("Ticket")) {
                        LocalDate validDate;
                        try {
                            validDate = LocalDate.parse(additionalInfo, DATE_FORMATTER);
                        } catch (DateTimeParseException e) {
                            LOGGER.warning("Invalid date format in line " + lineNumber + ": " + additionalInfo + ". Using current date.");
                            validDate = LocalDate.now();
                        }
                        medium = new Ticket(id, price, purchaseDate, validDate);
                    } else if (type.startsWith("NavigationCard")) {
                        // Extract additional NavigationCard info
                        String[] additionalParts = additionalInfo.split(" \\| ");
                        if (additionalParts.length < 3) {
                            LOGGER.warning("Incomplete NavigationCard info in line " + lineNumber + ": " + additionalInfo);
                            continue;
                        }

                        String cardType = additionalParts[0];
                        LocalDateTime expiry;
                        try {
                            expiry = LocalDateTime.parse(additionalParts[1], DATE_TIME_FORMATTER);
                        } catch (DateTimeParseException e) {
                            LOGGER.warning("Invalid expiry date format in line " + lineNumber + ": " + additionalParts[1] + ". Using one year from purchase.");
                            expiry = purchaseDate.plusYears(1);
                        }

                        String ownerFullName = additionalParts[2];
                        User owner = userCache.get(ownerFullName);

                        if (owner == null) {
                            // Try to create a placeholder User
                            String[] nameParts = ownerFullName.split(" ", 2);
                            String firstName = nameParts[0];
                            String lastName = nameParts.length > 1 ? nameParts[1] : "";

                            owner = new Passenger(firstName, lastName, 0, false);
                            LOGGER.info("Created placeholder user for card: " + ownerFullName);
                        }

                        medium = new NavigationCard(id, price, purchaseDate, expiry, cardType, owner);
                    } else {
                        // Unknown type, skip
                        LOGGER.warning("Unknown fare medium type in line " + lineNumber + ": " + type);
                        continue;
                    }

                    fareMedia.add(medium);
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Error parsing line " + lineNumber + ": " + line, e);
                }
            }

            // Update the FareMedium counter to the highest ID + 1
            if (maxId > 0) {
                FareMedium.setCounter(maxId + 1);
            }

            LOGGER.info("Successfully loaded " + fareMedia.size() + " fare media items");
            return fareMedia;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading fare media", e);

            // Try to recover from backup if main file failed
            return tryLoadFromBackup(FARE_MEDIA_FILE);
        }
    }

    /**
     * Try to load fare media from backup file
     * @param filename The main filename
     * @return List of fare media
     */
    private static ArrayList<FareMedium> tryLoadFromBackup(String filename) {
        File backupFile = new File(getFilePath(filename + BACKUP_EXTENSION));
        if (backupFile.exists()) {
            LOGGER.info("Attempting to load from backup file");
            try {
                // For simplicity, let's assume the backup file is in the old CSV format
                // This ensures backward compatibility even if the main file format changes
                return loadFareMediaFromCSV(backupFile);
            } catch (Exception backupEx) {
                LOGGER.log(Level.SEVERE, "Failed to recover from backup", backupEx);
            }
        }
        return new ArrayList<>();
    }

    /**
     * Load fare media from CSV format (for backward compatibility)
     * @param file The file to read from
     * @return List of fare media
     */
    private static ArrayList<FareMedium> loadFareMediaFromCSV(File file) throws IOException {
        ArrayList<FareMedium> fareMedia = new ArrayList<>();

        try (Scanner scanner = new Scanner(file)) {
            // Skip header
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                try {
                    String[] parts = line.split(",", 5);
                    if (parts.length < 4) continue;

                    int id = Integer.parseInt(parts[0]);
                    String type = parts[1];
                    double price = Double.parseDouble(parts[2]);
                    LocalDateTime purchaseDate = LocalDateTime.parse(parts[3], DATE_TIME_FORMATTER);

                    if (type.startsWith("Ticket")) {
                        LocalDate validDate = LocalDate.parse(parts[4], DATE_FORMATTER);
                        fareMedia.add(new Ticket(id, price, purchaseDate, validDate));
                    } else if (type.startsWith("NavigationCard")) {
                        String[] additionalInfo = parts[4].split(";");
                        String cardType = additionalInfo[0];
                        LocalDateTime expiry = LocalDateTime.parse(additionalInfo[1], DATE_TIME_FORMATTER);
                        String ownerName = additionalInfo[2];

                        User placeholderOwner = new Passenger(
                                ownerName.split(" ")[0],
                                ownerName.contains(" ") ? ownerName.split(" ")[1] : "",
                                0, false);

                        fareMedia.add(new NavigationCard(id, price, purchaseDate, expiry, cardType, placeholderOwner));
                    }
                } catch (Exception e) {
                    // Skip problematic lines in backup
                }
            }
        }

        return fareMedia;
    }

    /**
     * Saves a list of users to a text file in a table-like format.
     * @param users The list of users to save
     * @return true if successful, false otherwise
     */
    public static boolean saveUsers(ArrayList<User> users) {
        // Create backup of existing file
        createBackup(USERS_FILE);

        // Define column names and widths
        String[] columnNames = {"TYPE", "NAME", "SURNAME", "ADDITIONAL_INFO"};
        int[] columnWidths = {10, 15, 15, 40};

        try (PrintWriter writer = new PrintWriter(new FileWriter(getFilePath(USERS_FILE)))) {
            // Write table header
            writer.println(createSeparatorLine(columnWidths));
            writer.println(formatRow(columnNames, columnWidths));
            writer.println(createSeparatorLine(columnWidths));

            // Write each user
            for (User user : users) {
                String[] rowData = new String[4];

                rowData[0] = user.getType();
                rowData[1] = user.getName();
                rowData[2] = user.getSurname();

                // Add type-specific information
                StringBuilder additionalInfo = new StringBuilder();

                if (user instanceof Passenger) {
                    Passenger passenger = (Passenger) user;
                    additionalInfo.append("Age: ").append(passenger.getAge())
                            .append(" | Disabled: ").append(passenger.isDisabled());
                } else if (user instanceof Employee) {
                    Employee employee = (Employee) user;
                    additionalInfo.append("ID: ").append(employee.getId())
                            .append(" | Role: ").append(employee.getRole());
                }

                rowData[3] = additionalInfo.toString();
                writer.println(formatRow(rowData, columnWidths));
            }

            // Write table footer
            writer.println(createSeparatorLine(columnWidths));

            LOGGER.info("Successfully saved " + users.size() + " users to " + USERS_FILE);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error saving users: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Loads the list of users from a table-formatted text file.
     * @return The list of users, or an empty list if an error occurred
     */
    public static ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
        File file = new File(getFilePath(USERS_FILE));

        if (!file.exists()) {
            LOGGER.info("Users file does not exist. Creating a new list.");
            return users;
        }

        try (Scanner scanner = new Scanner(file)) {
            // Skip header (first three lines)
            for (int i = 0; i < 3 && scanner.hasNextLine(); i++) {
                scanner.nextLine();
            }

            int lineNumber = 3;

            // Read each data row
            while (scanner.hasNextLine()) {
                lineNumber++;
                String line = scanner.nextLine();

                // Skip separator lines and empty lines
                if (line.trim().isEmpty() || line.startsWith(LINE_SEPARATOR)) {
                    continue;
                }

                try {
                    // Split by the column separator and trim whitespace
                    String[] parts = line.split("\\" + COLUMN_SEPARATOR);
                    if (parts.length < 5) { // We expect at least 5 parts (including empty ones at start/end)
                        LOGGER.warning("Skipping malformed user line " + lineNumber + ": " + line);
                        continue;
                    }

                    // Extract and trim each field
                    String type = parts[1].trim();
                    String name = parts[2].trim();
                    String surname = parts[3].trim();
                    String additionalInfo = parts[4].trim();

                    User user;

                    // Create appropriate user based on type
                    if (type.equals("Passenger")) {
                        // Parse additional info like "Age: 30 | Disabled: false"
                        String ageStr = extractValue(additionalInfo, "Age:");
                        String disabledStr = extractValue(additionalInfo, "Disabled:");

                        try {
                            int age = Integer.parseInt(ageStr);
                            boolean disabled = Boolean.parseBoolean(disabledStr);
                            user = new Passenger(name, surname, age, disabled);
                        } catch (NumberFormatException e) {
                            LOGGER.warning("Invalid age format in line " + lineNumber + ": " + ageStr);
                            continue;
                        }
                    } else if (type.equals("Employee")) {
                        // Parse additional info like "ID: E12345 | Role: Driver"
                        String id = extractValue(additionalInfo, "ID:");
                        String role = extractValue(additionalInfo, "Role:");

                        user = new Employee(name, surname, id, role);
                    } else {
                        // Unknown type, skip
                        LOGGER.warning("Unknown user type in line " + lineNumber + ": " + type);
                        continue;
                    }

                    users.add(user);
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Error parsing user line " + lineNumber + ": " + line, e);
                }
            }

            LOGGER.info("Successfully loaded " + users.size() + " users");
            return users;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading users", e);

            // Try to recover from backup if main file failed
            return tryLoadUsersFromBackup();
        }
    }

    /**
     * Extract a value from a key-value string
     * @param text Text containing "Key: Value" patterns
     * @param key The key to look for
     * @return The extracted value
     */
    private static String extractValue(String text, String key) {
        int start = text.indexOf(key);
        if (start == -1) return "";

        start += key.length();
        int end = text.indexOf("|", start);
        if (end == -1) end = text.length();

        return text.substring(start, end).trim();
    }

    /**
     * Try to load users from backup file
     * @return List of users
     */
    private static ArrayList<User> tryLoadUsersFromBackup() {
        File backupFile = new File(getFilePath(USERS_FILE + BACKUP_EXTENSION));
        if (backupFile.exists()) {
            LOGGER.info("Attempting to load users from backup file");
            try {
                // For simplicity, let's assume the backup file is in the old CSV format
                return loadUsersFromCSV(backupFile);
            } catch (Exception backupEx) {
                LOGGER.log(Level.SEVERE, "Failed to recover users from backup", backupEx);
            }
        }
        return new ArrayList<>();
    }

    /**
     * Load users from CSV format (for backward compatibility)
     * @param file The file to read from
     * @return List of users
     */
    private static ArrayList<User> loadUsersFromCSV(File file) throws IOException {
        ArrayList<User> users = new ArrayList<>();

        try (Scanner scanner = new Scanner(file)) {
            // Skip header
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                try {
                    String[] parts = line.split(",", 4);
                    if (parts.length < 4) continue;

                    String type = parts[0];
                    String name = parts[1];
                    String surname = parts[2];
                    String additionalInfo = parts[3];

                    if (type.equals("Passenger")) {
                        String[] info = additionalInfo.split(";");
                        int age = Integer.parseInt(info[0]);
                        boolean disabled = Boolean.parseBoolean(info[1]);
                        users.add(new Passenger(name, surname, age, disabled));
                    } else if (type.equals("Employee")) {
                        String[] info = additionalInfo.split(";");
                        users.add(new Employee(name, surname, info[0], info[1]));
                    }
                } catch (Exception e) {
                    // Skip problematic lines in backup
                }
            }
        }

        return users;
    }

    /**
     * Saves the list of complaints to a text file in a table-like format.
     * @param complaints The list of complaints to save
     * @return true if successful, false otherwise
     */
    public static boolean saveComplaints(ArrayList<Complaint> complaints) {
        // Create backup of existing file
        createBackup(COMPLAINTS_FILE);

        // Define column names and widths
        String[] columnNames = {"ID", "TYPE", "REPORTER", "DESCRIPTION"};
        int[] columnWidths = {5, 15, 20, 60};

        try (PrintWriter writer = new PrintWriter(new FileWriter(getFilePath(COMPLAINTS_FILE)))) {
            // Write table header
            writer.println(createSeparatorLine(columnWidths));
            writer.println(formatRow(columnNames, columnWidths));
            writer.println(createSeparatorLine(columnWidths));

            // Write each complaint
            for (Complaint complaint : complaints) {
                String[] rowData = new String[4];

                rowData[0] = String.valueOf(complaint.getId());
                rowData[1] = complaint.getType();
                rowData[2] = complaint.getReporter();

                // Format description - replace newlines with special marker
                String description = complaint.getDescription()
                        .replace("\n", "[NL]")
                        .replace("\r", "");

                rowData[3] = description;
                writer.println(formatRow(rowData, columnWidths));
            }

            // Write table footer
            writer.println(createSeparatorLine(columnWidths));

            LOGGER.info("Successfully saved " + complaints.size() + " complaints to " + COMPLAINTS_FILE);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error saving complaints: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Loads complaints from a table-formatted text file.
     * @return The list of complaints, or an empty list if an error occurred
     */
    public static ArrayList<Complaint> loadComplaints() {
        ArrayList<Complaint> complaints = new ArrayList<>();
        File file = new File(getFilePath(COMPLAINTS_FILE));

        if (!file.exists()) {
            LOGGER.info("Complaints file does not exist. Creating a new list.");
            return complaints;
        }

        try (Scanner scanner = new Scanner(file)) {
            // Skip header (first three lines)
            for (int i = 0; i < 3 && scanner.hasNextLine(); i++) {
                scanner.nextLine();
            }

            int lineNumber = 3;
            int maxId = 0;

            // Read each data row
            while (scanner.hasNextLine()) {
                lineNumber++;
                String line = scanner.nextLine();

                // Skip separator lines and empty lines
                if (line.trim().isEmpty() || line.startsWith(LINE_SEPARATOR)) {
                    continue;
                }

                try {
                    // Split by the column separator
                    String[] parts = line.split("\\" + COLUMN_SEPARATOR);
                    if (parts.length < 5) { // We expect at least 5 parts (including empty ones at start/end)
                        LOGGER.warning("Skipping malformed complaint line " + lineNumber + ": " + line);
                        continue;
                    }

                    // Extract and trim each field
                    String idStr = parts[1].trim();
                    String type = parts[2].trim();
                    String reporter = parts[3].trim();
                    String description = parts[4].trim();

                    // Parse the data
                    int id = Integer.parseInt(idStr);
                    maxId = Math.max(maxId, id);

                    // Restore newlines in description
                    description = description.replace("[NL]", "\n");

                    Complaint complaint = new Complaint(id, type, reporter, description);
                    complaints.add(complaint);
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Error parsing complaint line " + lineNumber + ": " + line, e);
                }
            }

            // Update the Complaint counter to the highest ID + 1
            if (maxId > 0) {
                Complaint.setCounter(maxId + 1);
            }

            LOGGER.info("Successfully loaded " + complaints.size() + " complaints");
            return complaints;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading complaints", e);

            // Try to recover from backup if main file failed
            return tryLoadComplaintsFromBackup();
        }
    }

    /**
     * Try to load complaints from backup file
     * @return List of complaints
     */
    private static ArrayList<Complaint> tryLoadComplaintsFromBackup() {
        File backupFile = new File(getFilePath(COMPLAINTS_FILE + BACKUP_EXTENSION));
        if (backupFile.exists()) {
            LOGGER.info("Attempting to load from backup file");
            try {
                // For simplicity, let's assume the backup file is in the old CSV format
                return loadComplaintsFromCSV(backupFile);
            } catch (Exception backupEx) {
                LOGGER.log(Level.SEVERE, "Failed to recover from backup", backupEx);
            }
        }
        return new ArrayList<>();
    }

    /**
     * Load complaints from CSV format (for backward compatibility)
     * @param file The file to read from
     * @return List of complaints
     */
    private static ArrayList<Complaint> loadComplaintsFromCSV(File file) throws IOException {
        ArrayList<Complaint> complaints = new ArrayList<>();

        try (Scanner scanner = new Scanner(file)) {
            // Skip header
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                try {
                    // Handle quoted descriptions with commas
                    List<String> parts = new ArrayList<>();
                    StringBuilder sb = new StringBuilder();
                    boolean inQuotes = false;

                    for (char c : line.toCharArray()) {
                        if (c == ',' && !inQuotes) {
                            parts.add(sb.toString());
                            sb = new StringBuilder();
                        } else if (c == '"') {
                            inQuotes = !inQuotes;
                        } else {
                            sb.append(c);
                        }
                    }
                    parts.add(sb.toString()); // Add the last part

                    if (parts.size() < 4) continue;

                    int id = Integer.parseInt(parts.get(0));
                    String type = parts.get(1);
                    String reporter = parts.get(2);

                    // Unescape newlines
                    String description = parts.get(3).replace("\\n", "\n");

                    complaints.add(new Complaint(id, type, reporter, description));
                } catch (Exception e) {
                    // Skip problematic lines in backup
                    LOGGER.log(Level.WARNING, "Error parsing complaint from CSV", e);
                }
            }
        }

        return complaints;
    }

    /**
     * Exports data to a specified file in CSV format
     * @param data List of objects to export
     * @param filename Name of the file to export to
     * @param headers CSV headers
     * @param formatter Function to format each object into a CSV row
     * @return true if successful, false otherwise
     */
    public static boolean exportToCSV(List<?> data, String filename, String[] headers, DataFormatter formatter) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(getFilePath(filename)))) {
            // Write headers
            writer.println(String.join(",", headers));

            // Write data rows
            for (Object item : data) {
                writer.println(formatter.format(item));
            }

            LOGGER.info("Successfully exported data to " + filename);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error exporting data to " + filename, e);
            return false;
        }
    }

    /**
     * Functional interface for formatting data objects to CSV rows
     */
    @FunctionalInterface
    public interface DataFormatter {
        String format(Object data);
    }

    /**
     * Imports data from a CSV file using a provided parser
     * @param filename Name of the file to import from
     * @param parser Function to parse each CSV row into an object
     * @return List of imported objects
     */
    public static <T> List<T> importFromCSV(String filename, DataParser<T> parser) {
        List<T> result = new ArrayList<>();
        File file = new File(getFilePath(filename));

        if (!file.exists()) {
            LOGGER.warning("Import file does not exist: " + filename);
            return result;
        }

        try (Scanner scanner = new Scanner(file)) {
            // Skip header
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }

            int lineNumber = 1;
            while (scanner.hasNextLine()) {
                lineNumber++;
                String line = scanner.nextLine();
                try {
                    T item = parser.parse(line);
                    if (item != null) {
                        result.add(item);
                    }
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Error parsing line " + lineNumber + " in " + filename, e);
                }
            }

            LOGGER.info("Successfully imported " + result.size() + " items from " + filename);
            return result;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error importing data from " + filename, e);
            return result;
        }
    }

    /**
     * Functional interface for parsing CSV rows to data objects
     */
    @FunctionalInterface
    public interface DataParser<T> {
        T parse(String line) throws Exception;
    }

    /**
     * Performs a full system backup of all data files
     * @param backupDir Directory to store the backup
     * @return true if successful, false if any file failed to backup
     */
    public static boolean performSystemBackup(String backupDir) {
        File directory = new File(backupDir);
        if (!directory.exists() && !directory.mkdir()) {
            LOGGER.severe("Failed to create backup directory: " + backupDir);
            return false;
        }

        // Get timestamp for backup files
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        boolean success = true;

        // Backup fare media
        success &= backupFile(FARE_MEDIA_FILE, backupDir, "fareMedia_" + timestamp + ".bak");

        // Backup users
        success &= backupFile(USERS_FILE, backupDir, "users_" + timestamp + ".bak");

        // Backup complaints
        success &= backupFile(COMPLAINTS_FILE, backupDir, "complaints_" + timestamp + ".bak");

        if (success) {
            LOGGER.info("System backup completed successfully at " + timestamp);
        } else {
            LOGGER.warning("System backup completed with errors at " + timestamp);
        }

        return success;
    }

    /**
     * Backup a single file
     * @param sourceFilename Source file name
     * @param destDir Destination directory
     * @param destFilename Destination file name
     * @return true if successful
     */
    private static boolean backupFile(String sourceFilename, String destDir, String destFilename) {
        File sourceFile = new File(getFilePath(sourceFilename));
        if (!sourceFile.exists()) {
            LOGGER.warning("Source file does not exist: " + sourceFilename);
            return false;
        }

        File destFile = new File(destDir + File.separator + destFilename);

        try (FileInputStream in = new FileInputStream(sourceFile);
             FileOutputStream out = new FileOutputStream(destFile)) {

            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }

            LOGGER.info("Successfully backed up " + sourceFilename + " to " + destFilename);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to backup " + sourceFilename, e);
            return false;
        }
    }

    /**
     * Restores the system from a backup set
     * @param backupDir Directory containing backup files
     * @param timestamp Timestamp of backup to restore
     * @return true if successful
     */
    public static boolean restoreSystemBackup(String backupDir, String timestamp) {
        boolean success = true;

        // Restore fare media
        success &= restoreFile(backupDir, "fareMedia_" + timestamp + ".bak", FARE_MEDIA_FILE);

        // Restore users
        success &= restoreFile(backupDir, "users_" + timestamp + ".bak", USERS_FILE);

        // Restore complaints
        success &= restoreFile(backupDir, "complaints_" + timestamp + ".bak", COMPLAINTS_FILE);

        if (success) {
            LOGGER.info("System successfully restored from backup " + timestamp);
        } else {
            LOGGER.warning("System restoration completed with errors from backup " + timestamp);
        }

        return success;
    }

    /**
     * Restore a single file
     * @param sourceDir Source directory
     * @param sourceFilename Source file name
     * @param destFilename Destination file name
     * @return true if successful
     */
    private static boolean restoreFile(String sourceDir, String sourceFilename, String destFilename) {
        File sourceFile = new File(sourceDir + File.separator + sourceFilename);
        if (!sourceFile.exists()) {
            LOGGER.warning("Backup file does not exist: " + sourceFilename);
            return false;
        }

        File destFile = new File(getFilePath(destFilename));

        // Create backup of current file before overwriting
        if (destFile.exists()) {
            createBackup(destFilename);
        }

        try (FileInputStream in = new FileInputStream(sourceFile);
             FileOutputStream out = new FileOutputStream(destFile)) {

            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }

            LOGGER.info("Successfully restored " + destFilename + " from " + sourceFilename);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to restore " + destFilename, e);
            return false;
        }
    }

    /**
     * Lists available backups with timestamps
     * @param backupDir Directory containing backups
     * @return Map of timestamp to list of backup files
     */
    public static Map<String, List<String>> listAvailableBackups(String backupDir) {
        Map<String, List<String>> backups = new HashMap<>();
        File directory = new File(backupDir);

        if (!directory.exists() || !directory.isDirectory()) {
            LOGGER.warning("Backup directory does not exist: " + backupDir);
            return backups;
        }

        File[] files = directory.listFiles();
        if (files == null) {
            LOGGER.warning("Failed to list files in backup directory: " + backupDir);
            return backups;
        }

        for (File file : files) {
            String filename = file.getName();
            // Extract timestamp from filename (fareMedia_20240501_120000.bak)
            int underscoreIndex = filename.indexOf('_');
            if (underscoreIndex <= 0) continue;

            int secondUnderscoreIndex = filename.indexOf('_', underscoreIndex + 1);
            if (secondUnderscoreIndex <= 0) continue;

            int dotIndex = filename.lastIndexOf('.');
            if (dotIndex <= secondUnderscoreIndex) continue;

            String timestamp = filename.substring(secondUnderscoreIndex + 1, dotIndex);
            String prefix = filename.substring(0, underscoreIndex);

            backups.computeIfAbsent(timestamp, k -> new ArrayList<>()).add(prefix);
        }

        return backups;
    }

    /**
     * Validates the integrity of data files
     * @return Map of filename to validation status
     */
    public static Map<String, Boolean> validateDataIntegrity() {
        Map<String, Boolean> status = new HashMap<>();

        // Validate fare media file
        status.put(FARE_MEDIA_FILE, validateFile(FARE_MEDIA_FILE));

        // Validate users file
        status.put(USERS_FILE, validateFile(USERS_FILE));

        // Validate complaints file
        status.put(COMPLAINTS_FILE, validateFile(COMPLAINTS_FILE));

        return status;
    }

    /**
     * Validates a single file's integrity
     * @param filename File to validate
     * @return true if valid
     */
    private static boolean validateFile(String filename) {
        File file = new File(getFilePath(filename));

        if (!file.exists()) {
            LOGGER.warning("File does not exist: " + filename);
            return false;
        }

        try (Scanner scanner = new Scanner(file)) {
            if (!scanner.hasNextLine()) {
                LOGGER.warning("File is empty: " + filename);
                return false;
            }

            // Check for header separator line
            String firstLine = scanner.nextLine();
            if (!firstLine.startsWith(LINE_SEPARATOR)) {
                LOGGER.warning("File does not have proper header: " + filename);
                return false;
            }

            return true;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error validating file: " + filename, e);
            return false;
        }
    }
}