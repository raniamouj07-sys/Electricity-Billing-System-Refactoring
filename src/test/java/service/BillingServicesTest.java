package service;

import electricity.billing.system.model.Bill;
import electricity.billing.system.model.BillStatus;
import electricity.billing.system.model.BillType;
import electricity.billing.system.repository.DuplicateBillException;
import electricity.billing.system.service.BillCalculationService;
import electricity.billing.system.service.BillGenerationService;
import electricity.billing.system.service.PaymentService;
import electricity.billing.system.strategy.BillingStrategy;
import electricity.billing.system.strategy.NormalBillingStrategy;
import org.junit.jupiter.api.*;
import java.util.*;
import static fixtures.BillingFixtures.*; 
import static org.junit.jupiter.api.Assertions.*;

class BillingServicesTest {
    private MemoryBills bills;
    private BillCalculationService calculation;
    private BillGenerationService generation;
    private PaymentService payment;

    @BeforeEach
    void setup() {
        bills=new MemoryBills(); Directory directory=new Directory();
        BillingStrategy normal=new NormalBillingStrategy();
        calculation=new BillCalculationService(bills,directory,Map.of(BillType.NORMAL,normal,BillType.INDUSTRIAL,normal));
        generation=new BillGenerationService(bills,directory); payment=new PaymentService(bills);
    }

    @Test
    void adminCalculatesAndPersistsUnpaidBill() {
        Bill b=calculation.calculate(ADMIN,"M1","January",100);
        assertEquals(690,b.getTotalBill()); assertEquals(BillStatus.UNPAID,b.getStatus());
        assertSame(b,bills.findByMeterAndMonth("M1","January").orElseThrow());
        assertEquals(2,calculation.customers(ADMIN).size());
    }

    @Test
    void industrialUsesSameLegacyFormula() {
        assertEquals(690,calculation.calculate(ADMIN,"M2","January",100).getTotalBill());
    }

    @Test
    void invalidDuplicateAndUnauthorizedCalculations() {
        assertThrows(SecurityException.class,()->calculation.calculate(A,"M1","January",100));
        assertThrows(IllegalArgumentException.class,()->calculation.calculate(ADMIN,"M1","January",-1));
        assertThrows(IllegalArgumentException.class,()->calculation.calculate(ADMIN,"M1","nonsense",1));
        assertThrows(NoSuchElementException.class,()->calculation.calculate(ADMIN,"M9","January",1));
        calculation.calculate(ADMIN,"M1","January",100);
        assertThrows(DuplicateBillException.class,()->calculation.calculate(ADMIN,"M1","january",100));
        assertEquals(1,bills.findAll().size());
    }

    @Test
    void customerCanGenerateAndReadOnlyOwnBills() {
        calculation.calculate(ADMIN,"M1","January",100);
        calculation.calculate(ADMIN,"M2","February",50);
        var detail=generation.generate(A,"January");

        assertEquals("Alice",detail.customer().getName());
        assertEquals("M1",detail.meter().getMeterNumber());
        assertEquals(690,detail.bill().getTotalBill());
        assertEquals(RATES,detail.currentRates());
        assertEquals(1,generation.history(A).size());
        assertThrows(NoSuchElementException.class,()->generation.generate(A,"February"));
        assertThrows(SecurityException.class,()->generation.history(ADMIN));
    }

    @Test void paymentOnlyAfterExplicitCallAndCannotRepeat() {
        calculation.calculate(ADMIN,"M1","January",100);

        assertEquals(1,payment.unpaidBills(A).size());
        assertEquals(BillStatus.UNPAID,payment.getBill(A,"January").getStatus());
        assertThrows(IllegalStateException.class,()->payment.pay(A,"January",1));
        assertThrows(NoSuchElementException.class,()->payment.pay(B,"January",690));
        assertThrows(SecurityException.class,()->payment.pay(ADMIN,"January",690));
        assertEquals(BillStatus.PAID,payment.pay(A,"January",690).getStatus());
        assertEquals(BillStatus.PAID,bills.findByMeterAndMonth("M1","January").orElseThrow().getStatus());
        assertTrue(payment.unpaidBills(A).isEmpty());
        assertThrows(IllegalStateException.class,()->payment.pay(A,"January",690));
    }
    @Test void adminDepositFilters() {
        calculation.calculate(ADMIN,"M1","January",100);
        calculation.calculate(ADMIN,"M2","February",50);
        payment.pay(A,"January",690);

        assertEquals(2,payment.deposits(ADMIN,null,null,null).size());
        assertEquals(1,payment.deposits(ADMIN,"M1","January",BillStatus.PAID).size());
        assertEquals(1,payment.deposits(ADMIN,null,null,BillStatus.UNPAID).size());
        assertThrows(SecurityException.class,()->payment.deposits(A,null,null,null));
    }
}
