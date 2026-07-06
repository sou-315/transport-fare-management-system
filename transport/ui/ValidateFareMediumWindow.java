/**
 * This package contains UI components for the transport system.
 */
package transport.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import transport.core.FareMedium;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Window for validating fare media (tickets, cards) in the transport system.
 * This class provides an enhanced UI with modern styling and smooth animations
 * to check the validity status of fare media and display detailed validation results.
 *

 * @version 2.0
 */
public class ValidateFareMediumWindow {
    /**
     * Date and time formatter for consistent datetime display throughout the window.
     */
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Define an elegant dark blue color scheme - matching AddFareMediumWindow
    private static final String PRIMARY_DARK = "#001933";   // Darkest blue for depth
    private static final String PRIMARY_COLOR = "#003366";  // Main navy blue
    private static final String PRIMARY_LIGHT = "#004C99";  // Lighter blue for hover effects
    private static final String PRIMARY_ACCENT = "#0066CC"; // Bright blue accent for highlights
    private static final String SECONDARY_COLOR = "#006633"; // Deep green for success elements
    private static final String ACCENT_COLOR = "#FF9900";   // Golden orange for attention elements
    private static final String LIGHT_BG = "#F0F5FA";       // Light blue-tinted background
    private static final String DARK_TEXT = "#0A1929";      // Very dark blue text for readability
    private static final String LIGHT_TEXT = "#FFFFFF";     // White text for dark backgrounds
    private static final String SECTION_BG = "#FFFFFF";     // Pure white for section backgrounds

