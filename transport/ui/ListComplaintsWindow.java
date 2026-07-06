package transport.ui;

import javafx.geometry.VPos;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;
import transport.control.ComplaintController;
import transport.core.Complaint;
import transport.core.Suspendable;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * ListComplaintsWindow
 *
 * This class represents the main UI window for the Complaints Management System.
 * It displays a list of all complaints and provides filtering, viewing, and management capabilities.
 * The window includes:
 * - A list view of all complaints
 * - Detailed view of selected complaints
 * - Filtering and search options
 * - Service suspension status and management
 */
public class ListComplaintsWindow {
    // Static collection to store all complaints
    public static ArrayList<Complaint> complaints = new ArrayList<>();

    // Window constants
    private static final String WINDOW_TITLE = "Complaints Management";

    // Filter options for complaint categorization
    private static final String[] FILTER_OPTIONS = {"All Complaints", "Technical", "Payment", "Service", "Staff", "Safety", "Other"};

    // Filter options for service status
    private static final String[] STATUS_OPTIONS = {"All", "Suspended Services Only", "Active Services Only"};

    // Azure color scheme constants for professional UI appearance
    private static final String PRIMARY_DARK = "#001F3F";        // Darkest azure for depth
    private static final String PRIMARY_COLOR = "#007ACC";       // Main azure blue
    private static final String PRIMARY_LIGHT = "#1E90FF";       // Lighter azure
    private static final String PRIMARY_ACCENT = "#00BFFF";      // Bright azure accent
    private static final String SECONDARY_COLOR = "#0099CC";     // Secondary azure
    private static final String ACCENT_COLOR = "#87CEEB";        // Light azure accent
    private static final String TEXT_COLOR = "#003366";          // Dark azure text
    private static final String LIGHT_TEXT = "#FFFFFF";          // Light text
    private static final String BACKGROUND_COLOR = "#F0F8FF";    // Alice blue background
    private static final String CARD_BG = "#FFFFFF";             // White for cards
    private static final String SUSPENDED_COLOR = "#FF4444";     // Red for suspended services
    /**
     * Creates a custom vertical navigation panel with up/down buttons
     * This should be added to your main layout
     *
     * @return VBox containing the navigation panel
     */
    private static VBox createNavigationPanel() {
        // Create main container for navigation panel
        VBox navPanel = new VBox();
        navPanel.setAlignment(Pos.CENTER);
        navPanel.setStyle(
                "-fx-background-color: #EFEFEF;" +
                        "-fx-border-color: #CCCCCC;" +
                        "-fx-border-width: 0 0 0 1px;"
        );

        // Create up arrow button
        Button upButton = new Button("▲");
        upButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 8px 0px;" +
                        "-fx-min-width: 25px;" +
                        "-fx-font-size: 11px;"
        );

        // Create scrollbar track
        Rectangle scrollTrack = new Rectangle(8, 600);
        scrollTrack.setFill(Color.web("#EFEFEF"));
        scrollTrack.setStroke(Color.web("#DDDDDD"));
        scrollTrack.setStrokeWidth(1);
        scrollTrack.setArcWidth(4);
        scrollTrack.setArcHeight(4);

        // Create scrollbar thumb
        Rectangle scrollThumb = new Rectangle(6, 100);
        scrollThumb.setFill(Color.web("#CCCCCC"));
        scrollThumb.setArcWidth(3);
        scrollThumb.setArcHeight(3);
        scrollThumb.setEffect(new DropShadow(2, Color.web("#88888833")));

        // Make thumb draggable
        final double[] dragDelta = new double[1];

        scrollThumb.setOnMousePressed(event -> {
            dragDelta[0] = event.getY();
        });

        scrollThumb.setOnMouseDragged(event -> {
            double newY = event.getSceneY() - dragDelta[0];

            // Constrain to track bounds
            if (newY < 0) newY = 0;
            if (newY > scrollTrack.getHeight() - scrollThumb.getHeight()) {
                newY = scrollTrack.getHeight() - scrollThumb.getHeight();
            }

            scrollThumb.setTranslateY(newY);

            // Calculate scroll percentage
            double scrollPercent = newY / (scrollTrack.getHeight() - scrollThumb.getHeight());

            // You can adjust the scrolling of your content here
            // For example, if you have a ScrollPane:
            // yourScrollPane.setVvalue(scrollPercent);
        });

        // Style changes on hover
        scrollThumb.setOnMouseEntered(e -> {
            scrollThumb.setFill(Color.web("#AAAAAA"));
        });

        scrollThumb.setOnMouseExited(e -> {
            scrollThumb.setFill(Color.web("#CCCCCC"));
        });

