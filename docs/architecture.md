# Architecture BankSphere

Architecture Maven par domaine : `identity`, `account`, `transaction`, `setting`, `audit`, `document`, `notification`, `referential`, `shared`.

Points structurants : JWT stateless, BCrypt, DTO, validation Bean Validation, `@ControllerAdvice`, `@Transactional` au niveau service, `BigDecimal`, `@Version`, verrou pessimiste ciblé sur les comptes, audit AOP, Actuator, Swagger, reçu PDF et données de démonstration.
