package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.Utils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.Set;
import java.util.function.Consumer;

public class SetGlobalPropertyController {
    @FXML
    private Slider verbositySlider;

    @FXML
    private ChoiceBox<String> sourceSelectionChoiceBox;

    @FXML
    private ChoiceBox<String> recipeSelectionChoiceBox;

    @FXML
    private Button okButton;

    @FXML
    private Button cancelButton;

    private Stage dialogStage;

    private int maxVerbosity;
    private int currentVerbosity;
    private Set<String> sourceSelectionPolicies;
    private String currentSourceSelectionPolicy;
    private Set<String> recipeSelectionPolicies;
    private String currentRecipeSelectionPolicy;

    private Consumer<Integer> onVerbosityChanged;
    private Consumer<String> onDefaultRecipeSelectionPolicyChanged;
    private Consumer<String> onDefaultSourceSelectionPolicyChanged;

    public SetGlobalPropertyController(int maxVerbosity,
                                       int currentVerbosity,
                                       Set<String> sourceSelectionPolicies,
                                       String currentDefaultSourceSelectionPolicy,
                                       Set<String> recipeSelectionPolicies,
                                       String currentDefaultRecipeSelectionPolicy) {
        this.maxVerbosity = maxVerbosity;
        this.currentVerbosity = currentVerbosity;
        this.sourceSelectionPolicies = sourceSelectionPolicies;
        this.currentSourceSelectionPolicy = currentDefaultSourceSelectionPolicy;
        this.recipeSelectionPolicies = recipeSelectionPolicies;
        this.currentRecipeSelectionPolicy = currentDefaultRecipeSelectionPolicy;
    }

    @FXML
    private void initialize() {
        this.verbositySlider.setMax(maxVerbosity);
        this.verbositySlider.setValue(currentVerbosity);

        this.sourceSelectionChoiceBox.getItems().addAll(sourceSelectionPolicies);
        if(sourceSelectionPolicies.contains(currentSourceSelectionPolicy)) {
            this.sourceSelectionChoiceBox.setValue(currentSourceSelectionPolicy);
        }
        else {
            this.sourceSelectionChoiceBox.setValue(sourceSelectionPolicies.iterator().next());
        }

        this.recipeSelectionChoiceBox.getItems().addAll(recipeSelectionPolicies);
        if(recipeSelectionPolicies.contains(currentRecipeSelectionPolicy)) {
            this.recipeSelectionChoiceBox.setValue(currentRecipeSelectionPolicy);
        }
        else {
            this.recipeSelectionChoiceBox.setValue(recipeSelectionPolicies.iterator().next());
        }


        okButton.setOnAction(event -> {
            if(verbositySlider.getValue() != currentVerbosity) {
                onVerbosityChanged.accept((int) verbositySlider.getValue());
            }

            if(!sourceSelectionChoiceBox.getValue().equals(currentSourceSelectionPolicy)) {
                onDefaultSourceSelectionPolicyChanged.accept(sourceSelectionChoiceBox.getValue());
            }

            if(!recipeSelectionChoiceBox.getValue().equals(currentRecipeSelectionPolicy)) {
                onDefaultRecipeSelectionPolicyChanged.accept(recipeSelectionChoiceBox.getValue());
            }

            dialogStage.close();
        });

        cancelButton.setOnAction(event -> {
            dialogStage.close();
        });
    }

    public static void show(Window owner,
                            int maxVerbosity,
                            int currentVerbosity,
                            Set<String> sourceSelectionPolicies,
                            String currentDefaultSourceSelectionPolicy,
                            Set<String> recipeSelectionPolicies,
                            String currentDefaultRecipeSelectionPolicy,
                            Consumer<Integer> onVerbosityChanged,
                            Consumer<String> onDefaultSourceSelectionPolicyChanged,
                            Consumer<String> onDefaultRecipeSelectionPolicyChanged) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    SetGlobalPropertyController.class.getResource("/ui/frmSetGlobalProperty.fxml"));
            loader.setControllerFactory(param ->
                    new SetGlobalPropertyController(
                            maxVerbosity,
                            currentVerbosity,
                            sourceSelectionPolicies,
                            currentDefaultSourceSelectionPolicy,
                            recipeSelectionPolicies,
                            currentDefaultRecipeSelectionPolicy
                    ));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    SetGlobalPropertyController.class.getResource("/ui/common.css").toExternalForm());
            SetGlobalPropertyController controller = loader.getController();
            controller.onVerbosityChanged = onVerbosityChanged;
            controller.onDefaultSourceSelectionPolicyChanged = onDefaultSourceSelectionPolicyChanged;
            controller.onDefaultRecipeSelectionPolicyChanged = onDefaultRecipeSelectionPolicyChanged;

            Stage dialogStage = Utils.createModalDialog(owner, scene, "Set Global Property");
            controller.dialogStage = dialogStage;
            dialogStage.showAndWait();
        }
        catch (IOException e) {}
    }
}
