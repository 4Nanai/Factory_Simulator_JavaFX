package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;
import ece651.FactorySimulator.Buildings.Storage;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.util.function.Consumer;

public class InfoWindowController {

    @FXML
    private VBox dynamicInfoRegion;
    @FXML
    private VBox dynamicDisplayRegion;
    @FXML
    private Label buildingName;
    @FXML
    private Label buildingType;

    private Consumer<InfoWindowController> contentCallback;

    public void setBuildingInfo(Building building) {
        dynamicInfoRegion.getChildren().clear();
        dynamicDisplayRegion.getChildren().clear();
        this.buildingName.setText(building.getName());
        this.buildingType.setText(building.getBuildingType());
        if (building instanceof Factory factory) {
            Label type = new Label("Type");
            dynamicInfoRegion.getChildren().add(type);
            Label typeContent = new Label(factory.getTypeName());
            dynamicDisplayRegion.getChildren().add(typeContent);
        } else if (building instanceof Storage storage) {
            Label storedType = new Label("Stored Type");
            dynamicInfoRegion.getChildren().add(storedType);
            Label storedTypeContent = new Label(storage.getItemTypeStored());
            dynamicDisplayRegion.getChildren().add(storedTypeContent);
        } else if (building instanceof Mine mine) {
            Label mineName = new Label("Mine Name");
            dynamicInfoRegion.getChildren().add(mineName);
            Label mineNameContent = new Label(mine.getMineName().toString());
            dynamicDisplayRegion.getChildren().add(mineNameContent);
        }
    }

    public void setContentCallback(Consumer<InfoWindowController> callback) {
        this.contentCallback = callback;
        if (callback != null) {
            callback.accept(this);
        }
    }

    public static void show(Stage owner, double x, double y, Consumer<InfoWindowController> contentCallback) {
        try {
            FXMLLoader loader = new FXMLLoader(InfoWindowController.class.getResource("/ui/infoWindow.fxml"));
            Scene scene = new Scene(loader.load());
            scene.setFill(Color.TRANSPARENT);
            InfoWindowController controller = loader.getController();
            controller.setContentCallback(contentCallback);

            Stage infoStage = new Stage();
            infoStage.initStyle(StageStyle.TRANSPARENT);
            infoStage.initOwner(owner);
            infoStage.setAlwaysOnTop(true);
            infoStage.setScene(scene);
            infoStage.setX(x);
            infoStage.setY(y);

            // Define the EventFilter
            EventHandler<MouseEvent> eventFilter = event -> {
                double mouseX = event.getScreenX();
                double mouseY = event.getScreenY();

                if (mouseX < infoStage.getX() || mouseX > infoStage.getX() + infoStage.getWidth()
                        || mouseY < infoStage.getY() || mouseY > infoStage.getY() + infoStage.getHeight()) {
                    infoStage.close();
                }
            };

            // Add the EventFilter to the owner's scene
            owner.getScene().addEventFilter(MouseEvent.MOUSE_PRESSED, eventFilter);

            // Remove the EventFilter when the infoStage is closed
            infoStage.setOnHidden(event -> owner.getScene().removeEventFilter(MouseEvent.MOUSE_PRESSED, eventFilter));

            infoStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}