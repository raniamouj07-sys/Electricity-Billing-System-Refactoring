package electricity.billing.system.after.model;

import java.util.Objects;

public final class User {

    private final String meterNumber;
    private final String username;
    private final String name;
    private final UserType userType;

    public User(String meterNumber, String username,
                String name, UserType userType) {

        this.meterNumber = meterNumber;
        this.username = username;
        this.name = name;
        this.userType = Objects.requireNonNull(userType);
    }

    public String getMeterNumber() {
        return meterNumber;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public UserType getUserType() {
        return userType;
    }

    public boolean isAdmin() {
        return userType == UserType.ADMIN;// valid bcz enum constant is a unique instance created by Java.
    }

    public boolean isCustomer() {
        return userType == UserType.CUSTOMER;// same ici
    }
}