package electricity.billing.system.after.navigation;

import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.stage.Stage;
import javafx.util.Callback;
import java.io.IOException;
import java.util.Objects;

public class SceneManager {
    private final Stage stage;
    private Callback<Class<?>,Object> controllerFactory;

    public SceneManager(Stage stage) {
        this.stage=stage;
    }

    public void setControllerFactory(Callback<Class<?>,Object> factory) {
        controllerFactory=Objects.requireNonNull(factory);
    }

    public void switchScene(String fxmlFile) throws IOException {
        FXMLLoader loader=new FXMLLoader(Objects.requireNonNull(getClass().getResource("/view/"+fxmlFile)));

        if (controllerFactory!=null)
            loader.setControllerFactory(controllerFactory);

        Parent root=loader.load();

        if (stage.getScene()==null) {
            Scene scene=new Scene(root);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/css/application.css")).toExternalForm());
            stage.setScene(scene);
        }
        else
            stage.getScene().setRoot(root);

        stage.show();
    }
}
