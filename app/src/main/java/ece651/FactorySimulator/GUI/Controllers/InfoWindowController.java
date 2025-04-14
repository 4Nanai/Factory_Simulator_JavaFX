package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.Buildings.Mine;
import ece651.FactorySimulator.Buildings.Storage;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public class InfoWindowController {

    @FXML
    private VBox dynamicInfoVBox;
    @FXML
    private Label buildingName;
    @FXML
    private Label buildingType;

    private Consumer<InfoWindowController> contentCallback;

    public void setBuildingInfo(Building building) {
        this.buildingName.setText(building.getName());
        this.buildingType.setText(building.getBuildingType());
        if (building instanceof Factory factory) {
            setFactoryInfo(factory);
        } else if (building instanceof Storage storage) {
            setStorageInfo(storage);
        } else if (building instanceof Mine mine) {
            setMineInfo(mine);
        }
    }

    private void setMineInfo(Mine mine) {
        Label mineName = getInfoLabel("Mine Name");
        HBox multiElementHBox = getMultiElementHBox(mine.getMineName());
        HBox mineNameContent = new HBox();
        setupHBox(mineNameContent);
        mineNameContent.getChildren().addAll(mineName, multiElementHBox);
        dynamicInfoVBox.getChildren().add(mineNameContent);
    }

    private void setStorageInfo(Storage storage) {
        Label storedType = getInfoLabel("Stored Type");
        Label storedTypeContent = new Label(storage.getItemTypeStored());
        setupContentLabel(storedTypeContent);
        HBox storedTypeHBox = new HBox();
        setupHBox(storedTypeHBox);
        storedTypeHBox.getChildren().addAll(storedType, storedTypeContent);

        Label capacityInfo = getInfoLabel("Storage");
        Label capacityContent = new Label(String.valueOf(storage.getCapacity()));
        setupContentLabel(capacityContent);
        HBox capacityHBox = new HBox();
        setupHBox(capacityHBox);
        capacityHBox.getChildren().addAll(capacityInfo, capacityContent);

        Label priorityInfo = getInfoLabel("Priority");
        Label priorityContent = new Label(String.valueOf(storage.getPriority()));
        setupContentLabel(priorityContent);
        HBox priorityHBox = new HBox();
        setupHBox(priorityHBox);
        priorityHBox.getChildren().addAll(priorityInfo, priorityContent);

        Result sourceConnectionInfo = getSourceConnectionInfo(storage);

        dynamicInfoVBox.getChildren().addAll(storedTypeHBox, capacityHBox, priorityHBox, sourceConnectionInfo.unconnectedSourceHBox(), sourceConnectionInfo.recordedSourceHBox());
    }

    private static Result getSourceConnectionInfo(Building building) {
        Label connectedSourceLabel = getInfoLabel("Source Unconnected");
        List<String> unconnectedSource = building.findUnconnectedSource();
        HBox unconnectedSourceContent = getMultiElementHBox(unconnectedSource);

        HBox unconnectedSourceHBox = new HBox();
        setupHBox(unconnectedSourceHBox);
        unconnectedSourceHBox.getChildren().addAll(connectedSourceLabel, unconnectedSourceContent);

        Label recordedSourceLabel = getInfoLabel("Source Recorded");
        List<String> recordedSource = building.getSourcesName();
        HBox recordedSourceContent = getMultiElementHBox(recordedSource);

        HBox recordedSourceHBox = new HBox();
        setupHBox(recordedSourceHBox);
        recordedSourceHBox.getChildren().addAll(recordedSourceLabel, recordedSourceContent);
        return new Result(unconnectedSourceHBox, recordedSourceHBox);
    }

    private record Result(HBox unconnectedSourceHBox, HBox recordedSourceHBox) {
    }

    private void setFactoryInfo(Factory factory) {
        Label info = getInfoLabel("Type");
        Label content = new Label(factory.getTypeName());
        setupContentLabel(content);
        HBox typeHBox = new HBox();
        setupHBox(typeHBox);
        typeHBox.getChildren().addAll(info, content);

        Result sourceConnectionInfo = getSourceConnectionInfo(factory);

        dynamicInfoVBox.getChildren().addAll(typeHBox, sourceConnectionInfo.unconnectedSourceHBox(), sourceConnectionInfo.recordedSourceHBox());
    }

    private static HBox getMultiElementHBox(List<String> textList) {
        HBox contentBox = new HBox();
        contentBox.setSpacing(8);
        for (int i = 0; i < textList.size(); i++) {
            String sourceName = textList.get(i);
            Label label = new Label(sourceName);
            contentBox.getChildren().add(label);
            if (i < textList.size() - 1) {
                Separator separator = new Separator();
                separator.setOrientation(Orientation.VERTICAL);
                contentBox.getChildren().add(separator);
            }
        }
        return contentBox;
    }

    private static void setupHBox(HBox typeHBox) {
        typeHBox.setAlignment(Pos.CENTER_LEFT);
        typeHBox.setSpacing(40);
        typeHBox.getStyleClass().add("hbox-bordered");
    }

    private static void setupContentLabel(Label content) {
        content.setMaxWidth(Double.MAX_VALUE);
        content.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(content, Priority.ALWAYS);
    }



    private static Label getInfoLabel(String text) {
        Label info = new Label(text);
        info.setMaxWidth(Double.MAX_VALUE);
        info.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(info, Priority.ALWAYS);
        return info;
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