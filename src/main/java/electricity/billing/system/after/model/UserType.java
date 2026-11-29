package electricity.billing.system.after.model;

public enum UserType {
    ADMIN,
    CUSTOMER;

    public static UserType fromString(String value) {// useful car in our model we use Admin but in enum we stock them in uppercase ADMIN
        return UserType.valueOf(value.trim().toUpperCase(
                java.util.Locale.ROOT
        ));
    }
}