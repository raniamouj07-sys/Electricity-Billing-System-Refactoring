package electricity.billing.system.controller;

import electricity.billing.system.model.*;
import electricity.billing.system.model.BillingMonth;
import electricity.billing.system.model.Customer;
import electricity.billing.system.model.User;
import electricity.billing.system.service.BillCalculationService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

public final class CalculateBillController extends BillingPage {
    @FXML private ComboBox<Customer> meter;
    @FXML private ComboBox<String> month;
    @FXML private TextField units;
    @FXML private Label customerName;
    private final BillCalculationService service;
    private final User actor;

    public CalculateBillController(BillCalculationService service,User actor,Runnable back) {
        super(back);
        this.service=service;
        this.actor=actor;
    }

    @FXML
    private void initialize() {
        month.getItems().setAll(BillingMonth.values());

        meter.setConverter(new StringConverter<>() {
            @Override
            public String toString(Customer c) {
                return c == null ? "" : c.getMeterNumber();
            }

            @Override
            public Customer fromString(String s) {
                throw new UnsupportedOperationException();
            }
        });

        meter.valueProperty().addListener((obs,old,c) -> customerName.setText(c == null ? "" : c.getName() + " — " + c.getAddress()));

        run(() -> service.customers(actor),
                list -> meter.getItems().setAll(list));
    }

    @FXML
    private void calculate() {
        try {
            if (meter.getValue()==null || month.getValue()==null)
                throw new IllegalArgumentException("Select meter and month.");

            int n;
            try {
                n=Integer.parseInt(units.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Enter a whole number of units.");
            }

            String m=meter.getValue().getMeterNumber(), period=month.getValue();

            run(() -> service.calculate(actor,m,period,n),
                    b -> message.setText("Bill saved. Total: " + b.getTotalBill() + " — " + b.getStatus().getValue()));
        } catch (RuntimeException e) {
            error(e);
        }
    }
}
