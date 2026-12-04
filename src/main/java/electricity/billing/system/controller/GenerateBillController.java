package electricity.billing.system.controller;

import electricity.billing.system.model.*;
import electricity.billing.system.model.*;
import electricity.billing.system.service.BillGenerationService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
public final class GenerateBillController extends BillingPage {
    @FXML private ComboBox<String> month;
    @FXML private TextArea statement;
    @FXML private Button printButton;
    private final BillGenerationService service;
    private final User actor;

    public GenerateBillController(BillGenerationService service,User actor,Runnable back) {
        super(back); this.service=service;
        this.actor=actor;
    }

    @FXML
    private void initialize() {
        month.getItems().setAll(BillingMonth.values());
        printButton.setDisable(true);
        month.valueProperty().addListener((o,a,b)-> {
            statement.clear(); printButton.setDisable(true);
        });
    }

    @FXML
    private void generate() {
        String period=month.getValue();
        statement.clear();
        printButton.setDisable(true);

        if (period==null) {
            message.setText("Select a month.");
            return;
        }
        run(() -> service.generate(actor,period), d -> {
            statement.setText(format(d)); printButton.setDisable(false);
        });
    }

    static String format(BillGenerationService.BillDetails d) {
        Bill b=d.bill(); Customer c=d.customer(); Meter m=d.meter(); TaxRates t=d.currentRates();
        return "ELECTRICITY BILL — " + b.getMonth()
                + "\n\nCustomer: " + c.getName()
                + "\nMeter: " + b.getMeterNo()
                + "\nAddress: " + c.getAddress() + ", " + c.getCity() + ", " + c.getState()
                + "\nEmail: " + c.getEmail()
                + "\nPhone: " + c.getPhoneNumber()
                + "\n\nMeter location: " + m.getMeterLocation().getValue()
                + "\nMeter type: " + m.getMeterType().getValue()
                + "\nPhase: " + m.getPhaseCode()
                + "\nBill type: " + m.getBillType().getValue()
                + "\nBilling days: " + m.getBillingDays()
                + "\n\nCurrent tariff (not a historical snapshot):\nCost per unit: " + t.costPerUnit()
                + "\nMeter rent: " + t.meterRent()
                + "\nService charge: " + t.serviceCharge()
                + "\nService tax (not applied by legacy formula): " + t.serviceTax()
                + "\nSwacch Bharat: " + t.swacchBharat()
                + "\nFixed tax: " + t.fixedTax()
                + "\n\nUnits: " + b.getUnit()
                + "\nStored total: " + b.getTotalBill()
                + "\nStatus: " + b.getStatus().getValue()
                + "\nAmount due: " + (b.getStatus()== BillStatus.PAID ? 0 : b.getTotalBill());
    }

    @FXML
    private void printBill() {
        if (!statement.getText().isBlank()) {
            javafx.scene.text.Text text=new javafx.scene.text.Text(statement.getText());
            text.setWrappingWidth(480);
            print(text);
        }
    }
}
