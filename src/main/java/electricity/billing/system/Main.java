package electricity.billing.system;

import electricity.billing.system.Database.ConnectionProvider;
import electricity.billing.system.Database.DatabaseConnection;

import electricity.billing.system.command.Command;
import electricity.billing.system.repository.UserRepository;
import electricity.billing.system.repository.CustomerRepository;
import electricity.billing.system.repository.MeterRepository;

import electricity.billing.system.service.AuthenticationService;
import electricity.billing.system.service.CustomerService;

import electricity.billing.system.navigation.SceneManager;
import electricity.billing.system.navigation.SessionContext;
import electricity.billing.system.navigation.ControllerFactory;

import electricity.billing.system.controller.SplashController;
import electricity.billing.system.controller.LoginController;
import electricity.billing.system.controller.SignupController;
import electricity.billing.system.controller.NewCustomerController;
import electricity.billing.system.controller.MeterInfoController;
import electricity.billing.system.controller.CustomerDetailsController;
import electricity.billing.system.controller.ViewInformationController;
import electricity.billing.system.controller.UpdateInformationController;

import electricity.billing.system.command.*;
import electricity.billing.system.repository.JdbcBillingRepository;
import electricity.billing.system.service.BillingCustomerDirectoryAdapter;
import electricity.billing.system.navigation.BillingModule;

import java.util.Map;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        primaryStage.setTitle("Electricity Billing System");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        ConnectionProvider connectionProvider =
                DatabaseConnection.getInstance();

        UserRepository userRepository =
                new UserRepository(connectionProvider);

        CustomerRepository customerRepository =
                new CustomerRepository(connectionProvider);

        MeterRepository meterRepository =
                new MeterRepository(connectionProvider);

        AuthenticationService authenticationService =
                new AuthenticationService(userRepository);

        CustomerService customerService =
                new CustomerService(
                        customerRepository,
                        userRepository,
                        meterRepository,
                        connectionProvider
                );

        SceneManager sceneManager =
                new SceneManager(primaryStage);

        SessionContext sessionContext =
                new SessionContext();

        ControllerFactory controllerFactory =
                new ControllerFactory();

        controllerFactory.register(
                SplashController.class,
                () -> new SplashController(sceneManager)
        );

        controllerFactory.register(
                LoginController.class,
                () -> new LoginController(
                        authenticationService,
                        sceneManager,
                        sessionContext
                )
        );

        controllerFactory.register(
                SignupController.class,
                () -> new SignupController(
                        authenticationService,
                        sceneManager,
                        sessionContext
                )
        );

        controllerFactory.register(
                NewCustomerController.class,
                () -> new NewCustomerController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );

        controllerFactory.register(
                MeterInfoController.class,
                () -> new MeterInfoController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );

        controllerFactory.register(
                CustomerDetailsController.class,
                () -> new CustomerDetailsController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );

        controllerFactory.register(
                ViewInformationController.class,
                () -> new ViewInformationController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );

        controllerFactory.register(
                UpdateInformationController.class,
                () -> new UpdateInformationController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );

        JdbcBillingRepository billingRepository =
                new JdbcBillingRepository(connectionProvider);

        BillingCustomerDirectoryAdapter directory =
                new BillingCustomerDirectoryAdapter(
                        customerRepository,
                        meterRepository
                );

        BillingModule billingModule = new BillingModule(
                sceneManager,
                sessionContext,
                billingRepository,
                directory,

                user -> Map.<String, Command>of(
                        "New Customer",
                        () -> openView(sceneManager, "new-customer.fxml"),

                        "Customer Details",
                        () -> openView(sceneManager, "customer-details.fxml"),

                        "View Information",
                        () -> openView(sceneManager, "view-information.fxml"),

                        "Update Information",
                        () -> openView(sceneManager, "update-information.fxml")
                ),

                () -> openView(sceneManager, "login.fxml"),

                controllerFactory::call
        );

        sceneManager.setControllerFactory(
                billingModule::createController
        );

        sceneManager.switchScene("splash.fxml");
    }

    private static void openView(
            SceneManager scenes,
            String view
    ) {
        try {
            scenes.switchScene(view);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(
                    "Unable to open " + view, e
            );
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}