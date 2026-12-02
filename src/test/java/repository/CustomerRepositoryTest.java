package repository;

import electricity.billing.system.after.repository.*;
import electricity.billing.system.after.Database.ConnectionProvider;
import electricity.billing.system.after.model.Customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerRepositoryTest {

    private ConnectionProvider connectionProvider;
    private Connection connection;
    private PreparedStatement statement;
    private ResultSet resultSet;

    private CustomerRepository customerRepository;
    private Customer customer;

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

        customerRepository =
                new CustomerRepository(connectionProvider);

        customer = new Customer(
                "123456",
                "Customer",
                "Address",
                "Rabat",
                "Rabat-Sale-Kenitra",
                "customer@example.com",
                "0612345678"
        );
    }

    @Test
    void shouldCreateCustomer() throws SQLException {

        when(statement.executeUpdate()).thenReturn(1);

        int affectedRows =
                customerRepository.createCustomer(
                        connection, customer
                );

        assertEquals(1, affectedRows);

        verify(statement).setString(1, "123456");
        verify(statement).setString(2, "Customer");
        verify(statement).setString(3, "Address");
        verify(statement).setString(4, "Rabat");
        verify(statement).setString(5, "Rabat-Sale-Kenitra");
        verify(statement).setString(6, "customer@example.com");
        verify(statement).setString(7, "0612345678");

        verify(statement).executeUpdate();
    }

    @Test
    void shouldPreserveExternalTransactionConnection()
            throws SQLException {

        when(statement.executeUpdate()).thenReturn(1);

        customerRepository.createCustomer(connection, customer);

        verify(statement).close();

        verify(connection, never()).close();
        verify(connection, never()).commit();
        verify(connection, never()).rollback();

        verify(connectionProvider, never()).getConnection();
    }

    @Test
    void shouldReturnCustomerWhenMeterExists()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);

        when(resultSet.getString("meter_no"))
                .thenReturn("123456");

        when(resultSet.getString("name"))
                .thenReturn("Customer");

        when(resultSet.getString("address"))
                .thenReturn("Address");

        when(resultSet.getString("city"))
                .thenReturn("Rabat");

        when(resultSet.getString("state"))
                .thenReturn("Rabat-Sale-Kenitra");

        when(resultSet.getString("email"))
                .thenReturn("customer@example.com");

        when(resultSet.getString("phone_no"))
                .thenReturn("0612345678");

        Customer result =
                customerRepository.findByMeterNumber("123456");

        assertNotNull(result);
        assertEquals("123456", result.getMeterNumber());
        assertEquals("Customer", result.getName());
        assertEquals("Address", result.getAddress());
        assertEquals("Rabat", result.getCity());
        assertEquals("Rabat-Sale-Kenitra", result.getState());
        assertEquals("customer@example.com", result.getEmail());
        assertEquals("0612345678", result.getPhoneNumber());

        verify(statement).setString(1, "123456");

        verify(resultSet).close();
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void shouldReturnNullWhenCustomerDoesNotExist()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        Customer result =
                customerRepository.findByMeterNumber("999999");

        assertNull(result);
    }

    @Test
    void shouldReturnAllCustomers() throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next())
                .thenReturn(true, true, false);

        when(resultSet.getString("meter_no"))
                .thenReturn("123456", "654321");

        when(resultSet.getString("name"))
                .thenReturn("Customer One", "Customer Two");

        when(resultSet.getString("city"))
                .thenReturn("Rabat", "Casablanca");

        List<Customer> customers =
                customerRepository.findAll();

        assertEquals(2, customers.size());

        assertEquals("123456",
                customers.get(0).getMeterNumber());

        assertEquals("Customer One",
                customers.get(0).getName());

        assertEquals("654321",
                customers.get(1).getMeterNumber());

        assertEquals("Customer Two",
                customers.get(1).getName());

        assertEquals("Casablanca",
                customers.get(1).getCity());

        verify(statement, times(1)).executeQuery();
    }

    @Test
    void shouldReturnEmptyListWhenNoCustomersExist()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        List<Customer> customers =
                customerRepository.findAll();

        assertNotNull(customers);
        assertTrue(customers.isEmpty());
    }

    @Test
    void shouldSearchCustomersByMeterNumberAndName()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next())
                .thenReturn(true, false);

        when(resultSet.getString("meter_no"))
                .thenReturn("123456");

        when(resultSet.getString("name"))
                .thenReturn("Customer");

        List<Customer> customers =
                customerRepository.searchCustomers(
                        "123456", "Customer"
                );

        assertEquals(1, customers.size());

        assertEquals("123456",
                customers.get(0).getMeterNumber());

        assertEquals("Customer",
                customers.get(0).getName());

        verify(statement).setString(1, "123456");
        verify(statement).setString(2, "Customer");
    }

    @Test
    void shouldReturnEmptyListWhenSearchFindsNoCustomers()
            throws SQLException {

        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        List<Customer> customers =
                customerRepository.searchCustomers(
                        "999999", "Unknown"
                );

        assertNotNull(customers);
        assertTrue(customers.isEmpty());
    }

    @Test
    void shouldUpdateCustomerContactInformation()
            throws SQLException {

        when(statement.executeUpdate()).thenReturn(1);

        Customer updatedCustomer =
                customer.withUpdatedContactInformation(
                        "New Address",
                        "Casablanca",
                        "Casablanca-Settat",
                        "new@example.com",
                        "0698765432"
                );

        int affectedRows =
                customerRepository.updateCustomer(updatedCustomer);

        assertEquals(1, affectedRows);

        verify(statement).setString(1, "New Address");
        verify(statement).setString(2, "Casablanca");
        verify(statement).setString(3, "Casablanca-Settat");
        verify(statement).setString(4, "new@example.com");
        verify(statement).setString(5, "0698765432");
        verify(statement).setString(6, "123456");

        verify(statement).executeUpdate();
    }

    @Test
    void shouldReturnZeroWhenNoCustomerIsUpdated()
            throws SQLException {

        when(statement.executeUpdate()).thenReturn(0);

        int affectedRows =
                customerRepository.updateCustomer(customer);

        assertEquals(0, affectedRows);
    }

    @Test
    void shouldPropagateDatabaseException()
            throws SQLException {

        when(connectionProvider.getConnection())
                .thenThrow(new SQLException("Connection failed"));

        assertThrows(
                SQLException.class,
                () -> customerRepository.findAll()
        );
    }

    @Test
    void shouldCloseResourcesWhenQueryFails()
            throws SQLException {

        when(statement.executeQuery())
                .thenThrow(new SQLException("Query failed"));

        assertThrows(
                SQLException.class,
                () -> customerRepository.findAll()
        );

        verify(statement).close();
        verify(connection).close();
    }
}