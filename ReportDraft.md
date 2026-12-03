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

---> Unit testing on all these main model: Meter, User and Customer.

### Repository/DAO:
- In the following files we introduced the Repository/DAO (seen in previous labs like sqlDao etc) to centralize account-related database operations previously embedded in Swing classes.


- **Remark**:  Individual retrieval methods will return null when no record exists, while methods retrieving multiple records will return an empty list
### Repository Layer — Repository/DAO Pattern

#### Common improvements

- Introduced the **Repository/DAO pattern** to centralize database operations previously scattered across Swing classes.
- Applied **SRP** by separating persistence from business and presentation logic.
- Applied **DIP and Dependency Injection** through the `ConnectionProvider` abstraction.
- Supported **OCP** by allowing alternative connection provider implementations.
- Replaced SQL string concatenation with parameterized queries using `PreparedStatement`, preventing SQL injection through query parameters.
- Introduced try-with-resources for automatic JDBC resource management.
- Replaced generic exception handling with specific `SQLException` propagation.
- Returned domain objects instead of directly exposing JDBC `ResultSet` objects, reducing coupling and improving testability.

#### UserRepository

- Centralized authentication-related database operations and account registration.
- Prevented existing customer accounts from being overwritten during registration.
- Enabled shared transaction management for atomic customer and account creation.
- Centralized user role conversion while preserving compatibility with the existing database.

#### CustomerRepository
- The main purpose of this class, apart from applying the **DRY principle**, is to reduce the number of database queries. The meter dropdown, name dropdown and customer table previously required three separate queries fetching information from the same `new_customer` table. Instead, we can retrieve a `List<Customer>` once and reuse it for all three UI components.
- Centralized duplicated customer retrieval operations.
- Random meter identifier generation inside the UI → delegated to the `Meter` model, with uniqueness to be enforced through database constraints.
- Did not introduce a customer deletion method since it is not used in the legacy implementation.
- Applied **Introduce Parameter Object** by passing `Customer` objects instead of multiple individual attributes.
- Enabled shared transaction management with `UserRepository` to preserve data consistency.
#### MeterRepository
- Centralized meter registration and retrieval operations.
- Applied **Introduce Parameter Object** by using the `Meter` domain model instead of individual configuration parameters.
- Preserved database compatibility through enum conversions while maintaining type safety.
- Applied **DRY** by centralizing meter retrieval for reuse across customer and billing modules.
- Reduced coupling and prepared the billing module for integration with the **Strategy pattern**.

### UserRepository — Unit Testing
-  JUnit 5 and Mockito to test repository behavior independently of the MySQL database.
- Used mocks and stubs to simulate ConnectionProvider, Connection, PreparedStatement and ResultSet behavior.
- Applied DRY by centralizing common test initialization using @BeforeEach.
- Demonstrated the testability benefits of Dependency Injection, DIP and low coupling.
- Identified the need for complementary integration tests to validate actual SQL execution and database constraints.

#### CustomerRepository and MeterRepository — Unit Testing

- Used Mockito mocks and stubs to test customer and meter persistence independently of the MySQL database.
- Simulated multiple database records to verify correct iteration and construction of customer collections.
- Verified that customer retrieval through `findAll()` executes a single query per invocation, supporting the planned reuse of customer data across multiple UI components.
- Tested successful retrieval, missing records, empty collections and affected-row counts.
- Verified SQL parameter binding for customer creation, contact information updates and meter registration.
- Verified that externally supplied connections are not closed, committed or rolled back by `CustomerRepository`, preserving shared transaction ownership.
- Tested bidirectional enum conversions in `MeterRepository`, ensuring compatibility between domain models and database values, particularly the `BillType` required by the Strategy pattern.
- Verified rejection of invalid stored meter configurations.
- Verified exception propagation and JDBC resource cleanup even when database execution or domain object construction fails.

