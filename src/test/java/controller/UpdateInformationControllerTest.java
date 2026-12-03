package controller;

import electricity.billing.system.after.controller.UpdateInformationController;
import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.CustomerService;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("integration")
class UpdateInformationControllerTest extends JavaFXTestSupport {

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

    private void loadUpdateInformation() throws Exception {

        loadView(
                "update-information.fxml",
                UpdateInformationController.class,
                () -> new UpdateInformationController(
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

        loadUpdateInformation();
    }

    private void modifyContactInformation() {

        textField("addressField").setText("New Address");

        textField("cityField").setText("Casablanca");

        textField("stateField").setText("Casablanca-Settat");

        textField("emailField").setText("new@example.com");

        textField("phoneField").setText("0623456789");
    }

    @Test
    void shouldInitializeCustomerInformation()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            assertEquals(
                    "123456",
                    textField("meterNumberField").getText()
            );

            assertEquals(
                    "Test Customer",
                    textField("nameField").getText()
            );

            assertEquals(
                    "customer@example.com",
                    textField("emailField").getText()
            );

            assertFalse(
                    textField("meterNumberField").isEditable()
            );

            assertFalse(textField("nameField").isEditable());

            assertTrue(textField("emailField").isEditable());

            assertFalse(button("Save Changes").isDisabled());
        });
    }

    @Test
    void shouldRejectUnauthorizedAccess() throws Throwable {

        runOnJavaFXThread(() -> {

            loadUpdateInformation();

            assertEquals("Access denied.", message());

            assertTrue(button("Save Changes").isDisabled());

            assertTrue(textField("emailField").isDisabled());

            verifyNoInteractions(customerService);
        });
    }

    @Test
    void shouldUpdateContactInformationAndPreserveIdentity()
            throws Throwable {

        runOnJavaFXThread(() -> {

            when(customerService.updateCustomer(any(Customer.class)))
                    .thenReturn(true);

            loadAsCustomer();

            modifyContactInformation();

            textField("meterNumberField").setText("999999");

            textField("nameField").setText("Modified Name");

            click("Save Changes");

            ArgumentCaptor<Customer> captor =
                    ArgumentCaptor.forClass(Customer.class);

            verify(customerService)
                    .updateCustomer(captor.capture());

            Customer updatedCustomer = captor.getValue();

            assertNotSame(customer, updatedCustomer);

            assertEquals("123456", updatedCustomer.getMeterNumber());

            assertEquals("Test Customer", updatedCustomer.getName());

            assertEquals("New Address", updatedCustomer.getAddress());

            assertEquals("Casablanca", updatedCustomer.getCity());

            assertEquals(
                    "Casablanca-Settat",
                    updatedCustomer.getState()
            );

            assertEquals("new@example.com", updatedCustomer.getEmail());

            assertEquals("0623456789", updatedCustomer.getPhoneNumber());

            assertEquals("customer@example.com", customer.getEmail());

            assertEquals(
                    "Information updated successfully.",
                    message()
            );

            assertEquals(
                    "123456",
                    textField("meterNumberField").getText()
            );
        });
    }

    @Test
    void shouldAvoidUpdateWhenInformationHasNotChanged()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            click("Save Changes");

            assertEquals("No changes to save.", message());

            verify(customerService)
                    .findByMeterNumber("123456");

            verifyNoMoreInteractions(customerService);
        });
    }

    @Test
    void shouldHandleValidationFailure() throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            textField("emailField").setText("invalid-email");

            when(customerService.updateCustomer(any(Customer.class)))
                    .thenThrow(
                            new IllegalArgumentException("Invalid email.")
                    );

            click("Save Changes");

            assertEquals("Invalid email.", message());

            assertEquals(
                    "invalid-email",
                    textField("emailField").getText()
            );

            assertTrue(
                    label("messageLabel")
                            .getStyleClass().contains("error-label")
            );
        });
    }

    @Test
    void shouldPreserveOriginalStateWhenUpdateReturnsFalse()
            throws Throwable {

        runOnJavaFXThread(() -> {

            when(customerService.updateCustomer(any(Customer.class)))
                    .thenReturn(false);

            loadAsCustomer();

            modifyContactInformation();

            click("Save Changes");

            assertEquals(
                    "Customer information could not be updated.",
                    message()
            );

            click("Reset");

            assertEquals(
                    "customer@example.com",
                    textField("emailField").getText()
            );
        });
    }

    @Test
    void shouldPreserveOriginalStateAfterDatabaseFailure()
            throws Throwable {

        runOnJavaFXThread(() -> {

            when(customerService.updateCustomer(any(Customer.class)))
                    .thenThrow(new SQLException());

            loadAsCustomer();

            modifyContactInformation();

            click("Save Changes");

            assertEquals(
                    "Database error during update.",
                    message()
            );

            click("Reset");

            assertEquals(
                    "Test Address",
                    textField("addressField").getText()
            );

            assertEquals(
                    "customer@example.com",
                    textField("emailField").getText()
            );
        });
    }

    @Test
    void shouldResetFormWithoutAdditionalServiceCall()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            modifyContactInformation();

            click("Reset");

            assertEquals(
                    "Test Address",
                    textField("addressField").getText()
            );

            assertEquals("Rabat", textField("cityField").getText());

            assertEquals(
                    "customer@example.com",
                    textField("emailField").getText()
            );

            verify(customerService)
                    .findByMeterNumber("123456");

            verifyNoMoreInteractions(customerService);
        });
    }

    @Test
    void shouldUseSuccessfullyUpdatedInformationAsResetState()
            throws Throwable {

        runOnJavaFXThread(() -> {

            when(customerService.updateCustomer(any(Customer.class)))
                    .thenReturn(true);

            loadAsCustomer();

            modifyContactInformation();

            click("Save Changes");

            textField("emailField").setText("unsaved@example.com");

            click("Reset");

            assertEquals(
                    "new@example.com",
                    textField("emailField").getText()
            );

            verify(customerService, times(1))
                    .findByMeterNumber("123456");

            verify(customerService, times(1))
                    .updateCustomer(any(Customer.class));
        });
    }

    @Test
    void shouldRefreshInformationFromService()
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
                    textField("addressField").getText()
            );

            assertEquals(
                    "new@example.com",
                    textField("emailField").getText()
            );

            verify(customerService, times(2))
                    .findByMeterNumber("123456");
        });
    }

    @Test
    void shouldRejectUpdateWhenAuthenticatedCustomerChanges()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            modifyContactInformation();

            sessionContext.setAuthenticatedUser(
                    new User(
                            "654321", "anotherCustomer",
                            "Another Customer", UserType.CUSTOMER
                    )
            );

            click("Save Changes");

            assertEquals(
                    "Access denied or customer unavailable.",
                    message()
            );

            assertTrue(button("Save Changes").isDisabled());

            verify(customerService, never())
                    .updateCustomer(any(Customer.class));
        });
    }

    @Test
    void shouldReturnToViewInformation() throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsCustomer();

            click("Back");

            verify(sceneManager)
                    .switchScene("view-information.fxml");
        });
    }
}