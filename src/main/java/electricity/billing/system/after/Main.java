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

        sceneManager.setControllerFactory(controllerFactory);

        sceneManager.switchScene("dashboard.fxml");
    }

    public static void main(String[] args) {
        launch(args);
    }
}