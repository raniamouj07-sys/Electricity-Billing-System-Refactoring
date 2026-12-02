package electricity.billing.system.after.navigation;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

public final class SceneManager {

    private final Stage stage;

    private Callback<Class<?>, Object> controllerFactory;

    public SceneManager(Stage stage) {

        this.stage = Objects.requireNonNull(stage);
    }

    public void setControllerFactory(
            Callback<Class<?>, Object> controllerFactory) {

        this.controllerFactory =
                Objects.requireNonNull(controllerFactory);
    }

    public void switchScene(String fxmlFile)
            throws IOException {

        URL fxmlResource =
                getClass().getResource("/view/" + fxmlFile);

        if (fxmlResource == null) {
            throw new IOException(
                    "FXML file not found: " + fxmlFile
            );
        }

        FXMLLoader loader = new FXMLLoader(fxmlResource);

        if (controllerFactory != null) {
            loader.setControllerFactory(controllerFactory);
        }

        Parent root = loader.load();

        Scene scene = stage.getScene();

        if (scene == null) {

            scene = new Scene(root);

            URL stylesheet = getClass().getResource(
                    "/css/application.css"
            );

            if (stylesheet != null) {
                scene.getStylesheets().add(
                        stylesheet.toExternalForm()
                );
            }

            stage.setScene(scene);

        } else {

            scene.setRoot(root);
        }

        stage.show();
    }
}
