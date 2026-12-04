package controller;

import electricity.billing.system.after.controller.MeterInfoController;
import electricity.billing.system.after.model.Meter;
import electricity.billing.system.after.model.MeterLocation;
import electricity.billing.system.after.model.MeterType;
import electricity.billing.system.after.model.BillType;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.navigation.SceneManager;
import electricity.billing.system.after.navigation.SessionContext;
import electricity.billing.system.after.service.CustomerService;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("integration")
class MeterInfoControllerTest extends JavaFXTestSupport {

    private final CustomerService customerService =
            mock(CustomerService.class);

    private final SceneManager sceneManager =
            mock(SceneManager.class);

    private final SessionContext sessionContext =
            new SessionContext();

    private final User admin = new User(
            "EMP01", "admin", "Administrator", UserType.ADMIN
    );

    private void loadMeterInfo() throws Exception {

        loadView(
                "meter-info.fxml",
                MeterInfoController.class,
                () -> new MeterInfoController(
                        customerService,
                        sceneManager,
                        sessionContext
                )
        );
    }

    private void loadWithPendingRegistration() throws Exception {

        sessionContext.setAuthenticatedUser(admin);

        sessionContext.setPendingMeterNumber("123456");

        loadMeterInfo();
    }

    @Test
    void shouldInitializeMeterConfiguration()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadWithPendingRegistration();

            assertEquals(
                    "123456",
                    textField("meterNumberField").getText()
            );

            assertFalse(textField("meterNumberField").isEditable());

            assertEquals(
                    MeterLocation.INSIDE,
                    comboBox("meterLocationComboBox").getValue()
            );

            assertEquals(
                    MeterType.ELECTRIC,
                    comboBox("meterTypeComboBox").getValue()
            );

            assertEquals(
                    BillType.NORMAL,
                    comboBox("billTypeComboBox").getValue()
            );

            assertEquals(
                    "011",
                    comboBox("phaseCodeComboBox").getValue()
            );

