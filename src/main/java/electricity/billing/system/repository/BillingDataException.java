package electricity.billing.system.repository;

public class BillingDataException extends RuntimeException {
    public BillingDataException(String message) {
        super(message);
    }

    public BillingDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
