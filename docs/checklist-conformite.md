# Checklist de conformité

- Java 17, Spring Boot 3.x, Maven.
- Architecture par domaine.
- Entités proposées : BaseEntity, Address, Agency, Role, Permission, User, RefreshToken, OtpChallenge, CustomerProfile, BankAccount, Beneficiary, BankTransaction, AccountEntry, SystemSetting, AuditLog, GeneratedDocument, Notification.
- JWT stateless, BCrypt, rôles CLIENT/AGENT/ADMIN, `@PreAuthorize`.
- Virements internes/externes, dépôts/retraits simulés, frais, plafonds, OTP de démonstration `123456`.
- BigDecimal, transactions service, `@Version`, verrou `findLockedById`.
- Audit par AOP, Actuator, Swagger, PDF.
- Tests, README, Docker Compose, Flyway, collection Postman.
