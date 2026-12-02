package repository.integration;
import electricity.billing.system.after.model.Meter;
import electricity.billing.system.after.model.MeterLocation;
import electricity.billing.system.after.model.MeterType;
import electricity.billing.system.after.model.BillType;
import electricity.billing.system.after.repository.MeterRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
class MeterRepositoryIntegrationTest {

    private static final String METER_NUMBER = "930001";

    private TestConnectionProvider connectionProvider;
    private MeterRepository meterRepository;

    @BeforeEach
    void setUp() throws SQLException {

        connectionProvider = new TestConnectionProvider();

        meterRepository =
                new MeterRepository(connectionProvider);

        cleanTestData();
    }

    @AfterEach
    void tearDown() throws SQLException {
        cleanTestData();
    }

    private void cleanTestData() throws SQLException {

        String query = """
                DELETE FROM meter_info
                WHERE meter_number = ?
                """;

        try (
                Connection connection =
                        connectionProvider.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(query)
        ) {

            statement.setString(1, METER_NUMBER);
            statement.executeUpdate();
        }
    }

    @Test
    void shouldCreateAndRetrieveNormalMeter()
            throws SQLException {

        Meter meter = new Meter(
                METER_NUMBER,
                MeterLocation.INSIDE,
                MeterType.SMART,
                "011",
                BillType.NORMAL
        );

        int affectedRows = meterRepository.createMeter(meter);

        assertEquals(1, affectedRows);

        Meter result =
                meterRepository.findByMeterNumber(METER_NUMBER);

        assertNotNull(result);
        assertEquals(METER_NUMBER, result.getMeterNumber());

        assertEquals(MeterLocation.INSIDE,
                result.getMeterLocation());

        assertEquals(MeterType.SMART,
                result.getMeterType());

        assertEquals("011", result.getPhaseCode());

        assertEquals(BillType.NORMAL,
                result.getBillType());

        assertEquals(30, result.getBillingDays());
    }

    @Test
    void shouldCreateAndRetrieveIndustrialMeter()
            throws SQLException {

        Meter meter = new Meter(
                METER_NUMBER,
                MeterLocation.OUTSIDE,
                MeterType.ELECTRIC,
                "022",
                BillType.INDUSTRIAL,
                31
        );

        assertEquals(1, meterRepository.createMeter(meter));

        Meter result =
                meterRepository.findByMeterNumber(METER_NUMBER);

        assertNotNull(result);
        assertEquals(METER_NUMBER, result.getMeterNumber());

        assertEquals(MeterLocation.OUTSIDE,
                result.getMeterLocation());

        assertEquals(MeterType.ELECTRIC,
                result.getMeterType());

        assertEquals("022", result.getPhaseCode());

        assertEquals(BillType.INDUSTRIAL,
                result.getBillType());

        assertEquals(31, result.getBillingDays());
    }

    @Test
    void shouldReturnNullWhenMeterDoesNotExist()
            throws SQLException {

        Meter result =
                meterRepository.findByMeterNumber(METER_NUMBER);

        assertNull(result);
    }
}