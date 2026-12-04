package electricity.billing.system.controller;

import electricity.billing.system.model.*;
import electricity.billing.system.model.Bill;
import electricity.billing.system.model.BillStatus;
import electricity.billing.system.model.BillingMonth;
import electricity.billing.system.model.User;
import electricity.billing.system.service.PaymentService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public final class DepositDetailsController extends BillingPage {
    @FXML private TableView<Bill> table;
    @FXML private TextField meter;
    @FXML private ComboBox<String> month, status;
    private final PaymentService service;
    private final User actor;

    public DepositDetailsController(PaymentService service,User actor,Runnable back) {
        super(back);
        this.service=service;
        this.actor=actor;
    }

    @FXML
    private void initialize() {
        BillTable.configure(table);
        month.getItems().add("All months");
        month.getItems().addAll(BillingMonth.values());
        month.setValue("All months");
        status.getItems().setAll("All statuses","Paid","Not Paid");
        status.setValue("All statuses"); search();
    }

    @FXML
    private void search() {

        String m=meter.getText(), period="All months".equals(month.getValue()) ? null : month.getValue();

        BillStatus s="All statuses".equals(status.getValue()) ? null : BillStatus.fromString(status.getValue());

        run(() -> service.deposits(actor,m,period,s), list -> table.getItems().setAll(list));
    }

    @FXML
    private void printDeposits() { print(table); }
}
