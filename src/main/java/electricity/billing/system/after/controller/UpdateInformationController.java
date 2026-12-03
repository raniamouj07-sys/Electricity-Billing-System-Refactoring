package electricity.billing.system.after.controller;

import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.model.User;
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

public final class UpdateInformationController {

    private final CustomerService customerService;
    private final SceneManager sceneManager;
    private final SessionContext sessionContext;

    private Customer customer;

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
    private Button updateButton;

    @FXML
    private Button resetButton;

    @FXML
    private Button refreshButton;

    @FXML
    private Label messageLabel;

    public UpdateInformationController(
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

        nameField.setEditable(false);

        loadCustomer();
    }

    private void loadCustomer() {

        clearInformation();

        setFormDisabled(true);

        if (!sessionContext.isCustomer()) {

            refreshButton.setDisable(true);

            showError("Access denied.");

            return;
        }

        refreshButton.setDisable(false);

        User user = sessionContext.getAuthenticatedUser();

        try {

            customer = customerService.findByMeterNumber(
                    user.getMeterNumber()
            );

            if (customer == null) {

                showError("Customer information not found.");

                return;
            }

            displayCustomer(customer);

            setFormDisabled(false);

            messageLabel.setText("");

        } catch (SQLException e) {

            showError("Unable to retrieve customer information.");
        }
    }

    private void displayCustomer(Customer customer) {

        meterNumberField.setText(customer.getMeterNumber());
        nameField.setText(customer.getName());
        addressField.setText(customer.getAddress());
        cityField.setText(customer.getCity());
        stateField.setText(customer.getState());
        emailField.setText(customer.getEmail());
        phoneField.setText(customer.getPhoneNumber());
    }

    private boolean hasAccessToCustomer() {

        User user = sessionContext.getAuthenticatedUser();

        return sessionContext.isCustomer()
                && customer != null
                && Objects.equals(
                user.getMeterNumber(),
                customer.getMeterNumber()
        );
    }

    @FXML
    private void handleUpdate() {

        if (!hasAccessToCustomer()) {

            clearInformation();

            setFormDisabled(true);

            showError("Access denied or customer unavailable.");

            return;
        }

        try {

            Customer updatedCustomer =
                    customer.withUpdatedContactInformation(
                            addressField.getText().trim(),
                            cityField.getText().trim(),
                            stateField.getText().trim(),
                            emailField.getText().trim(),
                            phoneField.getText().trim()
                    );

            if (!hasContactInformationChanged(updatedCustomer)) {

                showSuccess("No changes to save.");

                return;
            }

            boolean updated =
                    customerService.updateCustomer(updatedCustomer);

            if (!updated) {

                showError("Customer information could not be updated.");

                return;
            }

            customer = updatedCustomer;

            displayCustomer(customer);

            showSuccess("Information updated successfully.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError("Database error during update.");
        }
    }

    private boolean hasContactInformationChanged(
            Customer updatedCustomer) {

        return !Objects.equals(
                customer.getAddress(),
                updatedCustomer.getAddress()
        )
                || !Objects.equals(
                customer.getCity(),
                updatedCustomer.getCity()
        )
                || !Objects.equals(
                customer.getState(),
                updatedCustomer.getState()
        )
                || !Objects.equals(
                customer.getEmail(),
                updatedCustomer.getEmail()
        )
                || !Objects.equals(
                customer.getPhoneNumber(),
                updatedCustomer.getPhoneNumber()
        );
    }

    @FXML
    private void handleReset() {

        if (!hasAccessToCustomer()) {

            clearInformation();

            setFormDisabled(true);

            showError("Access denied or customer unavailable.");

            return;
        }

        displayCustomer(customer);

        messageLabel.setText("");
    }

    @FXML
    private void handleRefresh() {

        loadCustomer();
    }

    @FXML
    private void handleBack() {

        try {

            if (sessionContext.isCustomer()) {

                sceneManager.switchScene("view-information.fxml");

            } else if (sessionContext.isAuthenticated()) {

                sceneManager.switchScene("dashboard.fxml");

            } else {

                sceneManager.switchScene("login.fxml");
            }

        } catch (IOException e) {

            showError("Unable to return to the previous page.");
        }
    }

    private void clearInformation() {

        customer = null;

        meterNumberField.clear();
        nameField.clear();
        addressField.clear();
        cityField.clear();
        stateField.clear();
        emailField.clear();
        phoneField.clear();
    }

    private void setFormDisabled(boolean disabled) {

        addressField.setDisable(disabled);
        cityField.setDisable(disabled);
        stateField.setDisable(disabled);
        emailField.setDisable(disabled);
        phoneField.setDisable(disabled);

        updateButton.setDisable(disabled);
        resetButton.setDisable(disabled);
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