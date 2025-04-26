package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.GUIMain;
import ece651.FactorySimulator.Networking.DTOs.GameProgressCreateDTO;
import ece651.FactorySimulator.Networking.DTOs.GameProgressSummaryDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SessionedResponseCallback;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class NewGameController {
    @FXML
    private ComboBox<String> cboInitJson;

    @FXML
    private TextField txtGameName;

    @FXML
    private Button btnCreate;

    @FXML
    private Button btnBack;

    @FXML
    private Label lblStatus;

    private NetworkClient networkClient;
    private Stage primaryStage;
    private GUIMain mainApplication;

    public void initialize() {
        // Initialize UI components
        btnCreate.setOnAction(event -> handleCreate());
        btnBack.setOnAction(event -> handleBack());

        // Validate input
        txtGameName.textProperty().addListener((observable, oldValue, newValue) -> {
            btnCreate.setDisable(newValue.trim().isEmpty() || cboInitJson.getSelectionModel().isEmpty());
        });

        cboInitJson.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            btnCreate.setDisable(newValue == null || txtGameName.getText().trim().isEmpty());
        });

        btnCreate.setDisable(true);
    }

    public void setNetworkClient(NetworkClient networkClient) {
        this.networkClient = networkClient;
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void setMainApplication(GUIMain mainApplication) {
        this.mainApplication = mainApplication;
    }

    public void loadInitJsonNames() {
        lblStatus.setText("Loading initial configurations...");

        networkClient.getInitJsonNames(new SessionedResponseCallback<List<String>>() {
            @Override
            public void onSuccess(List<String> data) {
                Platform.runLater(() -> {
                    ObservableList<String> items = FXCollections.observableArrayList(data);
                    cboInitJson.setItems(items);
                    lblStatus.setText("Loaded " + data.size() + " initial configurations");
                });
            }

            @Override
            public void onInvalidSession() {
                Platform.runLater(() -> {
                    lblStatus.setText("Session expired, please log in again");
                    try {
                        mainApplication.loadLoginScene(primaryStage);
                    } catch (Exception e) {
                        lblStatus.setText("Failed to load login screen: " + e.getMessage());
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                Platform.runLater(() -> {
                    lblStatus.setText("Failed to load initial configurations: " + errorMessage);
                });
            }
        });
    }

    private void handleCreate() {
        String gameName = txtGameName.getText().trim();
        String initJson = cboInitJson.getSelectionModel().getSelectedItem();

        if (gameName.isEmpty() || initJson == null) {
            lblStatus.setText("Please enter a game name and select an initial configuration");
            return;
        }

        lblStatus.setText("Creating game...");
        btnCreate.setDisable(true);

        GameProgressCreateDTO createDTO = new GameProgressCreateDTO(gameName, initJson);

        networkClient.createGameProgress(createDTO, new SessionedResponseCallback<GameProgressSummaryDTO>() {
            @Override
            public void onSuccess(GameProgressSummaryDTO data) {
                Platform.runLater(() -> {
                    lblStatus.setText("Game created successfully");
                    // Return to the game progress screen instead of directly loading the game
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/frmGameProgress.fxml"));
                        Parent progressRoot = loader.load();

                        GameProgressController progressController = loader.getController();
                        progressController.setNetworkClient(networkClient);
                        progressController.setPrimaryStage(primaryStage);
                        progressController.setMainApplication(mainApplication);
                        // Reload the game progress list so the newly created game is displayed
                        progressController.loadGameProgresses();

                        Scene progressScene = new Scene(progressRoot, 600, 500);
                        progressScene.getStylesheets().add(getClass().getResource("/ui/common.css").toExternalForm());
                        progressScene.getStylesheets().add(getClass().getResource("/ui/frmGameProgress.css").toExternalForm());

                        primaryStage.setScene(progressScene);
                    } catch (IOException e) {
                        lblStatus.setText("Failed to return to the game progress screen: " + e.getMessage());
                        btnCreate.setDisable(false);
                    }
                });
            }

            @Override
            public void onInvalidSession() {
                Platform.runLater(() -> {
                    lblStatus.setText("Session expired, please log in again");
                    try {
                        mainApplication.loadLoginScene(primaryStage);
                    } catch (Exception e) {
                        lblStatus.setText("Failed to load login screen: " + e.getMessage());
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                Platform.runLater(() -> {
                    lblStatus.setText("Failed to create game: " + errorMessage);
                    btnCreate.setDisable(false);
                });
            }
        });
    }

    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/frmGameProgress.fxml"));
            Parent progressRoot = loader.load();

            GameProgressController progressController = loader.getController();
            progressController.setNetworkClient(networkClient);
            progressController.setPrimaryStage(primaryStage);
            progressController.setMainApplication(mainApplication);
            progressController.loadGameProgresses();

            Scene progressScene = new Scene(progressRoot, 600, 500);
            progressScene.getStylesheets().add(getClass().getResource("/ui/common.css").toExternalForm());
            progressScene.getStylesheets().add(getClass().getResource("/ui/frmGameProgress.css").toExternalForm());

            primaryStage.setScene(progressScene);
        } catch (IOException e) {
            lblStatus.setText("Failed to return to the game progress screen: " + e.getMessage());
        }
    }
}