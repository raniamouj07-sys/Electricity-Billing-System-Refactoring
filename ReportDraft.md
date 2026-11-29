### User Model and UserType Enumeration

- Introduced an immutable `User` domain model, applying **SRP** and encapsulation.
- Replaced string-based user roles with a `UserType` enum to improve type safety.
- Centralized role verification and conversion logic, applying **DRY**.
- Introduced fail-fast validation to reject invalid or missing roles.
- Preserved compatibility with existing database role values.
- Avoided unnecessary exposure of user passwords.
