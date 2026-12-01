package repository;

import electricity.billing.system.after.repository.*;
import electricity.billing.system.after.Database.ConnectionProvider;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserRepositoryTest {

    private ConnectionProvider connectionProvider;
    private Connection connection;
    private PreparedStatement statement;
    private ResultSet resultSet;

    private UserRepository userRepository;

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

        userRepository = new UserRepository(connectionProvider);
    }

    @Test
    void shouldReturnUserWhenCredentialsAreValid()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(true);

        when(resultSet.getString("meter_no"))
                .thenReturn("123456");

        when(resultSet.getString("username"))
                .thenReturn("customer01");

        when(resultSet.getString("name"))
                .thenReturn("Customer");

        when(resultSet.getString("usertype"))
                .thenReturn("Customer");

        User user = userRepository.findByCredentials(
                "customer01", "password123", UserType.CUSTOMER
        );

        assertNotNull(user);
        assertEquals("123456", user.getMeterNumber());
        assertEquals("customer01", user.getUsername());
        assertEquals("Customer", user.getName());
        assertEquals(UserType.CUSTOMER, user.getUserType());

        verify(statement).setString(1, "customer01");
        verify(statement).setString(2, "password123");
        verify(statement).setString(3, "Customer");

        verify(statement).executeQuery();
    }

    @Test
    void shouldReturnNullWhenCredentialsAreInvalid()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(false);

        User user = userRepository.findByCredentials(
                "unknown", "wrongPassword", UserType.CUSTOMER
        );

        assertNull(user);
    }

    @Test
    void shouldPropagateDatabaseException()
            throws SQLException {

        when(connectionProvider.getConnection())
                .thenThrow(new SQLException("Connection failed"));

        assertThrows(
                SQLException.class,
                () -> userRepository.findByCredentials(
                        "customer01",
                        "password123",
                        UserType.CUSTOMER
                )
        );
    }

    @Test
    void shouldReturnNameWhenMeterExists()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(true);

        when(resultSet.getString("name"))
                .thenReturn("Customer");

        String name =
                userRepository.findNameByMeterNumber("123456");

        assertEquals("Customer", name);

        verify(statement).setString(1, "123456");
    }

    @Test
    void shouldReturnNullWhenMeterDoesNotExist()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(false);

        String name =
                userRepository.findNameByMeterNumber("999999");

        assertNull(name);
    }

    @Test
    void shouldCreateAdmin() throws SQLException {

        when(statement.executeUpdate()).thenReturn(1);

        int affectedRows = userRepository.createAdmin(
                "EMP01", "admin01", "Admin", "password123"
        );

        assertEquals(1, affectedRows);

        verify(statement).setString(1, "EMP01");
        verify(statement).setString(2, "admin01");
        verify(statement).setString(3, "Admin");
        verify(statement).setString(4, "password123");
        verify(statement).setString(5, "Admin");

        verify(statement).executeUpdate();
    }

    @Test
    void shouldRegisterCustomer() throws SQLException {

        when(statement.executeUpdate()).thenReturn(1);

        int affectedRows = userRepository.registerCustomer(
                "123456", "customer01", "password123"
        );

        assertEquals(1, affectedRows);

        verify(statement).setString(1, "customer01");
        verify(statement).setString(2, "password123");
        verify(statement).setString(3, "Customer");
        verify(statement).setString(4, "123456");

        verify(statement).executeUpdate();
    }

    @Test
    void shouldReturnZeroWhenNoAccountIsUpdated()
            throws SQLException {

        when(statement.executeUpdate()).thenReturn(0);

        int affectedRows = userRepository.registerCustomer(
                "999999", "customer01", "password123"
        );

        assertEquals(0, affectedRows);
    }

    @Test
    void shouldCreateCustomerAccountPlaceholder()
            throws SQLException {

        when(statement.executeUpdate()).thenReturn(1);

        int affectedRows = userRepository.createCustomerAccount(
                connection, "123456", "Customer"
        );

        assertEquals(1, affectedRows);

        verify(statement).setString(1, "123456");
        verify(statement).setString(2, "");
        verify(statement).setString(3, "Customer");
        verify(statement).setString(4, "");
        verify(statement).setString(5, "");

        verify(statement).executeUpdate();
    }

    @Test
    void shouldCloseOwnedResources() throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(false);

        userRepository.findByCredentials(
                "unknown", "password", UserType.CUSTOMER
        );

        verify(resultSet).close();
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void shouldNotCloseExternallyProvidedConnection()
            throws SQLException {

        when(statement.executeUpdate()).thenReturn(1);

        userRepository.createCustomerAccount(
                connection, "123456", "Customer"
        );

        verify(statement).close();

        verify(connection, never()).close();
        verify(connection, never()).commit();
        verify(connection, never()).rollback();

        verify(connectionProvider, never()).getConnection();
    }
}