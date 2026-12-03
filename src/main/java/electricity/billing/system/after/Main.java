package electricity.billing.system.after;

import electricity.billing.system.after.Database.ConnectionProvider;
import electricity.billing.system.after.Database.DatabaseConnection;

import electricity.billing.system.after.repository.UserRepository;
import electricity.billing.system.after.repository.CustomerRepository;
import electricity.billing.system.after.repository.MeterRepository;

import electricity.billing.system.after.service.AuthenticationService;
import electricity.billing.system.after.service.CustomerService;

import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.navigation.ControllerFactory;

import electricity.billing.system.after.controller.SplashController;
import electricity.billing.system.after.controller.LoginController;
import electricity.billing.system.after.controller.SignupController;
import electricity.billing.system.after.controller.NewCustomerController;
import electricity.billing.system.after.controller.MeterInfoController;
import electricity.billing.system.after.controller.CustomerDetailsController;
import electricity.billing.system.after.controller.ViewInformationController;
import electricity.billing.system.after.controller.UpdateInformationController;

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

        sceneManager.setControllerFactory(controllerFactory);

        sceneManager.switchScene("splash.fxml");
    }

    public static void main(String[] args) {
        launch(args);
    }
}