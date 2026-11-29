package electricity.billing.system.after.model;

public enum MeterType {

    ELECTRIC("Electric Meter"),
    SOLAR("Solar Meter"),
    SMART("Smart Meter");

    private final String value;

    MeterType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static MeterType fromString(String value) {
        for (MeterType type : values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }

        throw new IllegalArgumentException(
                "Invalid meter type: " + value
        );
    }
}