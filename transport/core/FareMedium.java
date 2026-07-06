package transport.core;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Base class for all fare media in the ESI-RUN system.
 */
public abstract class FareMedium implements Serializable {
    private static final long serialVersionUID = 1L;
    protected int id;
    protected LocalDateTime purchaseDate;
    protected double price;
    private static int counter = 1;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Creates a new fare medium with a specific price.
     * ID is generated automatically.
     *
     * @param price The price of the fare medium
     */
    public FareMedium(double price) {
        this.id = counter++;
        this.price = price;
        this.purchaseDate = LocalDateTime.now();
    }

    /**
     * Creates a fare medium with specific values (used when loading from file).
     *
     * @param id The fare medium ID
     * @param price The fare medium price
     * @param purchaseDate The purchase date
     */
    public FareMedium(int id, double price, LocalDateTime purchaseDate) {
        this.id = id;
        this.price = price;
        this.purchaseDate = purchaseDate;

        // Update counter if needed to avoid ID conflicts
        if (id >= counter) {
            counter = id + 1;
        }
    }

    /**
     * Gets the fare medium ID.
     * @return The ID
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the purchase date.
     * @return The purchase date
     */
    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    /**
     * Gets the formatted purchase date.
     * @return The formatted purchase date
     */
    public String getFormattedPurchaseDate() {
        return purchaseDate.format(FORMATTER);
    }

    /**
     * Gets the price.
     * @return The price
     */
    public double getPrice() {
        return price;
    }

    /**
     * Checks if the fare medium is valid.
     * @return true if valid, false otherwise
     */
    public abstract boolean isValid();

    /**
     * Gets the fare medium type.
     * @return The type as a string
     */
    public abstract String getType();

    /**
     * Sets the counter to a specific value.
     * Used when loading from file to ensure new IDs don't conflict.
     *
     * @param value The new counter value
     */
    public static void setCounter(int value) {
        counter = value;
    }
}