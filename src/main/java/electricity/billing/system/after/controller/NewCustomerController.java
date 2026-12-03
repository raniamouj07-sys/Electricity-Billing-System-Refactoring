package electricity.billing.system.after.controller;

import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.CustomerService;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public final class NewCustomerController {

    private final CustomerService customerService;
    private final SceneManager sceneManager;
    private final SessionContext sessionContext;

    @FXML
    private TextField meterNumberField;

    @FXML
    private TextField nameField;

    @FXML
    private TextField addressField;

    @FXML
    private TextField cityField;

    @FXML
    private TextField stateField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private Button generateMeterButton;

    @FXML
    private Button createCustomerButton;

    @FXML
    private Button clearButton;

    @FXML
    private Label messageLabel;

    public NewCustomerController(
            CustomerService customerService,
            SceneManager sceneManager,
            SessionContext sessionContext) {

        this.customerService =
                Objects.requireNonNull(customerService);

        this.sceneManager =
                Objects.requireNonNull(sceneManager);

        this.sessionContext =
                Objects.requireNonNull(sessionContext);
    }

    @FXML
    private void initialize() {

        meterNumberField.setEditable(false);

        if (!sessionContext.isAdmin()) {

            setFormDisabled(true);

            createCustomerButton.setDisable(true);

            showError("Access denied.");

            return;
        }

        String pendingMeterNumber =
                sessionContext.getPendingMeterNumber();

        if (pendingMeterNumber != null) {

            meterNumberField.setText(pendingMeterNumber);

            prepareMeterRegistration();

        } else {

            handleGenerateMeterNumber();
        }
    }

    @FXML
    private void handleGenerateMeterNumber() {

        if (!sessionContext.isAdmin()) {

            showError("Access denied.");

            return;
        }

        if (sessionContext.getPendingMeterNumber() != null) {
            return;
        }

        try {

            String meterNumber =
                    customerService.generateAvailableMeterNumber();

            meterNumberField.setText(meterNumber);

            createCustomerButton.setDisable(false);

            messageLabel.setText("");

        } catch (SQLException e) {

            meterNumberField.clear();

            createCustomerButton.setDisable(true);

            showError("Unable to generate a meter number.");
        }
    }

    @FXML
    private void handleCreateCustomer() {

        if (!sessionContext.isAdmin()) {

            showError("Access denied.");

            return;
        }

        if (sessionContext.getPendingMeterNumber() != null) {

            handleContinueToMeter();

            return;
        }

        try {

            Customer customer = new Customer(
                    meterNumberField.getText().trim(),
                    nameField.getText().trim(),
                    addressField.getText().trim(),
                    cityField.getText().trim(),
                    stateField.getText().trim(),
                    emailField.getText().trim(),
                    phoneField.getText().trim()
            );

            customerService.createCustomer(customer);

            sessionContext.setPendingMeterNumber(
                    customer.getMeterNumber()
            );

            prepareMeterRegistration();

            handleContinueToMeter();

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError("Unable to create customer. Please try again.");
        }
    }

    private void prepareMeterRegistration() {

        setFormDisabled(true);

        createCustomerButton.setDisable(false);

        createCustomerButton.setText("Continue to meter registration");

        showSuccess("Customer created. Meter registration is pending.");
    }

    private void handleContinueToMeter() {

        if (!sessionContext.isAdmin()) {

            showError("Access denied.");

            return;
        }

        if (sessionContext.getPendingMeterNumber() == null) {

            showError("Create a customer first.");

            return;
        }

        try {

            sceneManager.switchScene("meter-info.fxml");

        } catch (IOException e) {

            showError(
                    "Customer created, but the meter registration page "
                            + "could not be opened. Please try again."
            );
        }
    }

    @FXML
    private void handleClear() {

        if (!sessionContext.isAdmin()
                || sessionContext.getPendingMeterNumber() != null) {

            return;
        }

        nameField.clear();
        addressField.clear();
        cityField.clear();
        stateField.clear();
        emailField.clear();
        phoneField.clear();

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

    private void setFormDisabled(boolean disabled) {

        nameField.setDisable(disabled);
        addressField.setDisable(disabled);
        cityField.setDisable(disabled);
        stateField.setDisable(disabled);
        emailField.setDisable(disabled);
        phoneField.setDisable(disabled);

        generateMeterButton.setDisable(disabled);
        clearButton.setDisable(disabled);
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