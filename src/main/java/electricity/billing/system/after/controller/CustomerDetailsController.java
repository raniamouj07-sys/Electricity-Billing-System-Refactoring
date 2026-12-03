package electricity.billing.system.after.controller;

import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.CustomerService;

import javafx.fxml.FXML;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class CustomerDetailsController {

    private final CustomerService customerService;
    private final SceneManager sceneManager;
    private final SessionContext sessionContext;

    private List<Customer> customers = new ArrayList<>();

    @FXML
    private ComboBox<String> meterNumberComboBox;

    @FXML
    private ComboBox<String> nameComboBox;

    @FXML
    private TableView<Customer> customerTable;

    @FXML
    private TableColumn<Customer, String> meterColumn;

    @FXML
    private TableColumn<Customer, String> nameColumn;

    @FXML
    private TableColumn<Customer, String> addressColumn;

    @FXML
    private TableColumn<Customer, String> cityColumn;

    @FXML
    private TableColumn<Customer, String> stateColumn;

    @FXML
    private TableColumn<Customer, String> emailColumn;

    @FXML
    private TableColumn<Customer, String> phoneColumn;

    @FXML
    private Button searchButton;

    @FXML
    private Button resetButton;

    @FXML
    private Button refreshButton;

    @FXML
    private Label messageLabel;

    public CustomerDetailsController(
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

        configureTable();

        if (!sessionContext.isAdmin()) {

            setControlsDisabled(true);

            showError("Access denied.");

            return;
        }

        loadCustomers();
    }

    private void configureTable() {

        meterColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getMeterNumber()
                ));

        nameColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getName()
                ));

        addressColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getAddress()
                ));

        cityColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getCity()
                ));

        stateColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getState()
                ));

        emailColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getEmail()
                ));

        phoneColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getPhoneNumber()
                ));

        customerTable.setPlaceholder(
                new Label("No customers to display.")
        );
    }

    private void loadCustomers() {

        if (!sessionContext.isAdmin()) {

            denyAccess();

            return;
        }

        try {

            customers = customerService.findAllCustomers();

            populateFilters();

            displayCustomers(customers);

            setControlsDisabled(false);

            showSuccess(
                    customers.size() + " customer(s) loaded."
            );

        } catch (SQLException e) {

            showError("Unable to retrieve customers.");
        }
    }

    private void populateFilters() {

        Set<String> meterNumbers = new LinkedHashSet<>();

        Set<String> names = new LinkedHashSet<>();

        for (Customer customer : customers) {

            meterNumbers.add(customer.getMeterNumber());

            names.add(customer.getName());
        }

        meterNumberComboBox.getItems().setAll(meterNumbers);

        nameComboBox.getItems().setAll(names);

        meterNumberComboBox.setValue(null);

        nameComboBox.setValue(null);
    }

    private void displayCustomers(List<Customer> customerList) {

        customerTable.setItems(
                FXCollections.observableArrayList(customerList)
        );
    }

    @FXML
    private void handleSearch() {

        if (!sessionContext.isAdmin()) {

            denyAccess();

            return;
        }

        String selectedMeterNumber =
                meterNumberComboBox.getValue();

        String selectedName =
                nameComboBox.getValue();

        List<Customer> matchingCustomers =
                new ArrayList<>();

        for (Customer customer : customers) {

            boolean meterMatches =
                    selectedMeterNumber == null
                            || selectedMeterNumber.equals(
                            customer.getMeterNumber()
                    );

            boolean nameMatches =
                    selectedName == null
                            || selectedName.equals(
                            customer.getName()
                    );

            if (meterMatches && nameMatches) {

                matchingCustomers.add(customer);
            }
        }

        displayCustomers(matchingCustomers);

        showSuccess(
                matchingCustomers.size() + " customer(s) found."
        );
    }

    @FXML
    private void handleReset() {

        if (!sessionContext.isAdmin()) {

            denyAccess();

            return;
        }

        meterNumberComboBox.setValue(null);

        nameComboBox.setValue(null);

        displayCustomers(customers);

        showSuccess(
                customers.size() + " customer(s) displayed."
        );
    }

    @FXML
    private void handleRefresh() {

        loadCustomers();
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

    private void denyAccess() {

        customers = new ArrayList<>();

        customerTable.getItems().clear();

        meterNumberComboBox.getItems().clear();

        nameComboBox.getItems().clear();

        setControlsDisabled(true);

        showError("Access denied.");
    }

    private void setControlsDisabled(boolean disabled) {

        meterNumberComboBox.setDisable(disabled);
        nameComboBox.setDisable(disabled);
        customerTable.setDisable(disabled);

        searchButton.setDisable(disabled);
        resetButton.setDisable(disabled);
        refreshButton.setDisable(disabled);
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