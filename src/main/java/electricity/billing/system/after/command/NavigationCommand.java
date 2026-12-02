package electricity.billing.system.after.command;

import java.util.Objects;
import java.util.function.Consumer;

public class NavigationCommand implements Command {
    private final Consumer<String> navigate;
    private final String destination;

    public NavigationCommand(Consumer<String> navigate,String destination) {
        this.navigate = Objects.requireNonNull(navigate); this.destination = Objects.requireNonNull(destination);
    }

    @Override
    public void execute() { navigate.accept(destination); }
}
