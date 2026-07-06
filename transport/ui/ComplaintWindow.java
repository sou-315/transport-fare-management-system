package transport.ui;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.effect.Bloom;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import transport.control.ComplaintController;
import transport.core.Complaint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * ComplaintWindow is a JavaFX UI class that creates a modern, visually appealing
 * complaint submission form for a transportation system with Azure color theme
 * and enhanced animations matching the MainMenu style.
 *
 * This class follows the MVC pattern by serving as the View component, while
 * delegating business logic to the ComplaintController class.
 */
public class ComplaintWindow {
    /**
     * Reference to the shared complaints collection from ListComplaintsWindow
     */
    private static ArrayList<Complaint> complaints = ListComplaintsWindow.complaints;

    /**
     * Maps to track statistics for complaints by station, bus, and train
     */
    private static Map<String, Integer> stationStats = new HashMap<>();
    private static Map<String, Integer> busStats = new HashMap<>();
    private static Map<String, Integer> trainStats = new HashMap<>();

    /**
     * Azure color scheme constants for consistent styling
     * Using various shades of Azure blue for a cohesive design
     */
    // Azure color palette - main theme colors
    private static final String AZURE_DARK = "#002B5C";      // Deep azure for headers and depth
    private static final String AZURE_PRIMARY = "#007FFF";   // Main azure blue
    private static final String AZURE_MEDIUM = "#3399FF";    // Medium azure for hover effects
    private static final String AZURE_LIGHT = "#66B2FF";     // Light azure for accents
    private static final String AZURE_PALE = "#B3D9FF";      // Pale azure for backgrounds
    private static final String AZURE_SOFT = "#E6F2FF";      // Very soft azure for subtle backgrounds

    // Complementary colors for the Azure theme
    private static final String AZURE_SUCCESS = "#008B7A";   // Teal for success messages
    private static final String AZURE_WARNING = "#FF8C00";   // Orange for warnings
    private static final String AZURE_ERROR = "#DC143C";     // Crimson for errors
    private static final String AZURE_TEXT = "#1E3A5F";      // Dark azure for text
    private static final String WHITE = "#FFFFFF";           // Pure white
    private static final String LIGHT_AZURE_BG = "#F0F7FF";  // Light azure background

    /**
     * Initialize statistics maps by populating them from existing complaints
     */
    private static void initializeStats() {
        // Clear the maps
        stationStats.clear();
        busStats.clear();
        trainStats.clear();

        // Populate from existing complaints
        for (Complaint complaint : complaints) {
            if (complaint.getStation() != null) {
                stationStats.put(complaint.getStation(),
                        stationStats.getOrDefault(complaint.getStation(), 0) + 1);
            }

            if (complaint.getTransportMethod() != null) {
                if (complaint.getTransportMethod().startsWith("Bus")) {
                    busStats.put(complaint.getTransportMethod(),
                            busStats.getOrDefault(complaint.getTransportMethod(), 0) + 1);
                } else if (complaint.getTransportMethod().startsWith("Train")) {
                    trainStats.put(complaint.getTransportMethod(),
                            trainStats.getOrDefault(complaint.getTransportMethod(), 0) + 1);
                }
            }
        }
    }

    /**
     * Increment the count for a specific station in the statistics
     *
     * @param station The station to update
     */
    private static void incrementStationStat(String station) {
        stationStats.put(station, stationStats.getOrDefault(station, 0) + 1);
    }

    /**
     * Increment the count for a specific transport method in the statistics
     *
     * @param transportMethod The transport method to update
     */
    private static void incrementTransportStat(String transportMethod) {
        if (transportMethod.startsWith("Bus")) {
            busStats.put(transportMethod, busStats.getOrDefault(transportMethod, 0) + 1);
        } else if (transportMethod.startsWith("Train")) {
            trainStats.put(transportMethod, trainStats.getOrDefault(transportMethod, 0) + 1);
        }
    }

