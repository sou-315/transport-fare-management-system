/**
 * This package contains UI components for the transport system.
 */
package transport.ui;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.effect.Reflection;
import javafx.scene.effect.Bloom;
import javafx.scene.effect.Glow;
import javafx.scene.image.ImageView;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import transport.core.FileManager;
import transport.core.FareMedium;
import transport.core.User;

import java.util.ArrayList;

/**
 * Main application window for the ESI-RUN Transport System.
 * This class creates and manages the main menu interface with access to all system features.
 * It includes modern UI elements, animations, and manages data loading/saving operations.
 *

 * @version 1.0
 */
public class MainMenu extends Application {

    /**
     * Collection of users registered in the system.
     * Accessible by other windows for authentication and user management.
     */
    public static ArrayList<User> users = new ArrayList<>();

    // Define an elegant dark blue color scheme matching AddFareMediumWindow style
    private static final String PRIMARY_DARK = "#001933";   // Darkest blue for depth
    private static final String PRIMARY_COLOR = "#003366";  // Main navy blue
    private static final String PRIMARY_LIGHT = "#004C99";  // Lighter blue for hover effects
    private static final String PRIMARY_ACCENT = "#0066CC"; // Bright blue accent for highlights

    // Updated colors based on the "View Statistics" button
    private static final String SAVE_DATA_COLOR = "#009688";  // Teal/turquoise color for Save Data button
    private static final String SAVE_DATA_LIGHT = "#00BFA5"; // Lighter teal for hover effect

    private static final String ACCENT_COLOR = "#FF9900";   // Golden orange for attention elements
    private static final String LIGHT_BG = "#F0F5FA";       // Light blue-tinted background
    private static final String DARK_TEXT = "#0A1929";      // Very dark blue text for readability
    private static final String LIGHT_TEXT = "#FFFFFF";     // White text for dark backgrounds
    private static final String SECTION_BG = "#FFFFFF";     // Pure white for section backgrounds

    // New color definitions for complaint buttons and exit button
    private static final String COMPLAINT_COLOR = "#007FFF";  // Azure blue for complaint buttons
    private static final String COMPLAINT_LIGHT = "#3399FF";  // Lighter azure blue for hover effects

    // Updated exit button colors to use the requested #D21F35 color
    private static final String EXIT_COLOR = "#D21F35";      // The requested red color for exit button
    private static final String EXIT_LIGHT = "#E84F5F";      // Lighter version of #D21F35 for hover effect

