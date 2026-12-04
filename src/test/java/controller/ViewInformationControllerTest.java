package controller;

import electricity.billing.system.after.controller.ViewInformationController;
import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.CustomerService;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("integration")
class ViewInformationControllerTest extends JavaFXTestSupport {

    private final CustomerService customerService =
            mock(CustomerService.class);

    private final SceneManager sceneManager =
            mock(SceneManager.class);

    private final SessionContext sessionContext =
            new SessionContext();

    private final User user = new User(
            "123456", "customer", "Test Customer", UserType.CUSTOMER
    );

    private final Customer customer = new Customer(
            "123456", "Test Customer", "Test Address",
            "Rabat", "Rabat-Sale",
            "customer@example.com", "0612345678"
    );

    private void loadViewInformation() throws Exception {

        loadView(
                "view-information.fxml",
                ViewInformationController.class,
                () -> new ViewInformationController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );
    }

    private void loadAsCustomer() throws Exception {

        sessionContext.setAuthenticatedUser(user);

        when(customerService.findByMeterNumber("123456"))
                .thenReturn(customer);

        loadViewInformation();
    }

    @Test
    void shouldDisplayAuthenticatedCustomerInformation()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            assertEquals(
                    "123456",
                    label("meterNumberLabel").getText()
            );

            assertEquals(
                    "Test Customer",
                    label("nameLabel").getText()
            );

            assertEquals(
                    "Test Address",
                    label("addressLabel").getText()
            );

            assertEquals("Rabat", label("cityLabel").getText());

            assertEquals(
                    "Rabat-Sale",
                    label("stateLabel").getText()
            );

            assertEquals(
                    "customer@example.com",
                    label("emailLabel").getText()
            );

            assertEquals(
                    "0612345678",
                    label("phoneLabel").getText()
            );

            verify(customerService)
                    .findByMeterNumber(user.getMeterNumber());

            assertFalse(button("Update Information").isDisabled());
        });
    }

    @Test
    void shouldRejectUnauthenticatedUser() throws Throwable {

        runOnJavaFXThread(() -> {

            loadViewInformation();

            assertEquals("Access denied.", message());

            assertTrue(button("Update Information").isDisabled());

            assertTrue(button("Refresh").isDisabled());

            verifyNoInteractions(customerService);
        });
    }

    @Test
    void shouldRejectAdministratorAccess()
            throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(
                    new User(
                            "EMP01", "admin",
                            "Administrator", UserType.ADMIN
                    )
            );

            loadViewInformation();

            assertEquals("Access denied.", message());

            assertEquals("", label("nameLabel").getText());

            verifyNoInteractions(customerService);
        });
    }

    @Test
    void shouldHandleMissingCustomerInformation()
            throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(user);

            when(customerService.findByMeterNumber("123456"))
                    .thenReturn(null);

            loadViewInformation();

            assertEquals(
                    "Customer information not found.",
                    message()
            );

            assertTrue(button("Update Information").isDisabled());
        });
    }

    @Test
    void shouldNavigateToUpdateInformation()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            click("Update Information");

            verify(sceneManager)
                    .switchScene("update-information.fxml");
        });
    }

    @Test
    void shouldRefreshCustomerInformation()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            Customer updatedCustomer =
                    customer.withUpdatedContactInformation(
                            "New Address",
                            "Casablanca",
                            "Casablanca-Settat",
                            "new@example.com",
                            "0623456789"
                    );

            when(customerService.findByMeterNumber("123456"))
                    .thenReturn(updatedCustomer);

            click("Refresh");

            assertEquals(
                    "New Address",
                    label("addressLabel").getText()
            );

            assertEquals(
                    "Casablanca",
                    label("cityLabel").getText()
            );

            assertEquals(
                    "new@example.com",
                    label("emailLabel").getText()
            );

            verify(customerService, times(2))
                    .findByMeterNumber("123456");
        });
    }

    @Test
    void shouldClearStaleInformationWhenRefreshFails()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            when(customerService.findByMeterNumber("123456"))
                    .thenThrow(new SQLException());

            click("Refresh");

            assertEquals(
                    "Unable to retrieve customer information.",
                    message()
            );

            assertEquals("", label("nameLabel").getText());

            assertEquals("", label("emailLabel").getText());

            assertEquals("", label("meterNumberLabel").getText());

            assertTrue(button("Update Information").isDisabled());
        });
    }

    @Test
    void shouldRejectNavigationIfAuthenticatedCustomerChanges()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            sessionContext.setAuthenticatedUser(
                    new User(
                            "654321", "anotherCustomer",
                            "Another Customer", UserType.CUSTOMER
                    )
            );

            click("Update Information");

            assertEquals(
                    "Access denied or customer unavailable.",
                    message()
            );

            assertEquals("", label("nameLabel").getText());

            verifyNoInteractions(sceneManager);
        });
    }

    @Test
    void shouldReturnToDashboard() throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            click("Back");

            verify(sceneManager).switchScene("dashboard.fxml");
        });
    }
}