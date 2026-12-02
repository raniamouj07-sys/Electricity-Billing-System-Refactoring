package electricity.billing.system.after.command;

import java.util.function.Consumer;

public final class PayBillCommand extends NavigationCommand {

    public PayBillCommand(Consumer<String> navigate) {
        super(navigate,"pay-bill.fxml");
    }
}
