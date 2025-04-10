package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.GUI.ControlPairs;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;

public class LogPanelController extends BorderPane {

    public enum LogLevel {
        INFO, WARNING, ERROR
    }

    @FXML
    private BorderPane collapsedView;

    DoubleProperty parentHeight = new SimpleDoubleProperty();

    @FXML
    private Label latestMessageLabel;

    private final BooleanProperty expanded = new SimpleBooleanProperty(false);
    private final double EXPANDED_HEIGHT = 200;
    private final int MAX_MESSAGE_COUNT = 50;
    private int messageCount = 0;

    private VBox logContent;
    private ScrollPane scrollPane;
    private StackPane overlayContainer;
    private BorderPane floatingPanel;

    @FXML
    private void initialize() {
        initializeMessagePanel();
        updateCollapsedLabelContent();
        collapsedView.setOnMouseClicked(e -> toggleExpansion());
        //collapsedView.prefHeightProperty().bind(latestMessageLabel.heightProperty().add(10));
    }

    private void initializeMessagePanel() {
        logContent = new VBox();
        logContent.setSpacing(5.0);
        logContent.getStyleClass().add("message-log-content");
        logContent.setPadding(new Insets(10));

        scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("message-log-scroll");

        scrollPane.setContent(logContent);
    }

    private void updateCollapsedLabelContent() {
        String clickIndicator = expanded.get() ? "▼" : "▲";
        // If messageCount is greater than MAX_MESSAGE_COUNT, show the last message
        String lastMessage = messageCount == 0
                ? "- No messages -"
                : messageCount < MAX_MESSAGE_COUNT ? ((Label) logContent.getChildren().get(messageCount - 1)).getText()
                : ((Label) logContent.getChildren().get(logContent.getChildren().size() - 1)).getText();
        latestMessageLabel.setText(clickIndicator + " [" + messageCount + "] " + lastMessage);
    }

    public void setOverlayContainer(StackPane overlayContainer) {
        this.overlayContainer = overlayContainer;

        floatingPanel = new BorderPane();
        floatingPanel.getStyleClass().add("floating-message-panel");
        floatingPanel.setCenter(scrollPane);
        floatingPanel.setVisible(false);
        floatingPanel.setMouseTransparent(false);
        floatingPanel.setMaxHeight(EXPANDED_HEIGHT);
        floatingPanel.setMaxWidth(Double.MAX_VALUE);

        StackPane.setAlignment(floatingPanel, Pos.BOTTOM_CENTER);
        //StackPane.setMargin(floatingPanel, new Insets(0, 0, collapsedView.getMinHeight(), 0));

        overlayContainer.getChildren().add(floatingPanel);
    }

    public void toggleExpansion() {
        if (expanded.get()) {
            TranslateTransition transition = new TranslateTransition(Duration.millis(100), floatingPanel);
            transition.setToY(EXPANDED_HEIGHT);
            transition.setOnFinished(e -> {
                floatingPanel.setVisible(false);
            });
            transition.play();
        } else {
            floatingPanel.setVisible(true);
            scrollPane.setPrefHeight(EXPANDED_HEIGHT);

//            Platform.runLater(() -> {
//                Bounds bounds = collapsedView.localToScene(collapsedView.getBoundsInLocal());
//                double bottomMargin = overlayContainer.getHeight() - bounds.getMinY();
//                StackPane.setMargin(floatingPanel, new Insets(0, 0, bottomMargin -20, 0));
//            });

            TranslateTransition transition = new TranslateTransition(Duration.millis(100), floatingPanel);
            transition.setFromY(EXPANDED_HEIGHT);
            transition.setToY(-(collapsedView.getMinHeight() + 8));
            transition.play();

            scrollPane.setVvalue(1.0);
        }

        expanded.set(!expanded.get());
        updateCollapsedLabelContent();
    }

    public void addMessage(LogLevel level, String message) {
        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("message-" + level.toString().toLowerCase());
        messageLabel.getStyleClass().add("log-message");
        messageLabel.setWrapText(true);

        // Check if the message count exceeds the limit
        if (logContent.getChildren().size() >= MAX_MESSAGE_COUNT) {
            logContent.getChildren().remove(0);
        }

        // Add the new message to the log content and increment the count
        logContent.getChildren().add(messageLabel);
        messageCount++;
        updateCollapsedLabelContent();

        if (expanded.get()) {
            scrollPane.setVvalue(1.0);
        }
    }

    public void clearLog() {
        logContent.getChildren().clear();
        updateCollapsedLabelContent();
    }

    public BooleanProperty expandedProperty() {
        return expanded;
    }

    public boolean isExpanded() {
        return expanded.get();
    }

    public void setExpanded(boolean expanded) {
        this.expanded.set(expanded);
        if (expanded != this.expanded.get()) {
            toggleExpansion();
        }
    }

    public static ControlPairs<LogPanelController> createInstance() throws IOException {
        FXMLLoader loader = new FXMLLoader(RoadTileController.class.getResource("/ui/ucLogPanel.fxml"));
        loader.setControllerFactory(param -> new LogPanelController());
        Node node = loader.load();
        LogPanelController controller = loader.getController();
        return new ControlPairs<>(node, controller);
    }
}
