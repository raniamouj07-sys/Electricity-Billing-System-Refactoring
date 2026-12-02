package repository.integration;
import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.repository.CustomerRepository;
import electricity.billing.system.after.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
class CustomerRepositoryIntegrationTest {

    private static final String METER_NUMBER = "920001";

    private TestConnectionProvider connectionProvider;
    private CustomerRepository customerRepository;
    private UserRepository userRepository;

    private Customer customer;

    @BeforeEach
    void setUp() throws SQLException {

        connectionProvider = new TestConnectionProvider();

        customerRepository =
                new CustomerRepository(connectionProvider);

        userRepository =
                new UserRepository(connectionProvider);

        cleanTestData();

        customer = new Customer(
                METER_NUMBER,
                "Test Customer",
                "Old Address",
                "Rabat",
                "Rabat",
                "test@example.com",
                "0612345678"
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
    void shouldCreateAndRetrieveCustomer()
            throws SQLException {

        try (Connection connection =
                     connectionProvider.getConnection()) {

            int affectedRows =
                    customerRepository.createCustomer(
                            connection, customer
                    );

            assertEquals(1, affectedRows);
        }

        Customer result =
                customerRepository.findByMeterNumber(METER_NUMBER);

        assertNotNull(result);

        assertEquals(customer.getMeterNumber(),
                result.getMeterNumber());

        assertEquals(customer.getName(), result.getName());
        assertEquals(customer.getAddress(), result.getAddress());
        assertEquals(customer.getCity(), result.getCity());
        assertEquals(customer.getState(), result.getState());
        assertEquals(customer.getEmail(), result.getEmail());
        assertEquals(customer.getPhoneNumber(),
                result.getPhoneNumber());
    }

    @Test
    void shouldRetrieveAndSearchCustomers()
            throws SQLException {

        try (Connection connection =
                     connectionProvider.getConnection()) {

            assertEquals(1,
                    customerRepository.createCustomer(
                            connection, customer
                    )
            );
        }

        List<Customer> customers = customerRepository.findAll();

        boolean found = false;

        for (Customer result : customers) {

            if (METER_NUMBER.equals(result.getMeterNumber())) {
                found = true;
                break;
            }
        }

        assertTrue(found);

        List<Customer> matchingCustomers =
                customerRepository.searchCustomers(
                        METER_NUMBER, "Test Customer"
                );

        assertEquals(1, matchingCustomers.size());

        assertEquals(
                METER_NUMBER,
                matchingCustomers.get(0).getMeterNumber()
        );

        List<Customer> wrongName =
                customerRepository.searchCustomers(
                        METER_NUMBER, "Wrong Name"
                );

        assertTrue(wrongName.isEmpty());
    }

    @Test
    void shouldPersistUpdatedContactInformation()
            throws SQLException {

        try (Connection connection =
                     connectionProvider.getConnection()) {

            assertEquals(1,
                    customerRepository.createCustomer(
                            connection, customer
                    )
            );
        }

        Customer updatedCustomer =
                customer.withUpdatedContactInformation(
                        "New Address",
                        "Casablanca",
                        "Casablanca",
                        "updated@example.com",
                        "0698765432"
                );

        int affectedRows =
                customerRepository.updateCustomer(updatedCustomer);

        assertEquals(1, affectedRows);

        Customer result =
                customerRepository.findByMeterNumber(METER_NUMBER);

        assertNotNull(result);

        // Verify that identity is preserved
        assertEquals(METER_NUMBER, result.getMeterNumber());
        assertEquals("Test Customer", result.getName());

        // Verify that contact information was updated
        assertEquals("New Address", result.getAddress());
        assertEquals("Casablanca", result.getCity());
        assertEquals("Casablanca", result.getState());
        assertEquals("updated@example.com", result.getEmail());
        assertEquals("0698765432", result.getPhoneNumber());
    }

    @Test
    void shouldRollbackCustomerAndAccountCreation()
            throws SQLException {

        try (Connection connection =
                     connectionProvider.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int customerRows =
                        customerRepository.createCustomer(
                                connection, customer
                        );

                int accountRows =
                        userRepository.createCustomerAccount(
                                connection,
                                METER_NUMBER,
                                customer.getName()
                        );

                assertEquals(1, customerRows);
                assertEquals(1, accountRows);

            } finally {

                connection.rollback();
            }
        }

        assertNull(
                customerRepository.findByMeterNumber(METER_NUMBER)
        );

        assertNull(
                userRepository.findNameByMeterNumber(METER_NUMBER)
        );
    }
}