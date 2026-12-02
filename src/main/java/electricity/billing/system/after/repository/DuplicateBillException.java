package electricity.billing.system.after.repository;

public final class DuplicateBillException extends BillingDataException {
    public DuplicateBillException() {
        super("A bill already exists for this meter and month.");
    }
}
