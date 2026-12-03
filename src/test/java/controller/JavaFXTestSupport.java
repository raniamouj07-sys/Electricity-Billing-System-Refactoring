package controller;

import electricity.billing.system.after.navigation.ControllerFactory;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.function.Executable;

import java.net.URL;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import javafx.scene.Scene;

abstract class JavaFXTestSupport {

    private FXMLLoader loader;
    private Parent root;

    @BeforeAll
    static void initializeJavaFX() throws Exception {

        CountDownLatch latch = new CountDownLatch(1);

        Runnable initialization = () -> {
            Platform.setImplicitExit(false);
            latch.countDown();
        };

        try {

            Platform.startup(initialization);

        } catch (IllegalStateException e) {

            Platform.runLater(initialization);
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
    }

    protected void runOnJavaFXThread(Executable action)
            throws Throwable {

        FutureTask<Void> task = new FutureTask<>(() -> {

            try {

                action.execute();

            } catch (Throwable e) {

                throw new ExecutionException(e);
            }

            return null;
        });

        Platform.runLater(task);

        try {

            task.get(10, TimeUnit.SECONDS);

        } catch (ExecutionException e) {

            Throwable cause = e.getCause();

            if (cause instanceof ExecutionException
                    && cause.getCause() != null) {

                throw cause.getCause();
            }

            throw cause;
        }
    }

    protected <T> void loadView(
            String fxmlFile,
            Class<T> controllerClass,
            Supplier<? extends T> supplier) throws Exception {

        URL resource = getClass().getResource(
                "/view/" + fxmlFile
        );

        assertNotNull(resource, "Missing FXML: " + fxmlFile);

        ControllerFactory factory = new ControllerFactory();

        factory.register(controllerClass, supplier);

        loader = new FXMLLoader(resource);

        loader.setControllerFactory(factory);

        root = loader.load();

        assertNotNull(root);

        assertInstanceOf(
                controllerClass,
                loader.getController()
        );

        new Scene(root);

        root.applyCss();

        root.layout();
    }

    protected <T> T component(String id, Class<T> type) {

        Object component = loader.getNamespace().get(id);

        assertNotNull(component, "Missing FXML component: " + id);

        return type.cast(component);
    }

    protected TextField textField(String id) {

        return component(id, TextField.class);
    }

    protected Label label(String id) {

        return component(id, Label.class);
    }

    @SuppressWarnings("unchecked")
    protected <T> ComboBox<T> comboBox(String id) {

        return component(id, ComboBox.class);
    }

    protected Button button(String text) {

        Button button = findButton(root, text);

        assertNotNull(button, "Missing button: " + text);

        return button;
    }

    private Button findButton(Node node, String text) {

        if (node instanceof Button button
                && text.equals(button.getText())) {

            return button;
        }

        if (node instanceof ScrollPane scrollPane
                && scrollPane.getContent() != null) {

            Button result = findButton(
                    scrollPane.getContent(), text
            );

            if (result != null) {
                return result;
            }
        }

        if (node instanceof Parent parent) {

            for (Node child : parent.getChildrenUnmodifiable()) {

                Button result = findButton(child, text);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    protected void click(String text) {

        button(text).fire();
    }

    protected String message() {

        return label("messageLabel").getText();
    }
}