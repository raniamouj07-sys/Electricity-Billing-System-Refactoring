package controller;

import electricity.billing.system.after.controller.*;
import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.ControllerFactory;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.AuthenticationService;
import electricity.billing.system.after.service.CustomerService;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("integration")
class ControllerWorkflowIntegrationTest extends JavaFXTestSupport {

    private final AuthenticationService authenticationService =
            mock(AuthenticationService.class);

    private final CustomerService customerService =
            mock(CustomerService.class);

    private final SessionContext sessionContext =
            new SessionContext();

    private SceneManager configureNavigation(Stage stage) {

        SceneManager sceneManager = new SceneManager(stage);

        ControllerFactory factory = new ControllerFactory();

        factory.register(
                LoginController.class,
                () -> new LoginController(
                        authenticationService,
                        sceneManager,
                        sessionContext
                )
        );

        factory.register(
                SignupController.class,
                () -> new SignupController(
                        authenticationService,
                        sceneManager,
                        sessionContext
                )
        );

        factory.register(
                NewCustomerController.class,
                () -> new NewCustomerController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );

        factory.register(
                MeterInfoController.class,
                () -> new MeterInfoController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );

        factory.register(
                ViewInformationController.class,
                () -> new ViewInformationController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );

        factory.register(
                UpdateInformationController.class,
                () -> new UpdateInformationController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );

        sceneManager.setControllerFactory(factory);

        return sceneManager;
    }

    private void click(Stage stage, String text) {

        stage.getScene().getRoot().applyCss();

        stage.getScene().getRoot().layout();

        Button button = stage.getScene()
                .getRoot()
                .lookupAll(".button")
                .stream()
                .filter(node -> node instanceof Button)
                .map(node -> (Button) node)
                .filter(candidate -> text.equals(candidate.getText()))
                .findFirst()
                .orElse(null);

        assertNotNull(button, "Missing button: " + text);

        button.fire();
    }

    private TextField field(Stage stage, String id) {

        TextField field = (TextField) stage.getScene()
                .lookup("#" + id);

        assertNotNull(field, "Missing field: " + id);

        return field;
    }

    private Label label(Stage stage, String id) {

        Label label = (Label) stage.getScene()
                .lookup("#" + id);

        assertNotNull(label, "Missing label: " + id);

        return label;
    }

    @Test
    void shouldNavigateBetweenLoginAndSignupUsingSameScene()
            throws Throwable {

        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                SceneManager sceneManager =
                        configureNavigation(stage);

                sceneManager.switchScene("login.fxml");

                javafx.scene.Scene originalScene =
                        stage.getScene();

                click(stage, "Sign up");

                stage.getScene().getRoot().applyCss();

                stage.getScene().getRoot().layout();

                assertNotNull(
                        stage.getScene().lookup("#identifierField"),
                        "Signup page was not loaded correctly."
                );

                assertSame(originalScene, stage.getScene());

                click(stage, "Back");

                stage.getScene().getRoot().applyCss();

                stage.getScene().getRoot().layout();

                assertNotNull(
                        stage.getScene().lookup("#usernameField"),
                        "Login page was not loaded correctly."
                );

                assertSame(originalScene, stage.getScene());

                assertFalse(sessionContext.isAuthenticated());

            } finally {

                stage.close();
            }
        });
    }

    @Test
    void shouldTransferPendingMeterNumberBetweenControllers()
            throws Throwable {

        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                sessionContext.setAuthenticatedUser(
                        new User(
                                "EMP01", "admin",
                                "Administrator", UserType.ADMIN
                        )
                );

                when(customerService.generateAvailableMeterNumber())
                        .thenReturn("123456");

                SceneManager sceneManager =
                        configureNavigation(stage);

                sceneManager.switchScene("new-customer.fxml");

                javafx.scene.Scene originalScene =
                        stage.getScene();

                field(stage, "nameField").setText("Test Customer");

                field(stage, "addressField").setText("Test Address");

                field(stage, "cityField").setText("Rabat");

                field(stage, "stateField").setText("Rabat-Sale");

                field(stage, "emailField")
                        .setText("customer@example.com");

                field(stage, "phoneField").setText("0612345678");

                click(stage, "Create Customer");

                stage.getScene().getRoot().applyCss();

                stage.getScene().getRoot().layout();

                assertEquals(
                        "123456",
                        sessionContext.getPendingMeterNumber()
                );

                assertEquals(
                        "123456",
                        field(stage, "meterNumberField").getText()
                );

                assertEquals(
                        "30",
                        field(stage, "billingDaysField").getText()
                );

                assertSame(originalScene, stage.getScene());

                verify(customerService, times(1))
                        .createCustomer(any(Customer.class));

            } finally {

                stage.close();
            }
        });
    }

    @Test
    void shouldDisplayUpdatedInformationWhenReturningToView()
            throws Throwable {

        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                sessionContext.setAuthenticatedUser(
                        new User(
                                "123456", "customer",
                                "Test Customer", UserType.CUSTOMER
                        )
                );

                Customer original = new Customer(
                        "123456", "Test Customer", "Test Address",
                        "Rabat", "Rabat-Sale",
                        "customer@example.com", "0612345678"
                );

                when(customerService.findByMeterNumber("123456"))
                        .thenReturn(original);

                when(customerService.updateCustomer(any(Customer.class)))
                        .thenAnswer(invocation -> {

                            Customer updated = invocation.getArgument(0);

                            when(customerService.findByMeterNumber("123456"))
                                    .thenReturn(updated);

                            return true;
                        });

                SceneManager sceneManager =
                        configureNavigation(stage);

                sceneManager.switchScene("view-information.fxml");

                javafx.scene.Scene originalScene =
                        stage.getScene();

                click(stage, "Update Information");

                stage.getScene().getRoot().applyCss();

                stage.getScene().getRoot().layout();

                field(stage, "emailField")
                        .setText("updated@example.com");

                click(stage, "Save Changes");

                click(stage, "Back");

                stage.getScene().getRoot().applyCss();

                stage.getScene().getRoot().layout();

                assertEquals(
                        "updated@example.com",
                        label(stage, "emailLabel").getText()
                );

                assertSame(originalScene, stage.getScene());

                verify(customerService, times(3))
                        .findByMeterNumber("123456");

                verify(customerService, times(1))
                        .updateCustomer(any(Customer.class));

            } finally {

                stage.close();
            }
        });
    }
}