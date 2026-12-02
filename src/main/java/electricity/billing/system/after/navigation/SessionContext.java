package electricity.billing.system.after.navigation;
import electricity.billing.system.after.model.User;

public final class SessionContext {

    private User authenticatedUser;
    private String pendingMeterNumber;

    public User getAuthenticatedUser() {
        return authenticatedUser;
    }

    public void setAuthenticatedUser(User user) {
        this.authenticatedUser = user;
        this.pendingMeterNumber = null;
    }

    public boolean isAuthenticated() {
        return authenticatedUser != null;
    }

    public boolean isAdmin() {
        return authenticatedUser != null
                && authenticatedUser.isAdmin();
    }

    public boolean isCustomer() {
        return authenticatedUser != null
                && authenticatedUser.isCustomer();
    }

    public String getPendingMeterNumber() {
        return pendingMeterNumber;
    }

    public void setPendingMeterNumber(String meterNumber) {
        this.pendingMeterNumber = meterNumber;
    }

    public void clear() {
        authenticatedUser = null;
        pendingMeterNumber = null;
    }
}