        // Create down arrow button
        Button downButton = new Button("▼");
        downButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 8px 0px;" +
                        "-fx-min-width: 25px;" +
                        "-fx-font-size: 11px;"
        );

        // Setup button actions
        upButton.setOnAction(e -> {
            // Move thumb up
            double currentY = scrollThumb.getTranslateY();
            double newY = Math.max(0, currentY - 20);
            scrollThumb.setTranslateY(newY);

            // Calculate new scroll percentage
            double scrollPercent = newY / (scrollTrack.getHeight() - scrollThumb.getHeight());

            // You can adjust your content scroll here
            // yourScrollPane.setVvalue(scrollPercent);
        });

        downButton.setOnAction(e -> {
            // Move thumb down
            double currentY = scrollThumb.getTranslateY();
            double newY = Math.min(scrollTrack.getHeight() - scrollThumb.getHeight(), currentY + 20);
            scrollThumb.setTranslateY(newY);

            // Calculate new scroll percentage
            double scrollPercent = newY / (scrollTrack.getHeight() - scrollThumb.getHeight());

            // You can adjust your content scroll here
            // yourScrollPane.setVvalue(scrollPercent);
        });

        // Create a StackPane to hold track and thumb
        StackPane scrollPane = new StackPane();
        scrollPane.getChildren().addAll(scrollTrack, scrollThumb);
        scrollPane.setAlignment(Pos.TOP_CENTER);
        scrollPane.setPadding(new Insets(0, 5, 0, 5));

        // Add all elements to navigation panel
        navPanel.getChildren().addAll(upButton, scrollPane, downButton);

        return navPanel;
    }
    /**
     * Displays the Complaints Management window
     * Creates and configures the UI components and layout
     */
    public static void display() {
        // Create and configure the main window
        Stage window = new Stage();
        window.setTitle(WINDOW_TITLE);
        window.setMinWidth(900);
        window.setMinHeight(700);

        // Create an observable list backed by our complaints collection
        ObservableList<Complaint> complaintList = FXCollections.observableArrayList(complaints);

        // Create a filtered list wrapper to enable dynamic filtering
        FilteredList<Complaint> filteredComplaints = new FilteredList<>(complaintList, p -> true);

        // Create list view to display complaints
        ListView<Complaint> listView = new ListView<>(filteredComplaints);
        listView.setCellFactory(lv -> new ComplaintListCell());  // Custom cell rendering

        // Create ScrollPane to wrap ListView
        ScrollPane listScrollPane = new ScrollPane(listView);
        listScrollPane.setFitToWidth(true);
        listScrollPane.setFitToHeight(true);
        listScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS); // Always show vertical scrollbar
        listScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // Never show horizontal scrollbar
        listScrollPane.getStyleClass().add("complaints-scroll-pane");

        // Create the detail pane that shows information about selected complaints
        VBox detailPane = createDetailPane();

        // Create filter controls for complaint filtering
        VBox filterControls = createFilterControls(filteredComplaints);

        // Create the enhanced header bar with gradient and title
        StackPane header = createEnhancedHeader();

        // Create main layout using BorderPane
        BorderPane mainLayout = new BorderPane();
        mainLayout.setTop(header);
        mainLayout.setStyle("-fx-background-color: " + BACKGROUND_COLOR + ";");

        // Configure center area with list and details using SplitPane
        SplitPane centerPane = new SplitPane();
        centerPane.getItems().addAll(listScrollPane, detailPane); // Use scrollPane instead of directly using listView
        centerPane.setDividerPositions(0.4);  // 40% for list, 60% for details

        // Style the SplitPane
        centerPane.setStyle("-fx-background-color: " + BACKGROUND_COLOR + ";");

        // Add filter controls above the center split pane
        VBox centerContent = new VBox(10);
        centerContent.setPadding(new Insets(10));
        centerContent.getChildren().addAll(filterControls, centerPane);
        mainLayout.setCenter(centerContent);

        // Create custom vertical scrollbar navigation panel
        VBox customScrollNav = createNavigationPanel();

        // Add the custom navigation panel to the right side of the layout
        // mainLayout.setRight(customScrollNav); // Commented out as we're using the built-in ScrollPane instead

        // Add selection listener to update detail pane when a complaint is selected
        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            updateDetailPane(detailPane, newVal);
        });

        // Apply CSS styling to the scene
        Scene scene = new Scene(mainLayout, 900, 700);
        scene.getStylesheets().add(createStylesheet());

        window.setScene(scene);
        window.show();

        // Add fade-in animation for the entire window
        FadeTransition windowFadeIn = new FadeTransition(Duration.millis(800), mainLayout);
        windowFadeIn.setFromValue(0.3);
        windowFadeIn.setToValue(1.0);
        windowFadeIn.play();

        // Use Platform.runLater to ensure UI is fully loaded before selecting first item
        Platform.runLater(() -> {
            if (!listView.getItems().isEmpty()) {
                listView.getSelectionModel().select(0);  // Select first complaint by default
            }
        });

        // Process all complaints and enforce suspension rules during window initialization
        Suspendable.processAllComplaints();
        Suspendable.enforceSuspensionThreshold();
    }

    /**
     * Creates an enhanced header section with gradient background and animations
     *
     * @return StackPane containing the styled header with effects
     */
    private static StackPane createEnhancedHeader() {
        StackPane headerPane = new StackPane();
        headerPane.setMinHeight(120);

        // Create gradient background for header
        Rectangle headerBg = new Rectangle(0, 0, 900, 120);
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
        headerShadow.setRadius(8);
        headerBg.setEffect(headerShadow);

        // Create and style the main header text
        Text title = new Text(WINDOW_TITLE);
        title.setFont(Font.font("Montserrat", FontWeight.BOLD, 26));
        title.setFill(Color.WHITE);

        // Create and style the subheader text
        Text subheader = new Text("Advanced Complaint Management System");
        subheader.setFont(Font.font("Montserrat", FontWeight.NORMAL, 16));
        subheader.setFill(Color.WHITE);

        // Add a subtle glow effect to header text
        Glow glow = new Glow(0.3);
        title.setEffect(glow);

        // Combine header elements into a container
        VBox headerTextBox = new VBox(5, title, subheader);
        headerTextBox.setAlignment(Pos.CENTER);

        // Add all elements to header pane
        headerPane.getChildren().addAll(headerBg, headerTextBox);

        return headerPane;
    }

    /**
     * Creates filter controls for filtering the complaints list
     *
     * @param filteredList The FilteredList to apply predicates to
     * @return VBox containing all filter controls
     */
    private static VBox createFilterControls(FilteredList<Complaint> filteredList) {
        // Create container for filter controls with card styling
        VBox filterCard = new VBox(15);
        filterCard.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: " + ACCENT_COLOR + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 122, 204, 0.15), 8, 0, 0, 2);"
        );
        filterCard.setPadding(new Insets(20));

        // Create section title
        Label filterTitle = new Label("Filter & Search");
        filterTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        filterTitle.setStyle("-fx-text-fill: " + PRIMARY_COLOR + ";");

        // Create filter controls container
        HBox filterBox = new HBox(10);
        filterBox.setPadding(new Insets(10, 0, 10, 0));
        filterBox.setAlignment(Pos.CENTER_LEFT);

        // Create type filter components
        Label filterLabel = createStyledLabel("Filter by:");
        ComboBox<String> filterCombo = createStyledComboBox();
        filterCombo.getItems().addAll(FILTER_OPTIONS);
        filterCombo.setValue(FILTER_OPTIONS[0]);  // Default to "All Complaints"

        // Create transport filter components
        Label transportLabel = createStyledLabel("Transport:");
        ComboBox<String> transportCombo = createStyledComboBox();
        transportCombo.setPromptText("All Transports");
        transportCombo.getItems().addAll(
                "Bus1", "Bus2", "Bus3", "Bus4", "Bus5",
                "Train1", "Train2", "Train3", "Train4", "Train5"
        );
        transportCombo.setValue(null);  // Default to no specific transport filter

        // Create station filter components
        Label stationLabel = createStyledLabel("Station:");
        ComboBox<String> stationCombo = createStyledComboBox();
        stationCombo.setPromptText("All Stations");
        stationCombo.getItems().addAll(
                "Station1", "Station2", "Station3", "Station4", "Station5"
        );
        stationCombo.setValue(null);  // Default to no specific station filter

        // Create status filter components
        Label statusLabel = createStyledLabel("Status:");
        ComboBox<String> statusCombo = createStyledComboBox();
        statusCombo.getItems().addAll(STATUS_OPTIONS);
        statusCombo.setValue(STATUS_OPTIONS[0]);  // Default to "All" status

        // Create search field
        TextField searchField = createStyledTextField("Search complaints...");
        searchField.setPrefWidth(250);

        // Create refresh button
        Button refreshButton = createStyledButton("Refresh");

        // Define array wrappers to hold current filter values
        // These are used as final references that can be modified within lambda expressions
        final String[] currentFilter = {FILTER_OPTIONS[0]};
        final String[] currentSearch = {""};
        final String[] currentTransport = {null};
        final String[] currentStation = {null};
        final String[] currentStatus = {STATUS_OPTIONS[0]};

        // Helper method to update the filter predicate based on all current criteria
        Runnable updateFilterPredicate = () -> {
            String filter = currentFilter[0];
            String search = currentSearch[0];
            String transport = currentTransport[0];
            String station = currentStation[0];
            String status = currentStatus[0];

            // Set the predicate that determines which complaints are displayed
            filteredList.setPredicate(complaint -> {
                // Filter by complaint type
                boolean matchesType = filter.equals(FILTER_OPTIONS[0]) || complaint.getType().equals(filter);

                // Filter by transport
                boolean matchesTransport = transport == null ||
                        transport.equals(complaint.getTransportMethod());

                // Filter by station
                boolean matchesStation = station == null ||
                        station.equals(complaint.getStation());

                // Filter by status of the service
                boolean matchesStatus = true;
                if (status.equals(STATUS_OPTIONS[1])) { // "Suspended Services Only"
                    // Check if this complaint's transport or station is suspended
                    matchesStatus = isEntitySuspended(complaint.getTransportMethod()) ||
                            isEntitySuspended(complaint.getStation());
                } else if (status.equals(STATUS_OPTIONS[2])) { // "Active Services Only"
                    // Check if this complaint's transport and station are active
                    boolean transportActive = complaint.getTransportMethod() == null ||
                            !isEntitySuspended(complaint.getTransportMethod());
                    boolean stationActive = complaint.getStation() == null ||
                            !isEntitySuspended(complaint.getStation());
                    matchesStatus = transportActive && stationActive;
                }

                // Filter by search text
                boolean matchesSearch = search.isEmpty() ||
                        complaint.getReporter().toLowerCase().contains(search) ||
                        complaint.getType().toLowerCase().contains(search) ||
                        String.valueOf(complaint.getId()).contains(search) ||
                        (complaint.getDescription() != null &&
                                complaint.getDescription().toLowerCase().contains(search));

                // Complaint must match ALL criteria to be displayed
                return matchesType && matchesTransport && matchesStation && matchesStatus && matchesSearch;
            });
        };

        // Set up filter action for type
        filterCombo.setOnAction(e -> {
            currentFilter[0] = filterCombo.getValue();
            updateFilterPredicate.run();
        });

        // Set up filter action for transport
        transportCombo.setOnAction(e -> {
            currentTransport[0] = transportCombo.getValue();
            updateFilterPredicate.run();
        });

        // Set up filter action for station
        stationCombo.setOnAction(e -> {
            currentStation[0] = stationCombo.getValue();
            updateFilterPredicate.run();
        });

        // Set up filter action for status
        statusCombo.setOnAction(e -> {
            currentStatus[0] = statusCombo.getValue();
            updateFilterPredicate.run();
        });

        // Set up search functionality with live filtering
        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            currentSearch[0] = newValue.toLowerCase();  // Convert to lowercase for case-insensitive search
            updateFilterPredicate.run();
        });

        // Configure refresh button to reset all filters
        refreshButton.setOnAction(e -> {
            // Reset all filter controls to defaults
            filterCombo.setValue(FILTER_OPTIONS[0]);
            transportCombo.setValue(null);
            stationCombo.setValue(null);
            statusCombo.setValue(STATUS_OPTIONS[0]);
            searchField.clear();

            // Reset all filter variables
            currentFilter[0] = FILTER_OPTIONS[0];
            currentTransport[0] = null;
            currentStation[0] = null;
            currentStatus[0] = STATUS_OPTIONS[0];
            currentSearch[0] = "";

            // Show all complaints
            filteredList.setPredicate(p -> true);

            // Add refresh animation
            FadeTransition refreshAnim = new FadeTransition(Duration.millis(300), filterCard);
            refreshAnim.setFromValue(0.7);
            refreshAnim.setToValue(1.0);
            refreshAnim.play();
        });

        // Create a layout with two rows of controls for better organization
        HBox filterRow1 = new HBox(10);
        filterRow1.getChildren().addAll(filterLabel, filterCombo, transportLabel, transportCombo);

        HBox filterRow2 = new HBox(10);
        filterRow2.getChildren().addAll(stationLabel, stationCombo, statusLabel, statusCombo, searchField, refreshButton);

        VBox filterRows = new VBox(10);
        filterRows.getChildren().addAll(filterRow1, filterRow2);

        filterCard.getChildren().addAll(filterTitle, filterRows);

        // Add fade-in animation for filter controls
        FadeTransition filterFadeIn = new FadeTransition(Duration.millis(600), filterCard);
        filterFadeIn.setFromValue(0);
        filterFadeIn.setToValue(1);
        filterFadeIn.setDelay(Duration.millis(200));
        filterFadeIn.play();

        return filterCard;
    }

    /**
     * Creates styled label with azure theme
     */
    private static Label createStyledLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-weight: bold; " +
                        "-fx-font-size: 13px; " +
                        "-fx-text-fill: " + PRIMARY_COLOR + ";"
        );
        return label;
    }

    /**
     * Creates styled combo box with azure theme and focus effects
     */
    private static ComboBox<String> createStyledComboBox() {
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.setStyle(
                "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;" +
                        "-fx-border-color: " + ACCENT_COLOR + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 4;" +
                        "-fx-font-size: 13px;"
        );
        comboBox.setPrefWidth(150);
        comboBox.setPrefHeight(32);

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
                                "-fx-border-color: " + ACCENT_COLOR + ";" +
                                "-fx-border-width: 1px;" +
                                "-fx-padding: 4;" +
                                "-fx-font-size: 13px;"
                );
            }
        });

        return comboBox;
    }

    /**
     * Creates styled text field with azure theme and focus effects
     */
    private static TextField createStyledTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(
                "-fx-background-radius: 5;" +
                        "-fx-border-radius: 5;" +
                        "-fx-border-color: " + ACCENT_COLOR + ";" +
                        "-fx-border-width: 1px;" +
                        "-fx-padding: 8 12 8 12;" +
                        "-fx-font-size: 13px;"
        );
        field.setPrefHeight(32);

        // Add focus effects for better user feedback
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle(
                        "-fx-background-radius: 5;" +
                                "-fx-border-radius: 5;" +
                                "-fx-border-color: " + PRIMARY_ACCENT + ";" +
                                "-fx-border-width: 1.5px;" +
                                "-fx-padding: 8 12 8 12;" +
                                "-fx-font-size: 13px;" +
                                "-fx-effect: dropshadow(gaussian, " + PRIMARY_LIGHT + "33, 4, 0, 0, 0);"
                );
            } else {
                field.setStyle(
                        "-fx-background-radius: 5;" +
                                "-fx-border-radius: 5;" +
                                "-fx-border-color: " + ACCENT_COLOR + ";" +
                                "-fx-border-width: 1px;" +
                                "-fx-padding: 8 12 8 12;" +
                                "-fx-font-size: 13px;"
                );
            }
        });
        return field;
    }

    /**
     * Creates styled button with azure theme and hover effects
     */
    private static Button createStyledButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: linear-gradient(to right, " + PRIMARY_COLOR + ", " + PRIMARY_ACCENT + ");" +
                        "-fx-text-fill: " + LIGHT_TEXT + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 8 16 8 16;"
        );

        // Add drop shadow for 3D effect
        DropShadow buttonShadow = new DropShadow();
        buttonShadow.setColor(Color.web(PRIMARY_DARK));
        buttonShadow.setOffsetY(2);
        buttonShadow.setRadius(4);
        button.setEffect(buttonShadow);

        // Add hover effects
        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(to right, " + PRIMARY_LIGHT + ", " + PRIMARY_ACCENT + ");" +
                            "-fx-text-fill: " + LIGHT_TEXT + ";" +
                            "-fx-font-size: 13px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;" +
                            "-fx-background-radius: 20;" +
                            "-fx-padding: 8 16 8 16;"
            );
            buttonShadow.setRadius(6);
            button.setEffect(buttonShadow);
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: linear-gradient(to right, " + PRIMARY_COLOR + ", " + PRIMARY_ACCENT + ");" +
                            "-fx-text-fill: " + LIGHT_TEXT + ";" +
                            "-fx-font-size: 13px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;" +
                            "-fx-background-radius: 20;" +
                            "-fx-padding: 8 16 8 16;"
            );
            buttonShadow.setRadius(4);
            button.setEffect(buttonShadow);
        });

        return button;
    }

    /**
     * Checks if a transport or station entity is suspended
     *
     * @param entityId The ID of the entity to check
     * @return true if the entity is suspended, false otherwise
     */
    private static boolean isEntitySuspended(String entityId) {
        // Return early if the entity ID is null or empty
        if (entityId == null || entityId.isEmpty()) {
            return false;
        }

        // Get lists of suspended transports and stations from the controller
        List<Suspendable> suspendedTransports = ComplaintController.getSuspendedTransports();
        List<Suspendable> suspendedStations = ComplaintController.getSuspendedStations();

        // Check suspended transports list
        for (Suspendable transport : suspendedTransports) {
            if (transport.getId().equals(entityId)) {
                return true;
            }
        }

        // Check suspended stations list
        for (Suspendable station : suspendedStations) {
            if (station.getId().equals(entityId)) {
                return true;
            }
        }

        return false;  // Not found in any suspended lists
    }
    /**
     * Creates the detail pane that shows information about a selected complaint
     *
     * @return VBox containing the detail pane structure
     */
    private static VBox createDetailPane() {
        VBox detailPane = new VBox(15);
        detailPane.setPadding(new Insets(20));
        detailPane.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 0;" +
                        "-fx-border-radius: 0;" +
                        "-fx-border-color: #0099e6;" +
                        "-fx-border-width: 1px 0 0 0;" +  // Only top border
                        "-fx-effect: dropshadow(gaussian, rgba(0, 122, 204, 0.1), 4, 0, 0, 1);"
        );

        // Add title for the details section
        Text title = new Text("Complete Complaint Details");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setFill(Color.web("#0086cc"));

        // Add placeholder text for when no complaint is selected
        Label placeholder = new Label("Select a complaint to view details");
        placeholder.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: bold;");

        detailPane.getChildren().addAll(title, placeholder);

        // Add fade-in animation for detail pane
        FadeTransition detailFadeIn = new FadeTransition(Duration.millis(400), detailPane);
        detailFadeIn.setFromValue(0);
        detailFadeIn.setToValue(1);
        detailFadeIn.setDelay(Duration.millis(200));
        detailFadeIn.play();

        return detailPane;
    }

    /**
     * Updates the detail pane with information about the selected complaint
     *
     * @param detailPane The VBox container for the detail pane
     * @param complaint The selected complaint to display
     */
    private static void updateDetailPane(VBox detailPane, Complaint complaint) {
        // Clear existing content
        detailPane.getChildren().clear();

        // Add title for the details section
        Text title = new Text("Complete Complaint Details");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setFill(Color.web("#0086cc"));
        detailPane.getChildren().add(title);

        if (complaint == null) {
            // No complaint selected - show placeholder
            Label placeholder = new Label("Select a complaint to view details");
            placeholder.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: bold;");
            detailPane.getChildren().add(placeholder);
            return;
        }

        // Create grid for complaint details - similar to the picture layout
        GridPane detailGrid = new GridPane();
        detailGrid.setHgap(10);
        detailGrid.setVgap(15);
        detailGrid.setPadding(new Insets(15, 0, 10, 0));

        // Add all fields in grid format as shown in the picture
        int row = 0;

        // Complaint ID
        addDetailField(detailGrid, "Complaint ID:", String.valueOf(complaint.getId()), row++);

        // Reporter Name
        addDetailField(detailGrid, "Reporter Name:", complaint.getReporter(), row++);

        // Complaint Type
        addDetailField(detailGrid, "Complaint Type:", complaint.getType(), row++);

        // Date Submitted
        addDetailField(detailGrid, "Date Submitted:", complaint.getDate().toString(), row++);

        // Transport Method
        addDetailField(detailGrid, "Transport Method:",
                complaint.getTransportMethod() != null ? complaint.getTransportMethod() : "N/A", row++);

        // Station
        addDetailField(detailGrid, "Station:",
                complaint.getStation() != null ? complaint.getStation() : "N/A", row++);

        // Description label
        Label descLabel = new Label("Description:");
        descLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        detailGrid.add(descLabel, 0, row);
        GridPane.setValignment(descLabel, VPos.TOP);

        // Description text area with blue border like in the picture
        TextArea descriptionArea = new TextArea(complaint.getDescription() != null ?
                complaint.getDescription() : "No description provided");
        descriptionArea.setEditable(false);
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefRowCount(5);
        descriptionArea.setPrefColumnCount(30);
        descriptionArea.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #0099e6;" +
                        "-fx-border-radius: 4;" +
                        "-fx-font-size: 13px;"
        );
        detailGrid.add(descriptionArea, 1, row++);

        // Service Status section with light blue background like in the picture
        Label statusSectionLabel = new Label("Service Status");
        statusSectionLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #0086cc;");
        detailGrid.add(statusSectionLabel, 0, row++, 2, 1);

        // Add light blue background panel for status
        VBox statusPanel = new VBox(10);
        statusPanel.setPadding(new Insets(10));
        statusPanel.setStyle("-fx-background-color: #e6f7ff; -fx-background-radius: 4;");
        detailGrid.add(statusPanel, 0, row++, 2, 1);

        // Transport Status with green pill
        HBox transportStatusRow = new HBox(10);
        transportStatusRow.setAlignment(Pos.CENTER_LEFT);
        Label transportStatusLabel = new Label("Transport Status:");
        transportStatusLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Create status pill like in the image
        Label transportStatusValue = new Label("ACTIVE");
        transportStatusValue.setPadding(new Insets(2, 10, 2, 10));
        transportStatusValue.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20;"
        );

        transportStatusRow.getChildren().addAll(transportStatusLabel, transportStatusValue);
        statusPanel.getChildren().add(transportStatusRow);

        // Station Status with green pill
        HBox stationStatusRow = new HBox(10);
        stationStatusRow.setAlignment(Pos.CENTER_LEFT);
        Label stationStatusLabel = new Label("Station Status:");
        stationStatusLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Create status pill like in the image
        Label stationStatusValue = new Label("ACTIVE");
        stationStatusValue.setPadding(new Insets(2, 10, 2, 10));
        stationStatusValue.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20;"
        );

        stationStatusRow.getChildren().addAll(stationStatusLabel, stationStatusValue);
        statusPanel.getChildren().add(stationStatusRow);

        // Close button at the bottom center
        Button closeButton = new Button("Close");
        closeButton.setStyle(
                "-fx-background-color: #0099e6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 4;"
        );
        closeButton.setOnAction(e -> {
            // Handle close action (could be a reference back to main window)
            // This would typically hide a popup or navigate back
        });

        // Center the close button
        HBox buttonBox = new HBox(closeButton);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20, 0, 10, 0));

        // Add all components to the detail pane
        detailPane.getChildren().addAll(detailGrid, buttonBox);

        // Add fade-in animation for detail content
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), detailGrid);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    /**
     * Helper method to add a field row to the detail grid
     *
     * @param grid The GridPane to add the field to
     * @param labelText The label text
     * @param value The value text
     * @param rowIndex The row index to add at
     */
    private static void addDetailField(GridPane grid, String labelText, String value, int rowIndex) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-text-fill: #2c3e50;");

        grid.add(label, 0, rowIndex);
        grid.add(valueLabel, 1, rowIndex);
    }
    /**
     * Creates a detail section with a styled header
     *
     * @param sectionTitle The title for the section
     * @return VBox containing the section with styled header
     */
    private static VBox createDetailSection(String sectionTitle) {
        VBox section = new VBox(8);
        section.setPadding(new Insets(10, 0, 10, 0));

        // Create section header
        Text header = new Text(sectionTitle);
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        header.setFill(Color.web(PRIMARY_COLOR));

        // Add separator line
        Rectangle separator = new Rectangle(0, 1);
        separator.setFill(Color.web(ACCENT_COLOR));
        separator.widthProperty().bind(section.widthProperty());

        section.getChildren().addAll(header, separator);
        return section;
    }

    /**
     * Creates a detail row with label and value
     *
     * @param label The label text
     * @param value The value text
     * @return HBox containing the formatted row
     */
    private static HBox createDetailRow(String label, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label labelText = new Label(label);
        labelText.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + TEXT_COLOR + ";"
        );
        labelText.setPrefWidth(120);

        Label valueText = new Label(value);
        valueText.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + TEXT_COLOR + ";"
        );
        valueText.setWrapText(true);

        row.getChildren().addAll(labelText, valueText);
        return row;
    }

    /**
     * Creates a status indicator with colored background
     *
     * @param label The status label
     * @param status The status text
     * @param isSuspended Whether the status indicates suspension
     * @return HBox containing the status indicator
     */
    private static HBox createStatusIndicator(String label, String status, boolean isSuspended) {
        HBox statusBox = new HBox(10);
        statusBox.setAlignment(Pos.CENTER_LEFT);

        Label labelText = new Label(label);
        labelText.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + TEXT_COLOR + ";"
        );
        labelText.setPrefWidth(120);

        Label statusLabel = new Label(status);
        statusLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-color: " + (isSuspended ? SUSPENDED_COLOR : "#4CAF50") + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 4 8 4 8;"
        );

        statusBox.getChildren().addAll(labelText, statusLabel);
        return statusBox;
    }

    /**
     * Shows a full complaint dialog with all details
     *
     * @param complaint The complaint to display
     */
    private static void showFullComplaintDialog(Complaint complaint) {
        Stage dialog = new Stage();
        dialog.setTitle("Full Complaint Report - ID: " + complaint.getId());
        dialog.setMinWidth(500);
        dialog.setMinHeight(400);

        VBox dialogContent = new VBox(15);
        dialogContent.setPadding(new Insets(20));
        dialogContent.setStyle("-fx-background-color: " + BACKGROUND_COLOR + ";");

        // Create header
        Text header = new Text("Complete Complaint Details");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        header.setFill(Color.web(PRIMARY_COLOR));

        // Create detailed information
        VBox details = new VBox(10);
        details.getChildren().addAll(
                createDetailRow("Complaint ID:", String.valueOf(complaint.getId())),
                createDetailRow("Reporter Name:", complaint.getReporter()),
                createDetailRow("Complaint Type:", complaint.getType()),
                createDetailRow("Date Submitted:", complaint.getDate().toString()),
                createDetailRow("Transport Method:", complaint.getTransportMethod() != null ? complaint.getTransportMethod() : "Not Specified"),
                createDetailRow("Station:", complaint.getStation() != null ? complaint.getStation() : "Not Specified")
        );

        // Add description section
        Text descLabel = new Text("Description:");
        descLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        descLabel.setFill(Color.web(TEXT_COLOR));

        TextArea fullDescription = new TextArea(complaint.getDescription() != null ? complaint.getDescription() : "No description provided");
        fullDescription.setEditable(false);
        fullDescription.setWrapText(true);
        fullDescription.setPrefRowCount(8);
        fullDescription.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: " + ACCENT_COLOR + ";" +
                        "-fx-border-radius: 5;" +
                        "-fx-font-size: 13px;"
        );

        // Add status information
        VBox statusSection = createDetailSection("Service Status");
        boolean transportSuspended = complaint.getTransportMethod() != null &&
                isEntitySuspended(complaint.getTransportMethod());
        boolean stationSuspended = complaint.getStation() != null &&
                isEntitySuspended(complaint.getStation());

        statusSection.getChildren().addAll(
                createStatusIndicator("Transport Status:",
                        transportSuspended ? "SUSPENDED" : "ACTIVE", transportSuspended),
                createStatusIndicator("Station Status:",
                        stationSuspended ? "SUSPENDED" : "ACTIVE", stationSuspended)
        );

        // Close button
        Button closeButton = createStyledButton("Close");
        closeButton.setOnAction(e -> dialog.close());

        HBox buttonBox = new HBox();
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().add(closeButton);

        dialogContent.getChildren().addAll(header, details, descLabel, fullDescription, statusSection, buttonBox);

        ScrollPane scrollPane = new ScrollPane(dialogContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: " + BACKGROUND_COLOR + "; -fx-border-color: transparent;");

        Scene dialogScene = new Scene(scrollPane, 600, 500);
        dialog.setScene(dialogScene);
        dialog.show();

        // Add fade-in animation
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), dialogContent);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    /**
     * Exports a complaint to a text file
     *
     * @param complaint The complaint to export
     */
    private static void exportComplaintToFile(Complaint complaint) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Complaint");
        fileChooser.setInitialFileName("complaint_" + complaint.getId() + ".txt");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );

        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write("=== COMPLAINT REPORT ===\n\n");
                writer.write("Complaint ID: " + complaint.getId() + "\n");
                writer.write("Reporter: " + complaint.getReporter() + "\n");
                writer.write("Type: " + complaint.getType() + "\n");
                writer.write("Date: " + complaint.getDate().toString() + "\n");
                writer.write("Transport: " + (complaint.getTransportMethod() != null ? complaint.getTransportMethod() : "Not Specified") + "\n");
                writer.write("Station: " + (complaint.getStation() != null ? complaint.getStation() : "Not Specified") + "\n\n");
                writer.write("Description:\n");
                writer.write(complaint.getDescription() != null ? complaint.getDescription() : "No description provided");
                writer.write("\n\n=== STATUS INFORMATION ===\n");

                boolean transportSuspended = complaint.getTransportMethod() != null &&
                        isEntitySuspended(complaint.getTransportMethod());
                boolean stationSuspended = complaint.getStation() != null &&
                        isEntitySuspended(complaint.getStation());

                writer.write("Transport Status: " + (transportSuspended ? "SUSPENDED" : "ACTIVE") + "\n");
                writer.write("Station Status: " + (stationSuspended ? "SUSPENDED" : "ACTIVE") + "\n");
                writer.write("\nReport generated: " + java.time.LocalDateTime.now().toString() + "\n");

                // Show success message
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Export Successful");
                alert.setHeaderText(null);
                alert.setContentText("Complaint exported successfully to: " + file.getAbsolutePath());
                alert.showAndWait();

            } catch (IOException e) {
                // Show error message
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Export Failed");
                alert.setHeaderText(null);
                alert.setContentText("Failed to export complaint: " + e.getMessage());
                alert.showAndWait();
            }
        }
    }

    /**
     * Creates an inline CSS stylesheet for the application
     *
     * @return String containing CSS styles
     */
    private static String createStylesheet() {
        return "data:text/css," +
                ".list-view { " +
                "-fx-background-color: " + CARD_BG + "; " +
                "-fx-border-color: " + ACCENT_COLOR + "; " +
                "-fx-border-width: 1px; " +
                "-fx-border-radius: 10; " +
                "-fx-background-radius: 10; " +
                "} " +
                ".list-cell { " +
                "-fx-background-radius: 5; " +
                "-fx-border-radius: 5; " +
                "-fx-padding: 8; " +
                "} " +
                ".list-cell:selected { " +
                "-fx-background-color: " + PRIMARY_LIGHT + "; " +
                "-fx-text-fill: white; " +
                "} " +
                ".list-cell:hover { " +
                "-fx-background-color: " + ACCENT_COLOR + "; " +
                "} " +
                ".split-pane { " +
                "-fx-background-color: " + BACKGROUND_COLOR + "; " +
                "} " +
                ".split-pane .split-pane-divider { " +
                "-fx-background-color: " + ACCENT_COLOR + "; " +
                "}";
    }

    /**
     * Custom list cell for displaying complaints with enhanced formatting
     */
    private static class ComplaintListCell extends ListCell<Complaint> {
        @Override
        protected void updateItem(Complaint complaint, boolean empty) {
            super.updateItem(complaint, empty);

            if (empty || complaint == null) {
                setText(null);
                setGraphic(null);
                setStyle("");
            } else {
                // Create custom cell content
                VBox cellContent = new VBox(5);
                cellContent.setPadding(new Insets(8));

                // Create header with ID and type
                HBox header = new HBox(10);
                header.setAlignment(Pos.CENTER_LEFT);

                Label idLabel = new Label("#" + complaint.getId());
                idLabel.setStyle(
                        "-fx-font-weight: bold;" +
                                "-fx-font-size: 14px;" +
                                "-fx-text-fill: " + PRIMARY_COLOR + ";"
                );

                Label typeLabel = new Label(complaint.getType());
                typeLabel.setStyle(
                        "-fx-font-size: 11px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-color: " + SECONDARY_COLOR + ";" +
                                "-fx-background-radius: 10;" +
                                "-fx-padding: 2 6 2 6;"
                );

                header.getChildren().addAll(idLabel, typeLabel);

                // Create info line with reporter and date
                HBox infoLine = new HBox(5);
                infoLine.setAlignment(Pos.CENTER_LEFT);

                Label reporterLabel = new Label("Reporter: " + complaint.getReporter());
                reporterLabel.setStyle(
                        "-fx-font-size: 12px;" +
                                "-fx-text-fill: " + TEXT_COLOR + ";"
                );

                Label dateLabel = new Label(" | " + complaint.getDate().toString());
                dateLabel.setStyle(
                        "-fx-font-size: 11px;" +
                                "-fx-text-fill: #666666;"
                );

                infoLine.getChildren().addAll(reporterLabel, dateLabel);

                // Create transport/station info if available
                if (complaint.getTransportMethod() != null || complaint.getStation() != null) {
                    HBox transportInfo = new HBox(5);
                    transportInfo.setAlignment(Pos.CENTER_LEFT);

                    if (complaint.getTransportMethod() != null) {
                        Label transportLabel = new Label("🚌 " + complaint.getTransportMethod());
                        transportLabel.setStyle(
                                "-fx-font-size: 11px;" +
                                        "-fx-text-fill: " + (isEntitySuspended(complaint.getTransportMethod())
                                        ? SUSPENDED_COLOR : TEXT_COLOR) + ";"
                        );
                        transportInfo.getChildren().add(transportLabel);
                    }

                    if (complaint.getStation() != null) {
                        Label stationLabel = new Label("🚉 " + complaint.getStation());
                        stationLabel.setStyle(
                                "-fx-font-size: 11px;" +
                                        "-fx-text-fill: " + (isEntitySuspended(complaint.getStation())
                                        ? SUSPENDED_COLOR : TEXT_COLOR) + ";"
                        );
                        transportInfo.getChildren().add(stationLabel);
                    }

                    cellContent.getChildren().addAll(header, infoLine, transportInfo);
                } else {
                    cellContent.getChildren().addAll(header, infoLine);
                }

                setGraphic(cellContent);
                setText(null);

                // Set cell background and border styling
                setStyle(
                        "-fx-background-color: white;" +
                                "-fx-border-color: " + ACCENT_COLOR + ";" +
                                "-fx-border-width: 0 0 1 0;" +
                                "-fx-padding: 5;"
                );
            }
        }
    }
}

