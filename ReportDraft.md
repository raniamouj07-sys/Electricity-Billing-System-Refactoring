### User Model and UserType Enumeration

- Introduced an immutable `User` domain model, applying **SRP** and encapsulation.
- Replaced string-based user roles with a `UserType` enum to improve type safety.
- Centralized role verification and conversion logic, applying **DRY**.
- Introduced fail-fast validation to reject invalid or missing roles.
- Preserved compatibility with existing database role values.
- Avoided unnecessary exposure of user passwords.
- 
### Customer introduction and implementation: 
The problem is that there is no dedicated object representing a customer. Customer information is scattered across UI components, 
local variables and SQL queries.
Introducing a Customer model allows these different operations to manipulate the same domain representation.

### Customer Model
- Introduced a dedicated `Customer` domain model to centralize customer information previously scattered across Swing classes.(in newCustomer, update_information,Signup etc)
- Applied **SRP** by separating customer representation from persistence and presentation logic.
- Applied **encapsulation and immutability** through private final attributes, constructor initialization and getters.
- Introduced controlled contact information updates through `withUpdatedContactInformation()`, preserving customer identity and object immutability.
- Applied the **Fail Fast principle** to reject missing essential attributes(used Objects.requireNonNull() on both meter and name) .
- Maintained separation between authentication (`User`) and customer management (`Customer`).
- Reduced coupling and prepared the customer management module for the Repository pattern.

--->  You might tell yourself why isn't Customer implementing User but it would create a circular dependency(impossible to implement).Reducing coupling
and preserving the existing customer creation and account registration lifecycle. And we allow the update of Customer information even though it is final through
the creation of a new Object Customer because the previous application allowed it and the update of the database will be done in CustomerRepository(see below).

### Meter Model:
- Introduced an immutable Meter domain model, separating meter configuration from UI and persistence logic (SRP).
- Need to introduce multiple enum types . They all  require the method fromString since the database do not store the upperCase value. And enums are good to implement ocp 
principle in the case of appearance of new types of meters for example .
- Applied DRY through constructor delegation and centralized configuration handling.
- Chose to not add a Customer object dependency. it reduces the coupling so it is easier and better to retrieve when both are independent (for example billingStrategy
will need only the BillType not the actual customer so it will cause unecesary computations)
