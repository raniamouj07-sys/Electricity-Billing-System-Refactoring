package electricity.billing.system.after.model;

public record TaxRates(
        int costPerUnit,
        int meterRent,
        int serviceCharge,
        int serviceTax,
        int swacchBharat,
        int fixedTax
) {}
