package electricity.billing.system.after.controller;

import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.AuthenticationService;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public final class SignupController {

    private final AuthenticationService authenticationService;
    private final SceneManager sceneManager;
    private final SessionContext sessionContext;

    @FXML
    private ComboBox<UserType> userTypeComboBox;

    @FXML
    private Label identifierLabel;

    @FXML
    private TextField identifierField;

    @FXML
    private TextField nameField;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button findCustomerButton;

    @FXML
    private Label messageLabel;

    private String verifiedMeterNumber;

    public SignupController(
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

        userTypeComboBox.getItems().setAll(UserType.CUSTOMER);

        if (sessionContext.isAdmin()) {
            userTypeComboBox.getItems().add(UserType.ADMIN);
        }

        identifierField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    verifiedMeterNumber = null;

                    if (userTypeComboBox.getValue()
                            == UserType.CUSTOMER) {

                        nameField.clear();
                    }
                }
        );

        userTypeComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    handleRoleChange();
                }
        );

        userTypeComboBox.setValue(UserType.CUSTOMER);

        configureFields();

        messageLabel.setText("");
    }
    @FXML
    private void handleRoleChange() {
        handleClear();
        configureFields();
    }

    private void configureFields() {
        boolean admin =
                userTypeComboBox.getValue() == UserType.ADMIN;
        identifierLabel.setText(
                admin ? "Employee ID" : "Meter number"
        );

        identifierField.setPromptText(
                admin ? "Enter employee ID" : "Enter meter number"
        );

        nameField.setEditable(admin);

        nameField.setPromptText(
                admin ? "Enter full name" : "Customer name"
        );

        findCustomerButton.setVisible(!admin);
        findCustomerButton.setManaged(!admin);
    }

    @FXML
    private void handleFindCustomer() {

        if (userTypeComboBox.getValue() != UserType.CUSTOMER) {
            return;
        }

        verifiedMeterNumber = null;
        nameField.clear();

        try {

            String meterNumber =
                    identifierField.getText().trim();

            String name =
                    authenticationService.findCustomerName(
                            meterNumber
                    );

            if (name == null) {

                showError("Customer not found.");

                return;
            }

            nameField.setText(name);
            verifiedMeterNumber = meterNumber;

            showSuccess("Customer found.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError("Unable to retrieve customer information.");
        }
    }

    @FXML
    private void handleSignup() {

        messageLabel.setText("");

        try {

            boolean registered;

            UserType userType = userTypeComboBox.getValue();

            if (userType == UserType.ADMIN) {

                registered = authenticationService.registerAdmin(
                        sessionContext.getAuthenticatedUser(),
                        identifierField.getText(),
                        usernameField.getText(),
                        nameField.getText(),
                        passwordField.getText()
                );

            } else if (userType == UserType.CUSTOMER) {

                String meterNumber =
                        identifierField.getText().trim();

                if (!meterNumber.equals(verifiedMeterNumber)) {

                    showError("Find the customer before registering.");

                    return;
                }

                registered = authenticationService.registerCustomer(
                        meterNumber,
                        usernameField.getText(),
                        passwordField.getText()
                );

            } else {

                showError("Select a user type.");

                return;
            }

            if (registered) {

                handleClear();

                showSuccess("Account registered successfully.");

            } else {

                showError(
                        "Registration failed. Account may already exist."
                );
            }

        } catch (IllegalArgumentException | SecurityException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError("Database error during registration.");
        }
    }

    @FXML
    private void handleClear() {

        verifiedMeterNumber = null;

        identifierField.clear();
        nameField.clear();
        usernameField.clear();
        passwordField.clear();

        messageLabel.setText("");
    }

    @FXML
    private void handleBack() {

        try {

            if (sessionContext.isAuthenticated()) {

                sceneManager.switchScene("dashboard.fxml");

            } else {

                sceneManager.switchScene("login.fxml");
            }

        } catch (IOException e) {

            showError("Unable to return to the previous page.");
        }
    }

    private void showError(String message) {

        messageLabel.getStyleClass().remove("success-label");

        if (!messageLabel.getStyleClass().contains("error-label")) {
            messageLabel.getStyleClass().add("error-label");
        }

        messageLabel.setText(message);
    }

    private void showSuccess(String message) {

        messageLabel.getStyleClass().remove("error-label");

        if (!messageLabel.getStyleClass().contains("success-label")) {
            messageLabel.getStyleClass().add("success-label");
        }

        messageLabel.setText(message);
    }
}