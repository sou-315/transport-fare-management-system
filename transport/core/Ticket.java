package transport.core;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a single-use ticket in the ESI-RUN system.
 */
public class Ticket extends FareMedium implements Serializable {
    private static final long serialVersionUID = 1L;
    private LocalDate validDate;

    /**
     * Creates a new ticket with default values.
     * Valid only on the date of purchase.
     */
    public Ticket() {
        super(50);
        this.validDate = LocalDate.now();
    }

    /**
     * Creates a ticket with specific values (used when loading from file).
     *
     * @param id The ticket ID
     * @param price The ticket price
     * @param purchaseDate The purchase date
     * @param validDate The date the ticket is valid
     */
    public Ticket(int id, double price, LocalDateTime purchaseDate, LocalDate validDate) {
        super(id, price, purchaseDate);
        this.validDate = validDate;
    }

    /**
     * Checks if the ticket is valid.
     * A ticket is valid only on its issue date.
     *
     * @return true if valid, false otherwise
     */
    @Override
    public boolean isValid() {
        return LocalDate.now().isEqual(validDate);
    }

    /**
     * Gets the ticket type.
     * @return The ticket type as a string
     */
    @Override
    public String getType() {
        return "Ticket";
    }

    /**
     * Gets the date the ticket is valid.
     * @return The valid date
     */
    public LocalDate getDate() {
        return validDate;
    }
}