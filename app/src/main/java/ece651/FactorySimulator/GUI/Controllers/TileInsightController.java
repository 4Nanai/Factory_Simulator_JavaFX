package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Buildings.Building;
import javafx.collections.ListChangeListener;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public class TileInsightController {

    @FXML
    private ScrollPane pendingScrollPane;

    @FXML
    private VBox pendingList;

    @FXML
    private ScrollPane waitingScrollPane;

    @FXML
    private VBox waitingList;

    @FXML
    private ScrollPane workingScrollPane;

    @FXML
    private VBox workingList;

    private final double MAX_SCROLL_HEIGHT = 150.0; // Maximum height limit
    private final double MIN_SCROLL_HEIGHT = 30.0;  // Minimum height
    private final double ITEM_HEIGHT = 30.0;        // Estimated height of each item
    private final double PADDING = 10.0;            // Estimated padding
    private final double MIN_CONTENT_WIDTH = 150.0; // Minimum content width
    private final double MAX_CONTENT_WIDTH = 350.0; // Maximum content width

    @FXML
    public void initialize() {
        // Set ScrollPane to fit content width
        pendingScrollPane.setFitToWidth(true);
        waitingScrollPane.setFitToWidth(true);
        workingScrollPane.setFitToWidth(true);

        // Set initial minimum height
        pendingScrollPane.setPrefHeight(MIN_SCROLL_HEIGHT);
        waitingScrollPane.setPrefHeight(MIN_SCROLL_HEIGHT);
        workingScrollPane.setPrefHeight(MIN_SCROLL_HEIGHT);

        // Disable horizontal scroll bar
        pendingScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        waitingScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        workingScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Bind listeners to dynamically adjust height
        setupDynamicHeight(pendingScrollPane, pendingList);
        setupDynamicHeight(waitingScrollPane, waitingList);
        setupDynamicHeight(workingScrollPane, workingList);
    }

    private void setupDynamicHeight(ScrollPane scrollPane, VBox contentBox) {
        // Listen for content changes and dynamically adjust ScrollPane height
        contentBox.getChildren().addListener((ListChangeListener<Node>) c -> {
            updateScrollPaneHeight(scrollPane, contentBox);
        });
    }

    private void updateScrollPaneHeight(ScrollPane scrollPane, VBox contentBox) {
        int itemCount = contentBox.getChildren().size();

        // If there are no child elements, set the minimum height
        if (itemCount == 0) {
            scrollPane.setPrefHeight(MIN_SCROLL_HEIGHT);
            return;
        }

        // If there is only one child element and it is a "None" label, set the minimum height
        if (itemCount == 1 && contentBox.getChildren().get(0) instanceof Label label) {
            if (label.getText().equals("None") || label.getText().equals("无")) {
                scrollPane.setPrefHeight(MIN_SCROLL_HEIGHT);
                return;
            }
        }

        // Calculate content height (each item's height + spacing)
        double spacing = contentBox.getSpacing();

        // Calculate the required height
        double requiredHeight = (ITEM_HEIGHT * itemCount) + (spacing * (itemCount - 1)) + PADDING;

        // Set height, but do not exceed the maximum height limit
        scrollPane.setPrefHeight(Math.min(requiredHeight, MAX_SCROLL_HEIGHT));
    }

    /**
     * Calculate and set the appropriate content width to ensure labels are fully displayed
     */
    private void updateContentWidth(VBox contentBox) {
        double maxLabelWidth = MIN_CONTENT_WIDTH;

        // Iterate through all child elements to find the widest label
        for (Node node : contentBox.getChildren()) {
            if (node instanceof Label label) {

                // Calculate the preferred width of the label (based on its text content)
                label.setWrapText(false); // Ensure text does not wrap to get the actual width
                label.setMinWidth(Label.USE_PREF_SIZE);
                label.setMaxWidth(Double.MAX_VALUE);

                // Get the preferred width of the label
                double labelWidth = label.prefWidth(-1) + 20; // Add some extra space

                if (labelWidth > maxLabelWidth) {
                    maxLabelWidth = labelWidth;
                }
            }
        }

        // Limit the maximum width
        maxLabelWidth = Math.min(maxLabelWidth, MAX_CONTENT_WIDTH);

        // Set the width of the VBox
        contentBox.setPrefWidth(maxLabelWidth);

        // For each label, set the maximum width to allow text wrapping
        for (Node node : contentBox.getChildren()) {
            if (node instanceof Label) {
                Label label = (Label) node;
                label.setMaxWidth(maxLabelWidth - 10); // Subtract some margin
                label.setWrapText(true); // Allow text wrapping
            }
        }
    }

    public void setBuildingInfo(Building building) {
        if (building != null) {
            // Handle pending requests
            List<Integer> pendingRequest = building.getPendingRequest();
            if (!pendingRequest.isEmpty()) {
                this.pendingList.getChildren().clear();
                pendingRequest.forEach(task -> {
                    Label requestLabel = new Label(task + ": " + building.getRequest(task).showInfo());
                    requestLabel.getStyleClass().add("vbox-request-item");
                    pendingList.getChildren().add(requestLabel);
                });
                updateContentWidth(pendingList);
            } else {
                // If there are no pending requests, display a "None" label
                this.pendingList.getChildren().clear();
                Label noneLabel = new Label("None");
                noneLabel.getStyleClass().add("empty-list-label");
                this.pendingList.getChildren().add(noneLabel);
                pendingList.setPrefWidth(MIN_CONTENT_WIDTH);
            }

            // Handle waiting requests
            List<Integer> waitingRequest = building.getWaitingRequest();
            if (!waitingRequest.isEmpty()) {
                this.waitingList.getChildren().clear();
                waitingRequest.forEach(task -> {
                    Label requestLabel = new Label(task + ": " + building.getRequest(task).showInfo());
                    requestLabel.getStyleClass().add("vbox-request-item");
                    waitingList.getChildren().add(requestLabel);
                });
                updateContentWidth(waitingList);
            } else {
                // If there are no waiting requests, display a "None" label
                this.waitingList.getChildren().clear();
                Label noneLabel = new Label("None");
                noneLabel.getStyleClass().add("empty-list-label");
                this.waitingList.getChildren().add(noneLabel);
                waitingList.setPrefWidth(MIN_CONTENT_WIDTH);
            }

            // Handle working requests
            List<Integer> workingRequest = building.getWorkingRequest();
            if (!workingRequest.isEmpty()) {
                this.workingList.getChildren().clear();
                workingRequest.forEach(task -> {
                    Label requestLabel = new Label(task + ": " + building.getRequest(task).showInfo());
                    requestLabel.getStyleClass().add("vbox-request-item");
                    workingList.getChildren().add(requestLabel);
                });
                updateContentWidth(workingList);
            } else {
                // If there are no working requests, display a "None" label
                this.workingList.getChildren().clear();
                Label noneLabel = new Label("None");
                noneLabel.getStyleClass().add("empty-list-label");
                this.workingList.getChildren().add(noneLabel);
                workingList.setPrefWidth(MIN_CONTENT_WIDTH);
            }

            // Update the height of all ScrollPanes
            updateScrollPaneHeight(pendingScrollPane, pendingList);
            updateScrollPaneHeight(waitingScrollPane, waitingList);
            updateScrollPaneHeight(workingScrollPane, workingList);

            // Update the width of the BorderPane to fit the content
            updatePopupSize();
        }
    }

    /**
     * Update the size of the entire popup window to fit the content
     */
    private void updatePopupSize() {
        // Find the widest of the three lists
        double maxWidth = Math.max(
                Math.max(pendingList.getPrefWidth(), waitingList.getPrefWidth()),
                workingList.getPrefWidth()
        );

        // Set the appropriate width for the entire content area
        // Assuming BorderPane is the root node, may need adjustment based on actual structure
        Node root = pendingScrollPane.getParent();
        while (root != null && !(root instanceof BorderPane)) {
            root = root.getParent();
        }

        if (root instanceof BorderPane borderPane) {
            // Set the width of the BorderPane, considering labels and other UI elements
            borderPane.setPrefWidth(maxWidth + 120); // Add extra space for labels and margins
        }
    }

    private void setContentCallback(Consumer<TileInsightController> callback) {
        if (callback != null) {
            callback.accept(this);
        }
    }

    public static void show(Stage owner, double x, double y, Consumer<TileInsightController> contentCallback) {
        try {
            FXMLLoader loader = new FXMLLoader(InfoWindowController.class.getResource("/ui/frmInsight.fxml"));
            BorderPane content = loader.load();
            TileInsightController controller = loader.getController();
            controller.setContentCallback(contentCallback);

            Popup popup = new Popup();
            popup.getContent().add(content);
            popup.setAutoHide(true);

            // Define the EventFilter
            EventHandler<MouseEvent> eventHandler = MainController.getHidePopupEventHandler(popup);

            // Add the EventFilter to the owner's scene
            owner.getScene().removeEventFilter(MouseEvent.MOUSE_PRESSED, eventHandler);
            owner.getScene().addEventFilter(MouseEvent.MOUSE_PRESSED, eventHandler);

            // Remove the EventFilter when the infoStage is closed
            popup.setOnHidden(event -> owner.getScene().removeEventFilter(MouseEvent.MOUSE_PRESSED, eventHandler));

            // Get the screen bounds
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

            // Check if the popup is out of screen bounds
            double popupWidth = content.getPrefWidth();
            double popupHeight = content.getPrefHeight();

            if (x + popupWidth > screenBounds.getMaxX()) {
                x = screenBounds.getMaxX() - popupWidth; // Adjust to the right edge
            }
            if (y + popupHeight > screenBounds.getMaxY()) {
                y = y - popupHeight; // Adjust to the top edge
            }

            popup.show(owner, x, y);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}