    /**
     * Displays the fare medium validation window with enhanced styling and animations.
     * Creates and configures the window with all necessary UI components for
     * validating fare media and displaying results.
     */
    public static void display() {
        // Create and configure the main window
        Stage window = new Stage();
        window.setTitle("Transit Solutions - Fare Validation");

        /* ---------- Main Container Setup ---------- */
        // Create main container with vertical layout and spacing between elements
        VBox mainContainer = new VBox(20);
        mainContainer.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        mainContainer.setPadding(new Insets(25));

        /* ---------- Header Section ---------- */
        // Create fancy header with gradient background
        StackPane headerPane = new StackPane();
        headerPane.setMinHeight(120);

        // Create gradient background for header
        Rectangle headerBg = new Rectangle(0, 0, 500, 120);
        LinearGradient gradient = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(PRIMARY_DARK)),
                new Stop(0.7, Color.web(PRIMARY_COLOR)),
                new Stop(1, Color.web(PRIMARY_LIGHT))
        );
        headerBg.setFill(gradient);
        headerBg.setArcWidth(15);
        headerBg.setArcHeight(15);

        // Add drop shadow effect to header
        DropShadow headerShadow = new DropShadow();
        headerShadow.setColor(Color.web(PRIMARY_DARK));
        headerShadow.setOffsetY(3);
        headerShadow.setRadius(5);
        headerBg.setEffect(headerShadow);

        // Create and style the main header text
        Label headerLabel = new Label("Transportation System");
        headerLabel.setFont(Font.font("Montserrat", FontWeight.BOLD, 26));
        headerLabel.setStyle("-fx-text-fill: " + LIGHT_TEXT + ";");

        // Create and style the subheader text
        Label subheaderLabel = new Label("Fare Medium Validation");
        subheaderLabel.setFont(Font.font("Montserrat", FontWeight.NORMAL, 16));
        subheaderLabel.setStyle("-fx-text-fill: " + LIGHT_TEXT + ";");

        // Add a subtle glow effect to header text
        Glow glow = new Glow(0.3);
        headerLabel.setEffect(glow);

        // Combine header elements into a container
        VBox headerTextBox = new VBox(5, headerLabel, subheaderLabel);
        headerTextBox.setAlignment(Pos.CENTER);

        // Add all elements to header pane
        headerPane.getChildren().addAll(headerBg, headerTextBox);

        /* ---------- Validation Input Section ---------- */
        // Create enhanced section card for validation input
        VBox inputSection = createEnhancedSectionCard("Fare Medium Validation");

        // Create grid layout for input fields
        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(15);
        inputGrid.setVgap(15);
        inputGrid.setPadding(new Insets(20, 15, 20, 15));

        // Create enhanced input field for ID
        Label idLabel = createEnhancedLabel("Fare Medium ID:");
        TextField idField = createEnhancedTextField("Enter fare medium ID");

        // Add components to grid
        inputGrid.add(idLabel, 0, 0);
        inputGrid.add(idField, 1, 0);

        // Create the enhanced check validity button
        Button checkBtn = new Button("Check Validity");
        checkBtn.setPrefWidth(200);
        checkBtn.setPrefHeight(40);
        checkBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, " + PRIMARY_COLOR + ", " + PRIMARY_ACCENT + ");" +
                        "-fx-text-fill: " + LIGHT_TEXT + ";" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 20;"
        );

        // Add drop shadow for 3D effect
        DropShadow buttonShadow = new DropShadow();
        buttonShadow.setColor(Color.web(PRIMARY_DARK));
        buttonShadow.setOffsetY(3);
        buttonShadow.setRadius(5);
        checkBtn.setEffect(buttonShadow);

        // Add hover effects to the button
        checkBtn.setOnMouseEntered(e -> {
            checkBtn.setStyle(
                    "-fx-background-color: linear-gradient(to right, " + PRIMARY_LIGHT + ", " + PRIMARY_ACCENT + ");" +
                            "-fx-text-fill: " + LIGHT_TEXT + ";" +
                            "-fx-font-size: 15px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;" +
                            "-fx-background-radius: 20;"
            );
            buttonShadow.setRadius(8);
            checkBtn.setEffect(buttonShadow);
        });

        checkBtn.setOnMouseExited(e -> {
            checkBtn.setStyle(
                    "-fx-background-color: linear-gradient(to right, " + PRIMARY_COLOR + ", " + PRIMARY_ACCENT + ");" +
                            "-fx-text-fill: " + LIGHT_TEXT + ";" +
                            "-fx-font-size: 15px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;" +
                            "-fx-background-radius: 20;"
            );
            buttonShadow.setRadius(5);
            checkBtn.setEffect(buttonShadow);
        });

        checkBtn.setOnMousePressed(e -> {
            buttonShadow.setRadius(3);
            buttonShadow.setOffsetY(1);
            checkBtn.setEffect(buttonShadow);
        });

        checkBtn.setOnMouseReleased(e -> {
            buttonShadow.setRadius(5);
            buttonShadow.setOffsetY(3);
            checkBtn.setEffect(buttonShadow);
        });

        // Container for centering the button
        HBox buttonBox = new HBox(checkBtn);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        // Add grid and button to input section
        inputSection.getChildren().addAll(inputGrid, buttonBox);

        /* ---------- Results Section ---------- */
        // Create enhanced section card for results
        VBox resultsSection = createEnhancedSectionCard("Validation Result");

        // Initial instruction message
        Label statusLabel = new Label("Enter a fare medium ID and click 'Check Validity' to begin validation.");
        statusLabel.setWrapText(true);
        statusLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        statusLabel.setStyle("-fx-text-fill: " + DARK_TEXT + "; -fx-text-alignment: center;");
        statusLabel.setAlignment(Pos.CENTER);

        // Create the results container for displaying validation status
        VBox resultsContainer = new VBox(15);
        resultsContainer.setPadding(new Insets(15));
        resultsContainer.setVisible(false); // Initially hidden

        // Add status label and results container to results section
        resultsSection.getChildren().addAll(statusLabel, resultsContainer);

        /* ---------- Event Handlers ---------- */
        // Set up the button click event handler
        checkBtn.setOnAction(e -> {
            try {
                // Parse the ID from the input field
                int id = Integer.parseInt(idField.getText().trim());

                // Search for a fare medium with the given ID
                Optional<FareMedium> optionalMedium = ListFareMediumWindow.fareMedia.stream()
                        .filter(m -> m.getId() == id)
                        .findFirst();

                if (optionalMedium.isPresent()) {
                    // Fare medium found, get validation status
                    FareMedium medium = optionalMedium.get();
                    boolean isValid = medium.isValid();
                    boolean isExpired = isExpired(medium);
                    boolean isAccepted = isAccepted(medium);

                    // Update status message with success styling
                    statusLabel.setText("✓ Fare medium found - Validation completed");
                    statusLabel.setStyle("-fx-text-fill: " + SECONDARY_COLOR + "; -fx-font-weight: bold;");

                    // Clear previous results
                    resultsContainer.getChildren().clear();

                    // Create the enhanced summary section
                    createEnhancedValidationSummary(resultsContainer, medium, isValid, isExpired, isAccepted);

                    // Create detailed information section
                    createEnhancedDetailedInfo(resultsContainer, medium);

                    // Show results with animation
                    resultsContainer.setVisible(true);

                    // Add fade-in animation for results
                    FadeTransition fadeIn = new FadeTransition(Duration.millis(600), resultsContainer);
                    fadeIn.setFromValue(0);
                    fadeIn.setToValue(1);

                    // Add scale animation for impact
                    ScaleTransition scaleIn = new ScaleTransition(Duration.millis(400), resultsContainer);
                    scaleIn.setFromX(0.9);
                    scaleIn.setFromY(0.9);
                    scaleIn.setToX(1.0);
                    scaleIn.setToY(1.0);

                    // Play animations
                    fadeIn.play();
                    scaleIn.play();

                } else {
                    // No fare medium found with the given ID
                    statusLabel.setText("⚠ No fare medium with ID " + id + " was found in the system.");
                    statusLabel.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold;");
                    resultsContainer.setVisible(false);

                    // Add shake animation for error feedback
                    TranslateTransition shake = new TranslateTransition(Duration.millis(50), statusLabel);
                    shake.setFromX(0);
                    shake.setByX(10);
                    shake.setCycleCount(6);
                    shake.setAutoReverse(true);
                    shake.play();
                }
            } catch (NumberFormatException ex) {
                // Invalid input - not a number
                statusLabel.setText("⚠ Please enter a valid numeric ID.");
                statusLabel.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold;");
                resultsContainer.setVisible(false);

                // Add shake animation for error feedback
                TranslateTransition shake = new TranslateTransition(Duration.millis(50), idField);
                shake.setFromX(0);
                shake.setByX(10);
                shake.setCycleCount(6);
                shake.setAutoReverse(true);
                shake.play();
            }
        });

        /* ---------- Assemble the UI ---------- */
        // Add all sections to the main container
        mainContainer.getChildren().addAll(
                headerPane,
                inputSection,
                resultsSection
        );

        // Create scrollable container for the form
        ScrollPane scrollPane = new ScrollPane(mainContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: " + LIGHT_BG + "; -fx-background-color: " + LIGHT_BG + ";");

        // Create and display the scene
        Scene scene = new Scene(scrollPane, 650, 800);
        window.setScene(scene);
        window.show();

        // Add fade-in animation for the entire form
        FadeTransition formFadeIn = new FadeTransition(Duration.millis(800), mainContainer);
        formFadeIn.setFromValue(0.3);
        formFadeIn.setToValue(1.0);
        formFadeIn.play();
    }

    /**
     * Creates an enhanced validation summary section with modern styling and animations.
     */
    private static void createEnhancedValidationSummary(VBox container, FareMedium medium,
                                                        boolean isValid, boolean isExpired, boolean isAccepted) {
        // Create main summary container
        HBox summaryBox = new HBox(20);
        summaryBox.setAlignment(Pos.CENTER_LEFT);
        summaryBox.setPadding(new Insets(20));

        // Set background color and styling based on validity
        String backgroundColor, borderColor, textColor;
        if (isExpired || !isValid || !isAccepted) {
            backgroundColor = "linear-gradient(to right, #FFEBEE, #FFCDD2)";
            borderColor = "#D32F2F";
            textColor = "#C62828";
        } else {
            backgroundColor = "linear-gradient(to right, #E8F5E9, #C8E6C9)";
            borderColor = SECONDARY_COLOR;
            textColor = SECONDARY_COLOR;
        }

        summaryBox.setStyle(
                "-fx-background-color: " + backgroundColor + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: " + borderColor + ";" +
                        "-fx-border-width: 2px;"
        );

        // Add drop shadow effect
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web(borderColor));
        shadow.setRadius(5);
        shadow.setOffsetY(2);
        summaryBox.setEffect(shadow);

        // Create status columns
        VBox statusColumn1 = new VBox(8);
        statusColumn1.setAlignment(Pos.CENTER_LEFT);

        Label typeLabel = new Label("Type: " + medium.getType());
        typeLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        typeLabel.setStyle("-fx-text-fill: " + PRIMARY_COLOR + ";");

        Label idLabel = new Label("ID: " + medium.getId());
        idLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
        idLabel.setStyle("-fx-text-fill: " + DARK_TEXT + ";");

        Label priceLabel = new Label("Price: " + String.format("%.2f DA", medium.getPrice()));
        priceLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        priceLabel.setStyle("-fx-text-fill: " + PRIMARY_COLOR + ";");

        statusColumn1.getChildren().addAll(typeLabel, idLabel, priceLabel);

        VBox statusColumn2 = new VBox(8);
        statusColumn2.setAlignment(Pos.CENTER_LEFT);

        Label validLabel = new Label("Valid: " + (isValid ? "YES" : "NO"));
        validLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        validLabel.setStyle(isValid ? "-fx-text-fill: " + SECONDARY_COLOR + ";" : "-fx-text-fill: #D32F2F;");

        Label expiredLabel = new Label("Expired: " + (isExpired ? "YES" : "NO"));
        expiredLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        expiredLabel.setStyle(isExpired ? "-fx-text-fill: #D32F2F;" : "-fx-text-fill: " + SECONDARY_COLOR + ";");

        Label purchaseLabel = new Label("Purchased: " + medium.getPurchaseDate().format(dateFormatter));
        purchaseLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        purchaseLabel.setStyle("-fx-text-fill: " + DARK_TEXT + ";");

        statusColumn2.getChildren().addAll(validLabel, expiredLabel, purchaseLabel);

        VBox statusColumn3 = new VBox(8);
        statusColumn3.setAlignment(Pos.CENTER);

        Label decisionLabel = new Label("System Decision:");
        decisionLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        decisionLabel.setStyle("-fx-text-fill: " + DARK_TEXT + ";");

        Label decisionValue = new Label(isAccepted ? "ACCEPTED" : "REJECTED");
        decisionValue.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        decisionValue.setStyle("-fx-text-fill: " + textColor + ";");

        // Add icon-like styling to decision
        String icon = isAccepted ? "✓" : "✗";
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        iconLabel.setStyle("-fx-text-fill: " + textColor + ";");

        statusColumn3.getChildren().addAll(decisionLabel, decisionValue, iconLabel);

        summaryBox.getChildren().addAll(statusColumn1, statusColumn2, statusColumn3);
        container.getChildren().add(summaryBox);
    }

    /**
     * Creates an enhanced detailed information section with modern styling.
     */
    private static void createEnhancedDetailedInfo(VBox container, FareMedium medium) {
        // Create detailed information container
        VBox detailsBox = new VBox(12);
        detailsBox.setPadding(new Insets(20));
        detailsBox.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " + SECTION_BG + ", #F8FBFF);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #D0E1F9;" +
                        "-fx-border-width: 1px;"
        );

        // Add subtle shadow
        DropShadow detailsShadow = new DropShadow();
        detailsShadow.setColor(Color.web(PRIMARY_LIGHT, 0.1));
        detailsShadow.setRadius(3);
        detailsShadow.setOffsetY(2);
        detailsBox.setEffect(detailsShadow);

        Label detailsTitle = new Label("Detailed Information");
        detailsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        detailsTitle.setStyle(
                "-fx-text-fill: " + PRIMARY_COLOR + ";" +
                        "-fx-padding: 0 0 0 12px;" +
                        "-fx-border-color: transparent transparent transparent " + PRIMARY_COLOR + ";" +
                        "-fx-border-width: 0 0 0 4px;"
        );

        // Create separator
        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: " + PRIMARY_LIGHT + ";");
        separator.setOpacity(0.3);

        // Create a grid for details
        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(25);
        detailsGrid.setVgap(12);
        detailsGrid.setPadding(new Insets(15, 0, 0, 0));

        // Add details to grid
        int row = 0;
        detailsGrid.add(createDetailLabel("Full Type:"), 0, row);
        detailsGrid.add(createDetailValue(medium.getType()), 1, row++);

        detailsGrid.add(createDetailLabel("Unique ID:"), 0, row);
        detailsGrid.add(createDetailValue(String.valueOf(medium.getId())), 1, row++);

        detailsGrid.add(createDetailLabel("Purchase Date:"), 0, row);
        detailsGrid.add(createDetailValue(medium.getPurchaseDate().format(dateFormatter)), 1, row++);

        detailsGrid.add(createDetailLabel("Valid Until:"), 0, row);
        detailsGrid.add(createDetailValue(getExpirationDate(medium).format(dateFormatter)), 1, row++);

        detailsGrid.add(createDetailLabel("Validity Period:"), 0, row);
        String validityPeriod = medium.getType().toLowerCase().contains("ticket") ? "Today Only" : "30 Days";
        detailsGrid.add(createDetailValue(validityPeriod), 1, row++);

        detailsGrid.add(createDetailLabel("Current Status:"), 0, row);
        String status = medium.isValid() && !isExpired(medium) ? "Active" : "Inactive";
        Label statusValue = createDetailValue(status);
        if (status.equals("Active")) {
            statusValue.setStyle("-fx-text-fill: " + SECONDARY_COLOR + "; -fx-font-weight: bold;");
        } else {
            statusValue.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold;");
        }
        detailsGrid.add(statusValue, 1, row++);

        detailsBox.getChildren().addAll(detailsTitle, separator, detailsGrid);
        container.getChildren().add(detailsBox);
    }

    /**
     * Creates an enhanced section card with a title and subtle gradient.
     */
    private static VBox createEnhancedSectionCard(String title) {
        // Create and style the section title
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setStyle(
                "-fx-text-fill: " + PRIMARY_COLOR + ";" +
                        "-fx-padding: 0 0 0 12px;" +
                        "-fx-border-color: transparent transparent transparent " + PRIMARY_COLOR + ";" +
                        "-fx-border-width: 0 0 0 4px;"
        );

        // Create horizontal separator
        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: " + PRIMARY_LIGHT + ";");
        separator.setOpacity(0.3);
        separator.setPadding(new Insets(5, 0, 5, 0));

        // Create the container
        VBox sectionCard = new VBox(10);
        sectionCard.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " + SECTION_BG + ", #F8FBFF);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #D0E1F9;" +
                        "-fx-border-width: 1px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 40, 100, 0.08), 8, 0, 0, 2);"
        );
        sectionCard.setPadding(new Insets(15, 15, 20, 15));

        // Add title and separator
        VBox headerBox = new VBox(5, titleLabel, separator);
        sectionCard.getChildren().add(headerBox);

        return sectionCard;
    }

    /**
     * Creates an enhanced label with custom styling.
     */
    private static Label createEnhancedLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-weight: bold; " +
                        "-fx-font-size: 13px; " +
                        "-fx-text-fill: " + PRIMARY_COLOR + ";"
        );
        return label;
    }

    /**
     * Creates an enhanced text field with modern styling and focus effects.
     */
    private static TextField createEnhancedTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(
                "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;" +
                        "-fx-border-color: #D0E1F9;" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 10 12 10 12;" +
                        "-fx-font-size: 13px;"
        );
        field.setPrefHeight(38);
        field.setPrefWidth(250);

        // Add focus effects
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle(
                        "-fx-background-radius: 5;" +
                                "-fx-border-radius: 5;" +
                                "-fx-border-color: " + PRIMARY_ACCENT + ";" +
                                "-fx-border-width: 1.5px;" +
                                "-fx-padding: 10 12 10 12;" +
                                "-fx-font-size: 13px;" +
                                "-fx-effect: dropshadow(gaussian, " + PRIMARY_LIGHT + "33, 4, 0, 0, 0);"
                );
            } else {
                field.setStyle(
                        "-fx-background-radius: 5;" +
                                "-fx-border-radius: 5;" +
                                "-fx-border-color: #D0E1F9;" +
                                "-fx-border-width: 1px;" +
                                "-fx-padding: 10 12 10 12;" +
                                "-fx-font-size: 13px;"
                );
            }
        });
        return field;
    }

    /**
     * Creates a styled label for detail keys.
     */
    private static Label createDetailLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        label.setStyle("-fx-text-fill: " + PRIMARY_COLOR + ";");
        return label;
    }

    /**
     * Creates a styled label for detail values.
     */
    private static Label createDetailValue(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        label.setStyle("-fx-text-fill: " + DARK_TEXT + ";");
        return label;
    }

    /**
     * Determines if a fare medium is expired based on its type and purchase date.
     */
    private static boolean isExpired(FareMedium medium) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expirationDate = getExpirationDate(medium);

        String type = medium.getType().toLowerCase();

        if (type.contains("ticket")) {
            return now.isAfter(expirationDate) ||
                    !now.toLocalDate().equals(medium.getPurchaseDate().toLocalDate());
        }

        return now.isAfter(expirationDate);
    }

    /**
     * Calculates the expiration date/time for a fare medium based on its type.
     */
    private static LocalDateTime getExpirationDate(FareMedium medium) {
        String type = medium.getType().toLowerCase();
        LocalDateTime purchaseDate = medium.getPurchaseDate();

        if (type.contains("ticket")) {
            return purchaseDate.toLocalDate().atTime(23, 59, 59);
        } else if (type.contains("card") || type.contains("navigation")) {
            return purchaseDate.plusDays(30);
        } else {
            return purchaseDate.toLocalDate().atTime(23, 59, 59);
        }
    }

    /**
     * Determines if a fare medium should be accepted by the transport system.
     */
    private static boolean isAccepted(FareMedium medium) {
        String type = medium.getType().toLowerCase();
        boolean isValid = medium.isValid();
        boolean notExpired = !isExpired(medium);

        if (type.contains("ticket")) {
            return isValid && notExpired;
        } else if (type.contains("card") || type.contains("navigation")) {
            return isValid && notExpired;
        }

        return false;
    }
}