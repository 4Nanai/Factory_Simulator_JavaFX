package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.GUI.ControlPairs;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;

import java.io.IOException;

public class BuildingTileController extends BaseTileController {
    @FXML
    private Label buildingNameLabel;

    private String buildingName;

    public BuildingTileController(String buildingName) {
        this.buildingName = buildingName;
    }

    @FXML
    public void initialize() {
        buildingNameLabel.setText(buildingName);
    }

    public static ControlPairs<BuildingTileController> createInstance(String buildingName) {
        try {
            FXMLLoader loader = new FXMLLoader(BuildingTileController.class.getResource("/ui/ucBuildingTile.fxml"));
            loader.setControllerFactory(param -> new BuildingTileController(buildingName));
            Node node = loader.load();
            BuildingTileController controller = loader.getController();
            return new ControlPairs<>(node, controller);
        }
        catch (IOException e) {
            return null;
        }
    }
}
