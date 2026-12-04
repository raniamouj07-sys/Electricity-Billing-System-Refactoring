package electricity.billing.system.service;

import electricity.billing.system.model.User;

public final class BillingAccess {
    private BillingAccess() {}

    public static void requireAdmin(User user) {
        if (user == null || !user.isAdmin())
            throw new SecurityException("Administrator access required.");
    }

    public static String customerMeter(User user) {
        if (user == null || !user.isCustomer() || user.getMeterNumber() == null || user.getMeterNumber().isBlank())
            throw new SecurityException("Authenticated customer required.");

        return user.getMeterNumber();
    }
}
