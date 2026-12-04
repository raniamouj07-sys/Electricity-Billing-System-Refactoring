package electricity.billing.system.command;

import java.util.function.Consumer;

public final class CalculateBillCommand extends NavigationCommand {

    public CalculateBillCommand(Consumer<String> navigate) {
        super(navigate,"calculate-bill.fxml"); }

}
