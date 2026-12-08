package application.controller;

import application.model.Account;
import application.model.BankTransaction;
import application.service.AtmService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class DashboardController {

    private final AtmService atmService = new AtmService();

    private Label balanceLabel;
    private Label statusLabel;
    private TextField amountField;
    private ProgressIndicator progress;
    private GridPane buttonPane;
    private Button logoutButton;

    public void showDashboard(Stage stage, Account account) {

        // Header
        Label title = new Label("CAMPUS BANK - ATM");

        title.setStyle("-fx-font-size: 24px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: white;");

        HBox header = new HBox(title);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #183e65;");

        // Customer information
        Label welcomeLabel = new Label(
                "Welcome, " + account.getCustomerName());

        welcomeLabel.setStyle("-fx-font-size: 18px;"
                + "-fx-font-weight: bold;");

        String number = account.getAccountNumber();

        String maskedNumber = number.length() > 4
                ? "*".repeat(number.length() - 4)
                  + number.substring(number.length() - 4)
                : "****";

        Label accountLabel = new Label(
                "Account Number: " + maskedNumber);

        Label balanceTitle = new Label("Available Balance");

        balanceLabel = new Label(
                "$" + account.getBalance().toPlainString());

        balanceLabel.setStyle("-fx-font-size: 30px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: green;");

        // Amount field
        amountField = new TextField();
        amountField.setPromptText("Enter amount");
        amountField.setMaxWidth(250);

        Label amountLabel = new Label("Enter Amount ($):");

        // Buttons
        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");
        Button refreshButton = new Button("Refresh Balance");
        Button historyButton = new Button("Transaction History");

        logoutButton = new Button("Logout");

        Button[] buttons = {
                depositButton, withdrawButton,
                refreshButton, historyButton
        };

        for (Button button : buttons) {

            button.setPrefWidth(180);
            button.setPrefHeight(35);

            button.setStyle(
                    "-fx-background-color: #183e65;"
                    + "-fx-text-fill: white;");
        }

        logoutButton.setPrefWidth(180);

        logoutButton.setStyle(
                "-fx-background-color: #a53b3b;"
                + "-fx-text-fill: white;");

        // GridPane for buttons
        buttonPane = new GridPane();

        buttonPane.setHgap(15);
        buttonPane.setVgap(15);
        buttonPane.setAlignment(Pos.CENTER);

        buttonPane.add(depositButton, 0, 0);
        buttonPane.add(withdrawButton, 1, 0);
        buttonPane.add(refreshButton, 0, 1);
        buttonPane.add(historyButton, 1, 1);

        // Status and progress
        statusLabel = new Label("Select an ATM operation.");
        statusLabel.setWrapText(true);

        progress = new ProgressIndicator();
        progress.setPrefSize(30, 30);
        progress.setVisible(false);
        progress.setManaged(false);

        // Main content
        VBox content = new VBox(15);

        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25));

        content.getChildren().addAll(
                welcomeLabel,
                accountLabel,
                balanceTitle,
                balanceLabel,
                new Separator(),
                amountLabel,
                amountField,
                buttonPane,
                logoutButton,
                progress,
                statusLabel
        );

        // Deposit event
        depositButton.setOnAction(e ->
                processAmount(account, true));

        // Withdrawal event
        withdrawButton.setOnAction(e ->
                processAmount(account, false));

        // Refresh balance event
        refreshButton.setOnAction(e ->
                refreshBalance(account));

        // Transaction history event
        historyButton.setOnAction(e ->
                showHistory(account, stage));

        // Logout event
        logoutButton.setOnAction(e -> {

            LoginController loginController =
                    new LoginController();

            loginController.showLogin(stage);
        });

        // BorderPane layout
        BorderPane root = new BorderPane();

        root.setTop(header);
        root.setCenter(content);

        root.setStyle("-fx-background-color: #e8edf3;");

        Scene scene = new Scene(root, 600, 650);

        stage.setTitle("Campus Bank - ATM Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    // Process deposit or withdrawal
    private void processAmount(Account account,
                               boolean isDeposit) {

        String amountText = amountField.getText();

        setBusy(true);

        Task<BigDecimal> task = new Task<BigDecimal>() {

            @Override
            protected BigDecimal call() throws Exception {

                if (isDeposit) {

                    return atmService.deposit(
                            account.getAccountId(),
                            amountText);

                } else {

                    return atmService.withdraw(
                            account.getAccountId(),
                            amountText);
                }
            }
        };

        task.setOnSucceeded(e -> {

            BigDecimal newBalance = task.getValue();

            account.setBalance(newBalance);

            balanceLabel.setText(
                    "$" + newBalance.toPlainString());

            amountField.clear();

            setBusy(false);

            statusLabel.setText(isDeposit
                    ? "Deposit successful!"
                    : "Withdrawal successful!");

            statusLabel.setStyle("-fx-text-fill: green;");
        });

        task.setOnFailed(e -> {

            setBusy(false);
            showError(task.getException());
        });

        startTask(task);
    }

    // Refresh account balance
    private void refreshBalance(Account account) {

        setBusy(true);

        Task<BigDecimal> task = new Task<BigDecimal>() {

            @Override
            protected BigDecimal call() throws Exception {

                return atmService.getBalance(
                        account.getAccountId());
            }
        };

        task.setOnSucceeded(e -> {

            BigDecimal balance = task.getValue();

            account.setBalance(balance);

            balanceLabel.setText(
                    "$" + balance.toPlainString());

            setBusy(false);

            statusLabel.setText("Balance refreshed!");
            statusLabel.setStyle("-fx-text-fill: green;");
        });

        task.setOnFailed(e -> {

            setBusy(false);
            showError(task.getException());
        });

        startTask(task);
    }

    // Load transaction history
    private void showHistory(Account account, Stage owner) {

        setBusy(true);

        Task<List<BankTransaction>> task =
                new Task<List<BankTransaction>>() {

            @Override
            protected List<BankTransaction> call()
                    throws Exception {

                return atmService.getTransactionHistory(
                        account.getAccountId());
            }
        };

        task.setOnSucceeded(e -> {

            setBusy(false);

            statusLabel.setText("Transaction history loaded.");
            statusLabel.setStyle("-fx-text-fill: green;");

            openHistoryWindow(task.getValue(), owner);
        });

        task.setOnFailed(e -> {

            setBusy(false);
            showError(task.getException());
        });

        startTask(task);
    }

    // Create transaction history window
    private void openHistoryWindow(
            List<BankTransaction> transactions,
            Stage owner) {

        TableView<BankTransaction> table =
                new TableView<>();

        TableColumn<BankTransaction, Long> idColumn =
                new TableColumn<>("Transaction ID");

        idColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getTransactionId()));

        TableColumn<BankTransaction, LocalDateTime> timeColumn =
                new TableColumn<>("Date / Time");

        timeColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getTransactionTime()));

        TableColumn<BankTransaction, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getTransactionType()));

        TableColumn<BankTransaction, BigDecimal> amountColumn =
                new TableColumn<>("Amount");

        amountColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getAmount()));

        TableColumn<BankTransaction, BigDecimal> balanceColumn =
                new TableColumn<>("Balance After");

        balanceColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getBalanceAfter()));

        table.getColumns().add(idColumn);
        table.getColumns().add(timeColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(amountColumn);
        table.getColumns().add(balanceColumn);

        idColumn.setPrefWidth(110);
        timeColumn.setPrefWidth(200);
        typeColumn.setPrefWidth(120);
        amountColumn.setPrefWidth(110);
        balanceColumn.setPrefWidth(130);

        table.getItems().setAll(transactions);

        Label title = new Label("Transaction History");

        title.setStyle("-fx-font-size: 22px;"
                + "-fx-font-weight: bold;");

        Button closeButton = new Button("Close");

        VBox root = new VBox(15);

        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                title, table, closeButton);

        VBox.setVgrow(table, Priority.ALWAYS);

        Stage historyStage = new Stage();

        historyStage.initOwner(owner);
        historyStage.initModality(
                javafx.stage.Modality.WINDOW_MODAL);

        historyStage.setTitle("Campus Bank - Transaction History");

        historyStage.setScene(
                new Scene(root, 750, 400));

        closeButton.setOnAction(e ->
                historyStage.close());

        historyStage.show();
    }

    // Control UI during background operations
    private void setBusy(boolean busy) {

        buttonPane.setDisable(busy);
        logoutButton.setDisable(busy);
        amountField.setDisable(busy);

        progress.setVisible(busy);
        progress.setManaged(busy);

        if (busy) {

            statusLabel.setText("Processing...");
            statusLabel.setStyle("-fx-text-fill: blue;");
        }
    }

    // Display error message
    private void showError(Throwable error) {

        String message = error == null
                ? null : error.getMessage();

        if (error instanceof IllegalArgumentException
                || "Insufficient funds.".equals(message)
                || "Invalid transaction amount.".equals(message)
                || "Account not found.".equals(message)) {

            statusLabel.setText(message);

        } else {

            statusLabel.setText(
                    "Operation failed. Please try again.");
        }

        statusLabel.setStyle("-fx-text-fill: red;");
    }

    // Start background thread
    private void startTask(Task<?> task) {

        Thread thread = new Thread(task);

        thread.setDaemon(true);
        thread.start();
    }
}