package model;

import electricity.billing.system.model.BillType;
import electricity.billing.system.model.Meter;
import electricity.billing.system.model.MeterLocation;
import electricity.billing.system.model.MeterType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MeterTest {

    @Test
    void shouldUseDefaultBillingDays() {

        Meter meter = new Meter(
                "123456",
                MeterLocation.INSIDE,
                MeterType.SMART,
                "011",
                BillType.NORMAL
        );

        assertEquals(30, meter.getBillingDays());
    }

    @Test
    void shouldAcceptCustomBillingDays() {

        Meter meter = new Meter(
                "123456",
                MeterLocation.INSIDE,
                MeterType.SMART,
                "011",
                BillType.NORMAL,
                31
        );

        assertEquals(31, meter.getBillingDays());
    }

    @Test
    void shouldRejectInvalidPhaseCode() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Meter(
                        "123456",
                        MeterLocation.INSIDE,
                        MeterType.SMART,
                        "999",
                        BillType.NORMAL
                )
        );
    }

    @Test
    void shouldRejectZeroBillingDays() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Meter(
                        "123456",
                        MeterLocation.INSIDE,
                        MeterType.SMART,
                        "011",
                        BillType.NORMAL,
                        0
                )
        );
    }

    @Test
    void shouldRejectNegativeBillingDays() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Meter(
                        "123456",
                        MeterLocation.INSIDE,
                        MeterType.SMART,
                        "011",
                        BillType.NORMAL,
                        -10
                )
        );
    }

    @Test
    void shouldPreserveLeadingZerosInPhaseCode() {

        Meter meter = new Meter(
                "123456",
                MeterLocation.OUTSIDE,
                MeterType.ELECTRIC,
                "011",
                BillType.INDUSTRIAL
        );

        assertEquals("011", meter.getPhaseCode());
    }
}