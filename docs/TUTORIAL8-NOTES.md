# Tutorial 8 exercise notes

The Week 8 implementation and evidence are local working-tree changes. No files were staged, committed or pushed, as requested. The optional controller stretch task is included. Pair discussions and recording the coursework demo remain classroom/report activities; no partner discussion or demo recording is claimed here.

## Environment and setup (task 3)

The existing ProductsApiApplicationTests passed before changes. The running application returned the original e-book and iPhone seeds from GET /products and HTTP 404 with a JSON error body from GET /products/999. The existing test-scoped spring-boot-starter-webmvc-test dependency supplies the JUnit Jupiter, Mockito and MockMvc APIs; no separate dependencies for those libraries were added.

Tests use the existing service method names getAllProducts and getProductById, as the guide permits. Test classes are under src/test/java in the packages of their production classes.

## Activity 0 - can the test detect the relevant bug? (tasks 1-2)

| Row | Example | Can it detect the intended behaviour changing? | Reason |
|---|---|---|---|
| 1 | assertEquals(p, p) | No | Comparing a returned object with itself does not check which object should have been returned. |
| 2 | try/catch around the missing lookup | No | Both throwing the caught exception and returning normally complete the test successfully. |
| 3 | assertThrows for the missing lookup | Yes | It fails if the lookup stops throwing ProductNotFoundException or throws the wrong exception. |
| 4 | Call the list method with no assertion | No useful result check | It does not check the list's contents or size. |
| 5 | assertNotNull on the existing lookup | Yes, but weakly | It detects a null result, but the wrong non-null product still passes. |
| 6 | Call the stubbed repository directly and check its result | No service check | It bypasses ProductService, so changing the service implementation cannot affect this check. |
| 7 | Set the price and check its value with a tolerance | Yes | A setter that ignores the value or stores an incorrect price makes it fail. |

The table evaluates the intended checks, rather than claiming that unexpected exceptions can never fail a test: for example, a service call can throw before a self-comparison or assertion-free test completes, and row 6 also calls a real product getter. Those possibilities do not make these examples adequate checks of the intended service behaviour.

Row 2 accepts the absence of the expected exception, whereas row 3 requires it. A marker seeing self-comparisons or swallowed expected exceptions would have no evidence that the claimed result or error behaviour was checked.

## Activity 1 - price rules and red/green (tasks 4-6)

DigitalProductTest checks a price update from 9.99 to 7.49 with tolerance 0.001 and requires IllegalArgumentException for -0.01. The first run against the old code had eight product tests with four failures: negative-price rejection, negative-discount rejection, above-20% discount rejection, and preservation of the discounted price after a rejected discount. The failure excerpt is in evidence/tutorial8/initial-failures.txt.

Product.setPrice now rejects price < 0 before assignment. Changing the condition temporarily to price < -1 made shouldRejectNegativePrice fail with `Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown`. The correct condition was restored and the final tests pass.

## Activity 2 - isolated service and Mockito setup (tasks 7-11)

ProductServiceTest uses @ExtendWith(MockitoExtension.class), @Mock ProductRepository and @InjectMocks ProductService. Mockito creates the service through its Tutorial 7 constructor. The e-book and monitor fixtures are plain domain objects.

`when(repository.findAll()).thenReturn(List.of(ebook, monitor))` means: when the service asks the fake repository for all products, answer with this list. The listing test checks size and first name. The two lookup tests check the existing product's name/price and require ProductNotFoundException for an empty Optional.

Removing @ExtendWith temporarily caused NullPointerException while arranging the mock because `this.repository` was null. Restoring the extension and removing @Mock caused the same null-repository setup failure. Both annotations were restored.

The Mockito extension initializes Mockito's annotated fields for each test, while @Mock identifies the repository field that must receive a fake implementation.

For the temporary shouldPredict test, the recorded prediction was ProductNotFoundException because an unstubbed Optional-returning mock method returns Optional.empty(). The run produced ProductNotFoundException for product 1, confirming the prediction. The temporary test was removed.

## Activity 3 - interactions (tasks 12-14)

shouldSaveNewProduct stubs save, calls the real service, verifies repository.save(notes), and checks the returned product's name. Replacing the service's save delegation with `return product` produced Mockito's `Wanted but not invoked` failure. Returning the same product preserves its name even when nothing was saved, which is why the interaction verification matters. The real save delegation was restored.

The successful-delete test verifies delete(1L) after a found lookup. The missing-delete test uses assertThrows and verify(repository, never()).delete(any()), proving the repository's delete operation is not reached when lookup fails.

## Activity 4 - discount boundaries (tasks 15-17)

The planned discount cases and final tests are:

