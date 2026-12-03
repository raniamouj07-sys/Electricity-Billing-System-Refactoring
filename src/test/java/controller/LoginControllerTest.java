package controller;

import electricity.billing.system.after.controller.LoginController;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.AuthenticationService;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("integration")
class LoginControllerTest extends JavaFXTestSupport {

    private final AuthenticationService authenticationService =
            mock(AuthenticationService.class);

    private final SceneManager sceneManager =
            mock(SceneManager.class);

    private final SessionContext sessionContext =
            new SessionContext();

    private final User admin = new User(
            "EMP01", "admin", "Administrator", UserType.ADMIN
    );

    private void loadLogin() throws Exception {

        loadView(
                "login.fxml",
                LoginController.class,
                () -> new LoginController(
                        authenticationService,
                        sceneManager,
                        sessionContext
                )
        );
    }

    private void enterCredentials() {

        textField("usernameField").setText("admin");

        textField("passwordField").setText("password");

        comboBox("userTypeComboBox").setValue(UserType.ADMIN);
    }

    @Test
    void shouldInitializeLoginForm() throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(admin);

            loadLogin();

            assertEquals(
                    UserType.CUSTOMER,
                    comboBox("userTypeComboBox").getValue()
            );

            assertEquals(
                    2,
                    comboBox("userTypeComboBox").getItems().size()
            );

            assertFalse(sessionContext.isAuthenticated());

            assertEquals("", message());
        });
    }

    @Test
    void shouldAuthenticateAndOpenDashboard() throws Throwable {

        runOnJavaFXThread(() -> {

            when(authenticationService.login(
                    "admin", "password", UserType.ADMIN
            )).thenReturn(admin);

            loadLogin();

            enterCredentials();

            click("Login");

            assertSame(admin, sessionContext.getAuthenticatedUser());

            assertTrue(sessionContext.isAdmin());

            verify(sceneManager).switchScene("dashboard.fxml");
        });
    }

    @Test
    void shouldRejectInvalidCredentials() throws Throwable {

        runOnJavaFXThread(() -> {

            when(authenticationService.login(
                    "admin", "password", UserType.ADMIN
            )).thenReturn(null);

            loadLogin();

            enterCredentials();

            click("Login");

            assertEquals("Invalid credentials.", message());

            assertEquals("", textField("passwordField").getText());

            assertFalse(sessionContext.isAuthenticated());

            verifyNoInteractions(sceneManager);
        });
    }

    @Test
    void shouldDisplayValidationError() throws Throwable {

        runOnJavaFXThread(() -> {

            when(authenticationService.login(
                    "", "", UserType.CUSTOMER
            )).thenThrow(
                    new IllegalArgumentException("Username is required.")
            );

            loadLogin();

            click("Login");

            assertEquals("Username is required.", message());

            assertFalse(sessionContext.isAuthenticated());

            verifyNoInteractions(sceneManager);
        });
    }

    @Test
    void shouldHandleDatabaseFailure() throws Throwable {

        runOnJavaFXThread(() -> {

            when(authenticationService.login(
                    "admin", "password", UserType.ADMIN
            )).thenThrow(new SQLException());

            loadLogin();

            enterCredentials();

            click("Login");

            assertEquals(
                    "Database error. Please try again.",
                    message()
            );

            assertFalse(sessionContext.isAuthenticated());

            verifyNoInteractions(sceneManager);
        });
    }

    @Test
    void shouldClearSessionWhenDashboardNavigationFails()
            throws Throwable {

        runOnJavaFXThread(() -> {

            when(authenticationService.login(
                    "admin", "password", UserType.ADMIN
            )).thenReturn(admin);

            doThrow(new IOException())
                    .when(sceneManager)
                    .switchScene("dashboard.fxml");

            loadLogin();

            enterCredentials();

            click("Login");

            assertFalse(sessionContext.isAuthenticated());

            assertEquals("Unable to open dashboard.", message());
        });
    }

    @Test
    void shouldNavigateToSignup() throws Throwable {

        runOnJavaFXThread(() -> {

            loadLogin();

            click("Sign up");

            verify(sceneManager).switchScene("signup.fxml");

            verifyNoInteractions(authenticationService);
        });
    }

    @Test
    void shouldClearLoginForm() throws Throwable {

        runOnJavaFXThread(() -> {

            loadLogin();

            enterCredentials();

            click("Clear");

            assertEquals("", textField("usernameField").getText());

            assertEquals("", textField("passwordField").getText());

            assertEquals(
                    UserType.CUSTOMER,
                    comboBox("userTypeComboBox").getValue()
            );

            assertEquals("", message());

            verifyNoInteractions(authenticationService);
        });
    }
}