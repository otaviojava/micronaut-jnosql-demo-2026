# Eclipse JNoSQL with Micronaut

A practical example of integrating [Eclipse JNoSQL](https://www.jnosql.org/) with [Micronaut](https://micronaut.io/) through [Eclipse Open DI](https://github.com/eclipse-odi/odi), using MongoDB as the document database.

Eclipse JNoSQL 2.0.0-M3 expands its integration with Java frameworks, with compatibility improvements targeting Quarkus 4 and Micronaut. This milestone improves CDI Lite compatibility in JNoSQL, including converter resolution through the CDI `BeanContainer` API.

This example focuses on Micronaut. It demonstrates how developers can use Jakarta NoSQL entities and Jakarta Data repositories while retaining Micronaut's native HTTP programming model. Eclipse JNoSQL also supports Jakarta Query; this demo uses repository-derived queries rather than explicit query strings.

## How the integration works

Micronaut provides the application runtime and HTTP layer. Eclipse Open DI bridges Jakarta CDI with Micronaut, allowing the application to discover and inject the components used by Eclipse JNoSQL Lite.

JNoSQL Lite generates persistence and repository implementations at compile time. The MongoDB driver translates persistence operations into database-specific interactions.

```mermaid
flowchart LR
    HTTP[HTTP client] --> Controller[Micronaut controller]
    Controller --> Repository[Jakarta Data repository]
    Repository --> JNoSQL[Eclipse JNoSQL Lite]
    JNoSQL --> Driver[MongoDB driver]
    Driver --> MongoDB[(MongoDB)]
    CDI[Eclipse Open DI / CDI] -. Bean discovery and injection .-> Controller
    CDI -. Bean discovery and injection .-> JNoSQL
```

The application combines three responsibilities:

- **Micronaut:** HTTP endpoints, application lifecycle and dependency injection infrastructure.
- **Jakarta Data and Jakarta NoSQL:** standard repository contracts and entity mapping.
- **Eclipse JNoSQL:** generated repository implementations, persistence operations and database integration.

## Prerequisites

- JDK 25 (the version used by the included CI workflow; the project compiles targeting Java 21).
- Maven 3.9 or later.
- Docker with Docker Compose, or an existing MongoDB instance.

The example uses Micronaut 5.3.2, Eclipse Open DI 1.0.0, Jakarta CDI 4.1.0, Eclipse JNoSQL 2.0.0-M3 and MongoDB 8.0.

## Getting started

Clone the repository:

```bash
git clone https://github.com/otaviojava/micronaut-jnosql-demo-2026.git
cd micronaut-jnosql-demo-2026
```

### 1. Start MongoDB

The repository includes a Docker Compose configuration that starts MongoDB 8.0 and waits for its health check to succeed:

```bash
docker compose up -d --wait
```

Verify that MongoDB is running:

```bash
docker compose ps
```

Alternatively, if you prefer to use Docker directly instead of Docker Compose:

```bash
docker run -d --name micronaut-jnosql-mongodb \
  -p 127.0.0.1:27017:27017 \
  mongo:8.0

docker exec micronaut-jnosql-mongodb mongosh --quiet \
  --eval 'db.adminCommand({ping:1})'
```

Wait until the ping succeeds before starting the application. Use only one of these options to avoid a port conflict.

The database connection is configured in `src/main/resources/application.properties`:

```properties
jnosql.document.database=micronaut_jnosql
jnosql.mongodb.url=mongodb://localhost:27017
```

MongoDB creates the database when the application first writes data.

### 2. Build and run the application

```bash
mvn clean compile exec:java
```

During compilation, the JNoSQL Lite annotation processor generates the persistence infrastructure. Micronaut and Eclipse Open DI process bean metadata as part of the same build.

The application exposes its HTTP API at [http://localhost:8080/products](http://localhost:8080/products).

## Exploring the source code

### Jakarta NoSQL entity

The domain model uses a Java record with Jakarta NoSQL annotations:

```java
@Entity
public record Product(@Id String id, @Column String name) {
}
```

### Jakarta Data repository

The repository extends the standard Jakarta Data `CrudRepository` contract and adds a derived query method:

```java
@Repository
public interface Products extends CrudRepository<Product, String> {

    List<Product> findByName(String name);
}
```

There is no manually written repository implementation. Eclipse JNoSQL Lite generates it during compilation.

### Micronaut HTTP controller

The Micronaut controller receives the Jakarta Data repository through constructor injection:

```java
@Singleton
@Controller("/products")
@ExecuteOn(TaskExecutors.BLOCKING)
public class ProductController {

    private final Products products;

    @Inject
    public ProductController(Products products) {
        this.products = products;
    }

    // HTTP endpoint methods
}
```

The controller uses Micronaut's HTTP annotations and delegates persistence operations to the repository. Blocking database operations are dispatched to Micronaut's blocking executor.

### Application bootstrap

The application starts through the usual Micronaut entry point, with the Eclipse Open DI annotation enabling its integration:

```java
@OdiApplication
public class Application {

    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
```

## Interacting with the REST API

With the application running, open another terminal.

### Create products

```bash
curl -i -X POST http://localhost:8080/products \
  -H 'Content-Type: application/json' \
  -d '{"id":"p1","name":"Keyboard"}'

curl -i -X POST http://localhost:8080/products \
  -H 'Content-Type: application/json' \
  -d '{"id":"p2","name":"Monitor"}'
```

### Retrieve a product by ID

```bash
curl -i http://localhost:8080/products/p1
```

### List all products

```bash
curl -i http://localhost:8080/products
```

### Find products by name

```bash
curl -i 'http://localhost:8080/products/search?name=Keyboard'
```

This endpoint delegates to the Jakarta Data derived query method `findByName`.

### Delete a product

```bash
curl -i -X DELETE http://localhost:8080/products/p1
```

### Stop the application and database

Stop the application with Ctrl+C, then stop MongoDB:

```bash
docker compose down
```

If you used the standalone Docker container instead:

```bash
docker rm -f micronaut-jnosql-mongodb
```

## Integration details

The Maven configuration includes the Micronaut, Eclipse Open DI and JNoSQL Lite annotation processors, as well as the MongoDB driver and SmallRye Config for MicroProfile Config support.

The application uses JNoSQL Lite instead of the reflection-based mapping implementation. The POM excludes the reflection mapping artifact where appropriate and explicitly imports the JNoSQL bean packages required by the Open DI compiler configuration.

To inspect generated implementations or verify the dependency graph:

```bash
mvn clean compile
mvn dependency:tree
```

Generated source files are available under `target/generated-sources/annotations`.

The included GitHub Actions workflow is designed to provision MongoDB and exercise the HTTP API using Java 25. This example targets JVM execution; native-image support, full CDI compatibility and production-ready configuration are outside its scope. Both the database and HTTP server are bound to localhost for local development.

## Learn more

- [Eclipse JNoSQL](https://www.jnosql.org/)
- [Eclipse JNoSQL 2.0.0-M3](https://github.com/eclipse-jnosql/jnosql/releases/tag/2.0.0-M3)
- [Eclipse JNoSQL Extensions and Lite](https://github.com/eclipse-jnosql/jnosql-extensions)
- [Eclipse Open DI](https://github.com/eclipse-odi/odi)
- [Micronaut](https://micronaut.io/)
- [Jakarta Data](https://jakarta.ee/specifications/data/)
- [Jakarta NoSQL](https://jakarta.ee/specifications/nosql/)
