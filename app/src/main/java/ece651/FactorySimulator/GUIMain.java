package ece651.FactorySimulator;

import ece651.FactorySimulator.GUI.Controllers.BoardController;
import ece651.FactorySimulator.GUI.Controllers.ControlPairs;
import ece651.FactorySimulator.GUI.Controllers.RoadTileController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.awt.*;

public class GUIMain extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        ControlPairs<BoardController> boardPair = BoardController.createInstance(100, 50);
        Scene scene = new Scene((Parent) boardPair.getNode(), 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/ui/ucBoard.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/ui/ucRoadTile.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.show();

        ControlPairs<RoadTileController> road1 = RoadTileController.createInstance();
        boardPair.getController().putAt(1, 2, road1);
    }

    public static void run() {
        launch();
    }
}
