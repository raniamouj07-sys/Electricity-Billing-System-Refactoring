package electricity.billing.system.after.navigation;

import javafx.util.Callback;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public final class ControllerFactory
        implements Callback<Class<?>, Object> {

    private final Map<Class<?>, Supplier<?>> controllers =
            new HashMap<>();

    public <T> void register(
            Class<T> controllerClass,
            Supplier<? extends T> supplier) {

        Objects.requireNonNull(controllerClass);
        Objects.requireNonNull(supplier);

        controllers.put(controllerClass, supplier);
    }

    @Override
    public Object call(Class<?> controllerClass) {

        Supplier<?> supplier =
                controllers.get(controllerClass);

        if (supplier != null) {
            return supplier.get();
        }

        try {

            return controllerClass
                    .getDeclaredConstructor()
                    .newInstance();

        } catch (ReflectiveOperationException e) {

            throw new IllegalStateException(
                    "Unable to instantiate controller: "
                            + controllerClass.getName(),
                    e
            );
        }
    }
}
