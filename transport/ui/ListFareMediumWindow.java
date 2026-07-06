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
import javafx.stage.StageStyle;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.shape.Rectangle;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;
import transport.core.FareMedium;
import transport.core.FileManager;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ListFareMediumWindow class provides a sleek, modern graphical user interface for listing
 * and managing fare media in the transportation system. The enhanced UI matches the aesthetic
 * of the AddFareMediumWindow with a consistent blue color palette and animations.
 */
public class ListFareMediumWindow {
    public static ArrayList<FareMedium> fareMedia = new ArrayList<>();
    private static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Updated color scheme to match AddFareMediumWindow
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
    private static final String BORDER_COLOR = "#D0E1F9";   // Light blue border color
    private static final String ERROR_COLOR = "#D32F2F";    // Red for error messages and expired items

    public static void display() {
        // Create a new window
        Stage window = new Stage();
        window.setTitle("Transit Solutions - Fare Medium Management");

        /* ---------- Main Container Setup ---------- */
        // Create main container with a light background
        BorderPane layout = new BorderPane();
        layout.setStyle("-fx-background-color: " + LIGHT_BG + ";");

        /* ---------- Header Section ---------- */
        // Create fancy header with gradient background matching AddFareMediumWindow
        StackPane headerPane = new StackPane();
        headerPane.setMinHeight(120);

        // Create gradient background for header
        Rectangle headerBg = new Rectangle(0, 0, 600, 120);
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
        Label subheaderLabel = new Label("Fare Medium Management");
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

        /* ---------- List Section ---------- */
        // Create a card-like container for list view with enhanced styling
        VBox listSection = createEnhancedSectionCard("Fare Medium Details");

        // Create search and filter container with matching styling
        TextField searchField = createEnhancedTextField("Search fare medium...");
        searchField.setPrefWidth(250);

        ComboBox<String> filterCombo = createEnhancedComboBox();
        filterCombo.getItems().addAll("All Types", "Ticket", "Navigation Card");
        filterCombo.setValue("All Types");
        filterCombo.setPrefWidth(180);

        HBox searchBox = new HBox(15, searchField, filterCombo);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(0, 0, 20, 0));

        // Create list view with enhanced styling
        ListView<HBox> listView = new ListView<>();
        listView.setStyle(
                "-fx-background-color: " + SECTION_BG + ";" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-border-color: " + BORDER_COLOR + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 5px;"
        );
        VBox.setVgrow(listView, Priority.ALWAYS);

        // Add elements to list section
        VBox listContent = new VBox(15, searchBox, listView);
        listSection.getChildren().add(listContent);

        /* ---------- Statistics Section ---------- */
        // Create a card-like container for statistics with matching styling
        VBox statsSection = createEnhancedSectionCard(" Fare Medium Statistics");

        // Statistics labels with matching styling
        Label totalLabel = new Label("Total items: 0");
        styleStatsLabel(totalLabel, DARK_TEXT);

        Label validLabel = new Label("Valid items: 0");
        styleStatsLabel(validLabel, SECONDARY_COLOR);

        Label expiredLabel = new Label("Expired items: 0");
        styleStatsLabel(expiredLabel, ERROR_COLOR);

        // Add stats to container
        VBox statsContent = new VBox(15, totalLabel, validLabel, expiredLabel);
        statsContent.setPadding(new Insets(10, 0, 10, 0));
        statsSection.getChildren().add(statsContent);

        /* ---------- Split Pane Setup ---------- */
        // Create split pane with both sections
        SplitPane splitPane = new SplitPane(listSection, statsSection);
        splitPane.setDividerPositions(0.7);
        splitPane.setStyle("-fx-background-color: transparent; -fx-box-border: transparent;");

        // Add padding around the split pane
        StackPane splitPaneContainer = new StackPane(splitPane);
        splitPaneContainer.setPadding(new Insets(25));
        VBox.setVgrow(splitPaneContainer, Priority.ALWAYS);

        /* ---------- Set Event Handlers ---------- */
        // Set filter and search actions
        filterCombo.setOnAction(e -> refreshList(listView, filterCombo, searchField, totalLabel, validLabel, expiredLabel));
        searchField.textProperty().addListener((obs, oldVal, newVal) ->
                refreshList(listView, filterCombo, searchField, totalLabel, validLabel, expiredLabel));

