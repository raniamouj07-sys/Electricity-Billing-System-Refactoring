package model;

import electricity.billing.system.model.Bill;
import electricity.billing.system.model.BillStatus;
import electricity.billing.system.model.BillingMonth;
import electricity.billing.system.model.TaxRates;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BillingModelTest {
    @Test
    void databaseStatusIsPreserved() {
        assertEquals("Not Paid", BillStatus.UNPAID.getValue());
        assertEquals(BillStatus.UNPAID, BillStatus.fromString("Not Paid"));
        assertEquals(BillStatus.UNPAID, BillStatus.fromString("unpaid"));
        assertEquals(BillStatus.PAID, BillStatus.fromString("paid"));
        assertThrows(IllegalArgumentException.class, () -> BillStatus.fromString("unknown"));
    }
    @Test
    void billNormalizesMonthAndKeepsData() {
        Bill b = new Bill("M1", " january ", 100, 690, BillStatus.UNPAID);
        assertEquals("January", b.getMonth()); assertEquals("M1", b.getMeterNo());
        assertEquals(100, b.getUnit()); assertEquals(690, b.getTotalBill());
        assertEquals(BillStatus.UNPAID, b.getStatus());
    }
    @Test
    void invalidBillRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Bill("", "January", 0, 0, BillStatus.PAID));
        assertThrows(IllegalArgumentException.class, () -> new Bill("M1", "invalid", 0, 0, BillStatus.PAID));
        assertThrows(IllegalArgumentException.class, () -> new Bill("M1", "January", -1, 0, BillStatus.PAID));
        assertThrows(IllegalArgumentException.class, () -> new Bill("M1", "January", 0, -1, BillStatus.PAID));
        assertThrows(NullPointerException.class, () -> new Bill("M1", "January", 0, 0, null));
    }
    @Test
    void ratesAndMonthsValidated() {
        assertThrows(IllegalArgumentException.class, () -> new TaxRates(5,100,-1,20,10,30));
        assertEquals(12, BillingMonth.values().size());
        assertEquals("December", BillingMonth.normalize("december"));
    }
}