    /**
     * Initializes and displays the main application window.
     * Loads application data, creates UI components, and sets up animations.
     *
     * @param primaryStage The primary stage for this application
     */
    @Override
    public void start(Stage primaryStage) {
        // Load data when application starts
        loadApplicationData();

        // Create main container with gradient background
        BorderPane mainContainer = new BorderPane();

        // Set up background with subtle gradient effect matching AddFareMediumWindow
        LinearGradient linearGrad = new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(LIGHT_BG)),
                new Stop(1, Color.web("#E8EFF5"))
        );

        mainContainer.setBackground(new Background(
                new BackgroundFill(linearGrad, CornerRadii.EMPTY, Insets.EMPTY)
        ));

        // Create decorative top banner with stylized design - matching AddFareMediumWindow exactly
        StackPane headerPane = createStylizedHeader();
        mainContainer.setTop(headerPane);

        // Create content area for menu options
        VBox contentArea = new VBox(15);
        contentArea.setPadding(new Insets(25, 30, 30, 30));
        contentArea.setAlignment(Pos.CENTER);

        // Add decorative elements to enhance visual appeal
        HBox decorationBox = new HBox(20);
        decorationBox.setAlignment(Pos.CENTER);
        decorationBox.setPadding(new Insets(0, 0, 15, 0));

        // Create decorative colored circles with updated colors
        Circle circle1 = createDecorativeCircle(PRIMARY_ACCENT, 8);  // Primary accent blue
        Circle circle2 = createDecorativeCircle(SAVE_DATA_COLOR, 8); // Teal color
        Circle circle3 = createDecorativeCircle(EXIT_COLOR, 8);      // Updated red for exit - now #D21F35
        Circle circle5 = createDecorativeCircle(COMPLAINT_COLOR, 8); // Azure blue for complaints

        decorationBox.getChildren().addAll(circle1, circle2, circle3, circle5);
        contentArea.getChildren().add(decorationBox);

        // Create grouped button sections for different system functions

        // Transport Management section
        VBox transportGroup = createButtonGroup("Transport Management",
                createAnimatedButton("Add Fare Medium", PRIMARY_COLOR, PRIMARY_ACCENT, e -> AddFareMediumWindow.display()),
                createAnimatedButton("List Sold Fare Medium", PRIMARY_COLOR, PRIMARY_ACCENT, e -> ListFareMediumWindow.display()),
                createAnimatedButton("Validate Fare Medium", PRIMARY_COLOR, PRIMARY_ACCENT, e -> ValidateFareMediumWindow.display())
        );

        // Complaint Management section - using lighter blue colors
        VBox complaintGroup = createButtonGroup("Complaint Management",
                createAnimatedButton("Register a Complaint", COMPLAINT_COLOR, COMPLAINT_LIGHT, e -> ComplaintWindow.display()),
                createAnimatedButton("List All Complaints", COMPLAINT_COLOR, COMPLAINT_LIGHT, e -> ListComplaintsWindow.display())
        );

        // System Functions section
        VBox systemGroup = createButtonGroup("System",
                createAnimatedButton("Save Data", SAVE_DATA_COLOR, SAVE_DATA_LIGHT, e -> {
                    // Save both fare media and users data
                    boolean fareMediaSaved = FileManager.saveFareMedia(ListFareMediumWindow.fareMedia);
                    boolean usersSaved = FileManager.saveUsers(users);

                    // Show appropriate alert based on save success/failure
                    Alert alert = new Alert(
                            fareMediaSaved && usersSaved ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR
                    );
                    alert.setTitle("Data Save");
                    alert.setHeaderText(null);
                    alert.setContentText(
                            fareMediaSaved && usersSaved ?
                                    "All data saved successfully!" :
                                    "Error saving some data. Please try again."
                    );
                    alert.showAndWait();
                }),
                createAnimatedButton("Exit Application", EXIT_COLOR, EXIT_LIGHT, e -> {
                    // Save data before exiting the application
                    FileManager.saveFareMedia(ListFareMediumWindow.fareMedia);
                    FileManager.saveUsers(users);
                    Platform.exit();
                })
        );

        // Add all button groups to the content area
        contentArea.getChildren().addAll(transportGroup, complaintGroup, systemGroup);

        // Create a ScrollPane to contain the content area and enable scrolling
        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setPannable(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // Hide horizontal scrollbar
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS); // Always show vertical scrollbar

        // Add custom vertical scrollbar styling
        scrollPane.getStyleClass().add("custom-scroll");
        scrollPane.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background: transparent;" +
                        "-fx-border-color: transparent;"
        );

        // Add custom CSS to style the ScrollPane's scrollbar
        // This will create a thin, minimalist scrollbar similar to the one in the image
        String customScrollStyle =
                ".custom-scroll .scroll-bar:vertical {" +
                        "-fx-background-color: transparent;" +
                        "-fx-pref-width: 8px;" +
                        "-fx-padding: 0;" +
                        "}" +
                        ".custom-scroll .scroll-bar:vertical .track {" +
                        "-fx-background-color: #F0F0F0;" +
                        "-fx-background-radius: 4px;" +
                        "-fx-border-radius: 4px;" +
                        "}" +
                        ".custom-scroll .scroll-bar:vertical .thumb {" +
                        "-fx-background-color: #CCCCCC;" +
                        "-fx-background-radius: 4px;" +
                        "-fx-border-radius: 4px;" +
                        "}" +
                        ".custom-scroll .scroll-bar:vertical .thumb:hover {" +
                        "-fx-background-color: #AAAAAA;" +
                        "}" +
                        ".custom-scroll .scroll-bar:vertical .thumb:pressed {" +
                        "-fx-background-color: #888888;" +
                        "}" +
                        ".custom-scroll .scroll-bar:vertical .increment-button," +
                        ".custom-scroll .scroll-bar:vertical .decrement-button {" +
                        "-fx-background-color: transparent;" +
                        "-fx-padding: 0 5 0 5;" +
                        "}" +
                        ".custom-scroll .scroll-bar:vertical .increment-arrow," +
                        ".custom-scroll .scroll-bar:vertical .decrement-arrow {" +
                        "-fx-shape: \" \";" +
                        "-fx-padding: 0;" +
                        "}";

        // Add the custom scrollbar style to the scene
        mainContainer.setCenter(scrollPane);

        // Add footer with version information
        HBox footer = new HBox();
        footer.setPadding(new Insets(10));
        footer.setAlignment(Pos.CENTER);
        footer.setBackground(new Background(new BackgroundFill(
                Color.web(LIGHT_BG),
                CornerRadii.EMPTY,
                Insets.EMPTY
        )));

        Label versionLabel = new Label("ESI-RUN Transport System v1.0");
        versionLabel.setTextFill(Color.web(DARK_TEXT));
        versionLabel.setFont(Font.font("Segoe UI", 10));
        footer.getChildren().add(versionLabel);

        mainContainer.setBottom(footer);

        // Create scene with smooth animations
        Scene scene = new Scene(mainContainer, 380, 620);

        // Add custom CSS styles to the scene
        scene.getStylesheets().add("data:text/css," + customScrollStyle.replace(" ", "%20"));

        // Create fade-in animation for the entire scene
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), mainContainer);
        fadeIn.setFromValue(0.3);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        // Set stage properties and display
        primaryStage.setTitle("ESI-RUN");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Creates a stylized header matching exactly the style from AddFareMediumWindow
     * with gradient background, animations, and proper styling.
     *
     * @return A styled StackPane containing the header elements
     */
    private StackPane createStylizedHeader() {
        StackPane headerPane = new StackPane();
        headerPane.setMinHeight(120);

        // Create gradient background for header - exact same as AddFareMediumWindow
        Rectangle headerBg = new Rectangle(0, 0, 500, 120);
        LinearGradient gradient = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(PRIMARY_DARK)),
                new Stop(0.7, Color.web(PRIMARY_COLOR)),
                new Stop(1, Color.web(PRIMARY_LIGHT))
        );
        headerBg.setFill(gradient);
        headerBg.setArcWidth(15);
        headerBg.setArcHeight(15);

        // Add drop shadow effect to header - exact same as AddFareMediumWindow
        DropShadow headerShadow = new DropShadow();
        headerShadow.setColor(Color.web(PRIMARY_DARK));
        headerShadow.setOffsetY(3);
        headerShadow.setRadius(5);
        headerBg.setEffect(headerShadow);

        // Create and style the main header text - exact same styling as AddFareMediumWindow
        Label headerLabel = new Label("Transportation System");
        headerLabel.setFont(Font.font("Montserrat", FontWeight.BOLD, 26));
        headerLabel.setStyle("-fx-text-fill: " + LIGHT_TEXT + ";");

        // Create and style the subheader text - updated for main menu context
        Label subheaderLabel = new Label("ESI-RUN ");
        subheaderLabel.setFont(Font.font("Montserrat", FontWeight.NORMAL, 16));
        subheaderLabel.setStyle("-fx-text-fill: " + LIGHT_TEXT + ";");

        // Add a subtle glow effect to header text - exact same as AddFareMediumWindow
        Glow glow = new Glow(0.3);
        headerLabel.setEffect(glow);

        // Combine header elements into a container - exact same structure as AddFareMediumWindow
        VBox headerTextBox = new VBox(5, headerLabel, subheaderLabel);
        headerTextBox.setAlignment(Pos.CENTER);

        // Add all elements to header pane - exact same as AddFareMediumWindow
        headerPane.getChildren().addAll(headerBg, headerTextBox);

        // Add fade-in animation for header - exact same as AddFareMediumWindow
        FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), headerPane);
        fadeIn.setFromValue(0.3);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        // Add a subtle vertical bounce animation - exact same as AddFareMediumWindow
        TranslateTransition bounceTransition = new TranslateTransition(Duration.millis(800), headerTextBox);
        bounceTransition.setFromY(-10);
        bounceTransition.setToY(0);
        bounceTransition.play();

        return headerPane;
    }

    /**
     * Creates a visually distinct button group with title and styled container
     * using the updated color scheme and styling from AddFareMediumWindow.
     *
     * @param groupTitle The title for this button group
     * @param buttons The buttons to include in this group
     * @return A styled VBox containing the group title and buttons
     */
    private VBox createButtonGroup(String groupTitle, Button... buttons) {
        // Create and style the section card similar to AddFareMediumWindow
        VBox group = new VBox(10);
        group.setPadding(new Insets(15, 15, 20, 15));
        group.setAlignment(Pos.CENTER);

        // Create and style the section title with custom font and colors
        Label titleLabel = new Label(groupTitle);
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

        // Add title and separator to the header
        VBox headerBox = new VBox(5, titleLabel, separator);
        group.getChildren().add(headerBox);

        // Add all buttons to the group
        for (Button button : buttons) {
            group.getChildren().add(button);
        }

        // Style the container with enhanced card-like appearance
        group.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " + SECTION_BG + ", #F8FBFF);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #D0E1F9;" +
                        "-fx-border-width: 1px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 40, 100, 0.08), 8, 0, 0, 2);"
        );

        return group;
    }

    /**
     * Creates an animated button with gradient background and hover effects,
     * similar to the buttons in AddFareMediumWindow.
     *
     * @param text The text label for the button
     * @param startColor The start color for the gradient
     * @param endColor The end color for the gradient
     * @param action The event handler to be called when the button is clicked
     * @return A styled Button with animations
     */
    private Button createAnimatedButton(String text, String startColor, String endColor,
                                        javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = new Button(text);

        // Set button dimensions for consistent size
        button.setPrefWidth(270);
        button.setPrefHeight(40);

        // Set alignment and font
        button.setAlignment(Pos.CENTER);
        button.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        // Define styles for different button states using gradients like in AddFareMediumWindow

        // Normal state style with gradient background
        String normalStyle =
                "-fx-background-color: linear-gradient(to right, " + startColor + ", " + endColor + ");" +
                        "-fx-text-fill: " + LIGHT_TEXT + ";" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 20;";

        // Create drop shadow for 3D effect
        DropShadow buttonShadow = new DropShadow();
        buttonShadow.setColor(Color.web(PRIMARY_DARK));
        buttonShadow.setOffsetY(3);
        buttonShadow.setRadius(5);
        button.setEffect(buttonShadow);

        // Set initial style
        button.setStyle(normalStyle);

        // Add hover animations for interactive feedback
        button.setOnMouseEntered(e -> {
            // Lighter gradient on hover
            button.setStyle(
                    "-fx-background-color: linear-gradient(to right, " + endColor + ", " + startColor + ");" +
                            "-fx-text-fill: " + LIGHT_TEXT + ";" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;" +
                            "-fx-background-radius: 20;"
            );

            // Increase shadow radius for hover effect
            buttonShadow.setRadius(8);
            button.setEffect(buttonShadow);

            // Scale animation to make button slightly larger
            ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(200), button);
            scaleTransition.setToX(1.03);
            scaleTransition.setToY(1.03);
            scaleTransition.play();
        });

        // Reset animation when mouse exits
        button.setOnMouseExited(e -> {
            button.setStyle(normalStyle);

            // Reset shadow to normal
            buttonShadow.setRadius(5);
            button.setEffect(buttonShadow);

            // Scale back to normal size
            ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(200), button);
            scaleTransition.setToX(1);
            scaleTransition.setToY(1);
            scaleTransition.play();
        });

        // Add pressed and released state styles
        button.setOnMousePressed(e -> {
            buttonShadow.setRadius(3);
            buttonShadow.setOffsetY(1);
            button.setEffect(buttonShadow);
        });

        button.setOnMouseReleased(e -> {
            buttonShadow.setRadius(5);
            buttonShadow.setOffsetY(3);
            button.setEffect(buttonShadow);
        });

        // Set button action handler
        button.setOnAction(action);

        return button;
    }

    /**
     * Creates a decorative circle with glow effect for visual enhancement.
     *
     * @param color The color of the circle
     * @param radius The radius of the circle
     * @return A styled Circle with bloom effect
     */
    private Circle createDecorativeCircle(String color, double radius) {
        Circle circle = new Circle(radius);
        circle.setFill(Color.web(color));

        // Add bloom effect to create a subtle glow
        Bloom bloom = new Bloom();
        bloom.setThreshold(0.7);
        circle.setEffect(bloom);

        return circle;
    }

    /**
     * Creates a custom styled vertical scrollbar.
     *
     * @return A styled ScrollBar instance for vertical scrolling
     */
    private ScrollBar createCustomVerticalScrollbar() {
        ScrollBar scrollBar = new ScrollBar();
        scrollBar.setOrientation(Orientation.VERTICAL);
        scrollBar.setPrefWidth(8);
        scrollBar.setMin(0);
        scrollBar.setMax(100);
        scrollBar.setValue(0);

        // Style the scrollbar to be minimalist and modern
        scrollBar.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background-radius: 4px;" +
                        "-fx-border-radius: 4px;" +
                        "-fx-padding: 0;"
        );

        // Add custom CSS class for styling
        scrollBar.getStyleClass().add("custom-scrollbar");

        return scrollBar;
    }

    /**
     * Loads application data from persistent storage when the application starts.
     * Retrieves fare media and user data from files managed by FileManager.
     */
    private void loadApplicationData() {
        // Load fare media from storage
        ArrayList<FareMedium> loadedFareMedia = FileManager.loadFareMedia();
        if (loadedFareMedia != null) {
            ListFareMediumWindow.fareMedia = loadedFareMedia;
        }

        // Load users from storage
        ArrayList<User> loadedUsers = FileManager.loadUsers();
        if (loadedUsers != null) {
            users = loadedUsers;
        }
    }

    /**
     * Main method to launch the application.
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}