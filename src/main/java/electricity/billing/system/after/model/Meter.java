package electricity.billing.system.after.model;
import java.util.Objects;
import java.util.Set;

public final class Meter {
    public static final int DEFAULT_BILLING_DAYS = 30;// removing the number sday by this to be more explicit
    private static final Set<String> VALID_PHASE_CODES = Set.of("011", "022", "033", "044", "055", "066", "077", "088", "099");
    private final String meterNumber;
    private final MeterLocation meterLocation;
    private final MeterType meterType;
    private final String phaseCode;
    private final BillType billType;
    private final int billingDays;
    public Meter(String meterNumber,
                 MeterLocation meterLocation,
                 MeterType meterType,
                 String phaseCode,
                 BillType billType,
                 int billingDays) {
        this.meterNumber =
                Objects.requireNonNull(meterNumber);
        this.meterLocation =
                Objects.requireNonNull(meterLocation);
        this.meterType =
                Objects.requireNonNull(meterType);
        this.billType =
                Objects.requireNonNull(billType);
        if (phaseCode == null || !VALID_PHASE_CODES.contains(phaseCode)) {// dont depend on the UI anymore(removing the choice dependency)
            throw new IllegalArgumentException(
                    "Invalid phase code: " + phaseCode
            );
        }

        if (billingDays <= 0) {
            throw new IllegalArgumentException(
                    "Billing days must be positive."
            );
        }
        this.phaseCode = phaseCode;
        this.billingDays = billingDays;
    }

    public Meter(String meterNumber,
                 MeterLocation meterLocation,
                 MeterType meterType,
                 String phaseCode,
                 BillType billType) {//DRY applied ici avec l'utilisation du constructeur d'avant with this
        this(
                meterNumber,
                meterLocation,
                meterType,
                phaseCode,
                billType,
                DEFAULT_BILLING_DAYS
        );
    }
    public String getMeterNumber() {
        return meterNumber;
    }
    public MeterLocation getMeterLocation() {
        return meterLocation;
    }

    public MeterType getMeterType() {
        return meterType;
    }

    public String getPhaseCode() {
        return phaseCode;
    }

    public BillType getBillType() {
        return billType;
    }

    public int getBillingDays() {
        return billingDays;
    }
}