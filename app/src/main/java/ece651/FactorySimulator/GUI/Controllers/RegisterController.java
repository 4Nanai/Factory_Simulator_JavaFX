package ece651.FactorySimulator.GUI.Controllers;

import ece651.FactorySimulator.GUIMain;
import ece651.FactorySimulator.Networking.DTOs.UserRegistrationDTO;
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

public class RegisterController {
    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private PasswordField txtConfirmPassword;

    @FXML
    private Button btnRegister;

    @FXML
    private Button btnBack;

    @FXML
    private Label lblStatus;

    private NetworkClient networkClient;
    private Stage primaryStage;
    private GUIMain mainApplication;

    public void initialize() {
        // Initialize UI components
        btnRegister.setOnAction(event -> handleRegister());
        btnBack.setOnAction(event -> handleBackToLogin());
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

    private void handleRegister() {
        String username = txtUsername.getText();
        String password = txtPassword.getText();
        String confirmPassword = txtConfirmPassword.getText();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            lblStatus.setText("Please fill in all fields");
            return;
        }

        if (!password.equals(confirmPassword)) {
            lblStatus.setText("Passwords do not match");
            return;
        }

        lblStatus.setText("Registering...");
        btnRegister.setDisable(true);

        UserRegistrationDTO registrationDTO = new UserRegistrationDTO(username, password);

        networkClient.register(registrationDTO, new ResponseCallback<String>() {
            @Override
            public void onSuccess(String data) {
                Platform.runLater(() -> {
                    lblStatus.setText("Registration successful, please log in");
                    handleBackToLogin();
                });
            }

            @Override
            public void onError(String errorMessage) {
                Platform.runLater(() -> {
                    lblStatus.setText("Registration failed: " + errorMessage);
                    btnRegister.setDisable(false);
                });
            }
        });
    }

    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/frmLogin.fxml"));
            Parent loginRoot = loader.load();

            LoginController loginController = loader.getController();
            loginController.setNetworkClient(networkClient);
            loginController.setPrimaryStage(primaryStage);
            loginController.setMainApplication(mainApplication);

            Scene loginScene = new Scene(loginRoot, 400, 500);
            loginScene.getStylesheets().add(getClass().getResource("/ui/common.css").toExternalForm());
            loginScene.getStylesheets().add(getClass().getResource("/ui/frmLogin.css").toExternalForm());

            primaryStage.setScene(loginScene);
        } catch (IOException e) {
            lblStatus.setText("Failed to return to the login screen: " + e.getMessage());
        }
    }
}