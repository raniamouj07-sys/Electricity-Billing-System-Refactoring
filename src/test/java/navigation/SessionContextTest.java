package navigation;

import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.SessionContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SessionContextTest {// We are verifying that the session transitions correctly between different application states

    private SessionContext sessionContext;
    private User admin;
    private User customer;

    @BeforeEach
    void setUp() {

        sessionContext = new SessionContext();

        admin = new User(
                "EMP01",
                "admin01",
                "Test Administrator",
                UserType.ADMIN
        );

        customer = new User(
                "123456",
                "customer01",
                "Test Customer",
                UserType.CUSTOMER
        );
    }

    @Test
    void shouldInitiallyBeUnauthenticated() {

        assertNull(sessionContext.getAuthenticatedUser());
        assertNull(sessionContext.getPendingMeterNumber());

        assertFalse(sessionContext.isAuthenticated());
        assertFalse(sessionContext.isAdmin());
        assertFalse(sessionContext.isCustomer());
    }

    @Test
    void shouldStoreAuthenticatedAdmin() {

        sessionContext.setAuthenticatedUser(admin);

        assertSame(admin, sessionContext.getAuthenticatedUser());

        assertTrue(sessionContext.isAuthenticated());
        assertTrue(sessionContext.isAdmin());
        assertFalse(sessionContext.isCustomer());
    }

    @Test
    void shouldStoreAuthenticatedCustomer() {

        sessionContext.setAuthenticatedUser(customer);

        assertSame(customer, sessionContext.getAuthenticatedUser());

        assertTrue(sessionContext.isAuthenticated());
        assertTrue(sessionContext.isCustomer());
        assertFalse(sessionContext.isAdmin());
    }

    @Test
    void shouldStorePendingMeterNumber() {

        sessionContext.setAuthenticatedUser(admin);
        sessionContext.setPendingMeterNumber("654321");

        assertEquals(
                "654321",
                sessionContext.getPendingMeterNumber()
        );
    }

    @Test
    void shouldDistinguishPendingMeterFromAuthenticatedUser() {

        sessionContext.setAuthenticatedUser(admin);
        sessionContext.setPendingMeterNumber("654321");

        assertEquals(
                "EMP01",
                sessionContext.getAuthenticatedUser().getMeterNumber()
        );

        assertEquals(
                "654321",
                sessionContext.getPendingMeterNumber()
        );
    }

    @Test
    void shouldClearPendingMeterAfterRegistration() {

        sessionContext.setAuthenticatedUser(admin);
        sessionContext.setPendingMeterNumber("654321");

        sessionContext.setPendingMeterNumber(null);

        assertNull(sessionContext.getPendingMeterNumber());

        assertSame(admin, sessionContext.getAuthenticatedUser());

        assertTrue(sessionContext.isAuthenticated());
        assertTrue(sessionContext.isAdmin());
    }

    @Test
    void shouldResetPendingMeterWhenUserChanges() {

        sessionContext.setAuthenticatedUser(admin);
        sessionContext.setPendingMeterNumber("654321");

        sessionContext.setAuthenticatedUser(customer);

        assertNull(sessionContext.getPendingMeterNumber());

        assertSame(customer, sessionContext.getAuthenticatedUser());

        assertTrue(sessionContext.isAuthenticated());
        assertTrue(sessionContext.isCustomer());
        assertFalse(sessionContext.isAdmin());
    }

    @Test
    void shouldClearSessionOnLogout() {

        sessionContext.setAuthenticatedUser(admin);
        sessionContext.setPendingMeterNumber("654321");

        sessionContext.clear();

        assertNull(sessionContext.getAuthenticatedUser());
        assertNull(sessionContext.getPendingMeterNumber());

        assertFalse(sessionContext.isAuthenticated());
        assertFalse(sessionContext.isAdmin());
        assertFalse(sessionContext.isCustomer());
    }

    @Test
    void shouldClearPreviousSessionWhenUserIsSetToNull() {

        sessionContext.setAuthenticatedUser(admin);
        sessionContext.setPendingMeterNumber("654321");

        sessionContext.setAuthenticatedUser(null);

        assertNull(sessionContext.getAuthenticatedUser());
        assertNull(sessionContext.getPendingMeterNumber());

        assertFalse(sessionContext.isAuthenticated());
        assertFalse(sessionContext.isAdmin());
        assertFalse(sessionContext.isCustomer());
    }

    @Test
    void shouldKeepIndependentSessionsIsolated() {

        SessionContext anotherSession = new SessionContext();

        sessionContext.setAuthenticatedUser(admin);
        sessionContext.setPendingMeterNumber("654321");

        assertFalse(anotherSession.isAuthenticated());
        assertNull(anotherSession.getAuthenticatedUser());
        assertNull(anotherSession.getPendingMeterNumber());
    }
}