# gqldemo — Learning GraphQL with Spring Boot + PostgreSQL

A small, heavily-commented learning project: a GraphQL API built with
**Spring Boot** and **Spring for GraphQL**, backed by a real **PostgreSQL**
database running in Docker. It implements a simplified version of the
Star Wars schema from the official
[GraphQL.org tutorial](https://graphql.org/learn/introduction/) — a
`Character` interface implemented by `Human` and `Droid`, plus `Starship` —
backed by real Postgres tables instead of the tutorial's hardcoded
in-memory data.

It exposes these operations:
- `hero(episode)` — the hero of a given episode (`EMPIRE` → Luke Skywalker, anything else → R2-D2), or the overall Query root's default hero if omitted
- `human(id)` / `droid(id)` — look up one Human/Droid by id
- `characters` / `humans` / `droids` / `starships` — list everything of that kind
- `createHuman(name, totalCredits)` / `createDroid(name, primaryFunction)` — insert a new Human/Droid

## Prerequisites

- [Docker](https://www.docker.com/) (for PostgreSQL)
- Java 25+ (the project uses the Maven Wrapper, so you do **not** need Maven installed separately)

## Running it

```bash
# 1. Start PostgreSQL in the background
docker compose up -d

# 2. Start the Spring Boot app
./mvnw spring-boot:run
```

Then open **http://localhost:8080/graphiql** in your browser — this is
GraphiQL, an interactive GraphQL IDE with autocomplete, built into the app.
On first startup, [`StarWarsDataSeeder`](src/main/java/com/example/gqldemo/StarWarsDataSeeder.java)
populates the database with the classic cast (Luke, Leia, Han, R2-D2, C-3PO
and their starships), so there's data to query right away. Try:

```graphql
query {
  characters {
    id
    name
    appearsIn
    __typename
    ... on Human { totalCredits }
    ... on Droid { primaryFunction }
  }
}
```

```graphql
query {
  humans {
    name
    totalCredits
    starships { name length }
  }
}
```

```graphql
query { hero(episode: EMPIRE) { name } }   # -> Luke Skywalker
query { hero { name } }                    # -> R2-D2
```

```graphql
query {
  human(id: 1) {
    name
    friends { name }
  }
}
```

`Starship.length` takes an optional `unit` argument (`METER`, the default,
or `FOOT`):

```graphql
query {
  starships {
    name
    meters: length
    feet: length(unit: FOOT)
  }
}
```

```graphql
mutation { createHuman(name: "Obi-Wan Kenobi", totalCredits: 100) { id name } }
mutation { createDroid(name: "BB-8", primaryFunction: "Astromech") { id name } }
```

To stop: `docker compose down` (add `-v` to also wipe the stored data —
next startup will re-seed the classic cast from scratch).

## Project structure

```
gqldemo/
├── docker-compose.yml              # Defines the PostgreSQL container (db, user, password, port, persistent volume)
├── pom.xml                         # Maven build file: dependencies (Spring Boot, GraphQL, JPA, Postgres driver) and plugins
├── mvnw, mvnw.cmd, .mvn/           # Maven Wrapper — lets you build/run without installing Maven yourself
├── CLAUDE.md                       # Instructions for AI coding assistants working in this repo
├── README.md                       # This file
└── src/
    ├── main/
    │   ├── java/com/example/gqldemo/
    │   │   ├── GqldemoApplication.java       # Entry point — boots the embedded web server and Spring context
    │   │   ├── Episode.java                  # Enum: NEWHOPE / EMPIRE / JEDI
    │   │   ├── LengthUnit.java               # Enum: METER / FOOT (Starship.length argument)
    │   │   ├── Character.java                # Abstract JPA entity (single-table inheritance) matching the GraphQL "Character" interface
    │   │   ├── Human.java                    # Character subtype matching GraphQL "Human"
    │   │   ├── Droid.java                    # Character subtype matching GraphQL "Droid"
    │   │   ├── Starship.java                 # JPA entity matching GraphQL "Starship"
    │   │   ├── CharacterRepository.java      # Queries across all characters (Human + Droid)
    │   │   ├── HumanRepository.java          # Queries scoped to Human rows
    │   │   ├── DroidRepository.java          # Queries scoped to Droid rows
    │   │   ├── StarshipRepository.java       # Queries for starships
    │   │   ├── StarWarsGraphQlController.java # Resolvers: connects schema fields to the repositories
    │   │   └── StarWarsDataSeeder.java       # Seeds the classic cast on first startup
    │   └── resources/
    │       ├── application.yml               # Configuration: DB connection, JPA/Hibernate settings, GraphiQL toggle
    │       └── graphql/
    │           └── schema.graphqls            # The GraphQL schema (SDL) — the contract of what clients can query/mutate
    └── test/
        └── java/com/example/gqldemo/
            └── GqldemoApplicationTests.java   # Default Spring Boot smoke test (needs Postgres running to pass)
```

### What each piece is responsible for

| File | Purpose |
|---|---|
| `docker-compose.yml` | Runs Postgres 16 as a disposable container so you don't install a database on your machine |
| `application.yml` | Tells Spring Boot how to connect to Postgres, how to manage the schema (`ddl-auto: update`), and turns on GraphiQL |
| `schema.graphqls` | Declares the `Character` interface, `Human`/`Droid`/`Starship` types, and the `Query`/`Mutation` operations — the API's public contract |
| `Character.java` | Abstract JPA base entity backing the GraphQL `Character` interface, using single-table inheritance so Human and Droid rows live in one `characters` table |
| `Human.java` / `Droid.java` | Concrete `Character` subtypes, each adding their own fields (`totalCredits`/`starships` vs. `primaryFunction`) |
| `Starship.java` | JPA entity storing length in meters; the unit-converting `length(unit:)` field is resolved in the controller, not a plain getter |
| `*Repository.java` | Thin interfaces; Spring Data generates the database access code behind the scenes |
| `StarWarsGraphQlController.java` | The "glue" — receives GraphQL requests and calls the repositories to fulfill them |
| `StarWarsDataSeeder.java` | Runs once at startup and inserts the classic Star Wars cast if the database is empty |

## Architecture overview

This project follows a simple, classic layered design:

1. **Transport layer** (Spring for GraphQL + embedded Tomcat): accepts HTTP
   POST requests at `/graphql` (or interactive requests via `/graphiql`),
   parses the GraphQL query/mutation text, and validates it against
   `schema.graphqls`.
2. **Resolver layer** (`StarWarsGraphQlController`): each field on the
   schema's `Query`/`Mutation` types is mapped to one Java method here
   (`@QueryMapping`, `@MutationMapping`), plus one `@SchemaMapping` method
   for `Starship.length`, which needs an argument-aware resolver instead of
   a plain getter.
3. **Data access layer** (`CharacterRepository`/`HumanRepository`/
   `DroidRepository`/`StarshipRepository`): Spring Data JPA repositories.
   No SQL is written by hand — Spring generates the implementation from
   each interface at startup.
4. **Persistence** (PostgreSQL, via Hibernate as the JPA provider): Human
   and Droid rows share one `characters` table (single-table inheritance,
   distinguished by a `character_type` column); Starship has its own table;
   friendships and human-starship ownership live in separate join tables.

Because `Character`/`Human`/`Droid` are named to match the GraphQL
interface/type names exactly, Spring for GraphQL's default type resolver
can tell, for any given Java object, which concrete GraphQL type
(`Human` or `Droid`) to describe it as — no custom resolver code needed.

### Class diagram

```mermaid
classDiagram
    class Character {
        <<interface>>
        -Long id
        -String name
        -List~Character~ friends
        -List~Episode~ appearsIn
    }

    class Human {
        -Integer totalCredits
        -List~Starship~ starships
    }

    class Droid {
        -String primaryFunction
    }

    class Starship {
        -Long id
        -String name
        -Double lengthMeters
    }

    class StarWarsGraphQlController {
        +hero(Episode episode) Character
        +human(Long id) Human
        +droid(Long id) Droid
        +characters() List~Character~
        +humans() List~Human~
        +droids() List~Droid~
        +starships() List~Starship~
        +length(Starship starship, LengthUnit unit) Float
        +createHuman(String name, Integer totalCredits) Human
        +createDroid(String name, String primaryFunction) Droid
    }

    Human ..|> Character : implements
    Droid ..|> Character : implements
    Character --> Character : friends
    Human --> Starship : starships
    StarWarsGraphQlController ..> Character : returns
    StarWarsGraphQlController ..> Starship : returns
```

`Human` and `Droid` both extend the abstract `Character` entity via JPA
single-table inheritance — in the database this is one `characters` table
with a `character_type` discriminator column, even though the diagram
above shows them as separate classes (which they are, in Java).

### Sequence diagram: the `hero(episode: EMPIRE)` query

```mermaid
sequenceDiagram
    actor Client as Client (GraphiQL / app)
    participant HTTP as Spring MVC (/graphql)
    participant Ctrl as StarWarsGraphQlController
    participant Repo as CharacterRepository
    participant DB as PostgreSQL

    Client->>HTTP: POST /graphql { hero(episode: EMPIRE) { name } }
    HTTP->>HTTP: Parse & validate against schema.graphqls
    HTTP->>Ctrl: invoke hero(EMPIRE)
    Ctrl->>Repo: findByName("Luke Skywalker")
    Repo->>DB: SELECT * FROM characters WHERE name = ?
    DB-->>Repo: matching row (character_type = HUMAN)
    Repo-->>Ctrl: Human "Luke Skywalker"
    Ctrl-->>HTTP: Character (resolved as Human)
    HTTP-->>Client: { "data": { "hero": { "name": "Luke Skywalker" } } }
```

The `characters`/`humans`/`droids`/`starships` list queries follow the same
path, minus the name lookup: straight to the matching repository's
`findAll()`.

## Notes for going further

- This project intentionally has heavy inline comments in every Java file —
  it's meant to be read alongside the code, not just run.
- Natural next steps for learning: add a `reviews`/`createReview` mutation
  (the next section of the GraphQL.org tutorial), explore pagination, or
  look into `DataLoader` for batching the `friends`/`starships` lookups to
  avoid N+1 queries as the dataset grows.
