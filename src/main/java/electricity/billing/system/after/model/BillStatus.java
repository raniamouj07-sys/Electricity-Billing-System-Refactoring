package electricity.billing.system.after.model;

public enum BillStatus {
    PAID("Paid"), UNPAID("Not Paid");

    private final String value;

    BillStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static BillStatus fromString(String value) {
        if (value != null) {
            String text = value.trim();
            if ("Unpaid".equalsIgnoreCase(text))
                return UNPAID;// tolerate earlier refactor spelling

            for (BillStatus status : values())
                if (status.value.equalsIgnoreCase(text))
                    return status;
        }

        throw new IllegalArgumentException("Invalid bill status: " + value);
    }
}
