package electricity.billing.system.after.controller;

import electricity.billing.system.after.model.Meter;
import electricity.billing.system.after.model.MeterLocation;
import electricity.billing.system.after.model.MeterType;
import electricity.billing.system.after.model.BillType;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.CustomerService;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public final class MeterInfoController {

    private final CustomerService customerService;
    private final SceneManager sceneManager;
    private final SessionContext sessionContext;

    @FXML
    private TextField meterNumberField;

    @FXML
    private ComboBox<MeterLocation> meterLocationComboBox;

    @FXML
    private ComboBox<MeterType> meterTypeComboBox;

    @FXML
    private ComboBox<String> phaseCodeComboBox;

    @FXML
    private ComboBox<BillType> billTypeComboBox;

    @FXML
    private TextField billingDaysField;

    @FXML
    private Button registerMeterButton;

    @FXML
    private Button resetButton;

    @FXML
    private Label messageLabel;

    public MeterInfoController(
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

        meterLocationComboBox.getItems()
                .setAll(MeterLocation.values());

        meterTypeComboBox.getItems()
                .setAll(MeterType.values());

        billTypeComboBox.getItems()
                .setAll(BillType.values());

        phaseCodeComboBox.getItems().setAll(
                "011", "022", "033",
                "044", "055", "066",
                "077", "088", "099"
        );

        resetFields();

        if (!sessionContext.isAdmin()) {

            setFormDisabled(true);

            showError("Access denied.");

            return;
        }

        String meterNumber =
                sessionContext.getPendingMeterNumber();

        if (meterNumber == null) {

            setFormDisabled(true);

            showError("No pending customer registration.");

            return;
        }

        meterNumberField.setText(meterNumber);

        messageLabel.setText("");
    }

    @FXML
    private void handleRegisterMeter() {

        if (!sessionContext.isAdmin()) {

            showError("Access denied.");

            return;
        }

        String meterNumber =
                sessionContext.getPendingMeterNumber();

        if (meterNumber == null) {

            showError("No pending customer registration.");

            return;
        }

        if (meterLocationComboBox.getValue() == null
                || meterTypeComboBox.getValue() == null
                || phaseCodeComboBox.getValue() == null
                || billTypeComboBox.getValue() == null) {

            showError("Select all meter configuration values.");

            return;
        }

        try {

            int billingDays = Integer.parseInt(
                    billingDaysField.getText().trim()
            );

            Meter meter = new Meter(
                    meterNumber,
                    meterLocationComboBox.getValue(),
                    meterTypeComboBox.getValue(),
                    phaseCodeComboBox.getValue(),
                    billTypeComboBox.getValue(),
                    billingDays
            );

            boolean registered =
                    customerService.registerMeter(meter);

            if (!registered) {

                showError("Meter registration failed.");

                return;
            }

            sessionContext.setPendingMeterNumber(null);

            setFormDisabled(true);

            showSuccess("Meter registered successfully.");

            handleBack();

        } catch (NumberFormatException e) {

            showError("Billing days must be an integer.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError("Database error during meter registration.");
        }
    }

    @FXML
    private void handleReset() {

        if (!sessionContext.isAdmin()
                || sessionContext.getPendingMeterNumber() == null) {

            return;
        }

        resetFields();

        messageLabel.setText("");
    }

    private void resetFields() {

        meterLocationComboBox.setValue(MeterLocation.INSIDE);

        meterTypeComboBox.setValue(MeterType.ELECTRIC);

        phaseCodeComboBox.setValue("011");

        billTypeComboBox.setValue(BillType.NORMAL);

        billingDaysField.setText("30");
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

            if (sessionContext.getPendingMeterNumber() == null
                    && registerMeterButton.isDisabled()
                    && sessionContext.isAdmin()
                    && !meterNumberField.getText().isBlank()) {

                showError(
                        "Meter registered, but the dashboard "
                                + "could not be opened."
                );

            } else {

                showError("Unable to return to the previous page.");
            }
        }
    }

    private void setFormDisabled(boolean disabled) {

        meterLocationComboBox.setDisable(disabled);
        meterTypeComboBox.setDisable(disabled);
        phaseCodeComboBox.setDisable(disabled);
        billTypeComboBox.setDisable(disabled);
        billingDaysField.setDisable(disabled);

        registerMeterButton.setDisable(disabled);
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