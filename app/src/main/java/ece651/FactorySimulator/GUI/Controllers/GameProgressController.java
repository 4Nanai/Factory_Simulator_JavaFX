package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.GUIMain;
import ece651.FactorySimulator.Networking.DTOs.GameProgressSummaryDTO;
import ece651.FactorySimulator.Networking.DTOs.SimulationResponseDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.SessionedResponseCallback;
import ece651.FactorySimulator.Networking.SimulationResponseCallback;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class GameProgressController {
    @FXML
    private ListView<GameProgressSummaryDTO> lvGameProgresses;

    @FXML
    private Button btnContinue;

    @FXML
    private Button btnNew;

    @FXML
    private Button btnDelete;

    @FXML
    private Label lblStatus;

    private NetworkClient networkClient;
    private Stage primaryStage;
    private GUIMain mainApplication;

    public void initialize() {
        // Initialize UI components
        btnContinue.setDisable(true);
        btnDelete.setDisable(true);

        // Set ListView cell factory for custom display
        lvGameProgresses.setCellFactory(param -> new ListCell<GameProgressSummaryDTO>() {
            @Override
            protected void updateItem(GameProgressSummaryDTO item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    // Create custom layout
                    VBox container = new VBox(5);

                    // Game name (large font, bold)
                    Label nameLabel = new Label(item.getName());
                    nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                    // Creation time and last update time
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                    Label createdLabel = new Label("Created at: " +
                            dateFormat.format(new Date(item.getCreatedAt())));
                    createdLabel.setStyle("-fx-font-size: 12px;");

                    Label updatedLabel = new Label("Last updated: " +
                            dateFormat.format(new Date(item.getLastUpdated())));
                    updatedLabel.setStyle("-fx-font-size: 12px;");

                    container.getChildren().addAll(nameLabel, createdLabel, updatedLabel);
                    setGraphic(container);
                }
            }
        });

        // Add selection listener
        lvGameProgresses.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    btnContinue.setDisable(newValue == null);
                    btnDelete.setDisable(newValue == null);
                });

        // Set button events
        btnContinue.setOnAction(event -> handleContinue());
        btnNew.setOnAction(event -> handleNew());
        btnDelete.setOnAction(event -> handleDelete());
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

    public void loadGameProgresses() {
        lblStatus.setText("Loading game progress...");

        networkClient.getGameProgresses(new SessionedResponseCallback<List<GameProgressSummaryDTO>>() {
            @Override
            public void onSuccess(List<GameProgressSummaryDTO> data) {
                Platform.runLater(() -> {
                    ObservableList<GameProgressSummaryDTO> items = FXCollections.observableArrayList(data);
                    lvGameProgresses.setItems(items);
                    lblStatus.setText("Loaded " + data.size() + " game progress(es)");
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
                    lblStatus.setText("Failed to load game progress: " + errorMessage);
                });
            }
        });
    }

    private void handleContinue() {
        GameProgressSummaryDTO selected = lvGameProgresses.getSelectionModel().getSelectedItem();
        if (selected != null) {
            lblStatus.setText("Loading game data...");
            btnContinue.setDisable(true);

            // First, get the current game state
            networkClient.getCurrentState(selected.getID(), new SimulationResponseCallback() {
                @Override
                public void onSuccess(SimulationResponseDTO response) {
                    Platform.runLater(() -> {
                        try {
                            // Get FactorySimulationData from the response
                            FactorySimulationData gameData = response.getData();
                            // Then call loadMainScene with all required parameters
                            mainApplication.loadMainScene(primaryStage, selected.getID(), gameData);
                            lblStatus.setText("Game loaded successfully");
                        } catch (Exception e) {
                            lblStatus.setText("Failed to load game: " + e.getMessage());
                            btnContinue.setDisable(false);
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
                        lblStatus.setText("Failed to load game state: " + errorMessage);
                        btnContinue.setDisable(false);
                    });
                }
            });
        }
    }


    private void handleNew() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/frmNewGame.fxml"));
            Parent newGameRoot = loader.load();

            NewGameController newGameController = loader.getController();
            newGameController.setNetworkClient(networkClient);
            newGameController.setPrimaryStage(primaryStage);
            newGameController.setMainApplication(mainApplication);
            newGameController.loadInitJsonNames();

            Scene newGameScene = new Scene(newGameRoot, 400, 500);
            newGameScene.getStylesheets().add(getClass().getResource("/ui/common.css").toExternalForm());
            newGameScene.getStylesheets().add(getClass().getResource("/ui/frmNewGame.css").toExternalForm());

            primaryStage.setScene(newGameScene);
        } catch (IOException e) {
            lblStatus.setText("Failed to load new game screen: " + e.getMessage());
        }
    }

    private void handleDelete() {
        GameProgressSummaryDTO selected = lvGameProgresses.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Game Progress");
            alert.setHeaderText("Confirm Deletion");
            alert.setContentText("Are you sure you want to delete the game progress \"" + selected.getName() + "\"? This action cannot be undone.");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                lblStatus.setText("Deleting game progress...");
                btnDelete.setDisable(true);

                networkClient.deleteGameProgress(selected.getName(), new SessionedResponseCallback<String>() {
                    @Override
                    public void onSuccess(String data) {
                        Platform.runLater(() -> {
                            lblStatus.setText("Game progress deleted");
                            loadGameProgresses(); // Reload the list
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
                            lblStatus.setText("Failed to delete game progress: " + errorMessage);
                            btnDelete.setDisable(false);
                        });
                    }
                });
            }
        }
    }
}