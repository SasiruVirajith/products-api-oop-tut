# Tutorial 7 exercise notes

These notes cover the guide's written exercises and the compiler, startup and HTTP experiments performed on this project. Pair discussions remain classroom activities; no partner discussion is claimed here.

## Environment check

The original project built successfully, but `GET /products/999` returned HTTP 200 with an empty body. The Tutorial 6 prerequisite was completed by adding `ProductNotFoundException` and `GlobalExceptionHandler`: missing-product lookups and deletes now return HTTP 404 with a JSON error body. Existing successful responses were captured before the refactor for comparison afterward.

## Activity 0 - who creates each object? (tasks 1-2)

The package names in this table refer to the guide's hypothetical `com.example.shop` application. This repository uses `uk.ac.westminster.products_api` instead.

| Row | Class or expression | Spring bean? | Creator and timing / reason |
|---|---|---|---|
| 1 | `@RestController ProductController` | Yes | Spring creates it at startup because it is annotated and inside the application's package tree. |
| 2 | `@Service ProductService` | Yes | Spring creates it at startup because it is annotated and in scan scope. |
| 3 | `ProductService` without its annotation | No | No stereotype annotation registers this class during component scanning. |
| 4 | `new ArrayList<>()` in the service | No | Java creates the collection when the service's field initializer runs; the collection itself is not registered with Spring. |
| 5 | `@Component SlugGenerator` in `com.example.shop.util` | Yes | Spring creates it at startup because the annotation and package scope both qualify. |
| 6 | `@Component PdfExporter` in `com.thirdparty.tools` | No | Its package is outside the component scan rooted at `com.example.shop`. |
| 7 | `new Product(...)` in the example | No | Java creates this domain object when that constructor expression executes. This is the guide's hypothetical concrete Product, not this project's abstract Product. |
| 8 | `@Repository InMemoryProductRepository` in the repository package | Yes | Spring creates it at startup because it is annotated and within scan scope. |

Creating a collection or a domain value with `new` is normal; the responsibility moved today is the service's ownership of storage and seed setup, while Spring constructs and supplies the service and repository collaborators.

An annotated `PdfExporter` outside the scan tree will not be discovered, so a scanned class requiring it through its constructor would fail at startup with a missing-bean error, before serving a request.

## Activity 1 - constructor injection (tasks 3-6)

Making `productService` final without a constructor produced the compiler message `variable productService not initialized in the default constructor`. Restoring the single constructor fixed it.

The refactor makes dependencies explicit and final and lets a plain Java test construct ProductController with a supplied ProductService, even though successful API responses are unchanged.

Removing `@Service` temporarily produced this startup error:

```text
Parameter 0 of constructor in uk.ac.westminster.products_api.ProductController required a bean of type 'uk.ac.westminster.products_api.ProductService' that could not be found.
```

Failing during startup exposes incomplete wiring before a request can reach the controller. `@Service` was restored and successful startup was verified.

## Activity 2 - interface contract (tasks 7-9)

`repository/ProductRepository.java` declares only `findAll`, `findById`, `save` and `delete`, without a Spring annotation or implementation.

Temporarily adding `private List<Product> store = new ArrayList<>();` produced:

```text
error: modifier private not allowed here
```

Interface fields are implicitly public static final, so an interface cannot own the per-instance mutable storage needed by this repository. The experimental field and import were removed.

## Activities 3-4 - storage and dependency inversion (tasks 10-17)

`InMemoryProductRepository` follows the supplied code reference: a private final `Map<Long, Product>` backed by `HashMap`, a `Long nextId` starting at 1, and the four overridden methods. The existing e-book and iPhone seeds are saved in its constructor with null IDs so they receive IDs 1 and 2.

ProductService receives ProductRepository in its sole constructor. It contains no storage collection, ID counter or seed construction. List, lookup, save and delete delegate storage to the repository; search and polymorphic summaries read through `findAll`. Lookup and delete of missing products throw ProductNotFoundException in the service.

Temporarily replacing the service's field and constructor parameter with InMemoryProductRepository still compiled, started and passed the HTTP checks. The types were then restored to ProductRepository.

Depending on ProductRepository allows storage to be replaced by another implementation without editing ProductService's field, constructor or business methods.

## Activity 5 - behaviour and ambiguity (tasks 18-20)

A POST without an ID returned ID 3, and two subsequent GET /products requests both contained that product, demonstrating the default singleton repository instance shared across requests in this application context.

Adding a temporary annotated JdbcProductRepository with generated method stubs caused startup to fail:

```text
Parameter 0 of constructor in uk.ac.westminster.products_api.ProductService required a single bean, but 2 were found:
    - inMemoryProductRepository
    - jdbcProductRepository
```

Adding `@Primary` to InMemoryProductRepository resolved the conflict and the API checks passed. Removing `@Primary` and deleting JdbcProductRepository also resolved it, and the same checks passed again. The final project has exactly one repository implementation and no `@Primary`.

Replacing the in-memory implementation with a real database implementation would require zero changed lines in ProductService because it already depends on the shared ProductRepository contract; repository implementation and bean selection would change instead.

## Activity 6 - UML and justification (tasks 21-22)

`docs/uml/Product.puml` includes ProductRepository and InMemoryProductRepository, the dashed realization arrow, and the dependencies from controller to service and service to interface. `Product.png` was regenerated and visually inspected to confirm the service arrow lands on the interface. `DESIGN-NOTES.md` contains exactly three sentences covering modularity, testability and storage replacement.

## Verification results

- The existing Maven application-context test passed before and after the refactor.
- The original successful responses for `/products`, `/products/1`, `/products/2`, `/products/search?name=Code`, `/products/summaries`, `/customers/1`, `/hello`, `/status`, `/goodbye` and `/info` matched byte for byte after the refactor.
- GET and DELETE for `/products/999` returned HTTP 404 with JSON status 404, error `Not Found` and a message identifying product 999.
- Creating a digital product, fetching it individually, reading it in two consecutive lists, searching for it, reading its summary, deleting it, and checking the subsequent 404 responses all passed.
- Swagger UI and the OpenAPI endpoint returned HTTP 200, and the documented product routes were present.
- A temporary plain Java verification harness confirmed new ID assignment, updating an existing ID without duplication or consuming another ID, copying the result list, empty/missing results, deletion, and constructor injection with fake storage without starting Spring.
- All intentional compiler and startup failures were observed, and all temporary source changes were reverted. Logs and verification helpers are local build artifacts under ignored `target/tutorial7-checks/`.

The successful baseline comparison covers the existing seed data. The guide's HashMap implementation does not promise insertion order for arbitrary later data, and in-memory products reset when the application restarts.

## Activity 7 - submission (task 23)

The submission consists of ProductRepository.java, InMemoryProductRepository.java, the refactored service and controller, the updated PlantUML source and rendering, and DESIGN-NOTES.md. The missing Tutorial 6 error handling, these exercise notes and the README update are included alongside them.

The guide specifies the commit message `Tutorial 7: constructor injection and ProductRepository interface`, followed by a push and verification of the files on GitHub.
