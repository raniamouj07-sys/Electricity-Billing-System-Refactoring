package electricity.billing.system.controller;

import electricity.billing.system.model.*;
import electricity.billing.system.model.Bill;
import electricity.billing.system.model.User;
import electricity.billing.system.service.PaymentService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
public final class PaymentConfirmationController extends BillingPage {
    @FXML private Label details;
    @FXML private Button confirmButton;
    private final PaymentService service;
    private final User actor;
    private final Bill pending;

    public PaymentConfirmationController(PaymentService service,User actor,Bill pending,Runnable back) {
        super(back);
        this.service=service;
        this.actor=actor;
        this.pending=pending;
    }

    @FXML
    private void initialize() {
        details.setText(
                "Meter: " + pending.getMeterNo()
                + "\nMonth: " + pending.getMonth()
                + "\nAmount: " + pending.getTotalBill());
    }

    @FXML
    private void confirm() {
        run(() -> service.pay(actor,pending.getMonth(),pending.getTotalBill()), b -> {
            confirmButton.setDisable(true);
            message.setText("Simulated payment successful. Status: " + b.getStatus().getValue());
        });
    }
}
