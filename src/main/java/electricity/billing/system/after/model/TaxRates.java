package electricity.billing.system.after.model;

public record TaxRates(int costPerUnit, int meterRent, int serviceCharge,
                       int serviceTax, int swacchBharat, int fixedTax) {
    public TaxRates {
        if (costPerUnit < 0 ||
                meterRent < 0 ||
                serviceCharge < 0 ||
                serviceTax < 0 ||
                swacchBharat < 0 ||
                fixedTax < 0
        )
            throw new IllegalArgumentException("Tax rates must be nonnegative.");
    }
}
