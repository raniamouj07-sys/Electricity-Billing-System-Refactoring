package service.integration;


import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.repository.CustomerRepository;
import electricity.billing.system.after.repository.UserRepository;
import electricity.billing.system.after.repository.MeterRepository;
import repository.integration.TestConnectionProvider;
import electricity.billing.system.after.service.AuthenticationService;
import electricity.billing.system.after.service.CustomerService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
class AuthenticationServiceIntegrationTest {

    private static final String CUSTOMER_METER = "940001";
    private static final String ADMIN_ID = "940002";
    private static final String NEW_ADMIN_ID = "940003";

    private TestConnectionProvider connectionProvider;

    private UserRepository userRepository;
    private AuthenticationService authenticationService;
    private CustomerService customerService;

    @BeforeEach
    void setUp() throws SQLException {

        connectionProvider = new TestConnectionProvider();

        userRepository =
                new UserRepository(connectionProvider);

        CustomerRepository customerRepository =
                new CustomerRepository(connectionProvider);

        MeterRepository meterRepository =
                new MeterRepository(connectionProvider);

        authenticationService =
                new AuthenticationService(userRepository);

        customerService = new CustomerService(
                customerRepository,
                userRepository,
                meterRepository,
                connectionProvider
        );

        cleanTestData();
    }

    @AfterEach
    void tearDown() throws SQLException {
        cleanTestData();
    }

    private void cleanTestData() throws SQLException {

        try (Connection connection =
                     connectionProvider.getConnection()) {

            String accountQuery = """
                    DELETE FROM Signup
                    WHERE meter_no IN (?, ?, ?)
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(accountQuery)) {

                statement.setString(1, CUSTOMER_METER);
                statement.setString(2, ADMIN_ID);
                statement.setString(3, NEW_ADMIN_ID);

                statement.executeUpdate();
            }

            String customerQuery = """
                    DELETE FROM new_customer
                    WHERE meter_no = ?
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(customerQuery)) {

                statement.setString(1, CUSTOMER_METER);
                statement.executeUpdate();
            }
        }
    }

    private void createTestCustomer() throws SQLException {

        Customer customer = new Customer(
                CUSTOMER_METER,
                "Integration Customer",
                "Test Address",
                "Rabat",
                "Rabat",
                "integration@example.com",
                "0612345678"
        );

        customerService.createCustomer(customer);
    }

    @Test
    void shouldAuthenticateAdminAndCreateAnotherAdmin()
            throws SQLException {

        // Prepare an initial administrator
        assertEquals(1, userRepository.createAdmin(
                ADMIN_ID,
                "integration_admin",
                "Integration Administrator",
                "admin_password"
        ));

        User admin = authenticationService.login(
                "integration_admin",
                "admin_password",
                UserType.ADMIN
        );

        assertNotNull(admin);
        assertTrue(admin.isAdmin());

        boolean registered =
                authenticationService.registerAdmin(
                        admin,
                        NEW_ADMIN_ID,
                        "integration_new_admin",
                        "New Administrator",
                        "new_password"
                );

        assertTrue(registered);

        User newAdmin = authenticationService.login(
                "integration_new_admin",
                "new_password",
                UserType.ADMIN
        );

        assertNotNull(newAdmin);
        assertTrue(newAdmin.isAdmin());

        assertEquals(NEW_ADMIN_ID,
                newAdmin.getMeterNumber());
    }

    @Test
    void shouldCompleteCustomerRegistrationLifecycle()
            throws SQLException {

        createTestCustomer();

        String customerName =
                authenticationService.findCustomerName(
                        CUSTOMER_METER
                );

        assertEquals(
                "Integration Customer", customerName
        );

        boolean registered =
                authenticationService.registerCustomer(
                        CUSTOMER_METER,
                        "integration_customer",
                        "customer_password"
                );

        assertTrue(registered);

        User user = authenticationService.login(
                "integration_customer",
                "customer_password",
                UserType.CUSTOMER
        );

        assertNotNull(user);
        assertTrue(user.isCustomer());

        assertEquals(CUSTOMER_METER,
                user.getMeterNumber());

        assertEquals("Integration Customer",
                user.getName());

        User invalidLogin = authenticationService.login(
                "integration_customer",
                "wrong_password",
                UserType.CUSTOMER
        );

        assertNull(invalidLogin);
    }

    @Test
    void shouldPreventCustomerAccountOverwriting()
            throws SQLException {

        createTestCustomer();

        assertTrue(authenticationService.registerCustomer(
                CUSTOMER_METER,
                "integration_customer",
                "original_password"
        ));

        boolean secondRegistration =
                authenticationService.registerCustomer(
                        CUSTOMER_METER,
                        "overwritten_customer",
                        "new_password"
                );

        assertFalse(secondRegistration);

        User originalUser = authenticationService.login(
                "integration_customer",
                "original_password",
                UserType.CUSTOMER
        );

        assertNotNull(originalUser);

        User overwrittenUser = authenticationService.login(
                "overwritten_customer",
                "new_password",
                UserType.CUSTOMER
        );

        assertNull(overwrittenUser);
    }
}