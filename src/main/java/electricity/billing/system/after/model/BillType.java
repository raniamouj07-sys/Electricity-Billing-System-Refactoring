package electricity.billing.system.after.model;

public enum BillType {

    NORMAL("Normal"),
    INDUSTRIAL("Industrial");

    private final String value;

    BillType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static BillType fromString(String value) {
        for (BillType type : values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }

        throw new IllegalArgumentException(
                "Invalid bill type: " + value
        );
    }
}