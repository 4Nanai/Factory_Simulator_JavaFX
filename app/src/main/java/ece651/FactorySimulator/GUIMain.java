package ece651.FactorySimulator;

import ece651.FactorySimulator.GUI.Controllers.BoardController;
import ece651.FactorySimulator.GUI.ControlPairs;
import ece651.FactorySimulator.GUI.Controllers.LogPanelController;
import ece651.FactorySimulator.GUI.Controllers.MainController;
import ece651.FactorySimulator.GUI.Controllers.RoadTileController;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GUIMain extends Application {
    private static FactorySimulationData staticData;

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialize main form
        ControlPairs<MainController> mainPair = MainController.createInstance(primaryStage, staticData);

        // Service for pop-up log panel
        StackPane root = new StackPane(mainPair.getNode());
        mainPair.getController().setLogPanelOverlayContainer(root);

        // Display the main form
        Scene scene = new Scene(root, 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/ui/frmMain.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/ui/ucLogPanel.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/ui/ucBoard.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/ui/ucBuildingTile.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/ui/ucRoadTile.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/ui/common.css").toExternalForm());
        primaryStage.setTitle("Factory Simulator - ECE 651 Group 7");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void run(FactorySimulationData data) {
        staticData = data;
        launch();
    }
}
