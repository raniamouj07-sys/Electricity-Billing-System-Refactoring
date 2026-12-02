package electricity.billing.system.after.model;

import java.util.Objects;

public final class Bill {

    private final String meterNo, month;
    private final int unit, totalBill;
    private final BillStatus status;

    public Bill(String meterNo, String month, int unit, int totalBill, BillStatus status) {

        if (meterNo == null || meterNo.isBlank() || meterNo.length() > 100)
            throw new IllegalArgumentException("Invalid meter number.");

        if (unit < 0 || totalBill < 0)
            throw new IllegalArgumentException("Units and total must be nonnegative.");

        this.meterNo = meterNo;
        this.month = BillingMonth.normalize(month);
        this.unit = unit;
        this.totalBill = totalBill;
        this.status = Objects.requireNonNull(status);
    }

    public String getMeterNo() {
        return meterNo;
    }

    public String getMonth() {
        return month;
    }

    public int getUnit() {
        return unit;
    }

    public int getTotalBill() {
        return totalBill;
    }

    public BillStatus getStatus() {
        return status;
    }
}
