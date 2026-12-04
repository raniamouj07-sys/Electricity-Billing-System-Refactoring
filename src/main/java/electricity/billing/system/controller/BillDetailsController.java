package electricity.billing.system.controller;

import electricity.billing.system.model.*;
import electricity.billing.system.model.Bill;
import electricity.billing.system.model.User;
import electricity.billing.system.service.BillGenerationService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
public final class BillDetailsController extends BillingPage {
    @FXML private TableView<Bill> table;
    private final BillGenerationService service;
    private final User actor;

    public BillDetailsController(BillGenerationService service,User actor,Runnable back) {
        super(back);
        this.service=service;
        this.actor=actor;
    }

    @FXML
    private void initialize() {
        BillTable.configure(table);
        refresh();
    }

    @FXML
    private void refresh() {
        run(() -> service.history(actor),
                list -> table.getItems().setAll(list));
    }

    @FXML
    private void printHistory() {
        print(table);
    }
}
