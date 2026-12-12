# products-api-oop-tut

This repository holds my weekly lab work for **5COSC019W Object Oriented Programming** at the University of Westminster (studied through the Informatics Institute of Technology, IIT).

## Please note

This is **coursework for a university module**. It is not a product, a client project or something I am building or maintaining for real use. I created it only to complete the tutorials for the module, and it is kept here so my tutor and marker can see the work.

Because of that:

- The code follows the lab guides closely, so it is simple on purpose.
- Nothing here is production ready. There is no database or authentication, and error handling covers missing products.
- I do not plan to add features, accept contributions or provide support.

## What is in here

The project starts as a small Spring Boot REST API and grows a little each week. It now covers up to Tutorial 8.

| Tutorial | Topic | What it adds |
|---|---|---|
| 1 | Getting started | Spring Boot project, first endpoints |
| 2 | Encapsulation and UML | `Product`, `Customer` and `Address` classes, with UML diagrams |
| 3 | Collections, generics and the service layer | `ProductService` holding a `List<Product>`, with endpoints to read, create, delete and search products |
| 4 | Inheritance | Abstract `Product` with `DigitalProduct` and `PhysicalProduct` subclasses |
| 5 | Polymorphism and interfaces | Product summaries and the `Discountable` contract |
| 6 | Exceptions | `ProductNotFoundException` and a JSON 404 response for missing products |
| 7 | Spring IoC and dependency injection | Constructor injection and a `ProductRepository` interface backed by `InMemoryProductRepository` |
| 8 | Testing and code quality | Product and repository unit tests, isolated service tests with Mockito, MockMvc controller tests, and JaCoCo coverage |

### Product endpoints

Products are kept in a map in `InMemoryProductRepository`. Every restart restores the two seed products (the Clean Code e-book and iPhone); products added through the API last until the app stops.

| Method | Path | What it does |
|---|---|---|
| GET | `/products` | Returns all products |
| GET | `/products/{id}` | Returns one product by id |
| POST | `/products` | Saves a digital product. For a new product, omit `id` so the repository assigns it; send `name`, `price`, `downloadURL` and `fileSizeMB` |
| DELETE | `/products/{id}` | Deletes a product by id |
| GET | `/products/search?name=...` | Returns products whose name contains the text |
| GET | `/products/summaries` | Returns summaries using the concrete product implementations |

Fetching or deleting a missing product returns HTTP 404 with a JSON body containing `status`, `error` and `message`.

### Project structure

```
src/main/java/uk/ac/westminster/products_api/
    Product.java                   abstract product model
    DigitalProduct.java            digital product behaviour
    PhysicalProduct.java           physical product behaviour
    ProductService.java            business operations (no storage field or HTTP code)
    ProductController.java         web requests, constructor-injected service
    ProductNotFoundException.java  missing-product exception
    GlobalExceptionHandler.java    maps that exception to a JSON 404 response
    repository/
        ProductRepository.java          four-method storage contract
        InMemoryProductRepository.java  map, id counter and seed data
docs/uml/
    Product.puml             PlantUML source for the class diagram
    Product.png              the rendered class diagram
DESIGN-NOTES.md               exactly three sentences justifying the refactor
docs/TUTORIAL7-NOTES.md        exercise answers and verification results
```

The controller receives its service through its constructor, and the service receives the `ProductRepository` interface through its constructor. Spring supplies the single `@Repository` implementation at startup. Neither class constructs its own dependency.

## Running it

You need Java and Maven (the Maven wrapper is included).

```
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`. You can also run `ProductsApiApplication` from IntelliJ.

Then open Swagger UI at <http://localhost:8080/swagger-ui.html> to try the endpoints.

## Testing

Run the same command used by the marker:

```powershell
.\mvnw.cmd test
```

The suite has 22 tests: eight product tests, eight service tests, three repository tests, two controller web tests and the original application-context test. ProductServiceTest uses Mockito's `@Mock` and `@InjectMocks`; ProductControllerTest uses `@WebMvcTest` and `@MockitoBean`.

Generate the coverage report with:

```powershell
.\mvnw.cmd verify
```

Open `target/site/jacoco/index.html`. Service line coverage is 100% (18/18 lines), above the guide's 70% target. Coverage measures code execution; the assertions and Mockito verifications check behaviour. The tests revealed and fixed missing validation for negative prices and digital-product discounts outside 0-20%.

[TESTING-NOTES.md](TESTING-NOTES.md) contains the three-sentence justification. [Tutorial 8 exercise notes](docs/TUTORIAL8-NOTES.md) record the warm-up, deliberate failing-test experiments, coverage comparison and exit ticket; [the evidence folder](docs/evidence/tutorial8) contains actual Maven output, screenshots and coverage snapshots.

## Built with

- Java
- Spring Boot
- springdoc OpenAPI (Swagger UI)
- PlantUML for the class diagrams

## Author

K. Sasiru Virajith, Software Engineering student at the University of Westminster through IIT.
