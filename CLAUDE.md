# CLAUDE.md

Project-specific instructions for Claude Code sessions working in this repo.

## What this project is

A learning project: a GraphQL API built with Spring Boot (Spring for GraphQL)
and PostgreSQL, implementing a simplified version of the Star Wars schema
from the official GraphQL.org tutorial (https://graphql.org/learn/introduction/):
a `Character` interface implemented by `Human` and `Droid`, plus `Starship`,
backed by real Postgres tables (JPA single-table inheritance) instead of the
tutorial's hardcoded in-memory data. See [README.md](README.md) for the full
architecture, project structure, and diagrams.

## Tech stack

- Java 25, Maven (via the Maven Wrapper — `./mvnw`, no local Maven install needed)
- Spring Boot 4.1.0
- Spring for GraphQL (`spring-boot-starter-graphql`) + Spring Web (`spring-boot-starter-web`)
- Spring Data JPA (`spring-boot-starter-data-jpa`) + Hibernate
- PostgreSQL 16, run via Docker Compose (not installed locally)

## Running it

```bash
docker compose up -d          # start Postgres (localhost:5432)
./mvnw spring-boot:run        # start the app (localhost:8080)
```

GraphiQL (interactive query IDE): http://localhost:8080/graphiql
Raw GraphQL endpoint: `POST http://localhost:8080/graphql`

To stop: `docker compose down` (add `-v` to also delete the database volume).

## Where things live

- `src/main/resources/graphql/schema.graphqls` — the GraphQL schema (source of truth for what queries/mutations are valid)
- `src/main/java/com/example/gqldemo/Character.java` — abstract JPA base entity (single-table inheritance) matching the GraphQL `Character` interface
- `src/main/java/com/example/gqldemo/Human.java`, `Droid.java` — concrete `Character` subtypes matching the GraphQL `Human`/`Droid` types
- `src/main/java/com/example/gqldemo/Starship.java` — JPA entity matching the GraphQL `Starship` type
- `src/main/java/com/example/gqldemo/Episode.java`, `LengthUnit.java` — plain enums matching the GraphQL enums of the same name
- `src/main/java/com/example/gqldemo/CharacterRepository.java`, `HumanRepository.java`, `DroidRepository.java`, `StarshipRepository.java` — Spring Data repositories
- `src/main/java/com/example/gqldemo/StarWarsGraphQlController.java` — resolvers connecting the schema to the repositories
- `src/main/java/com/example/gqldemo/StarWarsDataSeeder.java` — `CommandLineRunner` that seeds the classic tutorial cast on first startup
- `src/main/resources/application.yml` — datasource, JPA, and GraphiQL config
- `docker-compose.yml` — the Postgres container definition

## Code style for this project (deliberate override of default conventions)

The user is new to Java and Spring Boot and explicitly asked for maximum
learning value over brevity. **Keep this project heavily commented** — every
class should explain its role, and non-obvious annotations/methods should
have inline comments explaining what Spring is doing and why. This is an
intentional, project-specific exception to the usual "don't comment
self-explanatory code" default — don't strip these comments out in future
changes, and keep new code in the same style.

## Known quirks

- `spring-boot-starter-graphql` alone does **not** pull in an embedded HTTP
  server in this Spring Boot version — `spring-boot-starter-web` is required
  alongside it, or the app fails to start with a `NoClassDefFoundError` on
  `CodecConfigurer`.
- `GqldemoApplicationTests` (`@SpringBootTest`, default contextLoads test)
  needs Postgres running (`docker compose up -d`) to pass, since there's no
  test-specific in-memory database or Testcontainers setup configured.
- The `Character` entity uses `@Table(name = "characters")` deliberately —
  Hibernate's default table name (the lowercase class name, `character`)
  collides with Postgres's own builtin `character` type. Don't remove this.
- The Java class is named `Character` (not e.g. `StarWarsCharacter`) so it
  matches the GraphQL interface name exactly, which lets Spring for
  GraphQL's default type resolver map Human/Droid objects to their GraphQL
  types with zero custom resolver code. This shadows `java.lang.Character`
  within the `com.example.gqldemo` package — harmless here, but worth
  knowing if you add code that ever needs the built-in `Character` type.
- `Character.friends` (`@ManyToMany`) is one-directional (no `mappedBy`) —
  `StarWarsDataSeeder` adds each friendship in both directions explicitly.
  If you add characters via `createHuman`/`createDroid` and want mutual
  friends, you'll need to update both sides yourself (or add a mutation
  for it).
