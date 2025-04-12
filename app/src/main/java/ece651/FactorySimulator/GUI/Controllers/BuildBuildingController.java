package ece651.FactorySimulator.GUI.Controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.Set;
import java.util.function.Consumer;

public class BuildBuildingController {
    @FXML
    private TextField nameTextField;

    @FXML
    private ChoiceBox<String> buildingTypeChoiceBox;

    @FXML
    private Button okButton;

    @FXML
    private Button cancelButton;

    private Stage dialogStage;

    private final Set<String> availableBuildingTypes;

    private Consumer<String> nameCallback;
    private Consumer<String> typeCallback;

    public BuildBuildingController(Set<String> availableBuildingTypes) {
        this.availableBuildingTypes = availableBuildingTypes;
    }

    @FXML
    private void initialize() {
        okButton.setDisable(true);

        nameTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            okButton.setDisable(newValue.isEmpty());
        });

        buildingTypeChoiceBox.getItems().addAll(availableBuildingTypes);
        if(!availableBuildingTypes.isEmpty()) {
            buildingTypeChoiceBox.setValue(availableBuildingTypes.iterator().next());
        }

        okButton.setOnAction(event -> {
            try {
                if (nameCallback != null) {
                    nameCallback.accept(nameTextField.getText());
                }
            }
            catch(Exception e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
                return;
            }

            if(typeCallback != null) {
                typeCallback.accept(buildingTypeChoiceBox.getValue());
            }

            dialogStage.close();
        });

        cancelButton.setOnAction(event -> {
            dialogStage.close();
        });
    }

    public static void show(Window owner,
                            Set<String> availableBuildingTypes,
                            Consumer<String> nameCallback,
                            Consumer<String> typeCallback) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    BuildBuildingController.class.getResource("/ui/frmBuildBuilding.fxml"));
            loader.setControllerFactory(param ->
                    new BuildBuildingController(availableBuildingTypes));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    BuildBuildingController.class.getResource("/ui/common.css").toExternalForm());
            BuildBuildingController controller = loader.getController();
            controller.nameCallback = nameCallback;
            controller.typeCallback = typeCallback;

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Add new building");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(owner);
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            controller.dialogStage = dialogStage;

            //Platform.runLater(() -> controller.stepsTextField.requestFocus());
            dialogStage.showAndWait();
        }
        catch (IOException e) {}
    }
}
