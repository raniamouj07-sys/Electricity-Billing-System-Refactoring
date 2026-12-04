package controller;

import electricity.billing.system.after.controller.SignupController;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.AuthenticationService;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("integration")
class SignupControllerTest extends JavaFXTestSupport {

    private final AuthenticationService authenticationService =
            mock(AuthenticationService.class);

    private final SceneManager sceneManager =
            mock(SceneManager.class);

    private final SessionContext sessionContext =
            new SessionContext();

    private final User admin = new User(
            "EMP01", "admin", "Administrator", UserType.ADMIN
    );

    private void loadSignup() throws Exception {

        loadView(
                "signup.fxml",
                SignupController.class,
                () -> new SignupController(
                        authenticationService,
                        sceneManager,
                        sessionContext
                )
        );
    }

    private void enterAccountCredentials() {

        textField("usernameField").setText("newuser");

        textField("passwordField").setText("password");
    }

    private void findCustomer() throws Exception {

        when(authenticationService.findCustomerName("123456"))
                .thenReturn("Test Customer");

        textField("identifierField").setText("123456");

        click("Find");
    }

    @Test
    void shouldOnlyAllowCustomerSignupForUnauthenticatedUser()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadSignup();

            assertEquals(
                    1,
                    comboBox("userTypeComboBox").getItems().size()
            );

            assertEquals(
                    UserType.CUSTOMER,
                    comboBox("userTypeComboBox").getValue()
            );

            assertFalse(textField("nameField").isEditable());

            assertTrue(button("Find").isVisible());
        });
    }

    @Test
    void shouldConfigureAdministratorRegistrationForm()
            throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(admin);

            loadSignup();

            assertTrue(
                    comboBox("userTypeComboBox")
                            .getItems().contains(UserType.ADMIN)
            );

            comboBox("userTypeComboBox").setValue(UserType.ADMIN);

            assertEquals(
                    "Employee ID",
                    label("identifierLabel").getText()
            );

            assertTrue(textField("nameField").isEditable());

            assertFalse(button("Find").isVisible());

            assertFalse(button("Find").isManaged());
        });
    }

    @Test
    void shouldRetrieveCustomerName() throws Throwable {

        runOnJavaFXThread(() -> {

            loadSignup();

            findCustomer();

            assertEquals(
                    "Test Customer",
                    textField("nameField").getText()
            );

            assertEquals("Customer found.", message());

            verify(authenticationService)
                    .findCustomerName("123456");
        });
    }

    @Test
    void shouldHandleCustomerNotFound() throws Throwable {

        runOnJavaFXThread(() -> {

            when(authenticationService.findCustomerName("123456"))
                    .thenReturn(null);

            loadSignup();

            textField("identifierField").setText("123456");

            click("Find");

            assertEquals("", textField("nameField").getText());

            assertEquals("Customer not found.", message());
        });
    }

    @Test
    void shouldInvalidateLookupWhenMeterNumberChanges()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadSignup();

            findCustomer();

            textField("identifierField").setText("654321");

            assertEquals("", textField("nameField").getText());

            enterAccountCredentials();

            click("Sign up");

            assertEquals(
                    "Find the customer before registering.",
                    message()
            );

            verify(authenticationService, never())
                    .registerCustomer(
                            anyString(), anyString(), anyString()
                    );
        });
    }

    @Test
    void shouldRegisterCustomerSuccessfully() throws Throwable {

        runOnJavaFXThread(() -> {

            when(authenticationService.registerCustomer(
                    "123456", "newuser", "password"
            )).thenReturn(true);

            loadSignup();

            findCustomer();

            enterAccountCredentials();

            click("Sign up");

            verify(authenticationService).registerCustomer(
                    "123456", "newuser", "password"
            );

            assertEquals(
                    "Account registered successfully.",
                    message()
            );

            assertEquals("", textField("identifierField").getText());

            assertEquals("", textField("passwordField").getText());

            assertTrue(
                    label("messageLabel")
                            .getStyleClass().contains("success-label")
            );
        });
    }

    @Test
    void shouldHandleExistingCustomerAccount() throws Throwable {

        runOnJavaFXThread(() -> {

            when(authenticationService.registerCustomer(
                    "123456", "newuser", "password"
            )).thenReturn(false);

            loadSignup();

            findCustomer();

            enterAccountCredentials();

            click("Sign up");

            assertEquals(
                    "Registration failed. Account may already exist.",
                    message()
            );
        });
    }

    @Test
    void shouldRegisterAdministratorUsingAuthenticatedUser()
            throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(admin);

            when(authenticationService.registerAdmin(
                    admin, "EMP02", "newuser",
                    "New Administrator", "password"
            )).thenReturn(true);

            loadSignup();

            comboBox("userTypeComboBox").setValue(UserType.ADMIN);

            textField("identifierField").setText("EMP02");

            textField("nameField").setText("New Administrator");

            enterAccountCredentials();

            click("Sign up");

            verify(authenticationService).registerAdmin(
                    admin, "EMP02", "newuser",
                    "New Administrator", "password"
            );

            assertEquals(
                    "Account registered successfully.",
                    message()
            );

            assertSame(admin, sessionContext.getAuthenticatedUser());
        });
    }

    @Test
    void shouldHandleDatabaseFailureDuringLookup()
            throws Throwable {

        runOnJavaFXThread(() -> {

            when(authenticationService.findCustomerName("123456"))
                    .thenThrow(new SQLException());

            loadSignup();

            textField("identifierField").setText("123456");

            click("Find");

            assertEquals(
                    "Unable to retrieve customer information.",
                    message()
            );

            assertEquals("", textField("nameField").getText());
        });
    }

    @Test
    void shouldReturnToLoginWhenUnauthenticated()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadSignup();

            click("Back");

            verify(sceneManager).switchScene("login.fxml");
        });
    }

    @Test
    void shouldReturnToDashboardWhenAuthenticated()
            throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(admin);

            loadSignup();

            click("Back");

            verify(sceneManager).switchScene("dashboard.fxml");
        });
    }
}