package ece651.FactorySimulator;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.GUI.ControlPairs;
import ece651.FactorySimulator.GUI.Controllers.GameProgressController;
import ece651.FactorySimulator.GUI.Controllers.LoginController;
import ece651.FactorySimulator.GUI.Controllers.MainController;
import ece651.FactorySimulator.Networking.NetworkClient;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class GUIMain extends Application {
    private static EventQueue eventQueue;
    private static NetworkClient networkClient;

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load the login scene
        loadLoginScene(primaryStage);

        // Set the primary stage
        primaryStage.setTitle("Factory Simulator - ECE 651 Group 7");
        primaryStage.show();
    }

    public void loadLoginScene(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/frmLogin.fxml"));
        Parent loginRoot = loader.load();

        LoginController loginController = loader.getController();
        loginController.setNetworkClient(networkClient);
        loginController.setPrimaryStage(primaryStage);
        loginController.setMainApplication(this);

        Scene loginScene = new Scene(loginRoot, 400, 500);
        loginScene.getStylesheets().add(getClass().getResource("/ui/common.css").toExternalForm());
        loginScene.getStylesheets().add(getClass().getResource("/ui/frmLogin.css").toExternalForm());

        primaryStage.setScene(loginScene);
    }

    public void loadGameProgressScene(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/frmGameProgress.fxml"));
        Parent progressRoot = loader.load();

        GameProgressController progressController = loader.getController();
        progressController.setNetworkClient(networkClient);
        progressController.setPrimaryStage(primaryStage);
        progressController.setMainApplication(this);
        progressController.loadGameProgresses();

        Scene progressScene = new Scene(progressRoot, 600, 500);
        progressScene.getStylesheets().add(getClass().getResource("/ui/common.css").toExternalForm());
        progressScene.getStylesheets().add(getClass().getResource("/ui/frmGameProgress.css").toExternalForm());

        primaryStage.setScene(progressScene);
    }

    public void loadMainScene(Stage primaryStage, long progressId, FactorySimulationData data) throws Exception {
        // Initialize the main scene
        data.setEventQueue(GUIMain.eventQueue);
        DataBuilder dataBuilder = new DataBuilder(data);
        dataBuilder.build();
        ControlPairs<MainController> mainPair = MainController.createInstance(primaryStage, eventQueue, data);
        mainPair.getController().setNetworkClient(networkClient);
        mainPair.getController().setProgressId(progressId);

        // Service Popup Log Panel
        StackPane root = new StackPane(mainPair.getNode());
        mainPair.getController().setLogPanelOverlayContainer(root);

        // Show the main scene
        Scene scene = new Scene(root, 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/ui/common.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/ui/ucLogPanel.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/ui/frmPopupMenu.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setWidth(1280);
        primaryStage.setHeight(720);
        primaryStage.centerOnScreen();
    }


    public static void run(NetworkClient client, EventQueue eventQueue) {
        GUIMain.networkClient = client;
        GUIMain.eventQueue = eventQueue;
        launch();
    }
}
