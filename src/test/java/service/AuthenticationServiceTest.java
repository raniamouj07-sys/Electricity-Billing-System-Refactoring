package service;

import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.repository.UserRepository;
import electricity.billing.system.after.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationServiceTest {

    private UserRepository userRepository;
    private AuthenticationService authenticationService;

    private User customer;
    private User admin;

    @BeforeEach
    void setUp() {

        userRepository = mock(UserRepository.class);

        authenticationService = new AuthenticationService(userRepository);// notre layered architecture simplifies testing.

        customer = new User(
                "123456",
                "customer01",
                "Test Customer",
                UserType.CUSTOMER
        );

        admin = new User(
                "EMP01",
                "admin01",
                "Test Administrator",
                UserType.ADMIN
        );
    }

    // ==================== LOGIN ====================

    @Test
    void shouldLoginWithValidCredentials()
            throws SQLException {

        when(userRepository.findByCredentials(
                "customer01",
                "password123",
                UserType.CUSTOMER
        )).thenReturn(customer);

        User result = authenticationService.login(
                "customer01",
                "password123",
                UserType.CUSTOMER
        );

        assertSame(customer, result);

        verify(userRepository).findByCredentials(
                "customer01",
                "password123",
                UserType.CUSTOMER
        );
    }

    @Test
    void shouldReturnNullForInvalidCredentials()
            throws SQLException {

        when(userRepository.findByCredentials(
                "customer01",
                "wrongPassword",
                UserType.CUSTOMER
        )).thenReturn(null);

        User result = authenticationService.login(
                "customer01",
                "wrongPassword",
                UserType.CUSTOMER
        );

        assertNull(result);
    }

    @Test
    void shouldRejectInvalidUsername() {

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(
                        null,
                        "password123",
                        UserType.CUSTOMER
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(
                        "",
                        "password123",
                        UserType.CUSTOMER
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(
                        "   ",
                        "password123",
                        UserType.CUSTOMER
                )
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldRejectInvalidPassword() {

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(
                        "customer01",
                        null,
                        UserType.CUSTOMER
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(
                        "customer01",
                        "",
                        UserType.CUSTOMER
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(
                        "customer01",
                        "   ",
                        UserType.CUSTOMER
                )
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldRejectNullUserType() {

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(
                        "customer01",
                        "password123",
                        null
                )
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldTrimUsernameWithoutChangingPassword()
            throws SQLException {

        when(userRepository.findByCredentials(
                "customer01",
                " password123 ",
                UserType.CUSTOMER
        )).thenReturn(customer);

        User result = authenticationService.login(
                "  customer01  ",
                " password123 ",
                UserType.CUSTOMER
        );

        assertSame(customer, result);

        verify(userRepository).findByCredentials(
                "customer01",
                " password123 ",
                UserType.CUSTOMER
        );
    }

    // ============== CUSTOMER NAME RETRIEVAL ==============

    @Test
    void shouldReturnCustomerName()
            throws SQLException {

        when(userRepository.findNameByMeterNumber("123456"))
                .thenReturn("Test Customer");

        String result =
                authenticationService.findCustomerName(" 123456 ");

        assertEquals("Test Customer", result);

        verify(userRepository)
                .findNameByMeterNumber("123456");
    }

    @Test
    void shouldReturnNullForUnknownMeter()
            throws SQLException {

        when(userRepository.findNameByMeterNumber("999999"))
                .thenReturn(null);

        String result =
                authenticationService.findCustomerName("999999");

        assertNull(result);
    }

    @Test
    void shouldRejectEmptyMeterNumber() {

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.findCustomerName("")
        );

        verifyNoInteractions(userRepository);
    }

    // ============== CUSTOMER REGISTRATION ==============

    @Test
    void shouldRegisterCustomerSuccessfully()
            throws SQLException {

        when(userRepository.registerCustomer(
                "123456",
                "customer01",
                "password123"
        )).thenReturn(1);

        boolean result =
                authenticationService.registerCustomer(
                        "123456",
                        "customer01",
                        "password123"
                );

        assertTrue(result);

        verify(userRepository).registerCustomer(
                "123456",
                "customer01",
                "password123"
        );
    }

    @Test
    void shouldReturnFalseWhenRegistrationFails()
            throws SQLException {

        when(userRepository.registerCustomer(
                "999999",
                "customer01",
                "password123"
        )).thenReturn(0);

        boolean result =
                authenticationService.registerCustomer(
                        "999999",
                        "customer01",
                        "password123"
                );

        assertFalse(result);
    }

    @Test
    void shouldRejectInvalidCustomerRegistration() {

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.registerCustomer(
                        "",
                        "customer01",
                        "password123"
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.registerCustomer(
                        "123456",
                        "",
                        "password123"
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.registerCustomer(
                        "123456",
                        "customer01",
                        ""
                )
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldRejectUnexpectedMultipleAccountUpdates()
            throws SQLException {

        when(userRepository.registerCustomer(
                "123456",
                "customer01",
                "password123"
        )).thenReturn(2);

        assertThrows(
                SQLException.class,
                () -> authenticationService.registerCustomer(
                        "123456",
                        "customer01",
                        "password123"
                )
        );
    }

    // ============== ADMIN REGISTRATION ==============

    @Test
    void shouldAllowAdminToCreateAnotherAdmin()
            throws SQLException {

        when(userRepository.createAdmin(
                "EMP02",
                "admin02",
                "New Administrator",
                "password123"
        )).thenReturn(1);

        boolean result =
                authenticationService.registerAdmin(
                        admin,
                        "EMP02",
                        "admin02",
                        "New Administrator",
                        "password123"
                );

        assertTrue(result);

        verify(userRepository).createAdmin(
                "EMP02",
                "admin02",
                "New Administrator",
                "password123"
        );
    }

    @Test
    void shouldReturnFalseWhenAdminCreationFails()
            throws SQLException {

        when(userRepository.createAdmin(
                "EMP02",
                "admin02",
                "New Administrator",
                "password123"
        )).thenReturn(0);

        assertFalse(authenticationService.registerAdmin(
                admin,
                "EMP02",
                "admin02",
                "New Administrator",
                "password123"
        ));
    }

    @Test
    void shouldRejectAdminCreationByCustomer() {

        assertThrows(
                SecurityException.class,
                () -> authenticationService.registerAdmin(
                        customer,
                        "EMP02",
                        "admin02",
                        "New Administrator",
                        "password123"
                )
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldRejectUnauthenticatedAdminCreation() {

        assertThrows(
                SecurityException.class,
                () -> authenticationService.registerAdmin(
                        null,
                        "EMP02",
                        "admin02",
                        "New Administrator",
                        "password123"
                )
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldRejectInvalidAdminInformation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.registerAdmin(
                        admin,
                        "",
                        "admin02",
                        "New Administrator",
                        "password123"
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.registerAdmin(
                        admin,
                        "EMP02",
                        "admin02",
                        "",
                        "password123"
                )
        );

        verifyNoInteractions(userRepository);
    }

    // ============== EXCEPTION HANDLING ==============

    @Test
    void shouldPropagateDatabaseException()
            throws SQLException {

        when(userRepository.findByCredentials(
                "customer01",
                "password123",
                UserType.CUSTOMER
        )).thenThrow(new SQLException("Database unavailable"));

        assertThrows(
                SQLException.class,
                () -> authenticationService.login(
                        "customer01",
                        "password123",
                        UserType.CUSTOMER
                )
        );
    }
}