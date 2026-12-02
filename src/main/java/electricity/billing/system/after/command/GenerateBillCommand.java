package electricity.billing.system.after.command;

import java.util.function.Consumer;
public final class GenerateBillCommand extends NavigationCommand {

    public GenerateBillCommand(Consumer<String> navigate) {
        super(navigate,"generate-bill.fxml");
    }
}