### Services:
#### Authentication service:
- The legacy application provides administrator registration without sufficient authorization.(which defies its whole purpose). We are reusing the isAdmin() method implemented in our User mode.
- This respects SRP and Separation of Concerns.(no javafx or any UI in our class).
- Dependency Injection: Receives the repository through its constructor.
- Extract Method: Introduced validateRequired() and registrationSucceeded()
#### Customer service:
- this one will contain the actual rollback behavior (both repository insertions will be rolled back together)
- Introduced shared transaction management across CustomerRepository and UserRepository, ensuring atomic customer and account creation through commit and rollback.
- Moved meter identifier generation out of the UI and introduced availability checks and retry logic to reduce identifier collisions.
- Applied DRY and Fail Fast through reusable customer information validation before persistence operations.
#### Service integrations test: 
- Validated collaboration between the Service, Repository and Database layers using real MySQL connections.
- Verified the complete customer lifecycle, from customer creation and account initialization to registration and authentication.
- Validated administrator account creation through the authentication service.
- Introduced a Mockito **Spy** to simulate a controlled account initialization failure while preserving real database operations.
- Verified automatic transaction rollback by checking that no partial customer record remains in MySQL after account initialization fails.
- Validated customer and meter registration workflows, contact information persistence and duplicate meter prevention.
- Complemented isolated service unit tests by verifying actual database effects and interactions between architectural layers.

#### Shared JavaFX Infrastructure — Navigation and Application Initialization

- Centralized application navigation through SceneManager, reusing a single Stage and Scene rather than creating independent windows.
- Preserved the shared FXML directory and CSS conventions.
- Applied Dependency Inversion by allowing SceneManager to depend on the JavaFX Callback abstraction rather than a concrete controller factory.
- Introduced explicit FXML resource error handling.
- Supported constructor-based Dependency Injection through a registration-based ControllerFactory.
- Centralized authentication state and pending customer registration information through SessionContext.
- Established Main as the Composition Root, centralizing database, repository, service and navigation dependency initialization.
- Preserved backward compatibility with controllers using accessible no-argument constructors.
- Prepared shared infrastructure for integration of both members' controllers without duplicating dependencies.

#### Shared Infrastructure — Unit Testing

- Validated authenticated session lifecycle, role identification and logout cleanup.
- Verified isolation of pending registration information from authenticated user identity.
- Verified controller creation, correct dependency injection and shared dependency identity.
- Tested factory extensibility, default constructor compatibility and invalid configuration handling.

#### LoginController and Login View — JavaFX MVC Refactoring

- Migrated the legacy Swing login interface to JavaFX using separate FXML and Controller components.
- Applied MVC and SRP by separating graphical declarations, event handling, authentication logic and persistence.
- Applied constructor-based Dependency Injection through the shared ControllerFactory.
- Delegated authentication and input validation to AuthenticationService rather than executing SQL or duplicating business logic inside the controller.
- Replaced string-based role selection with a strongly typed UserType ComboBox.
- Integrated authenticated user management through the shared SessionContext.
- Reused centralized SceneManager navigation without creating additional windows.
- Distinguished authentication, validation, database and navigation failures.
- Reused shared CSS conventions to maintain consistent graphical styling.
- Connected the presentation layer to the existing tested backend architecture.

#### NewCustomerController and New Customer View — JavaFX MVC Refactoring

- Delegated transactional customer and account creation to CustomerService, removing persistence coordination from the graphical interface.
- Reused service-level meter identifier generation and availability verification through a read-only meter number field.
- Introduced session-based transfer of pending customer registration information between customer creation and meter configuration interfaces.
- Prevented repeated customer insertion following navigation failures by distinguishing customer creation from continuation of meter registration.
- Preserved incomplete meter registration context during navigation within the authenticated session.
- Introduced administrator access checks and disabled customer creation controls for unauthorized users.
- Applied DRY and Extract Method through centralized form state management.
- Used GridPane and ScrollPane to organize customer information and maintain form accessibility.
- Preserved entered customer information when validation or database operations fail.