| Test | Input | Expected result for 9.99 |
|---|---|---|
| shouldApplyDiscountWhenRateIsTenPercent | 0.10 | 8.991 |
| shouldKeepFullPriceWhenDiscountIsZero | 0 | 9.99 |
| shouldApplyDiscountWhenRateIsTwentyPercent | 0.20 | 7.992 |
| shouldRejectDiscountWhenRateIsNegative | -0.01 | IllegalArgumentException |
| shouldRejectDiscountWhenRateExceedsTwentyPercent | 0.21 | IllegalArgumentException |
| shouldKeepDiscountedPriceWhenDiscountIsRejected | 0.21 | Exception and discounted price still 9.99 |

The original DigitalProduct implementation accepted both invalid rates, so the tests found a real missing rule. applyDiscount now checks `rate < 0 || rate > 0.20` and throws `IllegalArgumentException("Discount must be between 0 and 20%")` before changing state.

The adjacent values 0.20 and 0.21 test the actual acceptance boundary. Changing the upper condition temporarily from > to >= made shouldApplyDiscountWhenRateIsTwentyPercent fail, proving the inclusive maximum is checked. The correct condition was restored.

## Activity 5 - coverage and assertion audit (tasks 18-20)

Coverage was measured with JaCoCo through Maven, rather than IntelliJ's coverage runner, so it can be reproduced from this repository. JaCoCo 0.8.16 is configured in pom.xml with prepare-agent and report executions. Run `.\mvnw.cmd verify` and open target/site/jacoco/index.html.

| Class | Before repository/extra service tests | Final line coverage |
|---|---|---|
| ProductService | 10/18 lines = 55.56% | 18/18 lines = 100% |
| InMemoryProductRepository | 10/14 lines = 71.43% | 13/14 lines = 92.86% |

The first coverage run selected DigitalProductTest, ProductServiceTest's six guide tests and ProductsApiApplicationTests. It showed that the mock never exercised the real repository's lookup/delete methods, and this project's extra search/summary service methods were untested.

InMemoryProductRepositoryTest uses a real, fresh repository in @BeforeEach and checks new ID assignment and retrieval, an empty Optional for a missing ID, and deletion of a product known to exist. It checks that a new ID is non-null instead of assuming seed-free storage. Two extra service tests check name filtering and different subtype summaries, bringing service coverage above the guide's 70% target.

All new tests were reviewed for meaningful assertions or Mockito verifications. None compares an object with itself or swallows an expected exception with try/catch. Every one has a concrete regression that would fail it: wrong values or collections, missing expected exceptions, missing save/delete calls, an unexpected delete, absent ID/storage, an undeleted product, wrong HTTP status, or wrong JSON.

Coverage is not proof of complete correctness. The repository's findAll implementation and existing-ID save branch, physical-product discount rules, and controller routes other than the two product lookups remain untested. No additional tests were added merely to chase those percentages.

## Activity 6 - marker command and written justification (tasks 21-22)

The exact Windows wrapper command `.\mvnw.cmd test` completed with BUILD SUCCESS and `Tests run: 22, Failures: 0, Errors: 0, Skipped: 0`. The suite contains eight DigitalProduct tests, eight service tests, three repository tests, two web tests and the original context test. The full Maven build and coverage command also passed.

TESTING-NOTES.md in the project root contains exactly three sentences covering the tested rules, isolation through mocked storage, coverage and remaining gaps.

The evidence folder contains:

- maven-test-results.txt: unmodified output from the marker's command.
- maven-test-results.png: screenshot of that actual output displayed in the browser, including the Results line and BUILD SUCCESS.
- service-coverage.png: screenshot of the actual JaCoCo ProductService report.
- coverage-before.csv and coverage-after.csv: measured class-level coverage snapshots.
- initial-failures.txt: the original product-test failure excerpt.
- experiments.json: results of the six deliberate failing-test experiments.

The screenshot shows the recorded terminal output in a browser; it is not presented as an IntelliJ terminal screenshot. Temporary helpers and complete experiment logs remain under ignored target/tutorial8-checks/. The coursework demo video still needs to show the tests running when that video is recorded.

## Activity 7 - local work only (task 23)

DigitalProductTest.java, ProductServiceTest.java, InMemoryProductRepositoryTest.java, TESTING-NOTES.md, the optional ProductControllerTest.java, validation fixes and evidence are present locally. Staging, committing, pushing and GitHub submission verification were intentionally not performed under the user's explicit instruction.

## Exit ticket

1. when configures a mock's answer before the action; verify checks its recorded calls after the action.
2. A null @Mock field can mean the Mockito extension is missing or the field's @Mock annotation is missing.
3. None of the new tests had a self-comparison, swallowed expected exception or assertion-free result check; the price, discount and save-interaction experiments also demonstrated specific failures.

## Optional stretch task (task 24)

ProductControllerTest uses @WebMvcTest(ProductController.class), @Autowired MockMvc and @MockitoBean ProductService. Its tests check GET /products/1 returns 200 with name E-book and GET /products/99 returns 404 with the real GlobalExceptionHandler's JSON error. Both pass without starting a real HTTP server.