    /**
     * Main method to display the complaint window
     * Creates and configures the stage, scene, and main layout components
     */
    public static void display() {
        // Initialize statistics from existing complaints
        initializeStats();

        Stage window = new Stage();
        window.setTitle("Transportation Complaint System");

        // Create main container with gradient background
        BorderPane mainContainer = new BorderPane();

        // Set up background with Azure gradient effect
        LinearGradient linearGrad = new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(LIGHT_AZURE_BG)),
                new Stop(1, Color.web(AZURE_SOFT))
        );

        mainContainer.setBackground(new Background(
                new BackgroundFill(linearGrad, CornerRadii.EMPTY, Insets.EMPTY)
        ));

        // Create stylized header with animations
        StackPane headerPane = createStylizedHeader();
        mainContainer.setTop(headerPane);

        // Create main content area with animation
        VBox contentArea = new VBox(15);
        contentArea.setPadding(new Insets(25, 30, 30, 30));
        contentArea.setAlignment(Pos.CENTER);

        // Add decorative elements with Azure colors
        HBox decorationBox = new HBox(20);
        decorationBox.setAlignment(Pos.CENTER);
        decorationBox.setPadding(new Insets(0, 0, 15, 0));

        // Create decorative colored circles with Azure theme
        Circle circle1 = createDecorativeCircle(AZURE_PRIMARY, 8);
        Circle circle2 = createDecorativeCircle(AZURE_MEDIUM, 8);
        Circle circle3 = createDecorativeCircle(AZURE_LIGHT, 8);

        decorationBox.getChildren().addAll(circle1, circle2, circle3);
        contentArea.getChildren().add(decorationBox);

        // Create form layout with shadow effect
        VBox formContainer = createFormContainer();

        // Sidebar with tips, information, and statistics
        VBox sidebar = createSidebar();

        // Main content area - combines form and sidebar horizontally
        HBox mainContent = new HBox(15);
        mainContent.getChildren().addAll(formContainer, sidebar);
        mainContent.setAlignment(Pos.CENTER);

        contentArea.getChildren().add(mainContent);
        mainContainer.setCenter(contentArea);

        // Add footer with version information
        HBox footer = createFooter();
        mainContainer.setBottom(footer);

        // Create scene with smooth animations
        Scene scene = new Scene(mainContainer, 1000, 750);

        // Create fade-in animation for the entire scene
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), mainContainer);
        fadeIn.setFromValue(0.3);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        window.setScene(scene);
        window.show();
    }

    /**
     * Creates a stylized header matching the style from MainMenu
     * with Azure gradient background, animations, and proper styling.
     *
     * @return A styled StackPane containing the header elements
     */
    private static StackPane createStylizedHeader() {
        StackPane headerPane = new StackPane();
        headerPane.setMinHeight(120);

        // Create gradient background for header using Azure colors
        Rectangle headerBg = new Rectangle(0, 0, 1000, 120);
        LinearGradient gradient = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(AZURE_DARK)),
                new Stop(0.7, Color.web(AZURE_PRIMARY)),
                new Stop(1, Color.web(AZURE_MEDIUM))
        );
        headerBg.setFill(gradient);
        headerBg.setArcWidth(15);
        headerBg.setArcHeight(15);

        // Add drop shadow effect to header
        DropShadow headerShadow = new DropShadow();
        headerShadow.setColor(Color.web(AZURE_DARK));
        headerShadow.setOffsetY(3);
        headerShadow.setRadius(5);
        headerBg.setEffect(headerShadow);

        // Create and style the main header text
        Label headerLabel = new Label("Transportation Complaint System");
        headerLabel.setFont(Font.font("Montserrat", FontWeight.BOLD, 26));
        headerLabel.setStyle("-fx-text-fill: " + WHITE + ";");

        // Create and style the subheader text
        Label subheaderLabel = new Label("Register your complaint or feedback");
        subheaderLabel.setFont(Font.font("Montserrat", FontWeight.NORMAL, 16));
        subheaderLabel.setStyle("-fx-text-fill: " + WHITE + ";");

        // Add a subtle glow effect to header text
        Glow glow = new Glow(0.3);
        headerLabel.setEffect(glow);

        // Combine header elements into a container
        VBox headerTextBox = new VBox(5, headerLabel, subheaderLabel);
        headerTextBox.setAlignment(Pos.CENTER);

        // Add all elements to header pane
        headerPane.getChildren().addAll(headerBg, headerTextBox);

        // Add fade-in animation for header
        FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), headerPane);
        fadeIn.setFromValue(0.3);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        // Add a subtle vertical bounce animation
        TranslateTransition bounceTransition = new TranslateTransition(Duration.millis(800), headerTextBox);
        bounceTransition.setFromY(-10);
        bounceTransition.setToY(0);
        bounceTransition.play();

        return headerPane;
    }

    /**
     * Creates the main form container with complaint submission fields
     * Includes validation, feedback messages, and Azure-styled elements
     *
     * @return VBox containing the form elements and buttons
     */
    private static VBox createFormContainer() {
        // Create form elements with Azure styling
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(30, 40, 30, 40));
        grid.setVgap(20);
        grid.setHgap(20);

        // Add card-like styling with shadow and Azure colors
        grid.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " + WHITE + ", " + AZURE_SOFT + ");" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 123, 255, 0.15), 15, 0, 0, 5);" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: " + AZURE_PALE + ";" +
                        "-fx-border-width: 1px;"
        );

        // Form title
        Label formTitle = new Label("Submit Your Complaint");
        formTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        formTitle.setTextFill(Color.web(AZURE_PRIMARY));
        grid.add(formTitle, 0, 0, 2, 1);

        // Complaint type dropdown
        Label typeLabel = createFormLabel("Complaint Type");
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Technical", "Payment", "Service", "Staff", "Safety", "Other");
        typeBox.setValue("Technical");
        typeBox.setPrefWidth(300);
        styleComboBox(typeBox);

        // Transport type dropdown
        Label transportLabel = createFormLabel("Transport Type");
        ComboBox<String> transportBox = new ComboBox<>();

        for (int i = 1; i <= 5; i++) {
            transportBox.getItems().add("Bus" + i);
        }
        for (int i = 1; i <= 5; i++) {
            transportBox.getItems().add("Train" + i);
        }

        transportBox.setValue("Bus1");
        styleComboBox(transportBox);

        // Station dropdown
        Label stationLabel = createFormLabel("Station");
        ComboBox<String> stationBox = new ComboBox<>();
        styleComboBox(stationBox);

        updateStationOptions(stationBox, "Bus");

        transportBox.setOnAction(e -> {
            String transportMethod = transportBox.getValue();
            updateStationOptions(stationBox, transportMethod);
        });

        // Priority dropdown with Azure color coding
        Label priorityLabel = createFormLabel("Priority");
        ComboBox<String> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("Low", "Medium", "High", "Urgent");
        priorityBox.setValue("Medium");
        styleComboBox(priorityBox);

        // Dynamic color coding for priority selection
        priorityBox.setOnAction(e -> {
            String priority = priorityBox.getValue();
            String color = AZURE_PALE;

            switch(priority) {
                case "Low":
                    color = AZURE_PALE;
                    break;
                case "Medium":
                    color = "#FFE6B3";
                    break;
                case "High":
                    color = "#FFCCBC";
                    break;
                case "Urgent":
                    color = "#FFCDD2";
                    break;
            }

            priorityBox.setStyle(priorityBox.getStyle() + "-fx-background-color: " + color + ";");
        });

        // Reporter details input field
        Label reporterLabel = createFormLabel("Reporter Name");
        TextField reporterField = new TextField();
        reporterField.setPromptText("Enter your full name");
        styleTextField(reporterField);

        // Complaint description - multiline text area
        Label descriptionLabel = createFormLabel("Description");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Please provide detailed information about your complaint");
        descriptionArea.setPrefHeight(150);
        descriptionArea.setWrapText(true);
        styleTextArea(descriptionArea);

        // Add form elements to grid layout
        int row = 1;
        grid.add(typeLabel, 0, row);
        grid.add(typeBox, 1, row++);
        grid.add(transportLabel, 0, row);
        grid.add(transportBox, 1, row++);
        grid.add(stationLabel, 0, row);
        grid.add(stationBox, 1, row++);
        grid.add(priorityLabel, 0, row);
        grid.add(priorityBox, 1, row++);
        grid.add(reporterLabel, 0, row);
        grid.add(reporterField, 1, row++);
        grid.add(descriptionLabel, 0, row);
        grid.add(descriptionArea, 1, row++);

        // Set column constraints for responsive layout
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(30);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(70);
        grid.getColumnConstraints().addAll(col1, col2);

        // Create Azure-themed buttons with animations
        Button clearBtn = createAnimatedButton("Clear Form", AZURE_MEDIUM, AZURE_LIGHT, null);
        Button submitBtn = createAnimatedButton("Submit Complaint", AZURE_PRIMARY, AZURE_MEDIUM, null);
        Button statsBtn = createAnimatedButton("View Statistics", AZURE_SUCCESS, "#00A693", null);

        submitBtn.setPrefWidth(200);

        // Create button area with right alignment
        HBox buttonBox = new HBox(20, clearBtn, statsBtn, submitBtn);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(20, 40, 30, 40));

        // Create feedback area for success/error messages
        Label feedbackLabel = new Label();
        feedbackLabel.setWrapText(true);
        feedbackLabel.setFont(Font.font("Segoe UI", 14));
        feedbackLabel.setPadding(new Insets(15));

        VBox feedbackBox = new VBox(feedbackLabel);
        feedbackBox.setVisible(false);
        feedbackBox.setStyle("-fx-background-radius: 8px;");
        feedbackBox.setPadding(new Insets(0, 40, 10, 40));

        // Clear button click handler
        clearBtn.setOnAction(e -> {
            reporterField.clear();
            descriptionArea.clear();
            typeBox.setValue("Technical");
            transportBox.setValue("Bus1");
            updateStationOptions(stationBox, "Bus");
            priorityBox.setValue("Medium");
            feedbackBox.setVisible(false);
        });

        // Stats button click handler
        statsBtn.setOnAction(e -> {
            displayStatisticsWindow();
        });

        // Submit button click handler
        submitBtn.setOnAction(e -> {
            try {
                String type = typeBox.getValue();
                String reporter = reporterField.getText().trim();
                String description = descriptionArea.getText().trim();
                String transportMethod = transportBox.getValue();
                String station = stationBox.getValue();

                if (reporter.isEmpty()) {
                    throw new IllegalArgumentException("Reporter name is required");
                }
                if (description.isEmpty()) {
                    throw new IllegalArgumentException("Description is required");
                }

                Complaint complaint = ComplaintController.registerComplaint(type, reporter, description);
                complaint.setPriority(priorityBox.getValue());
                complaint.setTransportMethod(transportMethod);
                complaint.setStation(station);

                incrementStationStat(station);
                incrementTransportStat(transportMethod);

                feedbackLabel.setText("✓ Complaint registered successfully with ID: " + complaint.getId());

                feedbackBox.setStyle("-fx-background-color: " + AZURE_SUCCESS + "22;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-color: " + AZURE_SUCCESS + ";" +
                        "-fx-border-radius: 8px;" +
                        "-fx-border-width: 1px;");
                feedbackLabel.setTextFill(Color.web(AZURE_SUCCESS));
                feedbackBox.setVisible(true);

                feedbackBox.setOpacity(0);
                fadeInFeedback(feedbackBox);

                ComplaintController.saveComplaints();

            } catch (IllegalArgumentException ex) {
                feedbackLabel.setText("✗ Error: " + ex.getMessage());

                feedbackBox.setStyle("-fx-background-color: " + AZURE_ERROR + "22;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-color: " + AZURE_ERROR + ";" +
                        "-fx-border-radius: 8px;" +
                        "-fx-border-width: 1px;");
                feedbackLabel.setTextFill(Color.web(AZURE_ERROR));
                feedbackBox.setVisible(true);

                feedbackBox.setOpacity(0);
                fadeInFeedback(feedbackBox);
            }
        });

        // Main container to hold all form components
        VBox formContainer = new VBox();
        formContainer.setStyle("-fx-background-color: transparent;");
        formContainer.getChildren().addAll(grid, buttonBox, feedbackBox);
        formContainer.setPrefWidth(650);

        // Add fade-in animation for form container
        FadeTransition formFadeIn = new FadeTransition(Duration.millis(600), formContainer);
        formFadeIn.setFromValue(0);
        formFadeIn.setToValue(1.0);
        formFadeIn.setDelay(Duration.millis(200));
        formFadeIn.play();

        return formContainer;
    }

    /**
     * Creates an animated button with Azure gradient background and hover effects
     *
     * @param text The text label for the button
     * @param startColor The start color for the gradient
     * @param endColor The end color for the gradient
     * @param action The event handler (can be null)
     * @return A styled Button with animations
     */
    private static Button createAnimatedButton(String text, String startColor, String endColor,
                                               javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = new Button(text);

        button.setPrefWidth(170);
        button.setPrefHeight(40);
        button.setAlignment(Pos.CENTER);
        button.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        // Normal state style with Azure gradient
        String normalStyle =
                "-fx-background-color: linear-gradient(to right, " + startColor + ", " + endColor + ");" +
                        "-fx-text-fill: " + WHITE + ";" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 20;";

        // Create drop shadow for 3D effect
        DropShadow buttonShadow = new DropShadow();
        buttonShadow.setColor(Color.web(AZURE_DARK));
        buttonShadow.setOffsetY(3);
        buttonShadow.setRadius(5);
        button.setEffect(buttonShadow);

        button.setStyle(normalStyle);

        // Add hover animations
        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(to right, " + endColor + ", " + startColor + ");" +
                            "-fx-text-fill: " + WHITE + ";" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;" +
                            "-fx-background-radius: 20;"
            );

            buttonShadow.setRadius(8);
            button.setEffect(buttonShadow);

            ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(200), button);
            scaleTransition.setToX(1.03);
            scaleTransition.setToY(1.03);
            scaleTransition.play();
        });

        button.setOnMouseExited(e -> {
            button.setStyle(normalStyle);
            buttonShadow.setRadius(5);
            button.setEffect(buttonShadow);

            ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(200), button);
            scaleTransition.setToX(1);
            scaleTransition.setToY(1);
            scaleTransition.play();
        });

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

        if (action != null) {
            button.setOnAction(action);
        }

        return button;
    }

    /**
     * Creates a decorative circle with glow effect using Azure colors
     *
     * @param color The color of the circle
     * @param radius The radius of the circle
     * @return A styled Circle with bloom effect
     */
    private static Circle createDecorativeCircle(String color, double radius) {
        Circle circle = new Circle(radius);
        circle.setFill(Color.web(color));

        Bloom bloom = new Bloom();
        bloom.setThreshold(0.7);
        circle.setEffect(bloom);

        return circle;
    }

    /**
     * Fades in the feedback box with animation
     *
     * @param feedbackBox The feedback box to animate
     */
    private static void fadeInFeedback(VBox feedbackBox) {
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(400), feedbackBox);
        fadeTransition.setFromValue(0);
        fadeTransition.setToValue(1.0);
        fadeTransition.play();
    }

    /**
     * Creates and displays a window showing complaint statistics
     */
    private static void displayStatisticsWindow() {
        Stage statsWindow = new Stage();
        statsWindow.setTitle("Complaint Statistics");

        BorderPane layout = new BorderPane();
        layout.setStyle("-fx-background-color: " + LIGHT_AZURE_BG + ";");

        // Header with Azure styling
        Label headerLabel = new Label("Transportation Complaint Statistics");
        headerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        headerLabel.setTextFill(Color.web(AZURE_PRIMARY));
        headerLabel.setPadding(new Insets(20));
        layout.setTop(headerLabel);
        BorderPane.setAlignment(headerLabel, Pos.CENTER);

        // TabPane for different categories
        TabPane tabPane = new TabPane();

        Tab stationTab = new Tab("Station Statistics");
        stationTab.setClosable(false);
        VBox stationContent = createStatsContent(stationStats, "Station");
        stationTab.setContent(stationContent);

        Tab busTab = new Tab("Bus Statistics");
        busTab.setClosable(false);
        VBox busContent = createStatsContent(busStats, "Bus");
        busTab.setContent(busContent);

        Tab trainTab = new Tab("Train Statistics");
        trainTab.setClosable(false);
        VBox trainContent = createStatsContent(trainStats, "Train");
        trainTab.setContent(trainContent);

        tabPane.getTabs().addAll(stationTab, busTab, trainTab);
        layout.setCenter(tabPane);

        // Close button with Azure styling
        Button closeButton = createAnimatedButton("Close", AZURE_PRIMARY, AZURE_MEDIUM, e -> statsWindow.close());

        HBox buttonBox = new HBox(closeButton);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20));
        layout.setBottom(buttonBox);

        Scene scene = new Scene(layout, 600, 500);
        statsWindow.setScene(scene);

        // Add fade-in animation for stats window
        FadeTransition statsFadeIn = new FadeTransition(Duration.millis(400), layout);
        statsFadeIn.setFromValue(0);
        statsFadeIn.setToValue(1.0);
        statsFadeIn.play();

        statsWindow.show();
    }

    /**
     * Creates content for statistics tabs with Azure styling
     *
     * @param statsMap Map containing statistics data
     * @param categoryName Name of the category for display
     * @return VBox containing the statistics content
     */
    private static VBox createStatsContent(Map<String, Integer> statsMap, String categoryName) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        TableView<Map.Entry<String, Integer>> tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Style the table with Azure colors
        tableView.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + AZURE_PALE + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 5px;"
        );

        TableColumn<Map.Entry<String, Integer>, String> nameColumn =
                new TableColumn<>(categoryName + " Name");
        nameColumn.setCellValueFactory(param ->
                new javafx.beans.property.SimpleStringProperty(param.getValue().getKey()));

        TableColumn<Map.Entry<String, Integer>, String> countColumn =
                new TableColumn<>("Complaint Count");
        countColumn.setCellValueFactory(param ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(param.getValue().getValue())));

        tableView.getColumns().add(nameColumn);
        tableView.getColumns().add(countColumn);

        for (Map.Entry<String, Integer> entry : statsMap.entrySet()) {
            tableView.getItems().add(entry);
        }

        int totalCount = statsMap.values().stream().mapToInt(Integer::intValue).sum();
        Label totalLabel = new Label("Total Complaints: " + totalCount);
        totalLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        totalLabel.setTextFill(Color.web(AZURE_PRIMARY));

        VBox progressBarsBox = new VBox(10);
        progressBarsBox.setPadding(new Insets(20, 0, 0, 0));

        Label chartLabel = new Label("Complaint Distribution");
        chartLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        chartLabel.setTextFill(Color.web(AZURE_PRIMARY));
        progressBarsBox.getChildren().add(chartLabel);

        for (Map.Entry<String, Integer> entry : statsMap.entrySet()) {
            if (entry.getValue() > 0) {
                HBox barBox = new HBox(10);

                Label nameLabel = new Label(entry.getKey());
                nameLabel.setMinWidth(100);
                nameLabel.setTextFill(Color.web(AZURE_TEXT));

                ProgressBar progressBar = new ProgressBar((double) entry.getValue() / totalCount);
                progressBar.setPrefWidth(300);
                progressBar.setStyle(
                        "-fx-accent: " + AZURE_PRIMARY + ";" +
                                "-fx-background-color: " + AZURE_PALE + ";"
                );

                Label countLabel = new Label(entry.getValue() + " (" +
                        String.format("%.1f", ((double) entry.getValue() / totalCount) * 100) + "%)");
                countLabel.setTextFill(Color.web(AZURE_TEXT));

                barBox.getChildren().addAll(nameLabel, progressBar, countLabel);
                progressBarsBox.getChildren().add(barBox);
            }
        }

        content.getChildren().addAll(totalLabel, tableView, progressBarsBox);
        return content;
    }
    /**
     * Creates a styled form label with Azure color theme
     *
     * @param text The text for the label
     * @return A styled Label
     */
    private static Label createFormLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        label.setTextFill(Color.web(AZURE_TEXT));
        return label;
    }

    /**
     * Applies Azure-themed styling to a ComboBox
     *
     * @param comboBox The ComboBox to style
     */
    private static void styleComboBox(ComboBox<String> comboBox) {
        comboBox.setPrefWidth(300);
        comboBox.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + AZURE_PALE + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 5px;" +
                        "-fx-background-radius: 5px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + AZURE_TEXT + ";"
        );

        // Add hover effects
        comboBox.setOnMouseEntered(e -> {
            comboBox.setStyle(
                    "-fx-background-color: " + AZURE_SOFT + ";" +
                            "-fx-border-color: " + AZURE_MEDIUM + ";" +
                            "-fx-border-width: 2px;" +
                            "-fx-border-radius: 5px;" +
                            "-fx-background-radius: 5px;" +
                            "-fx-font-size: 14px;" +
                            "-fx-text-fill: " + AZURE_TEXT + ";"
            );
        });

        comboBox.setOnMouseExited(e -> {
            comboBox.setStyle(
                    "-fx-background-color: " + WHITE + ";" +
                            "-fx-border-color: " + AZURE_PALE + ";" +
                            "-fx-border-width: 1px;" +
                            "-fx-border-radius: 5px;" +
                            "-fx-background-radius: 5px;" +
                            "-fx-font-size: 14px;" +
                            "-fx-text-fill: " + AZURE_TEXT + ";"
            );
        });
    }

    /**
     * Applies Azure-themed styling to a TextField
     *
     * @param textField The TextField to style
     */
    private static void styleTextField(TextField textField) {
        textField.setPrefWidth(300);
        textField.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + AZURE_PALE + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 5px;" +
                        "-fx-background-radius: 5px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + AZURE_TEXT + ";" +
                        "-fx-prompt-text-fill: " + AZURE_LIGHT + ";"
        );

        // Add focus effects
        textField.setOnMouseEntered(e -> {
            textField.setStyle(
                    "-fx-background-color: " + AZURE_SOFT + ";" +
                            "-fx-border-color: " + AZURE_MEDIUM + ";" +
                            "-fx-border-width: 2px;" +
                            "-fx-border-radius: 5px;" +
                            "-fx-background-radius: 5px;" +
                            "-fx-font-size: 14px;" +
                            "-fx-text-fill: " + AZURE_TEXT + ";" +
                            "-fx-prompt-text-fill: " + AZURE_LIGHT + ";"
            );
        });

        textField.setOnMouseExited(e -> {
            if (!textField.isFocused()) {
                textField.setStyle(
                        "-fx-background-color: " + WHITE + ";" +
                                "-fx-border-color: " + AZURE_PALE + ";" +
                                "-fx-border-width: 1px;" +
                                "-fx-border-radius: 5px;" +
                                "-fx-background-radius: 5px;" +
                                "-fx-font-size: 14px;" +
                                "-fx-text-fill: " + AZURE_TEXT + ";" +
                                "-fx-prompt-text-fill: " + AZURE_LIGHT + ";"
                );
            }
        });

        textField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (isNowFocused) {
                textField.setStyle(
                        "-fx-background-color: " + AZURE_SOFT + ";" +
                                "-fx-border-color: " + AZURE_PRIMARY + ";" +
                                "-fx-border-width: 2px;" +
                                "-fx-border-radius: 5px;" +
                                "-fx-background-radius: 5px;" +
                                "-fx-font-size: 14px;" +
                                "-fx-text-fill: " + AZURE_TEXT + ";" +
                                "-fx-prompt-text-fill: " + AZURE_LIGHT + ";"
                );
            } else {
                textField.setStyle(
                        "-fx-background-color: " + WHITE + ";" +
                                "-fx-border-color: " + AZURE_PALE + ";" +
                                "-fx-border-width: 1px;" +
                                "-fx-border-radius: 5px;" +
                                "-fx-background-radius: 5px;" +
                                "-fx-font-size: 14px;" +
                                "-fx-text-fill: " + AZURE_TEXT + ";" +
                                "-fx-prompt-text-fill: " + AZURE_LIGHT + ";"
                );
            }
        });
    }

    /**
     * Applies Azure-themed styling to a TextArea
     *
     * @param textArea The TextArea to style
     */
    private static void styleTextArea(TextArea textArea) {
        textArea.setPrefWidth(300);
        textArea.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + AZURE_PALE + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 5px;" +
                        "-fx-background-radius: 5px;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + AZURE_TEXT + ";" +
                        "-fx-prompt-text-fill: " + AZURE_LIGHT + ";"
        );

        // Add focus effects
        textArea.setOnMouseEntered(e -> {
            textArea.setStyle(
                    "-fx-background-color: " + AZURE_SOFT + ";" +
                            "-fx-border-color: " + AZURE_MEDIUM + ";" +
                            "-fx-border-width: 2px;" +
                            "-fx-border-radius: 5px;" +
                            "-fx-background-radius: 5px;" +
                            "-fx-font-size: 14px;" +
                            "-fx-text-fill: " + AZURE_TEXT + ";" +
                            "-fx-prompt-text-fill: " + AZURE_LIGHT + ";"
            );
        });

        textArea.setOnMouseExited(e -> {
            if (!textArea.isFocused()) {
                textArea.setStyle(
                        "-fx-background-color: " + WHITE + ";" +
                                "-fx-border-color: " + AZURE_PALE + ";" +
                                "-fx-border-width: 1px;" +
                                "-fx-border-radius: 5px;" +
                                "-fx-background-radius: 5px;" +
                                "-fx-font-size: 14px;" +
                                "-fx-text-fill: " + AZURE_TEXT + ";" +
                                "-fx-prompt-text-fill: " + AZURE_LIGHT + ";"
                );
            }
        });

        textArea.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (isNowFocused) {
                textArea.setStyle(
                        "-fx-background-color: " + AZURE_SOFT + ";" +
                                "-fx-border-color: " + AZURE_PRIMARY + ";" +
                                "-fx-border-width: 2px;" +
                                "-fx-border-radius: 5px;" +
                                "-fx-background-radius: 5px;" +
                                "-fx-font-size: 14px;" +
                                "-fx-text-fill: " + AZURE_TEXT + ";" +
                                "-fx-prompt-text-fill: " + AZURE_LIGHT + ";"
                );
            } else {
                textArea.setStyle(
                        "-fx-background-color: " + WHITE + ";" +
                                "-fx-border-color: " + AZURE_PALE + ";" +
                                "-fx-border-width: 1px;" +
                                "-fx-border-radius: 5px;" +
                                "-fx-background-radius: 5px;" +
                                "-fx-font-size: 14px;" +
                                "-fx-text-fill: " + AZURE_TEXT + ";" +
                                "-fx-prompt-text-fill: " + AZURE_LIGHT + ";"
                );
            }
        });
    }

    /**
     * Updates station options based on the selected transport method
     *
     * @param stationBox The ComboBox to update
     * @param transportMethod The selected transport method
     */
    private static void updateStationOptions(ComboBox<String> stationBox, String transportMethod) {
        stationBox.getItems().clear();

        if (transportMethod != null && transportMethod.startsWith("Bus")) {
            stationBox.getItems().addAll(
                    "Station1",
                    "Station2",
                    "Station3",
                    "Station4",
                    "Station5"
            );
            stationBox.setValue("Station1");
        } else if (transportMethod != null && transportMethod.startsWith("Train")) {
            stationBox.getItems().addAll(
                    "Station1",
                    "Station2",
                    "Station3",
                    "Station4",
                    "Station5"
            );
            stationBox.setValue("Station1");
        }
    }

    /**
     * Creates a sidebar with tips and information about statistics
     *
     * @return VBox containing the sidebar content
     */
    private static VBox createSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setPrefWidth(300);
        sidebar.setPadding(new Insets(20));

        // Tips section
        Label tipsTitle = new Label("💡 Tips for Filing Complaints");
        tipsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        tipsTitle.setTextFill(Color.web(AZURE_PRIMARY));

        VBox tipsBox = new VBox(10);
        tipsBox.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + AZURE_PALE + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 123, 255, 0.1), 5, 0, 0, 2);"
        );
        tipsBox.setPadding(new Insets(15));

        String[] tips = {
                "• Be specific about the time and location",
                "• Include all relevant details",
                "• Use clear and concise language",
                "• Select the appropriate priority level",
                "• Keep a record of your complaint ID"
        };

        for (String tip : tips) {
            Label tipLabel = new Label(tip);
            tipLabel.setFont(Font.font("Segoe UI", 12));
            tipLabel.setTextFill(Color.web(AZURE_TEXT));
            tipLabel.setWrapText(true);
            tipsBox.getChildren().add(tipLabel);
        }

        // Statistics information section
        Label statsInfoTitle = new Label("📊 Statistics Information");
        statsInfoTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        statsInfoTitle.setTextFill(Color.web(AZURE_PRIMARY));

        VBox statsInfoBox = new VBox(10);
        statsInfoBox.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-border-color: " + AZURE_PALE + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 123, 255, 0.1), 5, 0, 0, 2);"
        );
        statsInfoBox.setPadding(new Insets(15));

        Label statsInfoLabel = new Label("You can view detailed statistics by clicking the 'View Statistics' button. This will show you complaint distribution across stations, buses, and trains.");
        statsInfoLabel.setFont(Font.font("Segoe UI", 12));
        statsInfoLabel.setTextFill(Color.web(AZURE_TEXT));
        statsInfoLabel.setWrapText(true);

        statsInfoBox.getChildren().add(statsInfoLabel);

        // Add all sections to sidebar
        sidebar.getChildren().addAll(
                tipsTitle, tipsBox,
                statsInfoTitle, statsInfoBox
        );

        // Add slide-in animation for sidebar
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(600), sidebar);
        slideIn.setFromX(300);
        slideIn.setToX(0);
        slideIn.setDelay(Duration.millis(400));
        slideIn.play();

        return sidebar;
    }
    /**
     * Creates a footer with version and copyright information
     *
     * @return HBox containing the footer content
     */
    private static HBox createFooter() {
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(15, 20, 15, 20));
        footer.setStyle("-fx-background-color: " + AZURE_DARK + ";");

        Label versionLabel = new Label("Transportation Complaint System v2.0 | © 2024 Transport Authority");
        versionLabel.setFont(Font.font("Segoe UI", 12));
        versionLabel.setTextFill(Color.web(WHITE));

        footer.getChildren().add(versionLabel);

        return footer;
    }
}