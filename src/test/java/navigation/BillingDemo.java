
package navigation;

import electricity.billing.system.model.User;
import electricity.billing.system.navigation.BillingModule;
import electricity.billing.system.navigation.SceneManager;
import electricity.billing.system.navigation.SessionContext;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.Map;

import static fixtures.BillingFixtures.*;

/**
 * Manual UI smoke test.
 * No authentication or database; use only from src/test.
 */
public class BillingDemo {

    public static void main(String[] args) {
        Application.launch(DemoApp.class, args);
    }

    public static class DemoApp extends Application {

        @Override
        public void start(Stage stage) {

            stage.setTitle("Test demo (fake users and bills)");
            stage.setMinWidth(800);
            stage.setMinHeight(600);

            SceneManager scenes = new SceneManager(stage);

            // NEW: Shared authentication session
            SessionContext sessionContext = new SessionContext();

            BillingModule[] module = new BillingModule[1];

            Runnable login = () -> {

                VBox root = new VBox(
                        12,
                        new Label("TEST ONLY — select a fake user")
                );

                for (User user : new User[]{ADMIN, A, B}) {

                    Button button = new Button(user.getName());

                    button.setOnAction(
                            e -> module[0].openDashboard(user)
                    );

                    root.getChildren().add(button);
                }

                if (stage.getScene() == null)
                    stage.setScene(new Scene(root, 800, 600));
                else
                    stage.getScene().setRoot(root);

                stage.show();
            };

            module[0] = new BillingModule(
                    scenes,
                    sessionContext, // NEW
                    new MemoryBills(),
                    new Directory(),
                    u -> Map.of(),
                    login,
                    type -> {
                        throw new IllegalArgumentException(
                                "Unknown test controller: " + type
                        );
                    }
            );

            scenes.setControllerFactory(
                    module[0]::createController
            );

            login.run();
        }
    }
}
