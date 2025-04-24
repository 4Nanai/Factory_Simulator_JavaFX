package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Utils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.Set;
import java.util.function.Consumer;

public class RenameBuildingController {

    public static final String DEFAULT_SELECTION_POLICY = "[Default]";

    @FXML
    private TextField nameTextField;

    @FXML
    private Button okButton;

    @FXML
    private Button cancelButton;

    private Stage dialogStage;

    private final String buildingName;

    private Consumer<String> onBuildingNameChanged;

    public RenameBuildingController(String buildingName) {
        this.buildingName = buildingName;
    }

    @FXML
    private void initialize() {
        this.nameTextField.setText(buildingName);

        nameTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            okButton.setDisable(newValue.isEmpty());
        });

        okButton.setOnAction(event -> {
            if(!nameTextField.getText().equals(buildingName)) {
                try {
                    onBuildingNameChanged.accept(nameTextField.getText());
                }
                catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, ex.getMessage()).show();
                    return;
                }
            }

            dialogStage.close();
        });

        cancelButton.setOnAction(event -> {
            dialogStage.close();
        });
    }

    public static void show(Window owner,
                            String buildingName,
                            Consumer<String> onBuildingNameChanged) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    RenameBuildingController.class.getResource("/ui/frmRenameBuilding.fxml"));
            loader.setControllerFactory(param ->
                    new RenameBuildingController(buildingName));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    RenameBuildingController.class.getResource("/ui/common.css").toExternalForm());
            RenameBuildingController controller = loader.getController();
            controller.onBuildingNameChanged = onBuildingNameChanged;

            Stage dialogStage = Utils.createModalDialog(owner, scene, "Set building name for" + buildingName);
            controller.dialogStage = dialogStage;
            dialogStage.showAndWait();
        }
        catch (IOException ignored) {}
    }
}
