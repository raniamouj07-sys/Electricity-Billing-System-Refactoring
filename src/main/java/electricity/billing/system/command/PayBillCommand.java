package electricity.billing.system.command;

import java.util.function.Consumer;

public final class PayBillCommand extends NavigationCommand {

    public PayBillCommand(Consumer<String> navigate) {
        super(navigate,"pay-bill.fxml");
    }
}
