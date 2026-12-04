package electricity.billing.system.after.controller;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.AuthenticationService;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public final class LoginController {

    private final AuthenticationService authenticationService;
    private final SceneManager sceneManager;
    private final SessionContext sessionContext;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ComboBox<UserType> userTypeComboBox;

    @FXML
    private Label messageLabel;

    public LoginController(
            AuthenticationService authenticationService,
            SceneManager sceneManager,
            SessionContext sessionContext) {

        this.authenticationService =
                Objects.requireNonNull(authenticationService);

        this.sceneManager =
                Objects.requireNonNull(sceneManager);

        this.sessionContext =
                Objects.requireNonNull(sessionContext);
    }
    @FXML
    private void initialize() {

        sessionContext.clear();

        userTypeComboBox.getItems()
                .setAll(UserType.values());

        userTypeComboBox.setValue(UserType.CUSTOMER);

        messageLabel.setText("");
    }

    @FXML
    private void handleLogin() {

        messageLabel.setText("");

        try {

            User user = authenticationService.login(
                    usernameField.getText(),
                    passwordField.getText(),
                    userTypeComboBox.getValue()
            );

            if (user == null) {

                messageLabel.setText("Invalid credentials.");
                passwordField.clear();

                return;
            }

            sessionContext.setAuthenticatedUser(user);

            try {

                sceneManager.switchScene("dashboard.fxml");

            } catch (IOException e) {

                sessionContext.clear();

                messageLabel.setText(
                        "Unable to open dashboard."
                );
            }

        } catch (IllegalArgumentException e) {

            messageLabel.setText(e.getMessage());

        } catch (SQLException e) {

            messageLabel.setText(
                    "Database error. Please try again."
            );
        }
    }

    @FXML
    private void handleSignup() {

        try {

            sceneManager.switchScene("signup.fxml");

        } catch (IOException e) {

            messageLabel.setText(
                    "Unable to open registration page."
            );
        }
    }

    @FXML
    private void handleClear() {

        usernameField.clear();
        passwordField.clear();

        userTypeComboBox.setValue(UserType.CUSTOMER);

        messageLabel.setText("");
    }
}