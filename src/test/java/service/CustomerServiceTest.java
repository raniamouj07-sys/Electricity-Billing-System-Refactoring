package service;
import electricity.billing.system.Database.ConnectionProvider;
import electricity.billing.system.model.*;
import electricity.billing.system.repository.CustomerRepository;
import electricity.billing.system.repository.MeterRepository;
import electricity.billing.system.repository.UserRepository;
import electricity.billing.system.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerServiceTest {//We are testing the rollback and commits to ensure the permanent correct state of the database even on failure.

    private CustomerRepository customerRepository;
    private UserRepository userRepository;
    private MeterRepository meterRepository;

    private ConnectionProvider connectionProvider;
    private Connection connection;

    private CustomerService customerService;

    private Customer customer;
    private Meter meter;

    @BeforeEach
    void setUp() throws SQLException {

        customerRepository =
                mock(CustomerRepository.class);

        userRepository =
                mock(UserRepository.class);

        meterRepository =
                mock(MeterRepository.class);

        connectionProvider =
                mock(ConnectionProvider.class);

        connection = mock(Connection.class);

        when(connectionProvider.getConnection())
                .thenReturn(connection);

        customerService = new CustomerService(
                customerRepository,
                userRepository,
                meterRepository,
                connectionProvider
        );

        customer = new Customer(
                "123456",
                "Test Customer",
                "Address",
                "Rabat",
                "Rabat",
                "customer@example.com",
                "0612345678"
        );

        meter = new Meter(
                "123456",
                MeterLocation.INSIDE,
                MeterType.SMART,
                "011",
                BillType.NORMAL
        );
    }


    @Test
    void shouldGenerateAvailableMeterNumber()
            throws SQLException {

        String meterNumber =
                customerService.generateAvailableMeterNumber();

        assertNotNull(meterNumber);
        assertTrue(meterNumber.matches("[0-9]{6}"));

        verify(customerRepository)
                .findByMeterNumber(meterNumber);

        verify(userRepository)
                .findNameByMeterNumber(meterNumber);

        verify(meterRepository)
                .findByMeterNumber(meterNumber);
    }

    @Test
    void shouldRetryWhenMeterNumberAlreadyExists()
            throws SQLException {

        when(customerRepository.findByMeterNumber(anyString()))
                .thenReturn(customer, null);

        String meterNumber =
                customerService.generateAvailableMeterNumber();

        assertNotNull(meterNumber);

        verify(customerRepository, times(2))
                .findByMeterNumber(anyString());

        verify(userRepository)
                .findNameByMeterNumber(meterNumber);

        verify(meterRepository)
                .findByMeterNumber(meterNumber);
    }

    @Test
    void shouldCreateCustomerAndAccountInSameTransaction()
            throws SQLException {

        when(customerRepository.createCustomer(
                connection, customer
        )).thenReturn(1);

        when(userRepository.createCustomerAccount(
                connection,
                "123456",
                "Test Customer"
        )).thenReturn(1);

        customerService.createCustomer(customer);

        verify(connection).setAutoCommit(false);

        verify(customerRepository).createCustomer(
                connection, customer
        );

        verify(userRepository).createCustomerAccount(
                connection,
                "123456",
                "Test Customer"
        );

        verify(connection).commit();
        verify(connection, never()).rollback();
        verify(connection).close();
    }

    @Test
    void shouldRejectExistingCustomer()
            throws SQLException {

        when(customerRepository.findByMeterNumber("123456"))
                .thenReturn(customer);

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(customer)
        );

        verify(customerRepository, never())
                .createCustomer(any(Connection.class),
                        any(Customer.class));

        verifyNoInteractions(userRepository, meterRepository);

        verify(connectionProvider, never()).getConnection();
    }

    @Test
    void shouldRejectExistingAccount()
            throws SQLException {

        when(userRepository.findNameByMeterNumber("123456"))
                .thenReturn("Existing Customer");

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(customer)
        );

        verify(connectionProvider, never()).getConnection();

        verify(customerRepository, never())
                .createCustomer(any(Connection.class),
                        any(Customer.class));
    }

    @Test
    void shouldRejectAlreadyRegisteredMeter()
            throws SQLException {

        when(meterRepository.findByMeterNumber("123456"))
                .thenReturn(meter);

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(customer)
        );

        verify(connectionProvider, never()).getConnection();
    }

    @Test
    void shouldRollbackWhenCustomerInsertionFails()
            throws SQLException {

        when(customerRepository.createCustomer(
                connection, customer
        )).thenThrow(new SQLException("Insertion failed"));

        assertThrows(
                SQLException.class,
                () -> customerService.createCustomer(customer)
        );

        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection).close();

        verify(userRepository, never())
                .createCustomerAccount(
                        any(Connection.class),
                        anyString(),
                        anyString()
                );
    }

    @Test
    void shouldRollbackWhenAccountCreationFails()
            throws SQLException {

        when(customerRepository.createCustomer(
                connection, customer
        )).thenReturn(1);

        when(userRepository.createCustomerAccount(
                connection,
                "123456",
                "Test Customer"
        )).thenThrow(new SQLException("Account creation failed"));

        assertThrows(
                SQLException.class,
                () -> customerService.createCustomer(customer)
        );

        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection).close();
    }

    @Test
    void shouldRollbackWhenAccountInsertionReturnsZero()
            throws SQLException {

        when(customerRepository.createCustomer(
                connection, customer
        )).thenReturn(1);

        when(userRepository.createCustomerAccount(
                connection,
                "123456",
                "Test Customer"
        )).thenReturn(0);

        assertThrows(
                SQLException.class,
                () -> customerService.createCustomer(customer)
        );

        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection).close();
    }

    @Test
    void shouldReturnCustomerByMeterNumber()
            throws SQLException {

        when(customerRepository.findByMeterNumber("123456"))
                .thenReturn(customer);

        Customer result =
                customerService.findByMeterNumber(" 123456 ");

        assertSame(customer, result);

        verify(customerRepository)
                .findByMeterNumber("123456");
    }

    @Test
    void shouldReturnNullWhenCustomerDoesNotExist()
            throws SQLException {

        when(customerRepository.findByMeterNumber("999999"))
                .thenReturn(null);

        assertNull(
                customerService.findByMeterNumber("999999")
        );
    }

    @Test
    void shouldRetrieveAllCustomers()
            throws SQLException {

        List<Customer> customers = new ArrayList<>();
        customers.add(customer);

        when(customerRepository.findAll())
                .thenReturn(customers);

        List<Customer> result =
                customerService.findAllCustomers();

        assertSame(customers, result);
        assertEquals(1, result.size());

        verify(customerRepository, times(1)).findAll();// tests the optimization we have done earlier ( 1 call pas 3 calls to the database to retrieve same data)
    }

    @Test
    void shouldSearchCustomers()
            throws SQLException {

        List<Customer> customers = new ArrayList<>();
        customers.add(customer);

        when(customerRepository.searchCustomers(
                "123456", "Test Customer"
        )).thenReturn(customers);

        List<Customer> result =
                customerService.searchCustomers(
                        " 123456 ", " Test Customer "
                );

        assertEquals(1, result.size());
        assertSame(customer, result.get(0));

        verify(customerRepository).searchCustomers(
                "123456", "Test Customer"
        );
    }


    @Test
    void shouldUpdateCustomerSuccessfully()
            throws SQLException {

        Customer updatedCustomer =
                customer.withUpdatedContactInformation(
                        "New Address",
                        "Casablanca",
                        "Casablanca",
                        "updated@example.com",
                        "0698765432"
                );

        when(customerRepository.updateCustomer(updatedCustomer))
                .thenReturn(1);

        assertTrue(
                customerService.updateCustomer(updatedCustomer)
        );

        verify(customerRepository)
                .updateCustomer(updatedCustomer);
    }

    @Test
    void shouldReturnFalseWhenNoCustomerIsUpdated()
            throws SQLException {

        when(customerRepository.updateCustomer(customer))
                .thenReturn(0);

        assertFalse(
                customerService.updateCustomer(customer)
        );
    }

    @Test
    void shouldRejectUnexpectedMultipleCustomerUpdates()
            throws SQLException {

        when(customerRepository.updateCustomer(customer))
                .thenReturn(2);

        assertThrows(
                SQLException.class,
                () -> customerService.updateCustomer(customer)
        );
    }

    @Test
    void shouldRegisterMeterForExistingCustomer()
            throws SQLException {

        when(customerRepository.findByMeterNumber("123456"))
                .thenReturn(customer);

        when(meterRepository.findByMeterNumber("123456"))
                .thenReturn(null);

        when(meterRepository.createMeter(meter))
                .thenReturn(1);

        assertTrue(customerService.registerMeter(meter));

        verify(meterRepository).createMeter(meter);
    }

    @Test
    void shouldRejectMeterWithoutExistingCustomer()
            throws SQLException {

        when(customerRepository.findByMeterNumber("123456"))
                .thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerMeter(meter)
        );

        verifyNoInteractions(meterRepository);
    }

    @Test
    void shouldRejectDuplicateMeterRegistration()
            throws SQLException {

        when(customerRepository.findByMeterNumber("123456"))
                .thenReturn(customer);

        when(meterRepository.findByMeterNumber("123456"))
                .thenReturn(meter);

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerMeter(meter)
        );

        verify(meterRepository, never())
                .createMeter(any(Meter.class));
    }

    @Test
    void shouldReturnFalseWhenMeterInsertionFails()
            throws SQLException {

        when(customerRepository.findByMeterNumber("123456"))
                .thenReturn(customer);

        when(meterRepository.createMeter(meter))
                .thenReturn(0);

        assertFalse(customerService.registerMeter(meter));
    }

    @Test
    void shouldRetrieveExistingMeter()
            throws SQLException {

        when(meterRepository.findByMeterNumber("123456"))
                .thenReturn(meter);

        Meter result =
                customerService.findMeter("123456");

        assertSame(meter, result);
    }

    @Test
    void shouldReturnNullWhenMeterDoesNotExist()
            throws SQLException {

        when(meterRepository.findByMeterNumber("999999"))
                .thenReturn(null);

        assertNull(customerService.findMeter("999999"));
    }

    @Test
    void shouldRejectNullCustomer() {

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(null)
        );

        verifyNoInteractions(
                customerRepository,
                userRepository,
                meterRepository,
                connectionProvider
        );
    }

    @Test
    void shouldRejectEmptyCustomerName() {

        Customer invalidCustomer = new Customer(
                "123456",
                "",
                "Address",
                "Rabat",
                "Rabat",
                "customer@example.com",
                "0612345678"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(invalidCustomer)
        );

        verifyNoInteractions(
                customerRepository,
                userRepository,
                meterRepository,
                connectionProvider
        );
    }

    @Test
    void shouldRejectInvalidEmailAddress() {

        Customer invalidCustomer =
                customer.withUpdatedContactInformation(
                        "Address",
                        "Rabat",
                        "Rabat",
                        "invalid-email",
                        "0612345678"
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateCustomer(invalidCustomer)
        );

        verifyNoInteractions(customerRepository);
    }

    @Test
    void shouldRejectInvalidPhoneNumber() {

        Customer invalidCustomer =
                customer.withUpdatedContactInformation(
                        "Address",
                        "Rabat",
                        "Rabat",
                        "customer@example.com",
                        "abc123"
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateCustomer(invalidCustomer)
        );

        verifyNoInteractions(customerRepository);
    }

    @Test
    void shouldPropagateDatabaseException()
            throws SQLException {

        when(customerRepository.findAll())
                .thenThrow(new SQLException("Database unavailable"));

        assertThrows(
                SQLException.class,
                () -> customerService.findAllCustomers()
        );
    }
}
