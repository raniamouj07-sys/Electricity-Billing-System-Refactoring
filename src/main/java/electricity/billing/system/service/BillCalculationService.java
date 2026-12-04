package electricity.billing.system.service;

import electricity.billing.system.model.*;
import electricity.billing.system.repository.*;
import electricity.billing.system.model.*;
import electricity.billing.system.repository.BillingRepository;
import electricity.billing.system.repository.DuplicateBillException;
import electricity.billing.system.strategy.BillingStrategy;
import java.util.*;

public final class BillCalculationService {
    private final BillingRepository bills;
    private final BillingCustomerDirectory directory;
    private final Map<BillType,BillingStrategy> strategies;

    public BillCalculationService(BillingRepository bills,
                                  BillingCustomerDirectory directory,
                                  Map<BillType,BillingStrategy> strategies) {

        this.bills = Objects.requireNonNull(bills);
        this.directory = Objects.requireNonNull(directory);
        this.strategies = Map.copyOf(strategies);
    }

    public List<Customer> customers(User actor) {
        BillingAccess.requireAdmin(actor);
        return directory.findAllCustomers();
    }

    public Bill calculate(User actor, String meterNo, String month, int units) {
        BillingAccess.requireAdmin(actor);

        if (meterNo == null || meterNo.isBlank() || units < 0)
            throw new IllegalArgumentException("Select a meter and enter nonnegative units.");

        String canonical = BillingMonth.normalize(month);

        directory.findCustomer(meterNo).orElseThrow(() -> new NoSuchElementException("Customer not found."));

        Meter meter = directory.findMeter(meterNo).orElseThrow(() -> new NoSuchElementException("Meter information not found."));

        if (bills.findByMeterAndMonth(meterNo,canonical).isPresent())
            throw new DuplicateBillException();

        BillingStrategy strategy = strategies.get(meter.getBillType());

        if (strategy == null)
            throw new IllegalStateException("No strategy configured for this bill type.");

        Bill bill = new Bill(meterNo,canonical,units,strategy.calculate(units,bills.getTaxRates()), BillStatus.UNPAID);

        bills.save(bill);

        return bill;
    }
}
