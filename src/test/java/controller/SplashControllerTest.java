package controller;

import electricity.billing.system.after.controller.SplashController;
import electricity.billing.system.after.navigation.SceneManager;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("integration")
class SplashControllerTest extends JavaFXTestSupport {

    private final SceneManager sceneManager =
            mock(SceneManager.class);

    private void loadSplash() throws Exception {

        loadView(
                "splash.fxml",
                SplashController.class,
                () -> new SplashController(sceneManager)
        );
    }

    @Test
    void shouldAutomaticallyNavigateToLogin()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadSplash();

            assertEquals("Starting application...", message());

            verifyNoInteractions(sceneManager);
        });

        verify(sceneManager, timeout(5000).times(1))
                .switchScene("login.fxml");
    }

    @Test
    void shouldDisplayErrorWhenLoginNavigationFails()
            throws Throwable {

        doThrow(new IOException())
                .when(sceneManager)
                .switchScene("login.fxml");

        runOnJavaFXThread(this::loadSplash);

        verify(sceneManager, timeout(5000))
                .switchScene("login.fxml");

        runOnJavaFXThread(() -> {

            assertEquals(
                    "Unable to open the login page.",
                    message()
            );

            assertTrue(
                    label("messageLabel")
                            .getStyleClass().contains("error-label")
            );
        });
    }
}