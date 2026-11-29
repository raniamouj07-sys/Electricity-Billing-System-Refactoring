package electricity.billing.system.after.model;

public enum BillStatus {

        PAID("Paid"),
        UNPAID("Unpaid");

        private final String value;

        BillStatus(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static electricity.billing.system.after.model.BillStatus fromString(String value) {
            for (electricity.billing.system.after.model.BillStatus status: values()) {
                if (status.value.equalsIgnoreCase(value)) {
                    return status;
                }
            }

            throw new IllegalArgumentException(
                    "Invalid bill type: " + value
            );
        }
}
