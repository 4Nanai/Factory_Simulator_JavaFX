package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Requests.Request;
import javafx.collections.ListChangeListener;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Map;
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

    @FXML
    private ScrollPane resourcesScrollPane;

    @FXML
    private VBox resourcesList;

    private final double MAX_SCROLL_HEIGHT = 150.0; // Maximum height limit
    private final double MIN_SCROLL_HEIGHT = 40.0;  // Minimum height
    private final double ITEM_HEIGHT = 36.0;        // Estimated height of each item
    private final double PADDING = 11.0;            // Estimated padding
    private final double MIN_CONTENT_WIDTH = 150.0; // Minimum content width
    private final double MAX_CONTENT_WIDTH = 350.0; // Maximum content width

    // Static Popup instance to maintain the same Popup across multiple calls
    private static Popup popup;

    // Store the static reference of the current controller to retrieve the controller from the content
    private static TileInsightController currentController;

    // Store the last passed Building object
    private static Building lastBuilding;

    @FXML
    public void initialize() {
        // Set ScrollPane to fit content width
        pendingScrollPane.setFitToWidth(true);
        waitingScrollPane.setFitToWidth(true);
        workingScrollPane.setFitToWidth(true);
        resourcesScrollPane.setFitToWidth(true);

        // Set initial minimum height
        pendingScrollPane.setPrefHeight(MIN_SCROLL_HEIGHT);
        waitingScrollPane.setPrefHeight(MIN_SCROLL_HEIGHT);
        workingScrollPane.setPrefHeight(MIN_SCROLL_HEIGHT);
        resourcesScrollPane.setPrefHeight(MIN_SCROLL_HEIGHT);

        // Disable horizontal scrollbars
        pendingScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        waitingScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        workingScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        resourcesScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Bind listeners to dynamically adjust height
        setupDynamicHeight(pendingScrollPane, pendingList);
        setupDynamicHeight(waitingScrollPane, waitingList);
        setupDynamicHeight(workingScrollPane, workingList);
        setupDynamicHeight(resourcesScrollPane, resourcesList);

        // Save the current controller reference
        currentController = this;
    }

    private void setupDynamicHeight(ScrollPane scrollPane, VBox contentBox) {
        // Listen for content changes and dynamically adjust ScrollPane height
        contentBox.getChildren().addListener((ListChangeListener<Node>) c -> {
            updateScrollPaneHeight(scrollPane, contentBox);
        });
    }

    private void updateScrollPaneHeight(ScrollPane scrollPane, VBox contentBox) {
        int itemCount = contentBox.getChildren().size();

        // If there is only one child element, and it is a "None" label, set the minimum height and disable the scrollbar
        if (itemCount == 1 && contentBox.getChildren().get(0) instanceof Label label) {
            if (label.getText().equals("None") || label.getText().equals("无")) {
                // Set minimum height and disable scrollbar
                scrollPane.setPrefHeight(MIN_SCROLL_HEIGHT);
                scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // Disable vertical scrollbar
                return;
            }
        }

        // Calculate content height (item height + spacing)
        double spacing = contentBox.getSpacing();

        // Calculate required height
        double requiredHeight = (ITEM_HEIGHT * itemCount) + (spacing * (itemCount - 1)) + 2 * PADDING;

        // Set height, but do not exceed the maximum height limit
        scrollPane.setPrefHeight(Math.max(MIN_SCROLL_HEIGHT, Math.min(requiredHeight, MAX_SCROLL_HEIGHT)));

        // Enable vertical scrollbar only if content height exceeds the maximum height limit
        if (requiredHeight > MAX_SCROLL_HEIGHT) {
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        } else {
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        }
    }

    private void updateContentWidth(VBox contentBox) {
        double maxLabelWidth = MIN_CONTENT_WIDTH;

        // Iterate through all child elements to find the widest label
        for (Node node : contentBox.getChildren()) {
            if (node instanceof HBox hbox) {
                // For resource items in HBox, calculate its width
                double hboxWidth = hbox.prefWidth(-1) + 20;

                if (hboxWidth > maxLabelWidth) {
                    maxLabelWidth = hboxWidth;
                }
            }
        }

        // Limit the maximum width
        maxLabelWidth = Math.min(maxLabelWidth, MAX_CONTENT_WIDTH);

        // Set the width of the VBox
        contentBox.setPrefWidth(maxLabelWidth);
    }

    public void setResourcesInfo(Map<String, Integer> resources) {
        resourcesList.getChildren().clear();

        if (resources == null || resources.isEmpty()) {
            // If there are no resources, display a "None" label
            Label noneLabel = new Label("None");
            noneLabel.getStyleClass().add("empty-list-label");
            resourcesList.getChildren().add(noneLabel);
            resourcesList.setPrefWidth(MIN_CONTENT_WIDTH);
        } else {
            // Add each resource item
            resources.forEach((name, amount) -> {
                // Create an HBox to horizontally arrange resource name and amount
                HBox resourceItem = new HBox(10); // 10 is the spacing between elements
                resourceItem.setAlignment(Pos.CENTER_LEFT);
                resourceItem.getStyleClass().add("vbox-request-item");

                // Resource name label
                Label nameLabel = new Label(name + ":");
                nameLabel.getStyleClass().add("resource-name");

                // Resource amount label
                Label amountLabel = new Label(amount.toString());
                amountLabel.getStyleClass().add("resource-amount");

                // Let the name label occupy available space
                HBox.setHgrow(nameLabel, Priority.ALWAYS);

                // Add labels to the HBox
                resourceItem.getChildren().addAll(nameLabel, amountLabel);

                // Add the HBox to the resource list
                resourcesList.getChildren().add(resourceItem);
            });

            // Update content width
            updateContentWidth(resourcesList);
        }

        // Update ScrollPane height
        updateScrollPaneHeight(resourcesScrollPane, resourcesList);

        // Update popup size
        updatePopupSize();
    }

    public void setBuildingInfo(Building building) {
        if (building != null) {
            // Save the current Building reference
            lastBuilding = building;

            // Handle pending requests
            List<Integer> pendingRequest = building.getPendingRequest();
            if (!pendingRequest.isEmpty()) {
                this.pendingList.getChildren().clear();
                addRequestToScrollPane(building, pendingRequest, pendingList);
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
                addRequestToScrollPane(building, waitingRequest, waitingList);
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
                addRequestToScrollPane(building, workingRequest, workingList);
            } else {
                // If there are no working requests, display a "None" label
                this.workingList.getChildren().clear();
                Label noneLabel = new Label("None");
                noneLabel.getStyleClass().add("empty-list-label");
                this.workingList.getChildren().add(noneLabel);
                workingList.setPrefWidth(MIN_CONTENT_WIDTH);
            }

            setResourcesInfo(building.getResources());

            // Update the height of all ScrollPanes
            updateScrollPaneHeight(pendingScrollPane, pendingList);
            updateScrollPaneHeight(waitingScrollPane, waitingList);
            updateScrollPaneHeight(workingScrollPane, workingList);

            // Update the width of the BorderPane to fit the content
            updatePopupSize();
        }
    }

    private void addRequestToScrollPane(Building building, List<Integer> requestList, VBox VBoxList) {
        requestList.forEach(task -> {
            Request request = building.getRequest(task);
            HBox requestItem = new HBox(10);
            requestItem.setAlignment(Pos.CENTER_LEFT);

            Label requestLabel = new Label(task + ": " + request.showInfo());
            requestLabel.getStyleClass().add("vbox-request-item");

            // 使用Group包装Label
            Group labelGroup = new Group(requestLabel);

            Label requestStatusLabel = new Label(request.getStatus().toString());
            requestStatusLabel.getStyleClass().addAll("request-status", "request-status-" + request.getStatus().toString().toLowerCase());
            requestItem.setPrefWidth(200);
            requestItem.getChildren().addAll(labelGroup, requestStatusLabel);
            VBoxList.getChildren().add(requestItem);
        });
        updateContentWidth(VBoxList);
    }


    private void updatePopupSize() {
        // Find the widest among all lists
        double maxWidth = Math.max(
                Math.max(pendingList.getPrefWidth(), waitingList.getPrefWidth()),
                Math.max(workingList.getPrefWidth(), resourcesList.getPrefWidth())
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

            // If the popup already exists, update its size
            if (popup != null && popup.isShowing()) {
                popup.sizeToScene();
            }
        }
    }

    /**
     * Static method to refresh the content of the Popup
     * Refresh the content using the last passed Building object
     */
    public static void refreshContent() {
        if (popup != null && popup.isShowing() && currentController != null && lastBuilding != null) {
            // Refresh content using the last Building object
            currentController.setBuildingInfo(lastBuilding);
        }
    }

    public static void show(Stage owner, double x, double y, Consumer<TileInsightController> contentCallback) {
        try {
            // If popup is null, create a new Popup and its content
            if (popup == null) {
                FXMLLoader loader = new FXMLLoader(InfoWindowController.class.getResource("/ui/frmInsight.fxml"));
                BorderPane content = loader.load();

                popup = new Popup();
                popup.getContent().add(content);
                popup.setAutoHide(true);
                popup.setAutoFix(true); // Enable auto-fix position
            }

            // Set content callback
            if (currentController != null && contentCallback != null) {
                contentCallback.accept(currentController);
            }

            refreshContent();

            // Get screen bounds
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

            // Calculate the width and height of the Popup
            double popupWidth = 0;
            double popupHeight = 0;

            // If the Popup is not yet displayed, use the preferred size of the content
            if (!popup.getContent().isEmpty()) {
                Node content = popup.getContent().get(0);
                popupWidth = content.prefWidth(-1);
                popupHeight = content.prefHeight(-1);
            }

            // Check if the Popup exceeds the screen bounds
            if (x + popupWidth > screenBounds.getMaxX()) {
                x = screenBounds.getMaxX() - popupWidth; // Adjust to the right edge
            }
            if (y + popupHeight > screenBounds.getMaxY()) {
                y = y - popupHeight; // Adjust to the top edge
            }

            // Define EventFilter
            EventHandler<MouseEvent> eventHandler = MainController.getHidePopupEventHandler(popup);

            // Add EventFilter to the owner's scene
            owner.getScene().removeEventFilter(MouseEvent.MOUSE_PRESSED, eventHandler);
            owner.getScene().addEventFilter(MouseEvent.MOUSE_PRESSED, eventHandler);

            // Remove EventFilter when the Popup is hidden
            popup.setOnHidden(event -> owner.getScene().removeEventFilter(MouseEvent.MOUSE_PRESSED, eventHandler));

            // Set the Popup position and display it
            popup.show(owner, x, y);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Method to hide the Popup
    public static void hide() {
        if (popup != null) {
            popup.hide();
        }
    }
}