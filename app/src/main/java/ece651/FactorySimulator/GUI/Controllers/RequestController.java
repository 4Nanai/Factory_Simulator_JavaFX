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

public class RequestController {

    @FXML
    private ChoiceBox<String> recipeChoiceBox;

    @FXML
    private Button okButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Stage dialogStage;

    private final List<String> availableRecipeNames;

    private Consumer<String> onConfirm;

    public RequestController(List<String> availableRecipeNames) {
        this.availableRecipeNames = availableRecipeNames;
    }

    @FXML
    private void initialize() {
        recipeChoiceBox.getItems().addAll(availableRecipeNames);
        if (!availableRecipeNames.isEmpty()) {
            recipeChoiceBox.setValue(availableRecipeNames.get(0));
        }

        okButton.setOnAction(event -> {
            if (onConfirm != null) {
                onConfirm.accept(recipeChoiceBox.getValue());
            }
            dialogStage.close();
        });

        cancelButton.setOnAction(event -> dialogStage.close());
    }

    public static void show(Window owner,
                            List<String> availableRecipeNames,
                            Consumer<String> onConfirm) {
        try {
            FXMLLoader loader = new FXMLLoader(RequestController.class.getResource("/ui/frmRequest.fxml"));
            loader.setControllerFactory(param -> new RequestController(availableRecipeNames));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    RequestController.class.getResource("/ui/common.css").toExternalForm());
            RequestController controller = loader.getController();
            controller.onConfirm = onConfirm;

            Stage dialogStage = Utils.createModalDialog(owner, scene, "Request a recipe");
            controller.dialogStage = dialogStage;
            dialogStage.showAndWait();
        } catch (IOException ignored) {}
    }
}
