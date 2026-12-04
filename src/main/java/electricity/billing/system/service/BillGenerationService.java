package electricity.billing.system.service;

import electricity.billing.system.model.*;
import electricity.billing.system.model.*;
import electricity.billing.system.repository.BillingRepository;
import java.util.*;

public final class BillGenerationService {
    public record BillDetails(Bill bill, Customer customer, Meter meter, TaxRates currentRates) {}
    private final BillingRepository bills;
    private final BillingCustomerDirectory directory;

    public BillGenerationService(BillingRepository bills, BillingCustomerDirectory directory) {
        this.bills = Objects.requireNonNull(bills);
        this.directory = Objects.requireNonNull(directory);
    }

    public BillDetails generate(User actor, String month) {
        String meterNo = BillingAccess.customerMeter(actor);

        Bill bill = bills.findByMeterAndMonth(meterNo,month).orElseThrow(() -> new NoSuchElementException("No bill for the selected month."));

        Customer customer = directory.findCustomer(meterNo).orElseThrow(() -> new NoSuchElementException("Customer not found."));

        Meter meter = directory.findMeter(meterNo).orElseThrow(() -> new NoSuchElementException("Meter not found."));

        return new BillDetails(bill, customer, meter, bills.getTaxRates());
    }

    public List<Bill> history(User actor) {
        return bills.findByMeterNo(BillingAccess.customerMeter(actor));
    }
}
