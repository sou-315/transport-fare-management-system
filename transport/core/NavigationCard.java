package transport.core;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a navigation card in the ESI-RUN system.
 * This is a personal card that offers discounts based on user profile.
 */
public class NavigationCard extends FareMedium implements Serializable {
    private static final long serialVersionUID = 1L;
    private LocalDateTime expiryDate;
    private String cardType;
    private User owner;

    /**
     * Creates a new navigation card for a user.
     * The price is calculated based on the user profile.
     *
     * @param user The card owner
     * @throws IllegalArgumentException if the user doesn't qualify for a card
     */
    public NavigationCard(User user) {
        super(5000);
        this.owner = user;

        if (user instanceof Passenger) {
            Passenger p = (Passenger) user;
            if (p.isDisabled()) {
                this.price *= 0.5;
                this.cardType = "Solidarity";
            } else if (p.getAge() < 25) {
                this.price *= 0.7;
                this.cardType = "Junior";
            } else if (p.getAge() > 65) {
                this.price *= 0.75;
                this.cardType = "Senior";
            } else {
                throw new IllegalArgumentException("No discount available for this passenger");
            }
        } else if (user instanceof Employee) {
            this.price *= 0.6;
            this.cardType = "Partner";
        } else {
            throw new IllegalArgumentException("Invalid user type");
        }
        this.expiryDate = purchaseDate.plusYears(1);
    }

    /**
     * Creates a navigation card with specific values (used when loading from file).
     *
     * @param id The card ID
     * @param price The card price
     * @param purchaseDate The purchase date
     * @param expiryDate The expiry date
     * @param cardType The card type/category
     * @param owner The card owner
     */
    public NavigationCard(int id, double price, LocalDateTime purchaseDate,
                          LocalDateTime expiryDate, String cardType, User owner) {
        super(id, price, purchaseDate);
        this.expiryDate = expiryDate;
        this.cardType = cardType;
        this.owner = owner;
    }

    /**
     * Checks if the card is valid.
     * A card is valid if the current date is before the expiry date.
     *
     * @return true if valid, false otherwise
     */
    @Override
    public boolean isValid() {
        return LocalDateTime.now().isBefore(expiryDate);
    }

    /**
     * Gets the card type.
     * @return The card type as a string
     */
    @Override
    public String getType() {
        return "NavigationCard - " + cardType;
    }

    /**
     * Gets the expiry date.
     * @return The expiry date
     */
    public LocalDateTime getExpiry() {
        return expiryDate;
    }

    /**
     * Gets the card owner.
     * @return The owner user object
     */
    public User getOwner() {
        return owner;
    }

    /**
     * Gets the card type/category.
     * @return The card type
     */
    public String getCardType() {
        return cardType;
    }
}