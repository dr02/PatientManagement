# MedSync — Patient Management Service

Manages patient registration, profile lookup, and paginated name search.

## Responsibilities
- Patient CRUD and paginated `Pageable` search endpoints
- Patient summary/name endpoints called by Appointment and Bed services via OpenFeign
- Global exception handling, OpenAPI 3 documentation, and JUnit 5 + Mockito unit tests