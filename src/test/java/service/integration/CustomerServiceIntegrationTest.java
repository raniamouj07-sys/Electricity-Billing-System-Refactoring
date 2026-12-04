package service.integration;
import electricity.billing.system.model.*;
import electricity.billing.system.repository.CustomerRepository;
import electricity.billing.system.repository.MeterRepository;
import electricity.billing.system.repository.UserRepository;
import repository.integration.TestConnectionProvider;
import electricity.billing.system.service.CustomerService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("integration")
class CustomerServiceIntegrationTest {

    private static final String METER_NUMBER = "950001";

    private TestConnectionProvider connectionProvider;

    private CustomerRepository customerRepository;
    private UserRepository userRepository;
    private MeterRepository meterRepository;

    private CustomerService customerService;

    private Customer customer;
    private Meter meter;

    @BeforeEach
    void setUp() throws SQLException {

        connectionProvider = new TestConnectionProvider();

        customerRepository =
                new CustomerRepository(connectionProvider);

        userRepository =
                new UserRepository(connectionProvider);

        meterRepository =
                new MeterRepository(connectionProvider);

        customerService = new CustomerService(
                customerRepository,
                userRepository,
                meterRepository,
                connectionProvider
        );

        cleanTestData();

        customer = new Customer(
                METER_NUMBER,
                "Integration Customer",
                "Old Address",
                "Rabat",
                "Rabat",
                "integration@example.com",
                "0612345678"
        );

        meter = new Meter(
                METER_NUMBER,
                MeterLocation.INSIDE,
                MeterType.SMART,
                "011",
                BillType.NORMAL
        );
    }

    @AfterEach
    void tearDown() throws SQLException {
        cleanTestData();
    }

    private void cleanTestData() throws SQLException {

        try (Connection connection =
                     connectionProvider.getConnection()) {

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 "DELETE FROM meter_info WHERE meter_number = ?"
                         )) {

                statement.setString(1, METER_NUMBER);
                statement.executeUpdate();
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 "DELETE FROM Signup WHERE meter_no = ?"
                         )) {

                statement.setString(1, METER_NUMBER);
                statement.executeUpdate();
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 "DELETE FROM new_customer WHERE meter_no = ?"
                         )) {

                statement.setString(1, METER_NUMBER);
                statement.executeUpdate();
            }
        }
    }

    @Test
    void shouldCreateCustomerAndAccountAtomically()
            throws SQLException {

        customerService.createCustomer(customer);

        Customer result =
                customerService.findByMeterNumber(METER_NUMBER);

        assertNotNull(result);

        assertEquals(customer.getName(),
                result.getName());

        assertEquals(customer.getEmail(),
                result.getEmail());

        String accountName =
                userRepository.findNameByMeterNumber(METER_NUMBER);

        assertEquals(customer.getName(), accountName);
    }

    @Test
    void shouldAutomaticallyRollbackWhenAccountCreationFails()
            throws SQLException {

        UserRepository failingUserRepository =
                spy(userRepository);

        doThrow(new SQLException("Simulated account insertion failure"))
                .when(failingUserRepository)
                .createCustomerAccount(
                        any(Connection.class),
                        eq(METER_NUMBER),
                        eq(customer.getName())
                );

        CustomerService failingService =
                new CustomerService(
                        customerRepository,
                        failingUserRepository,
                        meterRepository,
                        connectionProvider
                );

        SQLException exception = assertThrows(
                SQLException.class,
                () -> failingService.createCustomer(customer)
        );

        assertEquals(
                "Simulated account insertion failure",
                exception.getMessage()
        );

        verify(failingUserRepository)
                .createCustomerAccount(
                        any(Connection.class),
                        eq(METER_NUMBER),
                        eq(customer.getName())
                );

        // The first insertion must have been rolled back
        assertNull(
                customerRepository.findByMeterNumber(METER_NUMBER)
        );

        // No account should have been persisted
        assertNull(
                userRepository.findNameByMeterNumber(METER_NUMBER)
        );
    }

    @Test
    void shouldCreateCustomerAndRegisterMeter()
            throws SQLException {

        customerService.createCustomer(customer);

        boolean registered =
                customerService.registerMeter(meter);

        assertTrue(registered);

        Customer result =
                customerService.findByMeterNumber(METER_NUMBER);

        Meter registeredMeter =
                customerService.findMeter(METER_NUMBER);

        assertNotNull(result);
        assertNotNull(registeredMeter);

        assertEquals(
                result.getMeterNumber(),
                registeredMeter.getMeterNumber()
        );

        assertEquals(MeterType.SMART,
                registeredMeter.getMeterType());

        assertEquals(BillType.NORMAL,
                registeredMeter.getBillType());

        assertEquals("011",
                registeredMeter.getPhaseCode());

        assertEquals(30,
                registeredMeter.getBillingDays());
    }

    @Test
    void shouldPersistUpdatedCustomerInformation()
            throws SQLException {

        customerService.createCustomer(customer);

        Customer updatedCustomer =
                customer.withUpdatedContactInformation(
                        "New Address",
                        "Casablanca",
                        "Casablanca",
                        "updated@example.com",
                        "0698765432"
                );

        assertTrue(
                customerService.updateCustomer(updatedCustomer)
        );

        Customer result =
                customerService.findByMeterNumber(METER_NUMBER);

        assertNotNull(result);

        // Identity remains unchanged
        assertEquals(METER_NUMBER,
                result.getMeterNumber());

        assertEquals(customer.getName(),
                result.getName());

        // Updated information is persisted
        assertEquals("New Address", result.getAddress());
        assertEquals("Casablanca", result.getCity());
        assertEquals("Casablanca", result.getState());
        assertEquals("updated@example.com", result.getEmail());
        assertEquals("0698765432", result.getPhoneNumber());
    }

    @Test
    void shouldPreventDuplicateMeterRegistration()
            throws SQLException {

        customerService.createCustomer(customer);

        assertTrue(customerService.registerMeter(meter));

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerMeter(meter)
        );

        // Verify the existing configuration remains unchanged
        Meter result = customerService.findMeter(METER_NUMBER);

        assertNotNull(result);

        assertEquals(BillType.NORMAL,
                result.getBillType());

        // Verify that only one meter record exists
        String query = """
                SELECT COUNT(*) FROM meter_info
                WHERE meter_number = ?
                """;

        try (
                Connection connection =
                        connectionProvider.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(query)
        ) {

            statement.setString(1, METER_NUMBER);

            try (java.sql.ResultSet resultSet =
                         statement.executeQuery()) {

                assertTrue(resultSet.next());
                assertEquals(1, resultSet.getInt(1));
            }
        }
    }
}