### CustomerDetailsController: 
- the use of 1 query instead of 3 reduced the overhead and optimized by 66.6% 
- We use LinkedHashSet because unlike regular List they prevent duplicates.
- Originally, searching required another database query. However, since we already have the entire customer list, 
- we can perform graphical filtering directly on that list.(trade off: **the complete customer list is retained in memory, requiring O(N) additional storage, and each search takes O(N) time.** )
-Restricted access to customer listings to authenticated administrators at the presentation layer.

#### ViewInformationController and View Information Interface

- Retrieved customer information using the authenticated user's meter identifier stored in SessionContext, avoiding reliance on user-provided identifiers.
- Used read-only Label components to separate customer information consultation from modification.
- Applied Extract Method by separating customer retrieval, information display and graphical state initialization.
- Cleared previously displayed information before retrieval to prevent stale information from remaining visible after failed operations.
- Restricted access to the authenticated customer's own profile at the presentation layer.

#### UpdateInformationController and Update Information Interface

- Reused the immutable Customer model through withUpdatedContactInformation(), preserving customer identity while creating an updated domain object.
- Replaced the locally retained customer object only after successful database persistence.
- Prevented unnecessary UPDATE queries by detecting whether contact information had actually changed.
- Used Objects.equals() to perform null-safe comparisons of customer contact information.
- Introduced local form reset functionality without additional database access.
- Distinguished local reset from explicit database refresh to reduce unnecessary queries.
- Centralized customer identity and authorization checks before modifying personal information.
- Preserved the customer's meter number and name independently of graphical field values.
- Reused existing service-level validation rather than duplicating business validation inside the controller.

#### SplashController and Splash View

- Replaced manual timing and thread management with JavaFX's PauseTransition mechanism.
- Preserved interface responsiveness during the splash screen transition without blocking the JavaFX Application Thread.
- Used an indeterminate ProgressIndicator to communicate application startup.
- Reused centralized navigation to transition automatically to the login interface.
- Limited controller dependencies to SceneManager, avoiding unnecessary coupling to business services.

#### Main — Final Presentation Layer Integration

- Completed the Composition Root by registering all eight Member 1 controllers through ControllerFactory.
- Centralized application dependency creation and constructor-based injection.
- Reused shared repository, service, navigation and session instances across multiple controllers.
- Preserved independent controller instances while maintaining shared application state.
- Established the splash screen as the application entry interface, followed by authentication.
- Prepared the shared application infrastructure for integration with Member 2's presentation and business components.

#### Presentation Layer — Controller and Workflow Integration Testing

- Introduced reusable JavaFX testing infrastructure to centralize toolkit initialization, JavaFX thread management, FXML loading and graphical component retrieval.
- Applied DRY and Extract Method to eliminate duplicated testing infrastructure across controller test classes.
- Tested actual production controllers and FXML interfaces without introducing temporary controllers or modifying production method visibility.
- Verified FXML field injection, constructor-based dependency injection and graphical event handling through actual JavaFX components.
- Isolated presentation-layer behavior from database operations using Mockito to mock service dependencies.
- Used ArgumentCaptor to validate domain objects constructed from graphical form inputs.
- Verified authentication state management, role-based interface restrictions and customer identity preservation.
- Validated recovery from database and navigation failures, including prevention of repeated customer and meter registration.
- Verified that customer listing initialization uses a single retrieval operation and that local filtering and reset do not introduce additional service calls.
- Validated avoidance of unnecessary customer update operations when submitted information remains unchanged.
- Verified preservation of immutable customer state following unsuccessful persistence.
- Tested asynchronous splash screen navigation without blocking the JavaFX Application Thread.
- Introduced cross-controller workflow integration tests using the real SceneManager, ControllerFactory and shared SessionContext.
- Verified Scene reuse, pending meter identifier transfer and display of updated customer information across successive interfaces.
- Maintained independence from MySQL and Member 2's unfinished presentation components during controller testing.