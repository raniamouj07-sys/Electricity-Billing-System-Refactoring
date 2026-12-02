package navigation;

import electricity.billing.system.after.navigation.ControllerFactory;
import electricity.billing.system.after.navigation.SessionContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ControllerFactoryTest {// we are simulating and test shared dependencies between different controllers.

    private ControllerFactory controllerFactory;

    @BeforeEach
    void setUp() {

        controllerFactory = new ControllerFactory();
    }

    public static class DefaultController {

        public DefaultController() {
        }
    }

    public static class FirstController {

        private final SessionContext sessionContext;

        public FirstController(SessionContext sessionContext) {

            this.sessionContext = sessionContext;
        }

        public SessionContext getSessionContext() {

            return sessionContext;
        }
    }

    public static class SecondController {

        private final SessionContext sessionContext;

        public SecondController(SessionContext sessionContext) {

            this.sessionContext = sessionContext;
        }

        public SessionContext getSessionContext() {

            return sessionContext;
        }
    }

    @Test
    void shouldCreateRegisteredController() {

        SessionContext sessionContext = new SessionContext();

        controllerFactory.register(
                FirstController.class,
                () -> new FirstController(sessionContext)
        );

        Object result =
                controllerFactory.call(FirstController.class);

        assertInstanceOf(FirstController.class, result);
    }

    @Test
    void shouldInjectCorrectDependency() {

        SessionContext sessionContext = new SessionContext();

        controllerFactory.register(
                FirstController.class,
                () -> new FirstController(sessionContext)
        );

        FirstController controller =
                (FirstController) controllerFactory.call(
                        FirstController.class
                );

        assertSame(
                sessionContext,
                controller.getSessionContext()
        );
    }

    @Test
    void shouldCreateNewControllerForEachRequest() {

        SessionContext sessionContext = new SessionContext();

        controllerFactory.register(
                FirstController.class,
                () -> new FirstController(sessionContext)
        );

        Object first =
                controllerFactory.call(FirstController.class);

        Object second =
                controllerFactory.call(FirstController.class);

        assertNotSame(first, second);
    }

    @Test
    void shouldShareDependenciesBetweenDifferentControllers() {

        SessionContext sessionContext = new SessionContext();

        controllerFactory.register(
                FirstController.class,
                () -> new FirstController(sessionContext)
        );

        controllerFactory.register(
                SecondController.class,
                () -> new SecondController(sessionContext)
        );

        FirstController first =
                (FirstController) controllerFactory.call(
                        FirstController.class
                );

        SecondController second =
                (SecondController) controllerFactory.call(
                        SecondController.class
                );

        assertSame(
                first.getSessionContext(),
                second.getSessionContext()
        );

        assertSame(
                sessionContext,
                first.getSessionContext()
        );
    }

    @Test
    void shouldSupportDefaultConstructor() {

        Object result =
                controllerFactory.call(DefaultController.class);

        assertInstanceOf(DefaultController.class, result);
    }

    @Test
    void shouldRejectUnregisteredControllerWithoutDefaultConstructor() {

        assertThrows(
                IllegalStateException.class,
                () -> controllerFactory.call(FirstController.class)
        );
    }

    @Test
    void shouldSupportMultipleRegisteredControllers() {

        SessionContext sessionContext = new SessionContext();

        controllerFactory.register(
                FirstController.class,
                () -> new FirstController(sessionContext)
        );

        controllerFactory.register(
                SecondController.class,
                () -> new SecondController(sessionContext)
        );

        controllerFactory.register(
                DefaultController.class,
                DefaultController::new
        );

        assertInstanceOf(
                FirstController.class,
                controllerFactory.call(FirstController.class)
        );

        assertInstanceOf(
                SecondController.class,
                controllerFactory.call(SecondController.class)
        );

        assertInstanceOf(
                DefaultController.class,
                controllerFactory.call(DefaultController.class)
        );
    }

    @Test
    void shouldUseRegisteredSupplierInsteadOfDefaultConstructor() {

        DefaultController expectedController =
                new DefaultController();

        controllerFactory.register(
                DefaultController.class,
                () -> expectedController
        );

        assertSame(
                expectedController,
                controllerFactory.call(DefaultController.class)
        );
    }

    @Test
    void shouldSupportReplacingControllerRegistration() {

        SessionContext firstSession = new SessionContext();
        SessionContext secondSession = new SessionContext();

        controllerFactory.register(
                FirstController.class,
                () -> new FirstController(firstSession)
        );

        controllerFactory.register(
                FirstController.class,
                () -> new FirstController(secondSession)
        );

        FirstController controller =
                (FirstController) controllerFactory.call(
                        FirstController.class
                );

        assertSame(
                secondSession,
                controller.getSessionContext()
        );
    }

    @Test
    void shouldRejectNullControllerClass() {

        assertThrows(
                NullPointerException.class,
                () -> controllerFactory.register(
                        null,
                        DefaultController::new
                )
        );
    }

    @Test
    void shouldRejectNullSupplier() {

        assertThrows(
                NullPointerException.class,
                () -> controllerFactory.register(
                        DefaultController.class,
                        null
                )
        );
    }
}