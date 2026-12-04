package electricity.billing.system.after.controller;

import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.CustomerService;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public final class ViewInformationController {

    private final CustomerService customerService;
    private final SceneManager sceneManager;
    private final SessionContext sessionContext;

    @FXML
    private Label meterNumberLabel;

    @FXML
    private Label nameLabel;

    @FXML
    private Label addressLabel;

    @FXML
    private Label cityLabel;

    @FXML
    private Label stateLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label phoneLabel;

    @FXML
    private Button updateButton;

    @FXML
    private Button refreshButton;

    @FXML
    private Label messageLabel;

    private Customer customer;

    public ViewInformationController(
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

        loadCustomer();
    }

    private void loadCustomer() {

        clearInformation();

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

            updateButton.setDisable(false);

            messageLabel.setText("");

        } catch (SQLException e) {

            showError("Unable to retrieve customer information.");
        }
    }

    private void displayCustomer(Customer customer) {

        meterNumberLabel.setText(customer.getMeterNumber());
        nameLabel.setText(customer.getName());
        addressLabel.setText(customer.getAddress());
        cityLabel.setText(customer.getCity());
        stateLabel.setText(customer.getState());
        emailLabel.setText(customer.getEmail());
        phoneLabel.setText(customer.getPhoneNumber());
    }

    private void clearInformation() {

        customer = null;

        meterNumberLabel.setText("");
        nameLabel.setText("");
        addressLabel.setText("");
        cityLabel.setText("");
        stateLabel.setText("");
        emailLabel.setText("");
        phoneLabel.setText("");

        updateButton.setDisable(true);
    }

    @FXML
    private void handleRefresh() {

        loadCustomer();
    }

    @FXML
    private void handleUpdateInformation() {

        User user = sessionContext.getAuthenticatedUser();

        if (!sessionContext.isCustomer()
                || customer == null
                || !Objects.equals(
                user.getMeterNumber(),
                customer.getMeterNumber()
        )) {

            clearInformation();

            showError("Access denied or customer unavailable.");

            return;
        }

        try {

            sceneManager.switchScene("update-information.fxml");

        } catch (IOException e) {

            showError("Unable to open the update information page.");
        }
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
}