            assertEquals(
                    "30",
                    textField("billingDaysField").getText()
            );
        });
    }

    @Test
    void shouldRejectUnauthorizedAccess() throws Throwable {

        runOnJavaFXThread(() -> {

            loadMeterInfo();

            assertEquals("Access denied.", message());

            assertTrue(button("Register Meter").isDisabled());

            verifyNoInteractions(customerService);
        });
    }

    @Test
    void shouldRejectMissingPendingRegistration()
            throws Throwable {

        runOnJavaFXThread(() -> {

            sessionContext.setAuthenticatedUser(admin);

            loadMeterInfo();

            assertEquals(
                    "No pending customer registration.",
                    message()
            );

            assertTrue(button("Register Meter").isDisabled());

            verifyNoInteractions(customerService);
        });
    }

    @Test
    void shouldRegisterMeterAndClearPendingSession()
            throws Throwable {

        runOnJavaFXThread(() -> {

            when(customerService.registerMeter(any(Meter.class)))
                    .thenReturn(true);

            loadWithPendingRegistration();

            comboBox("meterLocationComboBox")
                    .setValue(MeterLocation.OUTSIDE);

            comboBox("meterTypeComboBox")
                    .setValue(MeterType.SMART);

            comboBox("phaseCodeComboBox").setValue("033");

            comboBox("billTypeComboBox").setValue(BillType.INDUSTRIAL);

            textField("billingDaysField").setText("31");

            click("Register Meter");

            ArgumentCaptor<Meter> captor =
                    ArgumentCaptor.forClass(Meter.class);

            verify(customerService)
                    .registerMeter(captor.capture());

            Meter meter = captor.getValue();

            assertEquals("123456", meter.getMeterNumber());

            assertEquals(
                    MeterLocation.OUTSIDE,
                    meter.getMeterLocation()
            );

            assertEquals(MeterType.SMART, meter.getMeterType());

            assertEquals("033", meter.getPhaseCode());

            assertEquals(BillType.INDUSTRIAL, meter.getBillType());

            assertEquals(31, meter.getBillingDays());

            assertNull(sessionContext.getPendingMeterNumber());

            assertTrue(sessionContext.isAdmin());

            assertTrue(button("Register Meter").isDisabled());

            verify(sceneManager).switchScene("dashboard.fxml");
        });
    }

    @Test
    void shouldRejectNonNumericBillingDays()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadWithPendingRegistration();

            textField("billingDaysField").setText("abc");

            click("Register Meter");

            assertEquals(
                    "Billing days must be an integer.",
                    message()
            );

            verifyNoInteractions(customerService);

            verifyNoInteractions(sceneManager);
        });
    }

    @Test
    void shouldRejectInvalidBillingPeriod()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadWithPendingRegistration();

            textField("billingDaysField").setText("0");

            click("Register Meter");

            assertFalse(message().isBlank());

            assertEquals(
                    "123456",
                    sessionContext.getPendingMeterNumber()
            );

            verifyNoInteractions(customerService);
        });
    }

    @Test
    void shouldPreservePendingRegistrationWhenServiceReturnsFalse()
            throws Throwable {

        runOnJavaFXThread(() -> {

            when(customerService.registerMeter(any(Meter.class)))
                    .thenReturn(false);

            loadWithPendingRegistration();

            click("Register Meter");

            assertEquals("Meter registration failed.", message());

            assertEquals(
                    "123456",
                    sessionContext.getPendingMeterNumber()
            );

            assertFalse(button("Register Meter").isDisabled());

            verifyNoInteractions(sceneManager);
        });
    }

    @Test
    void shouldPreservePendingRegistrationOnDatabaseFailure()
            throws Throwable {

        runOnJavaFXThread(() -> {

            when(customerService.registerMeter(any(Meter.class)))
                    .thenThrow(new SQLException());

            loadWithPendingRegistration();

            click("Register Meter");

            assertEquals(
                    "Database error during meter registration.",
                    message()
            );

            assertEquals(
                    "123456",
                    sessionContext.getPendingMeterNumber()
            );

            verifyNoInteractions(sceneManager);
        });
    }

    @Test
    void shouldPreventRepeatedRegistrationAfterNavigationFailure()
            throws Throwable {

        runOnJavaFXThread(() -> {

            when(customerService.registerMeter(any(Meter.class)))
                    .thenReturn(true);

            doThrow(new IOException())
                    .when(sceneManager)
                    .switchScene("dashboard.fxml");

            loadWithPendingRegistration();

            click("Register Meter");

            assertNull(sessionContext.getPendingMeterNumber());

            assertTrue(button("Register Meter").isDisabled());

            assertTrue(
                    message().contains("Meter registered")
            );

            click("Register Meter");

            verify(customerService, times(1))
                    .registerMeter(any(Meter.class));
        });
    }

    @Test
    void shouldRestoreDefaultMeterConfiguration()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadWithPendingRegistration();

            comboBox("meterLocationComboBox")
                    .setValue(MeterLocation.OUTSIDE);

            comboBox("meterTypeComboBox")
                    .setValue(MeterType.SMART);

            comboBox("phaseCodeComboBox").setValue("099");

            comboBox("billTypeComboBox").setValue(BillType.INDUSTRIAL);

            textField("billingDaysField").setText("45");

            click("Reset");

            assertEquals(
                    MeterLocation.INSIDE,
                    comboBox("meterLocationComboBox").getValue()
            );

            assertEquals(
                    MeterType.ELECTRIC,
                    comboBox("meterTypeComboBox").getValue()
            );

            assertEquals(
                    BillType.NORMAL,
                    comboBox("billTypeComboBox").getValue()
            );

            assertEquals(
                    "011",
                    comboBox("phaseCodeComboBox").getValue()
            );

            assertEquals(
                    "30",
                    textField("billingDaysField").getText()
            );

            verifyNoInteractions(customerService);
        });
    }

    @Test
    void shouldPreservePendingRegistrationWhenReturningToDashboard()
            throws Throwable {

        runOnJavaFXThread(() -> {

            loadWithPendingRegistration();

            click("Back");

            assertEquals(
                    "123456",
                    sessionContext.getPendingMeterNumber()
            );

            verify(sceneManager).switchScene("dashboard.fxml");

            verifyNoInteractions(customerService);
        });
    }
}