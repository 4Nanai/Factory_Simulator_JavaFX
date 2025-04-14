package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Utils;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.function.Consumer;

public class StepMultipleController {

    @FXML
    private TextField stepsTextField;

    @FXML
    private Button okButton;

    @FXML
    private Button cancelButton;

    private Stage dialogStage;
    private int value;
    private Consumer<Integer> callback;

    @FXML
    private void initialize() {
        okButton.setDisable(true);

        stepsTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            boolean valid = false;
            if (newValue != null && !newValue.isEmpty()) {
                    try {
                        long input = Long.parseLong(newValue);
                        if(input > 0 && input <= Integer.MAX_VALUE) {
                            value = (int) input;
                            valid = true;
                        }
                    } catch (NumberFormatException e) {}
            }
            okButton.setDisable(!valid);
        });

        okButton.setOnAction(event -> {
            if (callback != null) {
                callback.accept(value);
            }
            dialogStage.close();
        });

        cancelButton.setOnAction(event -> {
            dialogStage.close();
        });
    }

    public static void show(Window owner, Consumer<Integer> callback) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    StepMultipleController.class.getResource("/ui/frmStepMultiple.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    StepMultipleController.class.getResource("/ui/common.css").toExternalForm());
            StepMultipleController controller = loader.getController();
            controller.callback = callback;

            Stage dialogStage = Utils.createModalDialog(owner, scene, "Step multiple");
            controller.dialogStage = dialogStage;
            Platform.runLater(() -> controller.stepsTextField.requestFocus());
            dialogStage.showAndWait();
        }
        catch (IOException e) {}
    }
}
