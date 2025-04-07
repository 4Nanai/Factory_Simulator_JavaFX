package ece651.FactorySimulator.GUI.Controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    @FXML
    private GridPane roadGrid;
    @FXML
    private Label selectedBlockLabel;
    @FXML
    private ComboBox<RoadTileController.Direction> directionComboBox;
    @FXML
    private Button activateButton;
    @FXML
    private Button deactivateButton;
    @FXML
    private Button placementModeButton;
    @FXML
    private Button resetButton;

    private List<RoadTileController> roadControllers = new ArrayList<>();
    private RoadTileController selectedController = null;
    private int selectedRow = -1;
    private int selectedCol = -1;

    @FXML
    public void initialize() {
        setupRoadGrid();

        directionComboBox.setItems(FXCollections.observableArrayList(RoadTileController.Direction.values()));
    }

    private void setupRoadGrid() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                try {
                    ControlPairs<RoadTileController> tile = RoadTileController.createInstance();
                    roadControllers.add(tile.getController());

                    // Setup click handling for this road block
                    final int finalRow = row;
                    final int finalCol = col;
                    tile.getNode().setOnMouseClicked(event -> selectRoadBlock(finalRow, finalCol, tile.getController()));

                    // Add to the grid
                    roadGrid.add(tile.getNode(), col, row);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void selectRoadBlock(int row, int col, RoadTileController controller) {
        // Update selection
        selectedController = controller;
        selectedRow = row;
        selectedCol = col;

        // Update UI to reflect selection
        selectedBlockLabel.setText("Row " + row + ", Col " + col);

        // Enable the buttons now that a block is selected
        activateButton.setDisable(false);
        deactivateButton.setDisable(false);
        placementModeButton.setDisable(false);

        // Visual feedback - reset all blocks to normal first
        for (RoadTileController ctrl : roadControllers) {
            if (ctrl.isInPlacementMode()) {
                ctrl.setPlacementMode(false);
            }
        }
    }

    @FXML
    public void handleActivateDirection() {
        if (selectedController != null && directionComboBox.getValue() != null) {
            selectedController.activateDirection(directionComboBox.getValue());
        }
    }

    @FXML
    public void handleDeactivateDirection() {
        if (selectedController != null && directionComboBox.getValue() != null) {
            selectedController.deactivateDirection(directionComboBox.getValue());
        }
    }

    @FXML
    public void handleTogglePlacementMode() {
        if (selectedController != null) {
            boolean newState = !selectedController.isInPlacementMode();
            selectedController.setPlacementMode(newState);

            // Update the button text
            placementModeButton.setText(newState ? "Disable Placement Mode" : "Enable Placement Mode");
        }
    }

    @FXML
    public void handleResetAll() {
        for (RoadTileController controller : roadControllers) {
            controller.deactivateAllDirections();
            controller.setPlacementMode(false);
        }

        // Reset selection
        selectedController = null;
        selectedRow = -1;
        selectedCol = -1;
        selectedBlockLabel.setText("None");

        // Reset UI controls
        activateButton.setDisable(true);
        deactivateButton.setDisable(true);
        placementModeButton.setDisable(true);
        placementModeButton.setText("Toggle Placement Mode");
    }
}
