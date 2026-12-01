package repository.integration;


import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
class UserRepositoryIntegrationTest {

    private static final String METER_NUMBER = "910001";
    private static final String USERNAME = "test_user";
    private static final String PASSWORD = "test_password";

    private TestConnectionProvider connectionProvider;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() throws SQLException {

        connectionProvider = new TestConnectionProvider();

        userRepository =
                new UserRepository(connectionProvider);

        cleanTestData();
    }

    @AfterEach
    void tearDown() throws SQLException {
        cleanTestData();
    }

    private void cleanTestData() throws SQLException {

        String query = """
                DELETE FROM Signup
                WHERE meter_no = ?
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
    void shouldCreateAndAuthenticateAdmin()
            throws SQLException {

        int affectedRows = userRepository.createAdmin(
                METER_NUMBER,
                USERNAME,
                "Test Administrator",
                PASSWORD
        );

        assertEquals(1, affectedRows);

        User user = userRepository.findByCredentials(
                USERNAME, PASSWORD, UserType.ADMIN
        );

        assertNotNull(user);
        assertEquals(METER_NUMBER, user.getMeterNumber());
        assertEquals(USERNAME, user.getUsername());
        assertEquals("Test Administrator", user.getName());
        assertTrue(user.isAdmin());
    }

    @Test
    void shouldRejectInvalidCredentials()
            throws SQLException {

        assertEquals(1, userRepository.createAdmin(
                METER_NUMBER,
                USERNAME,
                "Test Administrator",
                PASSWORD
        ));

        User user = userRepository.findByCredentials(
                USERNAME, "wrong_password", UserType.ADMIN
        );

        assertNull(user);

        User wrongRole = userRepository.findByCredentials(
                USERNAME, PASSWORD, UserType.CUSTOMER
        );

        assertNull(wrongRole);
    }

    @Test
    void shouldRegisterAndAuthenticateCustomer()
            throws SQLException {

        try (Connection connection =
                     connectionProvider.getConnection()) {

            int affectedRows =
                    userRepository.createCustomerAccount(
                            connection,
                            METER_NUMBER,
                            "Test Customer"
                    );

            assertEquals(1, affectedRows);
        }

        assertEquals(
                "Test Customer",
                userRepository.findNameByMeterNumber(METER_NUMBER)
        );

        int registeredRows = userRepository.registerCustomer(
                METER_NUMBER, USERNAME, PASSWORD
        );

        assertEquals(1, registeredRows);

        User user = userRepository.findByCredentials(
                USERNAME, PASSWORD, UserType.CUSTOMER
        );

        assertNotNull(user);
        assertTrue(user.isCustomer());
        assertEquals(METER_NUMBER, user.getMeterNumber());
    }

    @Test
    void shouldPreventCustomerAccountOverwriting()
            throws SQLException {

        try (Connection connection =
                     connectionProvider.getConnection()) {

            assertEquals(1,
                    userRepository.createCustomerAccount(
                            connection,
                            METER_NUMBER,
                            "Test Customer"
                    )
            );
        }

        assertEquals(
                1,
                userRepository.registerCustomer(
                        METER_NUMBER, USERNAME, PASSWORD
                )
        );

        int affectedRows = userRepository.registerCustomer(
                METER_NUMBER,
                "another_username",
                "another_password"
        );

        assertEquals(0, affectedRows);

        User originalUser = userRepository.findByCredentials(
                USERNAME, PASSWORD, UserType.CUSTOMER
        );

        assertNotNull(originalUser);

        User overwrittenUser = userRepository.findByCredentials(
                "another_username",
                "another_password",
                UserType.CUSTOMER
        );

        assertNull(overwrittenUser);
    }

    @Test
    void shouldRejectRegistrationForUnknownMeter()
            throws SQLException {

        int affectedRows = userRepository.registerCustomer(
                METER_NUMBER, USERNAME, PASSWORD
        );

        assertEquals(0, affectedRows);
    }
}