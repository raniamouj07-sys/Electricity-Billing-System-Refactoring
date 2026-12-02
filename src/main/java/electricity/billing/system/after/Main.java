package electricity.billing.system.after;

import electricity.billing.system.after.navigation.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        primaryStage.setTitle("Electricity Billing System");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        SceneManager sceneManager =
                new SceneManager(primaryStage);

        sceneManager.switchScene("dashboard.fxml");
    }

    public static void main(String[] args) {
        launch(args);
    }
}