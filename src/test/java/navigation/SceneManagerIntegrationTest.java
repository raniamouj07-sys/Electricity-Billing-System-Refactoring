package navigation;
import electricity.billing.system.after.navigation.SceneManager;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
class SceneManagerIntegrationTest {

    @BeforeAll
    static void initializeJavaFX() throws Exception {

        CountDownLatch latch = new CountDownLatch(1);

        try {

            Platform.startup(() -> {
                Platform.setImplicitExit(false);
                latch.countDown();
            });

        } catch (IllegalStateException e) {

            Platform.runLater(() -> {
                Platform.setImplicitExit(false);
                latch.countDown();
            });
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
    }

    private void runOnJavaFXThread(
            Runnable action) throws Exception {

        FutureTask<Void> task =
                new FutureTask<>(action, null);

        Platform.runLater(task);

        task.get(10, TimeUnit.SECONDS);
    }

    @Test
    void shouldCreateInitialScene() throws Exception {

        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                SceneManager sceneManager =
                        new SceneManager(stage);

                assertNull(stage.getScene());

                assertDoesNotThrow(
                        () -> sceneManager.switchScene(
                                "test-first.fxml"
                        )
                );

                assertNotNull(stage.getScene());

                assertEquals(
                        "first-view",
                        stage.getScene().getRoot().getId()
                );

                assertTrue(stage.isShowing());

            } finally {

                stage.close();
            }
        });
    }

    @Test
    void shouldReuseExistingSceneDuringNavigation()
            throws Exception {

        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                SceneManager sceneManager =
                        new SceneManager(stage);

                assertDoesNotThrow(
                        () -> sceneManager.switchScene(
                                "test-first.fxml"
                        )
                );

                Scene originalScene = stage.getScene();
                Parent originalRoot = originalScene.getRoot();

                assertDoesNotThrow(
                        () -> sceneManager.switchScene(
                                "test-second.fxml"
                        )
                );

                assertSame(
                        originalScene,
                        stage.getScene()
                );

                assertNotSame(
                        originalRoot,
                        stage.getScene().getRoot()
                );

                assertEquals(
                        "second-view",
                        stage.getScene().getRoot().getId()
                );

            } finally {

                stage.close();
            }
        });
    }

    @Test
    void shouldLoadSharedStylesheet() throws Exception {

        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                SceneManager sceneManager =
                        new SceneManager(stage);

                assertDoesNotThrow(
                        () -> sceneManager.switchScene(
                                "test-first.fxml"
                        )
                );

                String stylesheet = SceneManager.class
                        .getResource("/css/application.css")
                        .toExternalForm();

                assertTrue(
                        stage.getScene()
                                .getStylesheets()
                                .contains(stylesheet)
                );

            } finally {

                stage.close();
            }
        });
    }

    @Test
    void shouldPreserveStylesheetDuringNavigation()
            throws Exception {

        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                SceneManager sceneManager =
                        new SceneManager(stage);

                assertDoesNotThrow(
                        () -> sceneManager.switchScene(
                                "test-first.fxml"
                        )
                );

                String stylesheet = SceneManager.class
                        .getResource("/css/application.css")
                        .toExternalForm();

                assertDoesNotThrow(
                        () -> sceneManager.switchScene(
                                "test-second.fxml"
                        )
                );

                assertTrue(
                        stage.getScene()
                                .getStylesheets()
                                .contains(stylesheet)
                );

                assertEquals(
                        1,
                        stage.getScene()
                                .getStylesheets()
                                .stream()
                                .filter(stylesheet::equals)
                                .count()
                );

            } finally {

                stage.close();
            }
        });
    }

    @Test
    void shouldRejectMissingFXMLResource() throws Exception {

        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                SceneManager sceneManager =
                        new SceneManager(stage);

                IOException exception = assertThrows(
                        IOException.class,
                        () -> sceneManager.switchScene(
                                "nonexistent-view.fxml"
                        )
                );

                assertTrue(
                        exception.getMessage()
                                .contains("FXML file not found")
                );

                assertNull(stage.getScene());

            } finally {

                stage.close();
            }
        });
    }

    @Test
    void shouldPreserveCurrentSceneWhenNavigationFails()
            throws Exception {

        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                SceneManager sceneManager =
                        new SceneManager(stage);

                assertDoesNotThrow(
                        () -> sceneManager.switchScene(
                                "test-first.fxml"
                        )
                );

                Scene originalScene = stage.getScene();
                Parent originalRoot = originalScene.getRoot();

                assertThrows(
                        IOException.class,
                        () -> sceneManager.switchScene(
                                "nonexistent-view.fxml"
                        )
                );

                assertSame(originalScene, stage.getScene());

                assertSame(
                        originalRoot,
                        stage.getScene().getRoot()
                );

            } finally {

                stage.close();
            }
        });
    }
}