package repository;

import electricity.billing.system.after.repository.*;
import electricity.billing.system.after.Database.ConnectionProvider;
import electricity.billing.system.after.model.Meter;
import electricity.billing.system.after.model.MeterLocation;
import electricity.billing.system.after.model.MeterType;
import electricity.billing.system.after.model.BillType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MeterRepositoryTest {

    private ConnectionProvider connectionProvider;
    private Connection connection;
    private PreparedStatement statement;
    private ResultSet resultSet;

    private MeterRepository meterRepository;
    private Meter meter;

    @BeforeEach
    void setUp() throws SQLException {

        connectionProvider = mock(ConnectionProvider.class);
        connection = mock(Connection.class);
        statement = mock(PreparedStatement.class);
        resultSet = mock(ResultSet.class);

        when(connectionProvider.getConnection())
                .thenReturn(connection);

        when(connection.prepareStatement(anyString()))
                .thenReturn(statement);

        meterRepository =
                new MeterRepository(connectionProvider);

        meter = new Meter(
                "123456",
                MeterLocation.INSIDE,
                MeterType.SMART,
                "011",
                BillType.NORMAL
        );
    }

    @Test
    void shouldCreateMeter() throws SQLException {

        when(statement.executeUpdate()).thenReturn(1);

        int affectedRows =
                meterRepository.createMeter(meter);

        assertEquals(1, affectedRows);

        verify(statement).setString(1, "123456");
        verify(statement).setString(2, "Inside");
        verify(statement).setString(3, "Smart Meter");
        verify(statement).setString(4, "011");
        verify(statement).setString(5, "Normal");
        verify(statement).setInt(6, 30);

        verify(statement).executeUpdate();

        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void shouldReturnZeroWhenNoMeterIsInserted()
            throws SQLException {

        when(statement.executeUpdate()).thenReturn(0);

        int affectedRows =
                meterRepository.createMeter(meter);

        assertEquals(0, affectedRows);
    }

    @Test
    void shouldReturnMeterWhenMeterNumberExists()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);

        when(resultSet.getString("meter_number"))
                .thenReturn("123456");

        when(resultSet.getString("meter_location"))
                .thenReturn("Outside");

        when(resultSet.getString("meter_type"))
                .thenReturn("Electric Meter");

        when(resultSet.getString("phase_code"))
                .thenReturn("022");

        when(resultSet.getString("bill_type"))
                .thenReturn("Industrial");

        when(resultSet.getInt("Days"))
                .thenReturn(30);

        Meter result =
                meterRepository.findByMeterNumber("123456");

        assertNotNull(result);
        assertEquals("123456", result.getMeterNumber());
        assertEquals(MeterLocation.OUTSIDE,
                result.getMeterLocation());
        assertEquals(MeterType.ELECTRIC,
                result.getMeterType());
        assertEquals("022", result.getPhaseCode());
        assertEquals(BillType.INDUSTRIAL,
                result.getBillType());
        assertEquals(30, result.getBillingDays());

        verify(statement).setString(1, "123456");

        verify(resultSet).close();
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void shouldReturnNullWhenMeterDoesNotExist()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        Meter result =
                meterRepository.findByMeterNumber("999999");

        assertNull(result);
    }

    @Test
    void shouldRejectInvalidStoredMeterConfiguration()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);

        when(resultSet.getString("meter_number"))
                .thenReturn("123456");

        when(resultSet.getString("meter_location"))
                .thenReturn("Inside");

        when(resultSet.getString("meter_type"))
                .thenReturn("Invalid Meter");

        assertThrows(
                IllegalArgumentException.class,
                () -> meterRepository.findByMeterNumber("123456")
        );

        verify(resultSet).close();
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void shouldPropagateDatabaseException()
            throws SQLException {

        when(connectionProvider.getConnection())
                .thenThrow(new SQLException("Connection failed"));

        assertThrows(
                SQLException.class,
                () -> meterRepository.findByMeterNumber("123456")
        );
    }

    @Test
    void shouldCloseResourcesWhenInsertionFails()
            throws SQLException {

        when(statement.executeUpdate())
                .thenThrow(new SQLException("Insertion failed"));

        assertThrows(
                SQLException.class,
                () -> meterRepository.createMeter(meter)
        );

        verify(statement).close();
        verify(connection).close();
    }
}