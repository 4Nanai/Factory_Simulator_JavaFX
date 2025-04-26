package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.GUIMain;
import ece651.FactorySimulator.Networking.DTOs.UserLoginDTO;
import ece651.FactorySimulator.Networking.NetworkClient;
import ece651.FactorySimulator.Networking.ResponseCallback;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {
    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Button btnLogin;

    @FXML
    private Button btnRegister;

    @FXML
    private Label lblStatus;

    private NetworkClient networkClient;
    private Stage primaryStage;
    private GUIMain mainApplication;

    public void initialize() {
        // Initialize UI components
        btnLogin.setOnAction(event -> handleLogin());
        btnRegister.setOnAction(event -> handleRegisterClick());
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

    private void handleLogin() {
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Please enter username and password");
            return;
        }

        lblStatus.setText("Logging in...");
        btnLogin.setDisable(true);

        UserLoginDTO loginDTO = new UserLoginDTO(username, password);

        networkClient.login(loginDTO, new ResponseCallback<String>() {
            @Override
            public void onSuccess(String data) {
                Platform.runLater(() -> {
                    try {
                        mainApplication.loadGameProgressScene(primaryStage);
                    } catch (Exception e) {
                        lblStatus.setText("Failed to load game progress screen: " + e.getMessage());
                        btnLogin.setDisable(false);
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                Platform.runLater(() -> {
                    lblStatus.setText("Login failed: " + errorMessage);
                    btnLogin.setDisable(false);
                });
            }
        });
    }

    private void handleRegisterClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/frmRegister.fxml"));
            Parent registerRoot = loader.load();

            RegisterController registerController = loader.getController();
            registerController.setNetworkClient(networkClient);
            registerController.setPrimaryStage(primaryStage);
            registerController.setMainApplication(mainApplication);

            Scene registerScene = new Scene(registerRoot, 400, 500);
            registerScene.getStylesheets().add(getClass().getResource("/ui/common.css").toExternalForm());
            registerScene.getStylesheets().add(getClass().getResource("/ui/frmRegister.css").toExternalForm());

            primaryStage.setScene(registerScene);
        } catch (IOException e) {
            lblStatus.setText("Failed to load registration screen: " + e.getMessage());
        }
    }
}