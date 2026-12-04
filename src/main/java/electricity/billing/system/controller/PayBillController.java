package electricity.billing.system.controller;

import electricity.billing.system.model.*;
import electricity.billing.system.model.Bill;
import electricity.billing.system.model.User;
import electricity.billing.system.service.PaymentService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import java.util.function.Consumer;

public final class PayBillController extends BillingPage {

    @FXML private ComboBox<Bill> bill;
    @FXML private Label details;
    private final PaymentService service;
    private final User actor;
    private final Consumer<Bill> confirm;

    public PayBillController(PaymentService service,User actor,Runnable back,Consumer<Bill> confirm) {
        super(back);
        this.service=service;
        this.actor=actor;
        this.confirm=confirm;
    }

    @FXML
    private void initialize() {
        bill.setConverter(new StringConverter<>() {
            @Override
            public String toString(Bill b) {
                return b==null ? "" : b.getMonth();
            }
            @Override
            public Bill fromString(String s) {
                throw new UnsupportedOperationException();
            }
        });

        bill.valueProperty().addListener(
                (o,a,b)-> details.setText(
                        b==null ? "" : "Meter: " + b.getMeterNo() + " | Units: " + b.getUnit() + " | Total: " + b.getTotalBill())
        );

        run(() -> service.unpaidBills(actor), list -> {
            bill.getItems().setAll(list);
            if (list.isEmpty())
                message.setText("No unpaid bills.");
        });
    }

    @FXML
    private void proceed() {
        if (bill.getValue()==null)
            message.setText("Select an unpaid bill.");

        else
            confirm.accept(bill.getValue());
    }
}
