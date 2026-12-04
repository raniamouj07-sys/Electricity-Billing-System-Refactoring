package electricity.billing.system.after.controller;

import electricity.billing.system.after.navigation.SceneManager;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.util.Duration;

import java.io.IOException;
import java.util.Objects;

public final class SplashController {

    private final SceneManager sceneManager;

    @FXML
    private Label messageLabel;

    public SplashController(SceneManager sceneManager) {

        this.sceneManager =
                Objects.requireNonNull(sceneManager);
    }

    @FXML
    private void initialize() {

        PauseTransition pause =
                new PauseTransition(Duration.seconds(2));

        pause.setOnFinished(event -> openLogin());

        pause.play();
    }

    private void openLogin() {

        try {

            sceneManager.switchScene("login.fxml");

        } catch (IOException e) {

            messageLabel.getStyleClass().add("error-label");

            messageLabel.setText("Unable to open the login page.");
        }
    }
}