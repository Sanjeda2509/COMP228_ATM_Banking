package application;

import javafx.application.Application;
import javafx.stage.Stage;

import application.controller.LoginController;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        LoginController loginController =
                new LoginController();

        loginController.showLogin(primaryStage);
    }

    public static void main(String[] args) {

        launch(args);
    }
}
