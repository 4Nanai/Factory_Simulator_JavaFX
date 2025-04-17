package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Utils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public class SelectDisconnectBuildingController {
    @FXML
    private Button okButton;

    @FXML
    private Button cancelButton;

    @FXML
    private ChoiceBox<String> sourceNameChoiceBox;

    @FXML
    private Stage dialogStage;

    private final List<String> availableSourceNames;

    private Consumer<String> sourceNameCallback;

    public SelectDisconnectBuildingController(List<String> availableSourceNames) {
        this.availableSourceNames = availableSourceNames;
    }

    @FXML
    private void initialize() {
        sourceNameChoiceBox.getItems().addAll(availableSourceNames);
        if (!availableSourceNames.isEmpty()) {
            sourceNameChoiceBox.setValue(availableSourceNames.get(0));
        }

        okButton.setOnAction(event -> {
            if (sourceNameCallback != null) {
                sourceNameCallback.accept(sourceNameChoiceBox.getValue());
            }
            dialogStage.close();
        });

        cancelButton.setOnAction(event -> dialogStage.close());
    }

    public static void show (Window owner, List<String> sourceBuildingNames, Consumer<String> sourceNameCallBack) {
        try {
            FXMLLoader loader = new FXMLLoader(SelectDisconnectBuildingController.class.getResource("/ui/frmSelectDisconnectBuilding.fxml"));
            loader.setControllerFactory(param -> new SelectDisconnectBuildingController(sourceBuildingNames));
            Scene scene = new Scene(loader.load());
            SelectDisconnectBuildingController controller = loader.getController();
            controller.sourceNameCallback = sourceNameCallBack;

            Stage dialogStage = Utils.createModalDialog(owner, scene, "Set building to disconnect");
            controller.dialogStage = dialogStage;
            dialogStage.showAndWait();
        } catch (IOException ignored) {}
    }
}
