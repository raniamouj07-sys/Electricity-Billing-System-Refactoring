package electricity.billing.system.after.model;

public enum MeterLocation {
    INSIDE("Inside"),
    OUTSIDE("Outside");
    private final String value;
    MeterLocation(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }
    public static MeterLocation fromString(String value) {
        for (MeterLocation location : values()) {
            if (location.value.equalsIgnoreCase(value)) {
                return location;
            }
        }
        throw new IllegalArgumentException(
                "Invalid meter location: " + value
        );
    }
}