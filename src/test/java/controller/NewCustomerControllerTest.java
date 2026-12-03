package controller;

import electricity.billing.system.after.controller.NewCustomerController;
import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.CustomerService;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("integration")
class NewCustomerControllerTest extends JavaFXTestSupport {

    private final CustomerService customerService =
            mock(CustomerService.class);

    private final SceneManager sceneManager =
            mock(SceneManager.class);

    private final SessionContext sessionContext =
            new SessionContext();

    private final User admin = new User(
            "EMP01", "admin", "Administrator", UserType.ADMIN
    );

    private void loadNewCustomer() throws Exception {

        loadView(
                "new-customer.fxml",
                NewCustomerController.class,
                () -> new NewCustomerController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );
    }

    private void loadAsAdmin() throws Exception {

        sessionContext.setAuthenticatedUser(admin);

        when(customerService.generateAvailableMeterNumber())
                .thenReturn("123456");

        loadNewCustomer();
    }

    private void fillCustomerForm() {

        textField("nameField").setText("Test Customer");

        textField("addressField").setText("Test Address");

        textField("cityField").setText("Rabat");

        textField("stateField").setText("Rabat-Sale");

        textField("emailField").setText("customer@example.com");

        textField("phoneField").setText("0612345678");
    }

    @Test
    void shouldGenerateMeterNumberOnInitialization()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            assertEquals(
                    "123456",
                    textField("meterNumberField").getText()
            );

            assertFalse(textField("meterNumberField").isEditable());

            verify(customerService)
                    .generateAvailableMeterNumber();
        });
    }

    @Test
    void shouldRejectUnauthorizedAccess() throws Throwable {

        runOnJavaFXThread(() -> {

            loadNewCustomer();

            assertEquals("Access denied.", message());

            assertTrue(button("Create Customer").isDisabled());

            assertTrue(button("Generate").isDisabled());

            assertTrue(textField("nameField").isDisabled());

            verifyNoInteractions(customerService);
        });
    }

    @Test
    void shouldGenerateAnotherMeterNumber() throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            when(customerService.generateAvailableMeterNumber())
                    .thenReturn("654321");

            click("Generate");

            assertEquals(
                    "654321",
                    textField("meterNumberField").getText()
            );

            verify(customerService, times(2))
                    .generateAvailableMeterNumber();
        });
    }

    @Test
    void shouldCreateCustomerAndContinueToMeterRegistration()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            fillCustomerForm();

            click("Create Customer");

            ArgumentCaptor<Customer> captor =
                    ArgumentCaptor.forClass(Customer.class);

            verify(customerService)
                    .createCustomer(captor.capture());

            Customer customer = captor.getValue();

            assertEquals("123456", customer.getMeterNumber());

            assertEquals("Test Customer", customer.getName());

            assertEquals("Test Address", customer.getAddress());

            assertEquals("Rabat", customer.getCity());

            assertEquals("Rabat-Sale", customer.getState());

            assertEquals(
                    "customer@example.com",
                    customer.getEmail()
            );

            assertEquals("0612345678", customer.getPhoneNumber());

            assertEquals(
                    "123456",
                    sessionContext.getPendingMeterNumber()
            );

            verify(sceneManager).switchScene("meter-info.fxml");
        });
    }

    @Test
    void shouldHandleCustomerValidationFailure()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            fillCustomerForm();

            doThrow(new IllegalArgumentException("Invalid email."))
                    .when(customerService)
                    .createCustomer(any(Customer.class));

            click("Create Customer");

            assertEquals("Invalid email.", message());

            assertNull(sessionContext.getPendingMeterNumber());

            assertFalse(textField("nameField").isDisabled());

            verifyNoInteractions(sceneManager);
        });
    }

    @Test
    void shouldPreserveFormWhenDatabaseOperationFails()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            fillCustomerForm();

            doThrow(new SQLException())
                    .when(customerService)
                    .createCustomer(any(Customer.class));

            click("Create Customer");

            assertEquals(
                    "Unable to create customer. Please try again.",
                    message()
            );

            assertEquals(
                    "Test Customer",
                    textField("nameField").getText()
            );

            assertNull(sessionContext.getPendingMeterNumber());

            verifyNoInteractions(sceneManager);
        });
    }

    @Test
    void shouldNotCreateCustomerAgainAfterNavigationFailure()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            fillCustomerForm();

            doThrow(new IOException())
                    .doNothing()
                    .when(sceneManager)
                    .switchScene("meter-info.fxml");

            click("Create Customer");

            assertEquals(
                    "123456",
                    sessionContext.getPendingMeterNumber()
            );

            assertTrue(textField("nameField").isDisabled());

            assertTrue(
                    message().contains("could not be opened")
            );

            click("Continue to meter registration");

            verify(customerService, times(1))
                    .createCustomer(any(Customer.class));

            verify(sceneManager, times(2))
                    .switchScene("meter-info.fxml");
        });
    }

    @Test
    void shouldResumePendingMeterRegistration()
            throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(admin);

            sessionContext.setPendingMeterNumber("654321");

            loadNewCustomer();

            assertEquals(
                    "654321",
                    textField("meterNumberField").getText()
            );

            assertTrue(textField("nameField").isDisabled());

            assertTrue(button("Generate").isDisabled());

            click("Continue to meter registration");

            verifyNoInteractions(customerService);

            verify(sceneManager).switchScene("meter-info.fxml");
        });
    }

    @Test
    void shouldHandleMeterNumberGenerationFailure()
            throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(admin);

            when(customerService.generateAvailableMeterNumber())
                    .thenThrow(new SQLException());

            loadNewCustomer();

            assertEquals(
                    "Unable to generate a meter number.",
                    message()
            );

            assertTrue(button("Create Customer").isDisabled());

            assertEquals(
                    "",
                    textField("meterNumberField").getText()
            );
        });
    }

    @Test
    void shouldClearFormWithoutChangingMeterNumber()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadAsAdmin();

            fillCustomerForm();

            click("Clear");

            assertEquals("", textField("nameField").getText());

            assertEquals("", textField("addressField").getText());

            assertEquals("", textField("cityField").getText());

            assertEquals("", textField("stateField").getText());

            assertEquals("", textField("emailField").getText());

            assertEquals("", textField("phoneField").getText());

            assertEquals(
                    "123456",
                    textField("meterNumberField").getText()
            );

            verify(customerService, times(1))
                    .generateAvailableMeterNumber();
        });
    }
}