        /* ---------- Assemble the UI ---------- */
        // Add all sections to the main layout
        layout.setTop(headerPane);
        layout.setCenter(splitPaneContainer);

        // Initial data load
        refreshListView(listView, totalLabel, validLabel, expiredLabel);

        // Create and display the scene
        Scene scene = new Scene(layout, 900, 700);
        window.setScene(scene);
        window.show();

        // Add fade-in animation for the entire form
        FadeTransition formFadeIn = new FadeTransition(Duration.millis(800), layout);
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
                        "-fx-border-color: " + BORDER_COLOR + ";" +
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
     * Create an enhanced text field with modern styling, placeholder text and focus effects.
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
                        "-fx-border-color: " + BORDER_COLOR + ";" +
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
                                "-fx-border-color: " + BORDER_COLOR + ";" +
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
                        "-fx-border-color: " + BORDER_COLOR + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 4;" +
                        "-fx-font-size: 13px;"
        );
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
                                "-fx-border-color: " + BORDER_COLOR + ";" +
                                "-fx-border-width: 1px;" +
                                "-fx-padding: 4;" +
                                "-fx-font-size: 13px;"
                );
            }
        });

        return comboBox;
    }

    /**
     * Style a statistics label with consistent formatting
     *
     * @param label The label to style
     * @param textColor The color for the text
     */
    private static void styleStatsLabel(Label label, String textColor) {
        label.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 15));
        label.setTextFill(Color.web(textColor));
        label.setPadding(new Insets(5, 10, 5, 10));
    }

    /**
     * Refresh the list view with current fare media data
     */
    private static void refreshListView(ListView<HBox> listView, Label totalLabel, Label validLabel, Label expiredLabel) {
        listView.getItems().clear();

        // Use AtomicInteger for counters so they can be modified in lambda expressions
        AtomicInteger validCount = new AtomicInteger(0);
        AtomicInteger expiredCount = new AtomicInteger(0);

        fareMedia.stream()
                .sorted((a, b) -> b.getPurchaseDate().compareTo(a.getPurchaseDate()))
                .forEach(medium -> {
                    boolean isValid = medium.isValid();
                    if (isValid) validCount.incrementAndGet(); else expiredCount.incrementAndGet();

                    HBox itemRow = createFareMediumListItem(medium, isValid);

                    // Add fade-in animation for each item
                    FadeTransition itemFadeIn = new FadeTransition(Duration.millis(300), itemRow);
                    itemFadeIn.setFromValue(0);
                    itemFadeIn.setToValue(1);

                    listView.getItems().add(itemRow);
                    itemFadeIn.play();
                });

        // Update statistics labels
        totalLabel.setText("Total items: " + fareMedia.size());
        validLabel.setText("Valid items: " + validCount.get());
        expiredLabel.setText("Expired items: " + expiredCount.get());
    }

    /**
     * Refresh the list with filter and search criteria
     */
    private static void refreshList(ListView<HBox> listView, ComboBox<String> filterCombo,
                                    TextField searchField, Label totalLabel,
                                    Label validLabel, Label expiredLabel) {
        listView.getItems().clear();

        String searchText = searchField.getText().toLowerCase();
        String filterType = filterCombo.getValue();

        AtomicInteger validCount = new AtomicInteger(0);
        AtomicInteger expiredCount = new AtomicInteger(0);
        AtomicInteger totalDisplayed = new AtomicInteger(0);

        fareMedia.stream()
                .sorted((a, b) -> b.getPurchaseDate().compareTo(a.getPurchaseDate()))
                .filter(medium -> {
                    // Filter by type - improved to handle different naming formats
                    if (!filterType.equals("All Types")) {
                        String mediumType = medium.getType().toLowerCase().replaceAll("\\s+", "");

                        if (filterType.equals("Navigation Card")) {
                            // Check for variations of "Navigation Card"
                            return mediumType.contains("navigation") && mediumType.contains("card");
                        } else if (filterType.equals("Ticket")) {
                            return mediumType.contains("ticket");
                        } else if (filterType.equals("Other")) {
                            if (medium.getType().isEmpty()) {
                                return true;
                            }

                            String typeLower = medium.getType().toLowerCase();
                            return !typeLower.contains("ticket") &&
                                    !(typeLower.contains("navigation") && typeLower.contains("card"));
                        }
                    }
                    return true;
                })
                .filter(medium -> {
                    // Filter by search text
                    if (!searchText.isEmpty()) {
                        return String.valueOf(medium.getId()).toLowerCase().contains(searchText) ||
                                medium.getType().toLowerCase().contains(searchText) ||
                                String.format("%.2f", medium.getPrice()).contains(searchText);
                    }
                    return true;
                })
                .forEach(medium -> {
                    boolean isValid = medium.isValid();
                    if (isValid) validCount.incrementAndGet(); else expiredCount.incrementAndGet();
                    totalDisplayed.incrementAndGet();

                    HBox itemRow = createFareMediumListItem(medium, isValid);

                    // Add fade-in animation for each filtered item
                    FadeTransition itemFadeIn = new FadeTransition(Duration.millis(300), itemRow);
                    itemFadeIn.setFromValue(0);
                    itemFadeIn.setToValue(1);

                    listView.getItems().add(itemRow);
                    itemFadeIn.play();
                });

        // Update statistics to reflect the filtered view
        totalLabel.setText("Total items: " + totalDisplayed.get() + " (of " + fareMedia.size() + ")");
        validLabel.setText("Valid items: " + validCount.get());
        expiredLabel.setText("Expired items: " + expiredCount.get());
    }

    /**
     * Create a styled list item for a fare medium with enhanced design matching AddFareMediumWindow
     */
    private static HBox createFareMediumListItem(FareMedium medium, boolean isValid) {
        // Icon/type indicator with updated styling
        Label typeIcon = new Label();
        typeIcon.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        // Set icon based on type
        String type = medium.getType().toLowerCase();
        switch (type) {
            case "ticket":
                typeIcon.setText("🎫");
                break;
            case "navigation card":
                typeIcon.setText("💳");
                break;
            case "":
                typeIcon.setText("🔑");
                break;
            default:
                typeIcon.setText("📋");
        }

        // Create a circle background for the icon with gradient matching AddFareMediumWindow
        StackPane iconContainer = new StackPane(typeIcon);
        iconContainer.setMinSize(48, 48);
        iconContainer.setMaxSize(48, 48);

        // Use different colors for valid vs expired items
        String bgColor = isValid ? PRIMARY_COLOR : "#9CA3AF";
        String hoverColor = isValid ? PRIMARY_LIGHT : "#8891A1";

        iconContainer.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                        "-fx-background-radius: 50%;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 4, 0, 0, 2);"
        );
        typeIcon.setTextFill(Color.WHITE);

        // Add hover effect to icon
        iconContainer.setOnMouseEntered(e ->
                iconContainer.setStyle(
                        "-fx-background-color: " + hoverColor + ";" +
                                "-fx-background-radius: 50%;" +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 6, 0, 0, 3);"
                )
        );

        iconContainer.setOnMouseExited(e ->
                iconContainer.setStyle(
                        "-fx-background-color: " + bgColor + ";" +
                                "-fx-background-radius: 50%;" +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 4, 0, 0, 2);"
                )
        );

        // Main info with updated typography
        Label idLabel = new Label("ID: " + medium.getId());
        idLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        idLabel.setTextFill(Color.web(DARK_TEXT));

        Label typeLabel = new Label(medium.getType());
        typeLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
        typeLabel.setTextFill(Color.web(PRIMARY_COLOR));

        VBox mainInfo = new VBox(4, idLabel, typeLabel);

        // Secondary info with improved styling
        Label priceLabel = new Label(String.format("%.2f DA", medium.getPrice()));
        priceLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        priceLabel.setTextFill(Color.web(PRIMARY_ACCENT));

        Label dateLabel = new Label(medium.getPurchaseDate().format(dateFormatter));
        dateLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        dateLabel.setTextFill(Color.web("#6B7280"));

        VBox secondaryInfo = new VBox(4, priceLabel, dateLabel);
        HBox.setHgrow(secondaryInfo, Priority.ALWAYS);
        secondaryInfo.setAlignment(Pos.CENTER_RIGHT);

        // Status indicator with matching design from AddFareMediumWindow
        Label statusLabel = new Label(isValid ? "VALID" : "EXPIRED");
        statusLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setPadding(new Insets(6, 12, 6, 12));

        // Use matching colors for status
        String statusBgColor = isValid ? SECONDARY_COLOR : ERROR_COLOR;
        statusLabel.setStyle(
                "-fx-background-color: " + statusBgColor + ";" +
                        "-fx-background-radius: 15px;"
        );

        // Container for status
        VBox statusContainer = new VBox(statusLabel);
        statusContainer.setAlignment(Pos.CENTER);
        statusContainer.setMinWidth(85);

        // Main container with enhanced styling
        HBox container = new HBox(18, iconContainer, mainInfo, secondaryInfo, statusContainer);
        container.setPadding(new Insets(12, 20, 12, 20));
        container.setAlignment(Pos.CENTER_LEFT);
        container.setMinHeight(70);

        // Add enhanced hover effects that match AddFareMediumWindow
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web(PRIMARY_DARK + "22"));
        shadow.setOffsetY(2);
        shadow.setRadius(3);

        container.setStyle(
                "-fx-background-color: " + SECTION_BG + ";" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-border-color: transparent;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 2, 0, 0, 1);"
        );

        container.setOnMouseEntered(e -> {
            container.setStyle(
                    "-fx-background-color: linear-gradient(to right, #F8FAFF, #EDF2F7);" +
                            "-fx-background-radius: 8px;" +
                            "-fx-border-radius: 8px;" +
                            "-fx-border-color: " + BORDER_COLOR + ";" +
                            "-fx-effect: dropshadow(gaussian, " + PRIMARY_DARK + "22, 8, 0, 0, 4);"
            );

            // Scale animation on hover
            container.setScaleX(1.005);
            container.setScaleY(1.005);
        });

        container.setOnMouseExited(e -> {
            container.setStyle(
                    "-fx-background-color: " + SECTION_BG + ";" +
                            "-fx-background-radius: 8px;" +
                            "-fx-border-radius: 8px;" +
                            "-fx-border-color: transparent;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 2, 0, 0, 1);"
            );

            // Reset scale
            container.setScaleX(1.0);
            container.setScaleY(1.0);
        });

        return container;
    }

    /**
     * Show a notification popup with updated styling matching AddFareMediumWindow's color scheme
     */
    private static void showNotification(Stage owner, String message, String type) {
        Stage popup = new Stage();
        popup.initOwner(owner);
        popup.initStyle(StageStyle.UNDECORATED);

        String backgroundColor;
        String symbolText;

        switch (type) {
            case "success":
                backgroundColor = SECONDARY_COLOR;
                symbolText = "✓";
                break;
            case "error":
                backgroundColor = ERROR_COLOR;
                symbolText = "⚠";
                break;
            default:
                backgroundColor = PRIMARY_ACCENT;
                symbolText = "ℹ";
        }

        Label symbolLabel = new Label(symbolText);
        symbolLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        symbolLabel.setTextFill(Color.WHITE);

        Label messageLabel = new Label(message);
        messageLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        messageLabel.setTextFill(Color.WHITE);

        HBox content = new HBox(15, symbolLabel, messageLabel);
        content.setPadding(new Insets(15, 25, 15, 25));
        content.setAlignment(Pos.CENTER_LEFT);
        content.setStyle(
                "-fx-background-color: linear-gradient(to right, " + backgroundColor + ", " +
                        (type.equals("success") ? "#008844" : type.equals("error") ? "#E53935" : "#0077E6") + ");" +
                        "-fx-background-radius: 8px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 3);"
        );

        Scene popupScene = new Scene(content);
        popupScene.setFill(Color.TRANSPARENT);

        popup.setScene(popupScene);
        popup.setAlwaysOnTop(true);

        // Position the notification
        popup.setX(owner.getX() + (owner.getWidth() - 300) / 2);
        popup.setY(owner.getY() + 80);

        popup.show();

        // Fade-in animation for notification
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), content);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        // Auto-hide after 3 seconds with fade out
        new Thread(() -> {
            try {
                Thread.sleep(2500);
                javafx.application.Platform.runLater(() -> {
                    FadeTransition fadeOut = new FadeTransition(Duration.millis(500), content);
                    fadeOut.setFromValue(1);
                    fadeOut.setToValue(0);
                    fadeOut.setOnFinished(e -> popup.close());
                    fadeOut.play();
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}