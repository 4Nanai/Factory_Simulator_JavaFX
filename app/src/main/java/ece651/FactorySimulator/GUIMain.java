package ece651.FactorySimulator;

import ece651.FactorySimulator.GUI.Controllers.BoardController;
import ece651.FactorySimulator.GUI.ControlPairs;
import ece651.FactorySimulator.GUI.Controllers.LogPanelController;
import ece651.FactorySimulator.GUI.Controllers.RoadTileController;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GUIMain extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        BorderPane mainContent = new BorderPane();

        ControlPairs<BoardController> boardPair = BoardController.createInstance(100, 50);
        mainContent.setCenter(boardPair.getNode());

        ControlPairs<LogPanelController> logPanelPair = LogPanelController.createInstance();
        mainContent.setBottom(logPanelPair.getNode());

        StackPane root = new StackPane(mainContent);

        logPanelPair.getController().setOverlayContainer(root);

        Scene scene = new Scene(root, 1280, 720);

        scene.getStylesheets().add(getClass().getResource("/ui/ucLogPanel.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/ui/ucBoard.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/ui/ucRoadTile.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.show();

        ControlPairs<RoadTileController> road1 = RoadTileController.createInstance();
        boardPair.getController().putAt(1, 2, road1);
        boardPair.getController().addOnTileClickedHandler((e) -> {
            String msg = "Clicked on tile at " + e.getContent().getCoord().getColumn() + ", " + e.getContent().getCoord().getRow() + " is "
                    + (e.getContent().getControlPairs() != null ? e.getContent().getControlPairs().getController().getClass().toString() : "null");
            System.out.println(msg);
            logPanelPair.getController().addMessage(LogPanelController.LogLevel.INFO, msg);
        });
        logPanelPair.getController().addMessage(LogPanelController.LogLevel.INFO, "Info message");
        logPanelPair.getController().addMessage(LogPanelController.LogLevel.WARNING, "Warning message");
        logPanelPair.getController().addMessage(LogPanelController.LogLevel.ERROR, "Error message");

    }

    public static void run() {
        launch();
    }
}
