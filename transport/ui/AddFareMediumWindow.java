package transport.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.effect.Glow;
import javafx.scene.effect.Reflection;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;
import transport.core.*;

import java.util.ArrayList;

/**
 * AddFareMediumWindow class provides a sleek, modern graphical user interface for adding new fare media
 * such as tickets or navigation cards for transportation users. The enhanced UI uses an elegant
 * blue color palette and smooth transitions for a more engaging user experience.
 */
public class AddFareMediumWindow {
    // Reference to the shared list of fare media from the ListFareMediumWindow
    private static ArrayList<FareMedium> fareMedia = ListFareMediumWindow.fareMedia;

    // Static counter for auto-incrementing employee IDs
    private static int nextEmployeeId = 1000;

    // Define an elegant dark blue color scheme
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
     * Displays the Add Fare Medium window with an enhanced, creative UI design.
     * This method creates and configures the entire UI using a sophisticated color palette
     * based on shades of blue (#003366) and introduces subtle animations.
     */
    public static void display() {
        // Create a new window
        Stage window = new Stage();
        window.setTitle("Transit Solutions - Add Fare Medium");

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
        Label subheaderLabel = new Label("Purchase Digital Fare Medium");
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

        /* ---------- User Information Section ---------- */
        // Create a card-like container for user information with enhanced styling
        VBox userInfoSection = createEnhancedSectionCard("User Information");

        // Create grid layout for form fields with appropriate spacing
        GridPane userInfoGrid = new GridPane();
        userInfoGrid.setHgap(15);
        userInfoGrid.setVgap(15);
        userInfoGrid.setPadding(new Insets(20, 15, 20, 15));

        // User Type Selection controls
        Label userTypeLabel = new Label("User Type:");
        userTypeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + PRIMARY_COLOR + ";");

        // Create radio buttons for user type selection with custom styling
        ToggleGroup userTypeGroup = new ToggleGroup();
        RadioButton passengerRadio = createEnhancedRadioButton("Passenger", userTypeGroup, true);
        RadioButton employeeRadio = createEnhancedRadioButton("Employee", userTypeGroup, false);

        // Container for radio buttons with horizontal layout
        HBox userTypeBox = new HBox(20, passengerRadio, employeeRadio);

        // Create text fields for user information with enhanced styling and placeholder text
        TextField nameField = createEnhancedTextField("Enter name");
        TextField surnameField = createEnhancedTextField("Enter surname");
        TextField ageField = createEnhancedTextField("Enter age");

        // Checkbox for disability status with custom styling
        CheckBox disabledBox = new CheckBox("Disabled person");
        disabledBox.setStyle(
                "-fx-font-size: 13px; " +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );

        // Add user fields to the grid layout with appropriate labels
        int row = 0;
        userInfoGrid.add(userTypeLabel, 0, row);
        userInfoGrid.add(userTypeBox, 1, row++);

        userInfoGrid.add(createEnhancedLabel("Name:"), 0, row);
        userInfoGrid.add(nameField, 1, row++);

        userInfoGrid.add(createEnhancedLabel("Surname:"), 0, row);
        userInfoGrid.add(surnameField, 1, row++);

        userInfoGrid.add(createEnhancedLabel("Age:"), 0, row);
        userInfoGrid.add(ageField, 1, row++);

        userInfoGrid.add(disabledBox, 1, row++);

        // Add the complete grid to the user information section
        userInfoSection.getChildren().add(userInfoGrid);

        /* ---------- Fare Medium Information Section ---------- */
        // Create a card-like container for fare medium details
        VBox fareMediumSection = createEnhancedSectionCard("Fare Medium Details");

        // Create grid layout for fare medium options
        GridPane fareMediumGrid = new GridPane();
        fareMediumGrid.setHgap(15);
        fareMediumGrid.setVgap(15);
        fareMediumGrid.setPadding(new Insets(20, 15, 20, 15));

        // Fare Medium Type selection dropdown
        Label fareTypeLabel = createEnhancedLabel("Fare Type:");
        ComboBox<String> fareTypeBox = createEnhancedComboBox();
        fareTypeBox.getItems().addAll("Ticket", "Navigation Card");
        fareTypeBox.setValue("Ticket"); // Default value

        // Payment Method selection dropdown
        Label paymentLabel = createEnhancedLabel("Payment Method:");
        ComboBox<String> paymentMethodBox = createEnhancedComboBox();
        paymentMethodBox.getItems().addAll("Cash", "Dahabia", "BaridiMob");
        paymentMethodBox.setValue("Cash"); // Default value

        // Add fields to the fare medium grid
        fareMediumGrid.add(fareTypeLabel, 0, 0);
        fareMediumGrid.add(fareTypeBox, 1, 0);
        fareMediumGrid.add(paymentLabel, 0, 1);
        fareMediumGrid.add(paymentMethodBox, 1, 1);

        // Add the grid to the fare medium section
        fareMediumSection.getChildren().add(fareMediumGrid);

        /* ---------- Submit Button ---------- */
        // Create and style the purchase button with enhanced styling
        Button submitBtn = new Button("Purchase");
        submitBtn.setPrefWidth(200);
        submitBtn.setPrefHeight(40);
        submitBtn.setStyle(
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
        submitBtn.setEffect(buttonShadow);

        // Add hover effects to the button for better user feedback
        submitBtn.setOnMouseEntered(e -> {
            submitBtn.setStyle(
                    "-fx-background-color: linear-gradient(to right, " + PRIMARY_LIGHT + ", " + PRIMARY_ACCENT + ");" +
                            "-fx-text-fill: " + LIGHT_TEXT + ";" +
                            "-fx-font-size: 15px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;" +
                            "-fx-background-radius: 20;"
            );
            buttonShadow.setRadius(8);
            submitBtn.setEffect(buttonShadow);
        });

        submitBtn.setOnMouseExited(e -> {
            submitBtn.setStyle(
                    "-fx-background-color: linear-gradient(to right, " + PRIMARY_COLOR + ", " + PRIMARY_ACCENT + ");" +
                            "-fx-text-fill: " + LIGHT_TEXT + ";" +
                            "-fx-font-size: 15px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;" +
                            "-fx-background-radius: 20;"
            );
            buttonShadow.setRadius(5);
            submitBtn.setEffect(buttonShadow);
        });

        submitBtn.setOnMousePressed(e -> {
            buttonShadow.setRadius(3);
            buttonShadow.setOffsetY(1);
            submitBtn.setEffect(buttonShadow);
        });

        submitBtn.setOnMouseReleased(e -> {
            buttonShadow.setRadius(5);
            buttonShadow.setOffsetY(3);
            submitBtn.setEffect(buttonShadow);
        });

        /* ---------- Result Display Section ---------- */
        // Create a card-like container for displaying operation results with enhanced styling
        VBox resultSection = new VBox(10);
        resultSection.setStyle(
                "-fx-background-color: " + SECTION_BG + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #E0E0E0;" +
                        "-fx-border-width: 1px;"
        );
        resultSection.setPadding(new Insets(15));

        // Create label for result messages
        Label resultLabel = new Label();
        resultLabel.setWrapText(true);
        resultLabel.setMaxWidth(Double.MAX_VALUE);
        resultLabel.setAlignment(Pos.CENTER);
        resultLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        resultSection.getChildren().add(resultLabel);
        resultSection.setVisible(false); // Hide initially until needed

        // Container for centering the submit button
        HBox submitBox = new HBox(submitBtn);
        submitBox.setAlignment(Pos.CENTER);
        submitBox.setPadding(new Insets(10, 0, 20, 0));

        /* ---------- Event Handlers ---------- */
        // Toggle appropriate fields based on user type selection
        employeeRadio.selectedProperty().addListener((obs, oldVal, newVal) -> {
            boolean isEmployee = newVal;
            // Enable employee fields and disable passenger fields when employee is selected
            ageField.setDisable(isEmployee);
            disabledBox.setDisable(isEmployee);
        });

        // Purchase button action handler
        submitBtn.setOnAction(e -> {
            try {
                // Validate required fields
                String name = nameField.getText().trim();
                String surname = surnameField.getText().trim();

                if (name.isEmpty() || surname.isEmpty()) {
                    throw new IllegalArgumentException("Name and surname are required");
                }

                User user;

                // Create appropriate user object based on selection
                if (employeeRadio.isSelected()) {
                    // Create Employee user with auto-generated ID
                    String empId = "EMP" + nextEmployeeId;
                    nextEmployeeId++; // Increment for next employee

                    user = new Employee(name, surname, empId, "Employee");
                } else {
                    // Create Passenger user
                    if (ageField.getText().trim().isEmpty()) {
                        throw new IllegalArgumentException("Age is required for passengers");
                    }

                    try {
                        // Parse and validate age input
                        int age = Integer.parseInt(ageField.getText().trim());
                        if (age <= 0 || age > 120) {
                            throw new IllegalArgumentException("Please enter a valid age (1-120)");
                        }
                        user = new Passenger(name, surname, age, disabledBox.isSelected());
                    } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException("Age must be a number");
                    }
                }

                // Add the created user to the system's user list
                MainMenu.users.add(user);

                // Create appropriate fare medium based on selection
                FareMedium medium;
                if (fareTypeBox.getValue().equals("Ticket")) {
                    medium = new Ticket();
                } else {
                    try {
                        medium = new NavigationCard(user);
                    } catch (IllegalArgumentException ex) {
                        throw new IllegalArgumentException("This user doesn't qualify for a Navigation Card: " + ex.getMessage());
                    }
                }

                // Add the created fare medium to the list
                fareMedia.add(medium);

                // Display success message with purchase details and animate appearance
                resultSection.setVisible(true);
                resultSection.setStyle(
                        "-fx-background-color: linear-gradient(to right, #E8F5E9, #C8E6C9);" +
                                "-fx-background-radius: 10;" +
                                "-fx-border-radius: 10;" +
                                "-fx-border-color: " + SECONDARY_COLOR + ";" +
                                "-fx-border-width: 1px;"
                );

                resultLabel.setText(String.format(
                        "✓ Purchase successful!\n\nFare Medium: %s\nID: %d\nPrice: %.2f DA\nPayment Method: %s",
                        medium.getType(),
                        medium.getId(),
                        medium.getPrice(),
                        paymentMethodBox.getValue()
                ));
                resultLabel.setStyle("-fx-text-fill: " + SECONDARY_COLOR + "; -fx-font-weight: bold;");

                // Add fade-in animation for result section
                FadeTransition fadeIn = new FadeTransition(Duration.millis(500), resultSection);
                fadeIn.setFromValue(0);
                fadeIn.setToValue(1);
                fadeIn.play();

                // Clear input fields for next purchase (only for tickets)
                if (fareTypeBox.getValue().equals("Ticket")) {
                    nameField.clear();
                    surnameField.clear();
                    ageField.clear();
                    disabledBox.setSelected(false);
                }

            } catch (Exception ex) {
                // Display error message if validation or creation fails
                resultSection.setVisible(true);
                resultSection.setStyle(
                        "-fx-background-color: linear-gradient(to right, #FFEBEE, #FFCDD2);" +
                                "-fx-background-radius: 10;" +
                                "-fx-border-radius: 10;" +
                                "-fx-border-color: #D32F2F;" +
                                "-fx-border-width: 1px;"
                );

                resultLabel.setText("⚠ Error: " + ex.getMessage());
                resultLabel.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold;");

                // Add shake animation for error feedback
                TranslateTransition shake = new TranslateTransition(Duration.millis(50), resultSection);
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
                userInfoSection,
                fareMediumSection,
                submitBox,
                resultSection
        );

        // Create scrollable container for the form
        ScrollPane scrollPane = new ScrollPane(mainContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: " + LIGHT_BG + "; -fx-background-color: " + LIGHT_BG + ";");

        // Remove the default border from ScrollPane
        scrollPane.getStyleClass().add("edge-to-edge");

        // Create and display the scene with enhanced styling
        Scene scene = new Scene(scrollPane, 550, 750);
        window.setScene(scene);
        window.show();

        // Add fade-in animation for the entire form
        FadeTransition formFadeIn = new FadeTransition(Duration.millis(800), mainContainer);
        formFadeIn.setFromValue(0.3);
        formFadeIn.setToValue(1.0);
        formFadeIn.play();
    }

    /**
     * Creates an enhanced card-like section with a title and subtle gradient for grouping related UI components.
     *
     * @param title The title text to display in the section header
     * @return A VBox container styled as a modern card with the given title
     */
    private static VBox createEnhancedSectionCard(String title) {
        // Create and style the section title with custom font and colors
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setStyle(
                "-fx-text-fill: " + PRIMARY_COLOR + ";" +
                        "-fx-padding: 0 0 0 12px;" +
                        "-fx-border-color: transparent transparent transparent " + PRIMARY_COLOR + ";" +
                        "-fx-border-width: 0 0 0 4px;"
        );

        // Create horizontal separator for visual division
        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: " + PRIMARY_LIGHT + ";");
        separator.setOpacity(0.3);
        separator.setPadding(new Insets(5, 0, 5, 0));

        // Create and style the container with enhanced card-like appearance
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

        // Add title and separator to the section
        VBox headerBox = new VBox(5, titleLabel, separator);
        sectionCard.getChildren().add(headerBox);

        return sectionCard;
    }

    /**
     * Creates an enhanced label with custom styling and colors.
     *
     * @param text The label text
     * @return A styled Label component with the blue color theme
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
     * Creates an enhanced text field with modern styling, placeholder text and focus effects.
     *
     * @param prompt The placeholder text to display
     * @return A styled TextField component with interactive effects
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

        // Add focus effects for better user feedback
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                // Highlight border and add inner glow when focused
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
                // Return to normal style when focus is lost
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
     * Creates an enhanced combo box (dropdown) with modern styling and effects.
     *
     * @return A styled ComboBox component with the blue color theme
     */
    private static ComboBox<String> createEnhancedComboBox() {
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.setStyle(
                "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;" +
                        "-fx-border-color: #D0E1F9;" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 4;" +
                        "-fx-font-size: 13px;"
        );
        comboBox.setPrefWidth(200);
        comboBox.setPrefHeight(38);

        // Add focus effects
        comboBox.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                comboBox.setStyle(
                        "-fx-background-radius: 5;" +
                                "-fx-border-radius: 5;" +
                                "-fx-border-color: " + PRIMARY_ACCENT + ";" +
                                "-fx-border-width: 1.5px;" +
                                "-fx-padding: 4;" +
                                "-fx-font-size: 13px;" +
                                "-fx-effect: dropshadow(gaussian, " + PRIMARY_LIGHT + "33, 4, 0, 0, 0);"
                );
            } else {
                comboBox.setStyle(
                        "-fx-background-radius: 5;" +
                                "-fx-border-radius: 5;" +
                                "-fx-border-color: #D0E1F9;" +
                                "-fx-border-width: 1px;" +
                                "-fx-padding: 4;" +
                                "-fx-font-size: 13px;"
                );
            }
        });

        return comboBox;
    }

    /**
     * Creates an enhanced radio button with custom styling for the blue theme.
     *
     * @param text The radio button text
     * @param group The toggle group this radio button belongs to
     * @param selected Whether this radio button should be selected by default
     * @return A styled RadioButton component
     */
    private static RadioButton createEnhancedRadioButton(String text, ToggleGroup group, boolean selected) {
        RadioButton radio = new RadioButton(text);
        radio.setToggleGroup(group);
        radio.setSelected(selected);
        radio.setStyle(
                "-fx-font-size: 13px; " +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );
        return radio;
    }
}