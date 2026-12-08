package application.controller;

import application.model.Account;
import application.service.AtmService;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginController {

    private final AtmService atmService = new AtmService();

    public void showLogin(Stage stage) {

        // Create title
        Label title = new Label("CAMPUS BANK");

        title.setStyle("-fx-font-size: 26px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #183e65;");

        Label subtitle = new Label("ATM Banking Simulator");

        // Create input fields
        Label accountLabel = new Label("Account Number:");
        TextField accountField = new TextField();

        accountField.setPromptText("Enter account number");

        Label pinLabel = new Label("PIN:");
        PasswordField pinField = new PasswordField();

        pinField.setPromptText("Enter PIN");

        // Create buttons
        Button loginButton = new Button("Login");
        Button clearButton = new Button("Clear");

        loginButton.setStyle("-fx-background-color: #183e65;"
                + "-fx-text-fill: white;");

        loginButton.setPrefWidth(100);
        clearButton.setPrefWidth(100);

        // Status message
        Label statusLabel =
                new Label("Please enter your account details.");

        statusLabel.setWrapText(true);

        // Progress indicator
        ProgressIndicator progress = new ProgressIndicator();

        progress.setPrefSize(30, 30);
        progress.setVisible(false);
        progress.setManaged(false);

        // GridPane for input fields
        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(15);
        form.setAlignment(Pos.CENTER);

        form.add(accountLabel, 0, 0);
        form.add(accountField, 1, 0);

        form.add(pinLabel, 0, 1);
        form.add(pinField, 1, 1);

        // HBox for buttons
        HBox buttonBox = new HBox(15);

        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(
                loginButton, clearButton);

        // VBox for main layout
        VBox root = new VBox(20);

        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        root.setStyle("-fx-background-color: #e8edf3;");

        root.getChildren().addAll(
                title,
                subtitle,
                form,
                buttonBox,
                progress,
                statusLabel
        );

        // Clear button event
        clearButton.setOnAction(e -> {

            accountField.clear();
            pinField.clear();

            statusLabel.setText(
                    "Please enter your account details.");

            statusLabel.setStyle("-fx-text-fill: black;");

            accountField.requestFocus();
        });

        // Login button event
        loginButton.setOnAction(e -> {

            String accountNumber = accountField.getText();
            String pin = pinField.getText();

            if (accountNumber.isBlank() || pin.isBlank()) {

                statusLabel.setText(
                        "Please enter account number and PIN.");

                statusLabel.setStyle("-fx-text-fill: red;");

                return;
            }

            statusLabel.setText("Processing...");
            statusLabel.setStyle("-fx-text-fill: blue;");

            loginButton.setDisable(true);
            clearButton.setDisable(true);
            accountField.setDisable(true);
            pinField.setDisable(true);

            progress.setVisible(true);
            progress.setManaged(true);

            // Background Task
            Task<Account> loginTask = new Task<Account>() {

                @Override
                protected Account call() throws Exception {

                    return atmService.login(accountNumber, pin);
                }
            };

            // Task completed successfully
            loginTask.setOnSucceeded(event -> {

                loginButton.setDisable(false);
                clearButton.setDisable(false);
                accountField.setDisable(false);
                pinField.setDisable(false);

                progress.setVisible(false);
                progress.setManaged(false);

                Account account = loginTask.getValue();

                if (account != null) {

                    statusLabel.setText(
                            "Login successful! Welcome "
                            + account.getCustomerName());

                    statusLabel.setStyle(
                            "-fx-text-fill: green;");

                    pinField.clear();
                    
                    DashboardController dashboardController =
                            new DashboardController();

                    dashboardController.showDashboard(stage, account);

                } else {

                    statusLabel.setText(
                            "Invalid account number or PIN.");

                    statusLabel.setStyle(
                            "-fx-text-fill: red;");
                }
            });

            // Task failed
            loginTask.setOnFailed(event -> {

                loginButton.setDisable(false);
                clearButton.setDisable(false);
                accountField.setDisable(false);
                pinField.setDisable(false);

                progress.setVisible(false);
                progress.setManaged(false);

                statusLabel.setText(
                        "Login failed. Please try again.");

                statusLabel.setStyle("-fx-text-fill: red;");
            });

            // Start background thread
            Thread thread = new Thread(loginTask);

            thread.setDaemon(true);
            thread.start();
        });

        // Create scene and stage
        Scene scene = new Scene(root, 500, 400);

        stage.setTitle("Campus Bank - ATM Login");
        stage.setScene(scene);
        stage.show();
    }
}
