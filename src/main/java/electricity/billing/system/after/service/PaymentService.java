package electricity.billing.system.after.service;

import electricity.billing.system.after.model.*;
import electricity.billing.system.after.repository.BillingRepository;
import java.util.*;

public final class PaymentService {

    private final BillingRepository bills;

    public PaymentService(BillingRepository bills) {
        this.bills = Objects.requireNonNull(bills);
    }

    public List<Bill> unpaidBills(User actor) {
        return bills.findByMeterNo(BillingAccess.customerMeter(actor)).stream().filter(b -> b.getStatus() == BillStatus.UNPAID).toList();
    }

    public Bill getBill(User actor,String month) {
        return bills.findByMeterAndMonth(BillingAccess.customerMeter(actor),month).orElseThrow(() -> new NoSuchElementException("Bill not found."));
    }

    public Bill pay(User actor, String month, int expectedTotal) {
        Bill bill = getBill(actor,month);

        if (bill.getStatus() == BillStatus.PAID)
            throw new IllegalStateException("Bill is already paid.");

        if (bill.getTotalBill() != expectedTotal)
            throw new IllegalStateException("Bill amount changed; review it again.");

        if (!bills.markAsPaid(bill.getMeterNo(),bill.getMonth()))
            throw new IllegalStateException("Bill is already paid or no longer available.");

        return new Bill(bill.getMeterNo(),bill.getMonth(),bill.getUnit(),bill.getTotalBill(),BillStatus.PAID);
    }

    public List<Bill> deposits(User actor, String meterNo, String month, BillStatus status) {
        BillingAccess.requireAdmin(actor);

        String canonical = month == null || month.isBlank() ? null : BillingMonth.normalize(month);

        return bills.findAll().stream().filter(b -> meterNo == null || meterNo.isBlank() || b.getMeterNo().equals(meterNo.trim()))
                .filter(b -> canonical == null || b.getMonth().equals(canonical)).filter(b -> status == null || b.getStatus() == status).toList();
    }
}
