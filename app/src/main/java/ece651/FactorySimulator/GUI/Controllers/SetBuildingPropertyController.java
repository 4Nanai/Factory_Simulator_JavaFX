package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Utils;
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

public class SetBuildingPropertyController {

    public static final String DEFAULT_SELECTION_POLICY = "[Default]";

    @FXML
    private TextField nameTextField;

    @FXML
    private ChoiceBox<String> sourceSelectionChoiceBox;

    @FXML
    private ChoiceBox<String> recipeSelectionChoiceBox;

    @FXML
    private Button okButton;

    @FXML
    private Button cancelButton;

    private Stage dialogStage;

    private String buildingName;
    private Set<String> sourceSelectionPolicies;
    private String currentSourceSelectionPolicy;
    private Set<String> recipeSelectionPolicies;
    private String currentRecipeSelectionPolicy;

    private Consumer<String> onBuildingNameChanged;
    private Consumer<String> onRecipeSelectionPolicyChanged;
    private Consumer<String> onSourceSelectionPolicyChanged;

    public SetBuildingPropertyController(String buildingName,
                                         Set<String> sourceSelectionPolicies,
                                         String currentSourceSelectionPolicy,
                                         Set<String> recipeSelectionPolicies,
                                            String currentRecipeSelectionPolicy) {
        this.buildingName = buildingName;
        this.sourceSelectionPolicies = sourceSelectionPolicies;
        this.currentRecipeSelectionPolicy = currentRecipeSelectionPolicy;
        this.recipeSelectionPolicies = recipeSelectionPolicies;
        this.currentSourceSelectionPolicy = currentSourceSelectionPolicy;
    }

    @FXML
    private void initialize() {
        this.nameTextField.setText(buildingName);

        this.recipeSelectionChoiceBox.getItems().add(DEFAULT_SELECTION_POLICY);
        this.recipeSelectionChoiceBox.getItems().addAll(recipeSelectionPolicies);
        if(recipeSelectionPolicies.contains(currentRecipeSelectionPolicy)) {
            this.recipeSelectionChoiceBox.setValue(currentRecipeSelectionPolicy);
        }
        else {
            this.recipeSelectionChoiceBox.setValue(DEFAULT_SELECTION_POLICY);
        }

        this.sourceSelectionChoiceBox.getItems().add(DEFAULT_SELECTION_POLICY);
        this.sourceSelectionChoiceBox.getItems().addAll(sourceSelectionPolicies);
        if(sourceSelectionPolicies.contains(currentSourceSelectionPolicy)) {
            this.sourceSelectionChoiceBox.setValue(currentSourceSelectionPolicy);
        }
        else {
            this.sourceSelectionChoiceBox.setValue(DEFAULT_SELECTION_POLICY);
        }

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

            if(!sourceSelectionChoiceBox.getValue().equals(currentSourceSelectionPolicy)) {
                onSourceSelectionPolicyChanged.accept(sourceSelectionChoiceBox.getValue());
            }

            if(!recipeSelectionChoiceBox.getValue().equals(currentRecipeSelectionPolicy)) {
                onRecipeSelectionPolicyChanged.accept(recipeSelectionChoiceBox.getValue());
            }

            dialogStage.close();
        });

        cancelButton.setOnAction(event -> {
            dialogStage.close();
        });
    }

    public static void show(Window owner,
                            String buildingName,
                            Set<String> sourceSelectionPolicies,
                            String currentSourceSelectionPolicy,
                            Set<String> recipeSelectionPolicies,
                            String currentRecipeSelectionPolicy,
                            Consumer<String> onBuildingNameChanged,
                            Consumer<String> onSourceSelectionPolicyChanged,
                            Consumer<String> onRecipeSelectionPolicyChanged) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    SetBuildingPropertyController.class.getResource("/ui/frmSetBuildingProperty.fxml"));
            loader.setControllerFactory(param ->
                    new SetBuildingPropertyController(buildingName,
                            sourceSelectionPolicies,
                            currentSourceSelectionPolicy,
                            recipeSelectionPolicies,
                            currentRecipeSelectionPolicy));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    SetBuildingPropertyController.class.getResource("/ui/common.css").toExternalForm());
            SetBuildingPropertyController controller = loader.getController();
            controller.onBuildingNameChanged = onBuildingNameChanged;
            controller.onSourceSelectionPolicyChanged = onSourceSelectionPolicyChanged;
            controller.onRecipeSelectionPolicyChanged = onRecipeSelectionPolicyChanged;

            Stage dialogStage = Utils.createModalDialog(owner, scene, "Set building property");
            controller.dialogStage = dialogStage;
            dialogStage.showAndWait();
        }
        catch (IOException e) {}
    }
}
