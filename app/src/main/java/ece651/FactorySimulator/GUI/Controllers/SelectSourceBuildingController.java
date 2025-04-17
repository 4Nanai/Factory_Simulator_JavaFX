package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Utils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public class SelectSourceBuildingController {

    @FXML
    private VBox parentVBox;

    @FXML
    private HBox autoRoutingHBox;

    @FXML
    private ChoiceBox<String> sourceNameChoiceBox;

    @FXML
    private CheckBox autoRoutingCheckBox;

    @FXML
    private Button okButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Stage dialogStage;

    private final List<String> availableSourceNames;

    private final boolean showAutoRouting;

    private Consumer<String> sourceNameCallback;

    private Consumer<Boolean> autoRoutingCallback;

    public SelectSourceBuildingController(List<String> availableSourceNames, boolean showAutoRouting) {
        this.availableSourceNames = availableSourceNames;
        this.showAutoRouting = showAutoRouting;
    }

    @FXML
    private void initialize() {
        if(!showAutoRouting) {
            parentVBox.getChildren().remove(autoRoutingHBox);
        }

        sourceNameChoiceBox.getItems().addAll(availableSourceNames);
        if (!availableSourceNames.isEmpty()) {
            sourceNameChoiceBox.setValue(availableSourceNames.get(0));
        }

        okButton.setOnAction(event -> {
            if (sourceNameCallback != null) {
                sourceNameCallback.accept(sourceNameChoiceBox.getValue());
            }
            if (autoRoutingCallback != null) {
                autoRoutingCallback.accept(autoRoutingCheckBox.isSelected());
            }
            dialogStage.close();
        });

        cancelButton.setOnAction(event -> dialogStage.close());
    }

    public static void show(Window owner,
                            List<String> availableSourceNames,
                            boolean showAutoRouting,
                            Consumer<String> sourceNameCallback,
                            Consumer<Boolean> autoRoutingCallback) {
        try {
            FXMLLoader loader = new FXMLLoader(SelectSourceBuildingController.class.getResource("/ui/frmSelectSourceBuilding.fxml"));
            loader.setControllerFactory(param -> new SelectSourceBuildingController(availableSourceNames, showAutoRouting));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    SelectSourceBuildingController.class.getResource("/ui/common.css").toExternalForm());
            SelectSourceBuildingController controller = loader.getController();
            controller.sourceNameCallback = sourceNameCallback;
            controller.autoRoutingCallback = autoRoutingCallback;

            Stage dialogStage = Utils.createModalDialog(owner, scene, "Set source building");
            controller.dialogStage = dialogStage;
            dialogStage.showAndWait();
        } catch (IOException ignored) {}
    }
}
