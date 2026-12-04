# Online Shop (Phase 1, Part 2)

Java 17 + Maven. Layers: `model` -> `service` -> `cli` -> `Main` (dependencies go only downwards).
Data is kept in memory (Map / List), no external database.

## Run
- IntelliJ IDEA: open the folder as a Maven project and run `org.example.Main`.
- Terminal: `mvn compile` then `java -cp target/classes org.example.Main`
- Tests (41 scenarios): `mvn test`

## Sample accounts
- Admin:    admin@shop.com / Admin12345
- Customer: customer@shop.com / Customer123
