package controller;

import electricity.billing.system.after.controller.CustomerDetailsController;
import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.CustomerService;

import javafx.scene.control.TableView;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("integration")
class CustomerDetailsControllerTest extends JavaFXTestSupport {

    private final CustomerService customerService =
            mock(CustomerService.class);

    private final SceneManager sceneManager =
            mock(SceneManager.class);

    private final SessionContext sessionContext =
            new SessionContext();

    private final User admin = new User(
            "EMP01", "admin", "Administrator", UserType.ADMIN
    );

    private final Customer firstCustomer = new Customer(
            "123456", "Ahmed", "Address 1",
            "Rabat", "Rabat-Sale",
            "ahmed@example.com", "0612345678"
    );

    private final Customer secondCustomer = new Customer(
            "654321", "Sara", "Address 2",
            "Casablanca", "Casablanca-Settat",
            "sara@example.com", "0623456789"
    );

    private final Customer thirdCustomer = new Customer(
            "789123", "Sara", "Address 3",
            "Agadir", "Souss-Massa",
            "sara2@example.com", "0634567890"
    );

    private final List<Customer> customers = List.of(
            firstCustomer, secondCustomer, thirdCustomer
    );

    private void loadCustomerDetails() throws Exception {

        loadView(
                "customer-details.fxml",
                CustomerDetailsController.class,
                () -> new CustomerDetailsController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );
    }

    private void loadAsAdmin() throws Exception {

        sessionContext.setAuthenticatedUser(admin);

        when(customerService.findAllCustomers())
                .thenReturn(customers);

        loadCustomerDetails();
    }

    @SuppressWarnings("unchecked")
    private TableView<Customer> customerTable() {

        return component("customerTable", TableView.class);
    }

    @Test
    void shouldPopulateAllComponentsUsingSingleServiceCall()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            assertEquals(customers, customerTable().getItems());

            assertEquals(
                    List.of("123456", "654321", "789123"),
                    comboBox("meterNumberComboBox").getItems()
            );

            assertEquals(
                    List.of("Ahmed", "Sara"),
                    comboBox("nameComboBox").getItems()
            );

            verify(customerService, times(1))
                    .findAllCustomers();

            verifyNoMoreInteractions(customerService);
        });
    }

    @Test
    void shouldDisplayCorrectTableColumnValues()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            assertEquals(
                    "123456",
                    customerTable().getColumns().get(0)
                            .getCellData(firstCustomer)
            );

            assertEquals(
                    "Ahmed",
                    customerTable().getColumns().get(1)
                            .getCellData(firstCustomer)
            );

            assertEquals(
                    "Address 1",
                    customerTable().getColumns().get(2)
                            .getCellData(firstCustomer)
            );

            assertEquals(
                    "Rabat",
                    customerTable().getColumns().get(3)
                            .getCellData(firstCustomer)
            );

            assertEquals(
                    "Rabat-Sale",
                    customerTable().getColumns().get(4)
                            .getCellData(firstCustomer)
            );

            assertEquals(
                    "ahmed@example.com",
                    customerTable().getColumns().get(5)
                            .getCellData(firstCustomer)
            );

            assertEquals(
                    "0612345678",
                    customerTable().getColumns().get(6)
                            .getCellData(firstCustomer)
            );
        });
    }

    @Test
    void shouldRejectUnauthorizedAccess() throws Throwable {

        runOnJavaFXThread(() -> {

            loadCustomerDetails();

            assertEquals("Access denied.", message());

            assertTrue(customerTable().getItems().isEmpty());

            assertTrue(button("Search").isDisabled());

            assertTrue(button("Refresh").isDisabled());

            verifyNoInteractions(customerService);
        });
    }

    @Test
    void shouldFilterByMeterNumberWithoutAdditionalServiceCall()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            comboBox("meterNumberComboBox").setValue("123456");

            click("Search");

            assertEquals(
                    List.of(firstCustomer),
                    customerTable().getItems()
            );

            verify(customerService, times(1))
                    .findAllCustomers();

            verifyNoMoreInteractions(customerService);
        });
    }

    @Test
    void shouldFilterByNameAndPreserveCustomersWithSameName()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            comboBox("nameComboBox").setValue("Sara");

            click("Search");

            assertEquals(
                    List.of(secondCustomer, thirdCustomer),
                    customerTable().getItems()
            );

            verify(customerService, times(1))
                    .findAllCustomers();

            verifyNoMoreInteractions(customerService);
        });
    }

    @Test
    void shouldFilterByBothMeterNumberAndName()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            comboBox("meterNumberComboBox").setValue("654321");

            comboBox("nameComboBox").setValue("Sara");

            click("Search");

            assertEquals(
                    List.of(secondCustomer),
                    customerTable().getItems()
            );

            verify(customerService, times(1))
                    .findAllCustomers();

            verifyNoMoreInteractions(customerService);
        });
    }

    @Test
    void shouldDisplayEmptyTableWhenFiltersDoNotMatch()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            comboBox("meterNumberComboBox").setValue("123456");

            comboBox("nameComboBox").setValue("Sara");

            click("Search");

            assertTrue(customerTable().getItems().isEmpty());

            assertEquals("0 customer(s) found.", message());
        });
    }

    @Test
    void shouldResetFiltersWithoutAdditionalServiceCall()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            comboBox("nameComboBox").setValue("Sara");

            click("Search");

            click("Reset");

            assertNull(comboBox("meterNumberComboBox").getValue());

            assertNull(comboBox("nameComboBox").getValue());

            assertEquals(customers, customerTable().getItems());

            verify(customerService, times(1))
                    .findAllCustomers();

            verifyNoMoreInteractions(customerService);
        });
    }

    @Test
    void shouldRetrieveLatestCustomersOnRefresh()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            when(customerService.findAllCustomers())
                    .thenReturn(List.of(firstCustomer));

            click("Refresh");

            assertEquals(
                    List.of(firstCustomer),
                    customerTable().getItems()
            );

            assertEquals(
                    List.of("123456"),
                    comboBox("meterNumberComboBox").getItems()
            );

            assertEquals(
                    List.of("Ahmed"),
                    comboBox("nameComboBox").getItems()
            );

            verify(customerService, times(2))
                    .findAllCustomers();
        });
    }

    @Test
    void shouldHandleDatabaseFailure() throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(admin);

            when(customerService.findAllCustomers())
                    .thenThrow(new SQLException());

            loadCustomerDetails();

            assertEquals(
                    "Unable to retrieve customers.",
                    message()
            );

            assertTrue(customerTable().getItems().isEmpty());
        });
    }

    @Test
    void shouldHandleEmptyCustomerList() throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(admin);

            when(customerService.findAllCustomers())
                    .thenReturn(List.of());

            loadCustomerDetails();

            assertTrue(customerTable().getItems().isEmpty());

            assertTrue(
                    comboBox("meterNumberComboBox").getItems().isEmpty()
            );

            assertTrue(
                    comboBox("nameComboBox").getItems().isEmpty()
            );

            assertEquals("0 customer(s) loaded.", message());
        });
    }
}