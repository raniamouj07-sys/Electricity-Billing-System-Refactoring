package electricity.billing.system.after.model;
import java.util.Objects;

public final class Customer {
    //created a whole new class instead of violating DRY (scattered information in all files with Swing)
    private final String meterNumber;
    private final String name;
    private final String address;
    private final String city;
    private final String state;
    private final String email;
    private final String phoneNumber;

    public Customer(String meterNumber,
                    String name,
                    String address,
                    String city,
                    String state,
                    String email,
                    String phoneNumber) {

        this.meterNumber = Objects.requireNonNull(meterNumber);// customer MUST have an identifier and a name (Comme des id's)
        this.name = Objects.requireNonNull(name);
        this.address = address;
        this.city = city;
        this.state = state;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public String getMeterNumber() {
        return meterNumber;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Customer withUpdatedContactInformation( // ATTENTION:  does not update the database-->  responsibility of CustomerRepository
            String address,
            String city,
            String state,
            String email,
            String phoneNumber) {

        return new Customer(
                this.meterNumber,
                this.name,
                address,
                city,
                state,
                email,
                phoneNumber
        );
    }
}
