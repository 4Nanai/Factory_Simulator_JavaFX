package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Buildings.Building;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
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

    public VBox pendingList;
    public VBox waitingList;
    public VBox workingList;

    public void setBuildingInfo(Building building) {
        if (building != null) {
            List<Integer> pendingRequest = building.getPendingRequest();
            if (!pendingRequest.isEmpty()) {
                this.pendingList.getChildren().clear();
                this.pendingList.setPrefWidth(150);
                pendingRequest.forEach(task -> {
                    Label requestLabel = new Label(task + ": " + building.getRequest(task).showInfo());
                    requestLabel.getStyleClass().add("vbox-request-item");
                    pendingList.getChildren().add(requestLabel);
                });
            }
            List<Integer> waitingRequest = building.getWaitingRequest();
            if (!waitingRequest.isEmpty()) {
                this.waitingList.getChildren().clear();
                this.waitingList.setPrefWidth(150);
                waitingRequest.forEach(task -> {
                    Label requestLabel = new Label(task + ": " + building.getRequest(task).showInfo());
                    requestLabel.getStyleClass().add("vbox-request-item");
                    waitingList.getChildren().add(requestLabel);
                });
            }
            List<Integer> workingRequest = building.getWorkingRequest();
            if (!workingRequest.isEmpty()) {
                this.workingList.getChildren().clear();
                this.workingList.setPrefWidth(150);
                workingRequest.forEach(task -> {
                    Label requestLabel = new Label(task + ": " + building.getRequest(task).showInfo());
                    requestLabel.getStyleClass().add("vbox-request-item");
                    workingList.getChildren().add(requestLabel);
                });
            }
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

            // get the screen bounds
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

            // check if the popup is out of screen bounds
            double popupWidth = content.getPrefWidth();
            double popupHeight = content.getPrefHeight();

            if (x + popupWidth > screenBounds.getMaxX()) {
                x = screenBounds.getMaxX() - popupWidth; // adjust to the right edge
            }
            if (y + popupHeight > screenBounds.getMaxY()) {
                y = y - popupHeight; // adjust to the top edge
            }

            popup.show(owner, x, y);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
