# Design: assertions 2.0

Status: the 2.0 core of sections 1-13 is implemented on `develop`. Of the revision of 2026-12-10 (sections 0A and
14-18, and the edits marked "rev. 2026-12-10"), work packages 1-3 are implemented: family packages, the module
descriptor and module test, `AssertException`, `ExceptionFactory` and `FailureCarrier`, the lazily created chain
state, the discovered configuration, the collecting mode, error codes and masking, the inline form of the checks,
the collection rules of 14.2, the benchmarks and the allocation test (`docs/benchmarks.md`). Work packages 4-7 are
implemented as well: `build-logic`, `assertions-korea`, `assertions-kotlin`, `assertions-korea-kotlin`,
`assertions-spring-boot` and `assertions-bom` (section 17). 2.0.0 is not released.
Scope: a ground-up rewrite of the code behind the existing name. The library stays `io.github.ones1kk:assertions`, the
entry point stays `Asserts.that(...)`. Source and binary compatibility with 1.0.0 are broken; every break is listed in
`MIGRATION.md` (section 9).

## 0A. Revision 2026-12-10

Three owner decisions change this design. Where an older section disagrees with sections 14-18, the newer section
is right; the older text was edited where the disagreement would mislead.

1. **The library is used in production code**, for runtime precondition and validation checks, in the place of
   Spring's `Assert`, Guava's `Preconditions` or Commons Lang's `Validate`. The first version of this document
   assumed a test assertion library. Consequences: the failure type, the cost of a passing check, a mode that
   collects every violation, error codes and masking of values, and a different roadmap (section 14).
2. **Packages and modules.** The public API is split into family packages under the root
   `io.github.ones1kk.assertion` (section 4.6), and the jar becomes a named module that does not export its
   internals (section 16). Global configuration is part of the core (section 15).
3. **More modules.** `assertions-korea` (domain checks built on the extension API), `assertions-kotlin`,
   `assertions-korea-kotlin`, `assertions-spring-boot`, `assertions-benchmarks` and a BOM (section 17). The order of
   work is section 18.

Sections superseded in part: 2.1, 2.2, 3.2, 4.6, 5.6, 6, 7.2, 8.

What follows the existing repository, and what is new to it:

| Kept from 1.0.0 | New to this repository |
|---|---|
| groupId `io.github.ones1kk`, artifactId `assertions` | Multi-module Gradle build in Kotlin DSL, version catalog |
| Class `Asserts`, method `that`; the failure type name `AssertException` (a `RuntimeException`) | One dependency: the JSpecify annotations |
| The `AbstractXxxAssert<SELF, ACTUAL>` + `XxxAssert` pair as the shape of an assert class | A failure pipeline (`Fact` -> `MessageFormatter` -> failure handler) shared by every assert |
| `as(String, Object...)` with `{}` placeholders | `Representation` as a public extension point |
| The idea of a pluggable message format (`configure(Formattable)`) | A third-party publishing plugin (Central Portal) |
| Apache-2.0 header, English docs | Family packages, a module descriptor, discovered configuration (rev. 2026-12-10) |

## 0. Preconditions

Nothing blocks implementation. Two items must be settled before the first release, because published coordinates and
dependencies cannot be withdrawn.

| # | Precondition | Blocks | State |
|---|---|---|---|
| P1 | Maven Central Portal access: the namespace `io.github.ones1kk` is visible at central.sonatype.com, a Portal user token exists, and a GPG key is available as GitHub secrets. | Release only | Not verified |
| P2 | The owner accepts the consequences of keeping the coordinates (section 2.2): 1.0.0 and 2.0.0 cannot be used side by side in one module, and there is no compatibility layer. | Release only | Open |
| P3 | Package cycles cannot be zero (section 4.6): `asString()` and `asInstanceOf(Class)` on every assert make `core`, `object` and `text` depend on each other. The plan keeps the three packages and forbids every other cycle. If the owner wants zero cycles, the three packages become one (`core`); nothing else in the plan changes. | Work package 1 | Decided here; owner may overrule |
| P4 | Every rule of `assertions-korea` (formats, check digits) is confirmed from an authoritative source before it is implemented; a rule that cannot be confirmed is left out (section 17.2). | Work package 4 | Settled by the owner: rules with only de-facto sources are implemented and marked DE-FACTO in `assertions-korea/RULES.md`; de-facto check digits are separate opt-in checks; rules with no source are left out |
| P5 | Default for values in messages: shown (as today) or masked (section 14.4). The plan keeps "shown" and makes masking one setting. | Work package 2 | Decided here; owner may overrule |

## 1. Why a rewrite

The 1.0.0 code has 198 main source files for about 25 asserted types. Its main entry point does not compile for collections,
arrays and maps; numeric logic goes through `double`; failures are `RuntimeException`; nulls throw
`NullPointerException`; the build does not run on current JDKs (review: 1 critical, 8 high, 13 medium findings). The
structure causes the defects: five files per type, 73 interfaces of which about 46 have exactly one implementation,
numeric code copy-pasted six times, and no single place where a failure is built.

Goals, in priority order (rev. 2026-12-10: goals 4-6 are new or changed for production use):

1. Checks are correct and type-check through the public entry point.
2. Every failure message shows what was expected and what the value was, without effort from the user.
3. No surprises from `null`, `NaN`, signed zero, or numbers above 2^53.
4. A failure is something production code can handle: a `RuntimeException` of the caller's choice that carries a
   code and the facts as data, and never the checked values as objects (section 14.1).
5. A passing check costs close to a hand-written `if`: no allocation other than the assert object (section 14.2).
6. Users can add checks for their own types that behave exactly like the built-in ones: same chaining, same
   description handling, same message layout, same failure modes. `assertions-korea` is built this way, from
   another module, and proves it (section 17.2).
7. Breadth follows what validation code needs. Parity with AssertJ is no longer a goal (section 6.5).

## 2. Identity, coordinates and migration

### 2.1 Decisions

| Thing | 1.0.0 | 2.0 | Reason |
|---|---|---|---|
| groupId / artifactId | `io.github.ones1kk` / `assertions` | unchanged | Owner requirement. Releases up to 1.0.0 exist under these coordinates (git tags 0.0.2 to 1.0.0); 2.0.0 is the next version of the same artifact. |
| Version | 1.0.0 | 2.0.0 | Breaking release of the same artifact. |
| Root package | `io.github.ones1kk.assertion.core` | `io.github.ones1kk.assertion` (rev. 2026-12-10) | See 2.2 and 4.6. `Asserts` moves one package up; `...core` keeps `AbstractAssert`. |
| Entry point | `Asserts.that(x)` (+ duplicate `AssertsForType`) | `Asserts.that(x)` | Owner requirement. `AssertsForType` is removed. |
| Related entry methods | none | `thatThrownBy`, `thatCode`, `thatExceptionOfType`, `catchThrowable`, `thatObject`, `thatComparable`, `thatIterable`, `thatCharSequence` | All start with `that`, so `Asserts.` completion lists them together and none collides with JUnit or AssertJ static imports. |
| Module names | one project | `assertions-core` (publishes `assertions`), `assertions-korea`, `assertions-kotlin`, `assertions-korea-kotlin`, `assertions-spring-boot`, `assertions-bom`; `assertions-benchmarks` is not published | Sections 3.2 and 17. |
| Kotlin package (later) | — | `io.github.ones1kk.assertion.kotlin` | One package root per module, so the modules never split a package (required by JPMS). |
| Sub-packages | 40, one per JDK type | 14: one per family, plus `message`, `failure`, `config`, `internal` (rev. 2026-12-10) | Section 4.6. |
| Failure type | `AssertException` (RuntimeException) | `io.github.ones1kk.assertion.failure.AssertException` (RuntimeException), or the exception the caller configures (rev. 2026-12-10) | Sections 5.6 and 14.1. |
| Tolerance | `Offset.offset(x)`, `Double` percentage | `Asserts.within(x)`, `byLessThan(x)`, `withinPercentage(p)` returning `Tolerance` | Reads as a sentence: `isCloseTo(10, within(2))`. One non-generic class replaces two generic ones. |

### 2.2 Can the package stay? It could; the owner chose to split it

Rev. 2026-12-10: the owner decided to organize the API by packages (section 4.6), so `Asserts` moves from
`io.github.ones1kk.assertion.core` to `io.github.ones1kk.assertion` and every 1.0.0 test file changes one import.
Compatibility with 1.0.0 has low priority (the owner may abandon 1.x). The reasoning below explains why the
coordinates stay and why there is no coexistence; its conclusion about keeping the package no longer applies.

What decided it at the time: whether a different package would buy anything once the coordinates stay the same.

- Build tools treat `io.github.ones1kk:assertions` as one artifact. Gradle resolves 1.0.0 and 2.0.0 to the higher
  version, Maven to the nearest one. The two versions can never be on one classpath through dependency management,
  whatever the package is. Coexistence is already given up by keeping the coordinates.
- With coexistence gone, a new package only adds cost: every import in every user test changes, for nothing.
- Keeping the package and `Asserts.that` means a 1.0.0 test file keeps its imports, and every chain that uses only
  unchanged method names (`isEqualTo`, `isNull`, `isPositive`, `isBefore`, `hasSize`, ...) recompiles untouched.

The alternative that does allow coexistence is new coordinates plus a new package (the first draft of this design).
It contradicts the requirement to keep the name, so it is not chosen. Revisit only if a user reports that they must
run both versions in one module.

### 2.3 What migration looks like, stated plainly

- **All at once per module.** A Gradle or Maven module is on 1.0.0 or on 2.0.0. A multi-module project can move one
  module at a time, because each module has its own test classpath.
- **No compatibility layer.** The old type names in sub-packages (`...core.lang.number.longs.LongAssert`,
  `...core.feature.Offset`, `...core.description.formatter.Formattable`) do not exist in 2.0. Code that only chains
  from `Asserts.that(...)` is affected only where a method was renamed or removed; code that imports assert classes
  by name must fix the imports (`...number.LongAssert`), and the import of `Asserts` loses `.core`.
- **Compile errors are the safe breaks.** Renamed and removed methods fail to compile and are listed with their
  replacement in `MIGRATION.md`.
- **Silent breaks are the dangerous ones.** These compile unchanged and behave differently. They are listed first in
  `MIGRATION.md` and in the 2.0.0 release notes:
  1. `as(...)` no longer replaces the failure message; it prefixes it. The 1.0.0 behavior is `withFailMessage(...)`.
  2. A null actual fails. In 1.0.0 `isEmpty()` and `isBlank()` passed for a null string and `isEmpty()` passed for a
     null array.
  3. Percentage closeness is relative to `expected`, not `actual`.
  4. `NaN` fails every ordering and sign assertion; it passed `isPositive()` and `isGreaterThan(x)` in 1.0.0.
  5. Arrays are equal by content in `isEqualTo`.
  6. Rev. 2026-12-10: this break is withdrawn. Failures are again `AssertException`, a `RuntimeException`, in a
     new package (`...failure`); `catch (AssertException e)` needs a new import and nothing else.
- **Transitive upgrades.** If some library a user depends on was compiled against 1.0.0, dependency resolution will
  hand it the 2.0.0 jar and it will fail at run time with `NoSuchMethodError`. No such library is known; an
  assertion library is a test-scope dependency and is rarely exposed transitively. Not verified (section 11).
- **1.0.x** receives no further releases.
- Java 11 users cannot upgrade (section 3.1).

### 2.4 Naming conventions

- Assert classes: `<Type>Assert`, public and final. `Abstract<Family>Assert` for a base class (section 4.3 says when
  a family gets one). No `Xxxs`, `XxxAssertion`, `XxxsAssertion`, `XxxImpl`.
- No class reuses a JDK simple name (`Objects`, `Arrays`, `Collections`, `Files`, `Comparable`).
- Methods:
  - State: `isXxx` / `isNotXxx`. Properties: `hasXxx` / `hasNoXxx`. Content: `contains...` / `doesNotContain...`;
    third-person verbs for the rest (`startsWith`, `matches`, `exists`).
  - Size is always called "size" and always takes a number: `hasSizeGreaterThan(int)`, never a second collection
    whose size is used silently. The one exception is the explicit `hasSameSizeAs(other)`. Strings have "length".
  - Names say what they check: `isNotEmpty` (not `isNotNullOrNotEmpty`), `containsKeys(K...)` (not
    `containsAllKey(Map)`).
- Where an established name exists in the Java testing vocabulary it is used unchanged (`isEqualToIgnoringCase`,
  `containsExactlyInAnyOrder`, `usingRecursiveComparison`). This is what "AssertJ-level" means for names.
- One name per check. AssertJ's aliases (`isNotPresent`/`isEmpty`, `offset`/`within`, `overridingErrorMessage`/
  `withFailMessage`) are not duplicated. The single exception is `as` / `describedAs`, because `as` is a keyword in
  Kotlin (section 7).
- A parameter that takes a lambda is the last parameter, so Kotlin callers can use trailing-lambda syntax:
  `matches(String description, Predicate condition)`, `returns(expected, extractor)`.

## 3. Platform and build

Versions were checked on 2026-12-09 against the listed sources.

| Item | Decision | Source |
|---|---|---|
| Java baseline (consumers) | **17** | 3.1 |
| JDK used to compile | 21 (toolchain), `--release 17` | https://docs.gradle.org/current/userguide/toolchains.html |
| Gradle | **9.9.3**, Kotlin DSL, version catalog `gradle/libs.versions.toml` | https://services.gradle.org/versions/current |
| Layout | Multi-module: root (no code) + `assertions-core` | 3.2 |
| Test framework | JUnit **6.1.3** (`org.junit:junit-bom`), Jupiter only | https://repo1.maven.org/maven2/org/junit/junit-bom/maven-metadata.xml |
| Coverage | JaCoCo **0.8.16** | https://www.jacoco.org/jacoco/trunk/doc/changes.html |
| Dependency (api) | `org.jspecify:jspecify:1.0.0`, annotations only; the only dependency (opentest4j is removed, rev. 2026-12-10) | 3.3, 14.1 |
| Module system | `module-info.java`, module `io.github.ones1kk.assertion` | 16 |
| Kotlin (later modules) | **2.5.0** (latest on Maven Central, 2026-12-02) | 17.3 |
| Spring Boot (later module) | **4.2.0**: Java 17 or later, Spring Framework 7.1.0 | 17.4 |
| Benchmarks | JMH **1.37**, without a Gradle plugin | 17.5 |
| Publishing | `com.vanniktech.maven.publish` **0.37.0** to the Central Portal | https://vanniktech.github.io/gradle-maven-publish-plugin/central/ |
| Toolchain provisioning | `org.gradle.toolchains.foojay-resolver-convention` 1.0.0 | Gradle toolchains guide |
| CI | GitHub Actions, test matrix 17 / 21 / 25 | 3.5 |

A throwaway project with this layout was built on Gradle 9.9.3 / Corretto 21.0.7 with the configuration cache on:
`build`, `publishToMavenLocal` and `test -PtestJdk=17` succeeded for `assertions-core`; a second module written in
Kotlin 2.5.0 compiled against it and its published POM depends on `...:assertions`, not `...:assertions-core`.

### 3.1 Java 17

Unchanged from the first draft. An assertion library runs inside the consumer's test JVM; JUnit 6 and Gradle 9 both
require 17, so a project on current tooling can still test on 17, and a 21 baseline would shut it out for one tidier
`switch`. Java 11 is dropped: JUnit 6 cannot run there. Tests run on 21 by default and on another JDK with
`-PtestJdk=<n>`. Revisit when JUnit raises its baseline.

### 3.2 Modules

```
assertions/                         rootProject.name = "assertions-root" (not published)
├─ settings.gradle.kts, build.gradle.kts, gradle.properties, gradle/libs.versions.toml
├─ build-logic/                     convention plugins (from work package 4)
├─ assertions-core/                 publishes io.github.ones1kk:assertions
├─ assertions-korea/                publishes ...:assertions-korea                (section 17.2)
├─ assertions-kotlin/               publishes ...:assertions-kotlin               (sections 7, 17.3)
├─ assertions-korea-kotlin/         publishes ...:assertions-korea-kotlin         (section 17.3)
├─ assertions-spring-boot/          publishes ...:assertions-spring-boot          (section 17.4)
├─ assertions-bom/                  publishes ...:assertions-bom                  (section 17.6)
└─ assertions-benchmarks/           not published                                 (section 17.5)
```

Rev. 2026-12-10: `assertions-junit-jupiter` is dropped (section 6.5).

- The core module's directory and Gradle project are named `assertions-core`; its artifactId is set to `assertions`.
  The directory name says what the module is next to its siblings; the artifactId is the one users already have.
- The root project is named `assertions-root` so that no Gradle project shares the identity
  `io.github.ones1kk:assertions` with the published artifact.
- All modules share one version, set in `gradle.properties`.
- **Version catalog: yes.** The first draft said "no catalog until a second module appears". A second and third
  module are now planned, and the catalog is one file.
- **Convention plugins: not yet.** With one module, a `build-logic` build would be a layer with one user. The shared
  configuration (toolchain, `--release 17`, lint flags, JaCoCo, publishing POM) moves into convention plugins in the
  work package that adds the second published module (`assertions-korea`, work package 4).
- Compiler flags for main sources: `-Xlint:all -Werror`.
- Rev. 2026-12-10: `module-info.java` replaces the `Automatic-Module-Name` entry (section 16).

### 3.3 JSpecify

Every package is `@NullMarked` (each has a `package-info.java`); every parameter and return type that may be null is `@Nullable`. This is done now
because of the Kotlin release (section 7): Kotlin reads these annotations and turns them into real nullable and
non-null types, which is what makes `that(nullableInt)` pick the wrapper overload and `that(5)` the primitive one.

Scope `api`: annotations on public signatures should be resolvable by consumers. JUnit Jupiter 6.1.3 declares the
same artifact at the same version with compile scope, so it is already on the classpath of every JUnit 6 project.
The jar is 4 KB and has no dependencies.

### 3.4 Publishing

Unchanged from the first draft except for the coordinates. OSSRH was shut down on 2025-06-30
(https://central.sonatype.org/pages/ossrh-eol/), so the existing nexus-plugin setup cannot publish.
`com.vanniktech.maven.publish` publishes `components["java"]` with sources and javadoc jars through the Central
Portal API (https://central.sonatype.org/publish/publish-portal-gradle/ lists it among the community plugins; there
is no official one).

- Coordinates: `io.github.ones1kk:assertions:2.0.0`. Working version `2.0.0-SNAPSHOT`.
- `./gradlew publishToMavenCentral` uploads a deployment that the owner releases by hand in the Portal. Rev.
  2026-12-10: the release workflow runs `publishAndReleaseToMavenCentral`, which also releases it (documented at
  https://vanniktech.github.io/gradle-maven-publish-plugin/central/; not run here).
- Signing is enabled only when `signingInMemoryKey` is present, so `publishToMavenLocal` works without a key.

### 3.5 Coverage and CI

- JaCoCo: `check` depends on `jacocoTestCoverageVerification`, line 0.90, branch 0.85 (1.0.0 measured 80.2% / 78.8%
  under a gate with no minimum).
- `build.yml`: push to `master` and `develop`, every pull request. Matrix `java: [17, 21, 25]`; compilation is always
  on 21, only the test JVM varies. The 21 job uploads `assertions-core/build/reports/jacoco/test/jacocoTestReport.xml`
  to Codecov.
- `release.yml`: on a tag `X.Y.Z`, `./gradlew build publishToMavenCentral -Pversion=<tag>`.
- `codeql.yml`: kept, action versions raised.

## 4. Architecture

### 4.1 One pipeline for every failure

```
Asserts.that(actual)                    static factory: one constructor call per overload
   └─ XxxAssert                         holds actual and the chain's context
        ├─ assertion method             expect(condition, facts...)      <- the only thing an assertion writes
        ├─ Fact[]                       label + raw value; nothing is rendered while assertions pass
        ├─ Representation               value -> text            (per chain, or the process default)
        ├─ MessageFormatter             description + facts -> message   (per chain, or the process default)
        ├─ Failure                      code, description, message, facts as text; no reference to a checked value
        ├─ FailureHandler               throw now | collect (Asserts.collect / checkAll, section 14.3)
        └─ ExceptionFactory             Failure -> RuntimeException      (per chain, or the process default)
```

Rev. 2026-12-10: the last three lines replace `AssertionFailedError` and the soft-assertion and assumption modes.

Every built-in and every user-written assertion goes down this path. That is what makes the cross-cutting features
uniform: a description, a custom representation, a message override, a custom formatter and, from 2.1, soft mode all
work on a user's `MoneyAssert` without the user doing anything.

The 1.0.0 code had the opposite shape: 21 `*ErrorMessage` builder classes, each assert calling
its own, a formatter consulted only when `as()` had been called, and `throw` statements spread over the verifier
classes.

### 4.2 Type hierarchy (2.0.0)

```
AbstractAssert<SELF, A>
├─ AbstractObjectAssert<SELF, A>                 extracting
│  └─ ObjectAssert<T>                            fallback for any type
├─ BooleanAssert
├─ AbstractComparableAssert<SELF, A>             ordering
│  ├─ ComparableAssert<A>                        any Comparable: enums, Duration, YearMonth, UUID, ...
│  ├─ CharacterAssert
│  └─ AbstractNumberAssert<SELF, A>              sign, zero, closeness (exact arithmetic)
│     ├─ AbstractIntegralAssert<SELF, A>         parity; long overloads
│     │  └─ ByteAssert, ShortAssert, IntegerAssert, LongAssert, BigIntegerAssert
│     ├─ AbstractFloatingPointAssert<SELF, A>    NaN rules; double overloads
│     │  └─ FloatAssert, DoubleAssert
│     └─ BigDecimalAssert
├─ AbstractCharSequenceAssert<SELF, A>
│  └─ StringAssert, CharSequenceAssert
├─ AbstractElementsAssert<SELF, A, E>            size, content, order, predicates, navigation, extracting
│  ├─ AbstractIterableAssert<SELF, A, E>
│  │  └─ IterableAssert<E>, CollectionAssert<E>, ListAssert<E>
│  ├─ ObjectArrayAssert<E>
│  └─ AbstractPrimitiveArrayAssert<SELF, A, E>
│     └─ BooleanArrayAssert, ByteArrayAssert, CharArrayAssert, ShortArrayAssert,
│        IntArrayAssert, LongArrayAssert, FloatArrayAssert, DoubleArrayAssert
├─ AbstractMapAssert<SELF, A, K, V>
│  └─ MapAssert<K, V>
├─ OptionalAssert<T>, OptionalIntAssert, OptionalLongAssert, OptionalDoubleAssert
├─ AbstractThrowableAssert<SELF, A>
│  └─ ThrowableAssert<T>
├─ AbstractTemporalAssert<SELF, T>               before / after on the time-line
│  ├─ LocalDateAssert, YearAssert, MonthAssert, MonthDayAssert
│  └─ AbstractTimeBasedAssert<SELF, T>           closeness by Duration
│     └─ InstantAssert, LocalDateTimeAssert, LocalTimeAssert, ZonedDateTimeAssert, OffsetDateTimeAssert
├─ AbstractPathAssert<SELF, A>
│  └─ PathAssert, FileAssert
├─ ClassAssert
└─ AbstractUriAssert<SELF, A>
   └─ UriAssert, UrlAssert
```

Other public types: `Asserts`, `AssertFactory`, `ThrowingRunnable`, `ThrowingConsumer`, `Tolerance`, `Tuple`,
`ThrowableTypeAssert`; in `message`: `Fact`, `Representation`, `StandardRepresentation`, `MessageFormatter`; new in
rev. 2026-12-10: `failure.AssertException`, `failure.Failure`, `failure.ExceptionFactory`,
`config.AssertionsConfiguration`.

73 public types before the revision, 77 after work package 1 (1.0.0: 198 files for a quarter of the coverage). The
count is not a goal; the rule in 4.3 is. The package of each type is in section 4.6.

### 4.3 Where each abstraction earns its keep

The rule for a class: **a family gets an abstract base when the library itself has two or more leaves under it, or
when it is a documented base for user types.** Otherwise the assert is one final class.
The rule for an interface: **it exists only where callers are meant to pass their own implementation.** No interface
describes a class that implements it.

| Abstraction | Leaves in 2.0 | What it removes or enables |
|---|---|---|
| `AbstractAssert<SELF, A>` | all | Chain state, the failure pipeline, the common assertions, the extension API. The only place with an unchecked cast (`self()`) and the only place that builds a failure. |
| Final leaf `XxxAssert` | — | Closes the `SELF` recursion and fixes `A`. A leaf has a constructor and, at most, methods that exist for that one type. It contains no shared logic. This is the price of self-types and the reason leaves look empty. |
| `AbstractObjectAssert` | 1 + user types | `extracting`. Becomes the home of field/property assertions and recursive comparison in 2.2. The base for user domain-object asserts. |
| `AbstractComparableAssert` | 3 direct | Eight ordering methods written once. Base for user value types that are `Comparable`. |
| `AbstractNumberAssert` | 8 | Sign, zero and closeness once, in exact `BigDecimal` arithmetic. Replaces twelve copy-pasted files of about 290 lines each (six numeric families) in which the arithmetic was wrong. |
| `AbstractIntegralAssert` | 5 | Parity, and one set of `long` overloads so literals widen (`that(5L).isGreaterThan(3)`). Because the overloads live here, the five leaves have no methods at all. |
| `AbstractFloatingPointAssert` | 2 | The NaN rule in one place, and one set of `double` overloads. |
| `AbstractCharSequenceAssert` | 2 | Thirty text methods once for `String` and every other `CharSequence`. |
| `AbstractElementsAssert` | 12 | About 55 methods implemented once for iterables, object arrays and primitive arrays. A subclass supplies `elements(actual)` and nothing else. AssertJ implements the same methods separately for iterables, object arrays and each primitive array. |
| `AbstractIterableAssert` | 3 + user types | One `elements()` for everything `Iterable`. Base for user collection asserts. |
| `AbstractPrimitiveArrayAssert` | 8 | One boxed view for eight array types; the leaves have no methods. Library-internal (package-private constructor). |
| `AbstractMapAssert` | 1 + user types | A single leaf, kept abstract because map-like domain types (headers, attributes) are a real extension case. |
| `AbstractThrowableAssert` | 1 + user types | A single leaf, kept abstract for user exception asserts (`hasErrorCode`). |
| `AbstractTemporalAssert` | 4 direct | Before/after once; the comparator is a constructor argument, which is how zoned and offset date-times get time-line order without their own code. |
| `AbstractTimeBasedAssert` | 5 | Closeness by `Duration` once, only for types where `Duration.between` is defined. |
| `AbstractPathAssert` | 2 | `Path` and `File` share every check through `path(actual)` while `actual` keeps its own type, so `that(file).isEqualTo(otherFile)` compares files. |
| `AbstractUriAssert` | 2 | `URI` and `URL` share the component checks through six getters. Library-internal. |
| `Representation` (interface) | 1 built-in | Extension point: how values print. |
| `MessageFormatter` (interface) | 1 built-in | Extension point: how a message is laid out. The corrected successor of 1.0.0 `Formattable`: it always applies and it sees every fact. |
| `AssertFactory`, `ThrowingRunnable`, `ThrowingConsumer` (interfaces) | — | Lambda and method-reference targets. |
| `FailureHandler` (interface in the non-exported `internal` package) | throw; collect | The seam for the collecting mode (section 14.3). Not API. The contract "a failure may not throw" is exercised by every check in the test suite. |

Single final classes without a base: `BooleanAssert`, `ClassAssert`, the four optional asserts. Nobody extends
them; a user who wants more for `Boolean` extends `AbstractAssert<X, Boolean>`.

Removed and not coming back:

| 1.0.0 layer | Why it added nothing |
|---|---|
| `Asserts` -> `AssertsForType` | Two facades with identical signatures. |
| `XxxAssertion` interfaces (about 46 with one implementation) | Mirrors of one class each. |
| `Xxxs` verifier objects and their `XxxsAssertion` interfaces | A stateless object created per call to hold the method bodies of the assert class. |
| `feature/*` (`ComparableLanguageImpl`, `CollectionContainableImpl`, `Measurable`, ...) | Wrappers around `compareTo`, `contains` and `size()`. |
| `message/*ErrorMessage` (21 classes) | Replaced by facts stated at the assertion. |
| `AssertionsInfo`, `ErrorMessageInfo`, `Configurable`, `Description` | One private context object inside `AbstractAssert`. |

### 4.4 Extension points

The complete guide with compiled examples is `docs/EXTENDING.md` (section 9). The contracts:

**1. A custom assert class.** Extend the base of the family the type belongs to.

```java
public final class MoneyAssert extends AbstractComparableAssert<MoneyAssert, Money> {
    public MoneyAssert(Money actual) { super(actual); }

    public MoneyAssert hasCurrency(String code) {
        return expectValue("currency", code, Money::currency);
    }
    public MoneyAssert isRound() {
        return expect(m -> m.amount() % 100 == 0, Fact.statement("expected a round amount"));
    }
}
```

```
[order 7]
expected currency: "USD"
actual currency  : "KRW"
but was          : Money[amount=5, currency=KRW]
```

The protected API of `AbstractAssert`, all of it:

| Member | Contract |
|---|---|
| `actual` | The value; may be null. |
| `self()` | `this` as `SELF`. |
| `expect(condition, facts...)` | Fails with the facts plus `but was` unless `actual` is non-null and satisfies the condition. The condition never sees null. |
| `expect(condition, expectation, diagnostics)` | Same; `diagnostics` computes extra facts from the non-null actual and runs only on failure. |
| `expectValue(what, expected, extractor)` | Fails unless `extractor(actual)` equals `expected`. Produces `expected <what>` / `actual <what>` / `but was` and an error that IDEs can diff. Most "has property X" assertions are this one line. |
| `fail(facts...)`, `failComparing(expected, actualValue, facts...)` | Unconditional failure. **May return normally** when failures are collected, so the caller writes `return fail(...)`. |
| `derive(value, factory)` | A new assert on another value that inherits description, representation, formatter and failure mode. |
| `navigate(precondition, step, factory, facts...)` | `derive` with a precondition (`first()` needs a non-empty group). If the precondition fails in a collecting mode, the returned assert is marked skipped and its assertions do nothing, so one cause yields one failure. |
| `areEqual(a, b)` | The equality of this chain (5.1). Always used instead of `equals`, so that comparator support changes one method. |
| `shownActual()` (rev. 2026-12-10) | Overridable. The value printed after `but was`; the default is `actual`. A domain assert returns a masked form here (`900101-1******`); element asserts return their snapshot. |
| `failureCause()` (rev. 2026-12-10) | Overridable. The cause attached to the exception of every failure; the default is none. Throwable asserts return the asserted throwable. |
| `failWithCode(code, facts...)` (work package 2) | As `fail`, with a default error code that `withCode(...)` on the chain overrides (section 14.4). |

An assertion written with `expect` or `expectValue` cannot throw `NullPointerException` on a null actual, cannot
forget the description, and cannot bypass the collecting mode. Rev. 2026-12-10: both allocate on every call (a
lambda and the facts), so code on a hot path writes the check inline and calls `fail` only when it fails
(section 14.2); that form must test `actual` for null itself.

Bases with a hook: `AbstractElementsAssert.elements(actual)` (a container that is not `Iterable` gets all group
assertions from this one method), `AbstractPathAssert.path(actual)`, `AbstractNumberAssert.toBigDecimal(value)`
(for a `Number` type whose `toString()` is not a plain decimal), and, rev. 2026-12-10,
`AbstractComparableAssert.compare(a, b)` and `unordered(value)` (the order used by every ordering assertion, and the
values that have no place in it, such as NaN; `checkArgument(value, name)` is the final helper that rejects a null or
unordered argument). The last three were package-private; the number bases override them from another package now.

**2. Using a custom assert.** A static factory of the user's own (`MoneyAssert.assertThat(m)`), or
`Asserts.that(m, MoneyAssert::new)`, which is the form that soft assertions will mirror. `AssertFactory` is also
what navigation methods accept: `that(list).first(MoneyAssert::new)`, `that(obj).asInstanceOf(String.class,
Asserts::that)`, `that(optional).value(Asserts::that)`. `Asserts::that` works as a factory because the compiler
selects the overload from the value type; no table of factory constants is needed for non-generic types.

**3. Value representation.** `Representation` is `String toStringOf(Object)`. `StandardRepresentation` is immutable;
`Representation.standard().withType(Money.class, m -> m.amount() + " " + m.currency())` returns a copy with one more
rule, applied before the built-in ones and also to values nested in collections, maps, arrays and optionals. Scope:
`withRepresentation(r)` for one chain, `Asserts.setDefaultRepresentation(r)` for the process.

**4. Message layout.** `MessageFormatter` is `String format(description, facts, representation)`. The standard
formatter produces the layout of section 5.7. Scope: `withMessageFormatter(f)` per chain,
`Asserts.setDefaultMessageFormatter(f)` for the process. 1.0.0 `configure(Formattable)` maps to this.

**5. Not extension points.** `Asserts` cannot be subclassed (users define their own entry class next to it).
The failure handler and everything else in `io.github.ones1kk.assertion.internal` are not API (section 16 says what
protects them). The URI getters stay package-private.

**6. Exception type (rev. 2026-12-10).** `ExceptionFactory` is `RuntimeException create(Failure, cause)`. Scope:
`withExceptionFactory(f)` or `withException(IllegalArgumentException::new)` for one chain,
`Asserts.setDefaultExceptionFactory(f)` or a discovered configuration for the process (sections 14.1, 15).

### 4.5 Generics and overload resolution

Rules:

- Every fluent method returns `SELF`.
- Factory methods never return wildcard types (the 1.0.0 defect C1).
- Element and key/value parameters are typed (`contains(E...)`, `containsKey(K)`), so `that(listOfLong).contains(1)`
  is a compile error instead of a run-time failure. Generic varargs methods are `final` with `@SafeVarargs`.
- `actual` keeps its static type: `that(List)` gives `A = List<? extends E>`, so `matches(l -> l.get(0)...)` sees a
  list. This is why `IterableAssert`, `CollectionAssert` and `ListAssert` are three leaves.
- A wildcard-typed actual needs a type argument for typed methods:
  `Asserts.<Number>that(numbers).contains(1, 2L)` for a `List<? extends Number>`. Untyped methods (`hasSize`,
  `allMatch`) work without it.
- Number literals widen through the `long` / `double` overloads of the two number bases.

| Argument of `that(...)` | Result |
|---|---|
| `boolean`/`Boolean`, `byte`/`Byte`, `short`/`Short`, `int`/`Integer`, `long`/`Long`, `float`/`Float`, `double`/`Double`, `char`/`Character` | `BooleanAssert` ... `CharacterAssert` |
| `BigInteger`, `BigDecimal` | `BigIntegerAssert`, `BigDecimalAssert` |
| `String` / `CharSequence`, `StringBuilder`, `StringBuffer` | `StringAssert` / `CharSequenceAssert` |
| `List` / `Collection` (sets, queues) / other `Iterable` | `ListAssert<E>` / `CollectionAssert<E>` / `IterableAssert<E>` |
| `E[]` / `int[]`, `long[]`, ... | `ObjectArrayAssert<E>` / `IntArrayAssert`, `LongArrayAssert`, ... |
| `Map` | `MapAssert<K, V>` |
| `Optional`, `OptionalInt`, `OptionalLong`, `OptionalDouble` | the four optional asserts |
| any `Throwable` | `ThrowableAssert<T>` |
| `Instant`, `LocalDate`, `LocalDateTime`, `LocalTime`, `ZonedDateTime`, `OffsetDateTime`, `Year`, `Month`, `MonthDay` | one assert each |
| `Path`, `File`, `Class`, `URI`, `URL` | `PathAssert`, `FileAssert`, `ClassAssert`, `UriAssert`, `UrlAssert` |
| enums, `Duration`, `YearMonth`, `UUID`, any other `Comparable` | `ComparableAssert<T>` |
| records, `Thread`, anything else | `ObjectAssert<T>` |
| `null` literal | compile error (ambiguous): `thatObject(null)` |
| a type matching two families (a user type that is `Comparable` and `Iterable`, a `Comparable` exception, `CharBuffer`) | compile error (ambiguous): `thatObject`, `thatComparable`, `thatIterable`, `thatCharSequence` |

Explicit overloads exist for the JDK types that match two families: `Path` (`Iterable` and `Comparable`), `File`,
`URI`, `StringBuilder`, `StringBuffer`, `Month`, `Year`, `MonthDay` and the date-time classes (all `Comparable`).

Verified: a stub with every public signature of 2.0.0 (74 types) compiles with
`javac --release 17 -Xlint:all -Werror`; a usage file confirms each row above, the chains that failed in 1.0.0, and
`Asserts::that` as a factory; nine negative files confirm the compile errors; four custom assert classes in another
package compile against the protected API; a run confirms the pipeline of 4.1 including a collecting handler.
Probe: section 12.

### 4.6 Packages and visibility

Rev. 2026-12-10. The first version kept every assert class in one package so that helpers and hooks could stay
package-private. The owner decided to organize by packages and by a module descriptor instead: users find a type by
its family, and the module system, not package-private visibility, keeps the internals out of reach (section 16).

Root: `io.github.ones1kk.assertion`. Fifteen packages in five layers:

| Layer | Package | Contents |
|---|---|---|
| 4 facade | (root) | `Asserts`; from work package 2 also `Validation` |
| 3 asserts | `.core` | `AbstractAssert`, `AssertFactory`, `ThrowingConsumer`, `ThrowingRunnable` |
| 3 | `.object` | `AbstractObjectAssert`, `ObjectAssert` |
| 3 | `.lang` | `AbstractComparableAssert`, `ComparableAssert`, `BooleanAssert`, `CharacterAssert`, `ClassAssert` |
| 3 | `.text` | `AbstractCharSequenceAssert`, `CharSequenceAssert`, `StringAssert` |
| 3 | `.number` | `AbstractNumberAssert`, `AbstractIntegralAssert`, `AbstractFloatingPointAssert`, the eight number asserts, `Tolerance` |
| 3 | `.collection` | `AbstractElementsAssert`, `AbstractIterableAssert`, `IterableAssert`, `CollectionAssert`, `ListAssert`, `ObjectArrayAssert`, `AbstractPrimitiveArrayAssert`, the eight primitive array asserts, `AbstractMapAssert`, `MapAssert`, `Tuple` |
| 3 | `.optional` | `OptionalAssert`, `OptionalIntAssert`, `OptionalLongAssert`, `OptionalDoubleAssert` |
| 3 | `.time` | `AbstractTemporalAssert`, `AbstractTimeBasedAssert`, the nine `java.time` asserts |
| 3 | `.io` | `AbstractPathAssert`, `PathAssert`, `FileAssert`, `AbstractUriAssert`, `UriAssert`, `UrlAssert` |
| 3 | `.throwable` | `AbstractThrowableAssert`, `ThrowableAssert`, `ThrowableTypeAssert` |
| 2 | `.internal` | `Args`, `Templates`, `Numbers`, `Elements`, `Nested`, `Chain`, `FailureHandler`, `GlobalConfiguration`. Public classes in a package the module does not export |
| 1 | `.config` | `AssertionsConfiguration` (section 15) |
| 0 | `.message` | `Fact`, `Representation`, `StandardRepresentation`, `MessageFormatter` |
| 0 | `.failure` | `AssertException`, `Failure`, `ExceptionFactory`; from work package 2 also `Violations`, `ViolationsException` |

Differences from the split the owner proposed, and why:

| Proposed | Here | Reason |
|---|---|---|
| root holds `Asserts`, `AbstractAssert` and the extension types | root holds only the facade; `AbstractAssert` and the functional interfaces are in `.core` | `Asserts` names every leaf class, and every leaf extends `AbstractAssert`. In one package they would put the root at the top and at the bottom of the graph at once: a cycle between the root and every family. |
| `.exception` | `.throwable` for the throwable asserts, `.failure` for the library's own exception | With a library exception type, "exception" would name two different things. The failure types must also sit below `.internal`, which builds them, while the throwable asserts sit above it. |
| (no home for `Comparable`, `Boolean`, `Character`, `Class`) | `.lang` | They are `java.lang` types without a family of their own. `.object` stays small: it is where recursive comparison would go. |
| (no home for optionals) | `.optional` | Not collections; `OptionalDoubleAssert` uses `Tolerance`. |
| `.io` with URI and URL | kept | Six classes; a `.net` package of three would add a package and no clarity. |

**Dependency direction.**

1. *Between layers: strictly downward, no exceptions.* `message` and `failure` depend on nothing in the library;
   `config` on those two; `internal` on those three; the assert packages on all four; the root on everything.
2. *Inside layer 3, "extends" and "calls" point toward `.core` and form no cycle:* every family -> `core`;
   `number` -> `lang` (the number bases extend `AbstractComparableAssert`); `optional` -> `number` (`Tolerance`).
3. *Inside layer 3, a method may return an assert of another family (navigation).* Today: `core` -> `object`
   (`asInstanceOf(Class)` returns `ObjectAssert`), `core` -> `text` (`asString()` returns `StringAssert`),
   `collection` -> `object`, `optional` -> `object`, `io` -> `text`, `throwable` -> `text`.

Rule 3 creates the only cycle: {`core`, `object`, `text`}. It cannot be removed without removing API. `asString()`
exists on every assert, so `StringAssert` is reachable from `AbstractAssert`, which `StringAssert` extends. More
generally, as soon as two families navigate to each other they cannot be in acyclic packages, and the families do:
a number can be printed (`asString()`), and parsing a string to a number is the obvious next method.

What decides between the alternatives is whether `StringAssert` may live outside `.text`:

- *Chosen:* keep `.object` and `.text`, accept the one cycle through navigation, forbid every other one.
- *Zero cycles today:* move the five classes of `.object` and `.text` into `.core`. `StringAssert` is then not in
  `.text`, and the first `String`-to-number navigation brings the cycle back. If the owner prefers this, only the
  location of those five files changes (precondition P3).
- *Rejected:* `asString(factory)` instead of `asString()`. It removes API to satisfy a packaging rule.

Enforcement: `PackageDependencyTest` runs `jdeps -verbose:package` on the compiled classes and compares the edges
with the checked-in list `src/test/resources/package-dependencies.txt`. A new edge fails the build until it is added
to the list, which is the moment to ask which rule allows it. (The output format of `jdeps` was checked on the
probe; the test itself is not written.)

**What replaces package-private access.** `javac` reported 73 errors in 13 files after a mechanical move of the
current sources into these packages (probe, section 12). Each kind, and its resolution with the smallest public
surface:

| Was package-private | Needed from | Now |
|---|---|---|
| `Args`, `Templates`, `Numbers`, `Elements`, `Defaults`, `FailureHandler` | every family; `Asserts` | Public classes in `.internal` (`Defaults` becomes `GlobalConfiguration`). No API. |
| `AbstractAssert.Context`, `skipped()`, `context().skipped = true`, `bind(handler)`, `failWithoutActual`, `failWithCause`, `failComparingWithoutActual`, `reportNested`, `representation()` | `number`, `collection`, `optional`, `io`, `throwable`, `text`, the tests, later `Validation` in the root | `.internal.Chain`: the chain's state and the failure pipeline. `AbstractAssert` keeps it in a private field and registers a reader with `Chain.install(...)` in its static initializer; library code calls `Chain.of(assertion)` or `Chain.peek(assertion)`. This is the JDK's `SharedSecrets` pattern and is new to this repository. No member is added to `AbstractAssert`. |
| `check`, `nestedFacts`, `NestedFailure`, `indent`, `listOf` (static helpers on `AbstractAssert`) | `collection`, `optional` | `.internal.Nested` and `Elements.listOf`. No API. |
| `AbstractNumberAssert.differenceFact` | `optional` | `Numbers.differenceFact`. No API. |
| `actualForMessage()` overridden by `AbstractElementsAssert` | `collection` | `protected Object shownActual()`. API: +1 protected hook, which domain modules need anyway to mask their value. |
| `failureCause()` overridden by `AbstractThrowableAssert` | `throwable` | `protected Throwable failureCause()`. API: +1 protected hook. |
| `compare`, `unordered`, `checkArgument` on `AbstractComparableAssert`, overridden by the number bases | `number` | `protected int compare(A, A)`, `protected boolean unordered(A)`, `protected final void checkArgument(A, String)`. API: +3 protected members. An override across packages has no narrower visibility in Java, and the order of a value type is something an extension may want to supply. |
| Constructors of the 45 leaf asserts and of `ThrowableTypeAssert` | `Asserts` | `public`. API: +46 constructors. `Asserts.that(...)` stays the documented way; `LongAssert::new` now also works as an `AssertFactory`. |
| `Tolerance` constructor | `Asserts` | `public static Tolerance within(BigDecimal)`, `byLessThan(BigDecimal)`, `withinPercentage(BigDecimal)`. API: +3. |
| `Tolerance.accepts(actual, expected)` | `optional` | `public`. API: +1; a user assert with its own `isCloseTo(..., Tolerance)` needs it too. |
| `Tuple` constructor | `Asserts` | `public static Tuple of(Object...)`. API: +1. |
| `AbstractThrowableAssert.requireThrown()` | `Asserts` | Removed; `Asserts.thatThrownBy` reports through `Chain`. |
| `Asserts.catchThrowable` called by `ThrowableTypeAssert` | an upward call from layer 3 to layer 4 | A private `try`/`catch` in `ThrowableTypeAssert`. |
| `snapshot()`, `rootCauseOf`, `sign`, the URI getters, the constructors of `AbstractPrimitiveArrayAssert` and `AbstractUriAssert` | their own package | Unchanged. |

A type of `.internal` in the signature of a public or protected member of an exported package is a compile error in
this build (`-Xlint:exports` with `-Werror`; confirmed on the probe), so the table above cannot erode unnoticed.

Rule for the other modules: no module declares a package that the core uses or could use. The names `korea`,
`kotlin` and `spring` under the root are reserved for them.

### 4.7 Shared numeric and element logic

- **Ordering** uses the type's `compareTo` through one hook. The number base replaces it with exact numeric
  comparison, so `0.0` and `-0.0` are equal in ordering and `long` values are never converted to `double`.
- **Sign, zero, parity** are computed on the exact value; parity in integer arithmetic.
- **Closeness** has one implementation for all eight numeric types: `|actual − expected| <= allowed` in `BigDecimal`.
  Every `byte` to `long`, `BigInteger`, finite `float`/`double` and `BigDecimal` converts exactly, and subtraction,
  absolute value, multiplication and comparison are exact: no rounding and no overflow (`Long.MIN_VALUE` against
  `Long.MAX_VALUE` included).
- **Elements**: each group assert takes one snapshot list of its elements (a one-shot iterable is read once and every
  assertion in the chain sees the same elements). All containment algorithms are static functions over that list and
  an equality function.

### 4.8 Compatibility rules for later phases

A later minor release adds `that(...)` overloads (for example `that(Duration)` returning a `DurationAssert`). That
changes the static type an existing call resolves to. Rules that keep this safe:

1. A new overload may only replace a result that was `ObjectAssert<T>` or `ComparableAssert<T>`.
2. The new assert class extends the base of the old result (`AbstractObjectAssert` or `AbstractComparableAssert`),
   so every chained call that compiled still compiles and means the same. Only a variable declared with the old
   type (`ComparableAssert<Duration> a = that(d)`) breaks; this is listed in the changelog.
3. A type whose assertions cannot keep the meaning of `isEqualTo` on the original object (a `Stream`, which must be
   consumed) gets a dedicated assert class designed for that, not a silent conversion.
4. No public method is renamed or removed in a 2.x release. A final leaf is never turned into an abstract class.

## 5. Behavior rules

Unchanged from the first draft unless marked.

### 5.1 Equality

`isEqualTo` and every element comparison use `java.util.Objects.deepEquals`, through `areEqual`:

- `null` equals `null`; `null` never equals a value. No `NullPointerException`.
- Arrays, including primitive arrays, are equal by content.
- Everything else follows the type's own `equals`: `Double.NaN` equals `Double.NaN`; `0.0` does not equal `-0.0`;
  `new BigDecimal("1.0")` does not equal `new BigDecimal("1.00")` (use `isEqualByComparingTo`); `Integer 5` does not
  equal `Long 5`; a `ZonedDateTime` does not equal the same instant in another zone; arrays nested inside a collection
  are compared by that collection's `equals`, that is, by identity.
- New: the number bases add `isEqualTo(long)` and `isEqualTo(double)`, which compare numerically, so
  `that(5).isEqualTo(5L)` and `that(1.5f).isEqualTo(1.5)` pass. `isEqualTo(Object)` keeps `equals` semantics.
- When expected and actual differ but print identically, the message appends the class and identity hash to both.

### 5.2 Null

| Role | Behavior |
|---|---|
| `actual` is null | Every assertion fails with its normal message ending in `but was: null`. Exceptions, where null is a legitimate subject: `isNull`, `isNotNull`, `isEqualTo`, `isNotEqualTo`, `isSameAs`, `isNotSameAs`, `isIn`, `isNotIn`, `isNullOrEmpty`, the `isEqualToIgnoring...` family, `doesNotThrowAnyException`. |
| An argument where null is a value (`isEqualTo(null)`, `contains((E) null)`, `containsKey(null)`, `hasMessage(null)`) | Treated as a value. |
| An argument where null is meaningless (a bound, a predicate, a regex, a class, a tolerance, a varargs array, a factory) | `IllegalArgumentException("<name> must not be null")`. A usage error, not an assertion failure, and never a bare `NullPointerException`. |

Enforced by structure: assertions are written with `expect`, which fails on a null actual before the condition runs.
The library never calls `contains(null)`, `containsKey(null)` or `containsValue(...)` on the user's collection
(immutable and sorted collections throw there). For a non-null key `MapAssert` asks the map itself, so a map with
its own key equality answers the way the map does.

### 5.3 NaN, infinity, signed zero (`FloatAssert`, `DoubleAssert`)

- `actual` is NaN: every ordering, sign, zero and closeness assertion fails, including the `isNot...` forms. Only
  `isNaN`, `isEqualTo(NaN)` and the generic object assertions can pass.
- NaN as an argument: `IllegalArgumentException`.
- Infinities are ordered normally. In closeness, two values are close when they are numerically equal (the same
  infinity); otherwise both must be finite.
- `-0.0`: `isZero()` passes, `isNegative()` fails, `isEqualTo(0.0)` fails.

### 5.4 Closeness

```java
that(actual).isCloseTo(expected, within(t));            // |actual − expected| <= t
that(actual).isCloseTo(expected, byLessThan(t));        // |actual − expected| <  t      (new)
that(actual).isCloseTo(expected, withinPercentage(p));  // |actual − expected| <= |expected| × p / 100
```

- Any sign and zero are valid for `actual` and `expected`.
- Evaluated exactly on the values as represented. `that(1.1).isCloseTo(1.0, within(0.1))` fails: the `double` nearest
  to 1.1 is more than 0.1 above 1.0. Documented with this example.
- `within(double)` reads the tolerance as the decimal the user wrote (`BigDecimal.valueOf`).
- Percentage is relative to `expected`. With `expected == 0` only `actual == 0` passes.
- Invalid tolerances (negative, NaN, infinite; zero for `byLessThan`) are `IllegalArgumentException`.
- `isNotCloseTo` is the negation, except that a null or NaN `actual` fails both.
- Time-based temporals: `isCloseTo(expected, Duration)` with `Duration.between(actual, expected).abs()`.

### 5.5 Description and message override

- `as(description, args...)` / `describedAs(...)`: applies to every assertion after it in the chain until replaced.
  It is **prefixed** on its own line (`[description]`); it never replaces expected and actual.
- New: `withFailMessage(message, args...)` replaces the facts of every later failure in the chain with the given
  text. The description line, if any, is still printed above it. This is what 1.0.0 `as` did.
- Both take `{}` placeholders filled left to right with `String.valueOf(arg)`. No `String.format`: `%` is literal, a
  placeholder without an argument stays `{}`, surplus arguments are ignored. Formatting cannot throw. Arguments are
  rendered only when a failure occurs.
- A null template is an `IllegalArgumentException` at the call, on passing runs too.
- Derived asserts (`first()`, `extracting(...)`, `cause()`, ...) inherit the description.
- ANSI colors are removed without replacement; a `MessageFormatter` can add them.

### 5.6 Failure type

Rev. 2026-12-10. A failed check throws `io.github.ones1kk.assertion.failure.AssertException`, a `RuntimeException`,
unless the chain or the process configures another exception (section 14.1). The first version used
`org.opentest4j.AssertionFailedError`; an `Error` is wrong for production code: `catch (Exception e)` boundaries and
transaction rollback rules do not see it, and frameworks treat it as a fatal condition.

- The exception carries a `Failure`: code, description, message and the facts as label and text. It holds no
  reference to a checked value (section 14.4).
- Usage errors stay `IllegalArgumentException`, thrown where the assertion is written wrongly (a null predicate, an
  empty varargs). They are bugs in the calling code, not failed checks, and never go through the exception factory.
- I/O problems in path assertions are `UncheckedIOException`.
- Failures of throwable asserts attach the asserted throwable as the cause.
- A failure is built and handed to the chain's failure handler, which throws or collects (section 14.3).
- opentest4j is no longer a dependency. The expected/actual pair that IDEs showed as a diff is gone with it; the
  same values are in the facts as text.

### 5.7 Message format

A message is an optional description line followed by facts. A fact is `label: value` or a bare statement. Labels of
valued facts are padded to the same width. The first fact states the expectation, the last is `but was` with the
actual value, and diagnostics sit between.

```
[order total]
expected to be greater than: 10
but was                    : 5
```

```
expected to contain: ["a", "x"]
missing            : ["x"]
but was            : ["a", "b"]
```

```
expected to be close to: 1700000000000000100L
tolerance              : 10
difference             : 100
but was                : 1700000000000000000L
```

```
expected all elements to satisfy the given requirements
element [1]: "b"
  expected to be blank
  but was: "b"
but was    : ["", "b"]
```

Standard representation:

| Value | Rendered as |
|---|---|
| `null` | `null` |
| `CharSequence` | `"text"` |
| `Character` | `'c'` |
| `Long` / `Float` | `5L` / `1.5f` |
| Other numbers, booleans | `toString()` |
| Arrays (object and primitive), `Collection` | `[a, b]`, elements rendered recursively |
| `Map` / `Map.Entry` | `{k=v, k=v}` / `k=v` |
| `Tuple` | `("a", 1)`: values by the standard rules (rules added with `withType` do not reach inside a tuple) |
| `Optional`, `OptionalInt`, ... | `Optional[v]` / `Optional.empty`, `OptionalInt[1]` / `OptionalInt.empty` |
| `Class` | type name |
| Anything else, including non-`Collection` iterables such as `Path` | `toString()` |

A container that contains itself prints `(cycle)`. Containers print at most 1000 elements
(`withMaxElements`), then `... (N more)`. A `toString()` that throws is reported as
`ClassName@hash (toString() threw X)` instead of losing the failure. Rules added with `withType` run first.

**Nothing is rendered while assertions pass.** A `Fact` holds the raw value; text is produced when a failure is
built. (The first draft rendered facts eagerly, which would have printed a 10,000-element list on every passing
`contains`.)

The exact facts of every assertion are specified in the implementation plan and asserted verbatim by the tests.

## 6. Features

### 6.1 Inventory of AssertJ core

Sources: the AssertJ Core 3.27.7 guide (https://docs.assertj.dev/assertj-core/3.27/index.html and its pages
`assertions-guide/supported-types.html`, `assertion-description.html`, `overriding-error-message.html`,
`configuration.html`, `representation.html`, `group-assertions.html`, `exception-assertions.html`,
`recursive-comparison.html`, `recursive-assertion.html`, `soft-assertions.html`, `assumptions.html`,
`extension.html`), and the public methods of `org.assertj.core.api` read with `javap` from
https://repo1.maven.org/maven2/org/assertj/assertj-core/3.27.7/assertj-core-3.27.7.jar. 3.27.7 is the latest stable
release; 4.0.0-M1 exists as a milestone and was not inventoried.

Rev. 2026-12-10: the table records what AssertJ offers and what 2.0 already contains. The phases of the rows not yet
implemented are replaced by section 6.5.

| Area (AssertJ) | Main content | Phase |
|---|---|---|
| Common: `isEqualTo`, `isSameAs`, `isIn`, `isInstanceOf...`, `hasToString`, `hasSameClassAs`, `matches`, `satisfies`, `satisfiesAnyOf`, `asInstanceOf`, `asString` | | **2.0** |
| Description, `withFailMessage`, representation (per assertion, global) | | **2.0**, including `ServiceLoader` discovery (section 15) |
| Object: `extracting(Function)`, `returns` | | **2.0** |
| Object: `extracting("name")`, `hasFieldOrProperty...`, `hasNoNullFieldsOrProperties...`, `hasOnlyFields`, `usingRecursiveComparison`, `usingRecursiveAssertion` | reflection | 2.2 |
| Numbers: all primitives and wrappers, `BigInteger`, `BigDecimal`, sign, `isBetween`, `isStrictlyBetween`, `isCloseTo` with offset / strict offset / percentage, `isEven`/`isOdd`, NaN/finite/infinite | | **2.0**; `hasScaleOf` variants, `withPrecision`, atomics 2.4-2.5 |
| Character | case, comparisons | **2.0**; `inUnicode` 2.3 |
| CharSequence / String: emptiness, length, `contains...`, `startsWith`/`endsWith` (+ ignoring case), regex (`matches`, `containsPattern`), ignoring case / whitespace | | **2.0** |
| String long tail: normalizing newlines/punctuation/unicode, `isBase64`, `asInt`..., digit/whitespace/alphabetic/ASCII checks, case checks, `hasLineCount`, `isSubstringOf`, `containsSubsequence`, lexicographic comparison | | 2.3 |
| Iterable / Collection / List / object array: size family, `contains`, `containsOnly`, `containsOnlyOnce`, `containsExactly(InAnyOrder)`, `containsAnyOf`, `containsSequence`, `containsSubsequence`, `startsWith`, `endsWith`, `...ElementsOf`, `isSubsetOf`, `doesNotHaveDuplicates`, `isSorted(AccordingTo)`, `allMatch`/`anyMatch`/`noneMatch`, `allSatisfy`/`anySatisfy`/`noneSatisfy`, `satisfiesExactly`, `first`/`last`/`element`/`singleElement`, `extracting`, `flatExtracting`, `filteredOn(Predicate)`, `tuple` | | **2.0** |
| Group long tail: `satisfiesExactlyInAnyOrder`, `satisfiesOnlyOnce`, `zipSatisfy`, element type checks, `containsOnlyNulls`, `doesNotContainSequence/Subsequence`, `isUnmodifiable`, `filteredOn(function, value)`, `filteredOnNull`, `filteredOnAssertions`, `extractingResultOf`, `contains(value, atIndex)`, 2D arrays | | 2.4 |
| Primitive arrays | same content assertions | **2.0**; `byte[]` as hex/Base64/string 2.4 |
| Map: size family, keys, values, entries, `containsAllEntriesOf`, `hasEntrySatisfying`, `allSatisfy`, `extractingByKey` | | **2.0**; `containsExactly`, `containsAnyOf`, `hasKeySatisfying`, `hasValueSatisfying`, `anySatisfy`/`noneSatisfy`, `extractingByKeys`, `extractingFromEntries`, `isUnmodifiable` 2.4 |
| Optional, OptionalInt/Long/Double | | **2.0**; `containsInstanceOf`, `map`/`flatMap` 2.4 |
| Throwable: message, cause, root cause, `cause()`/`rootCause()`/`message()` navigation; `assertThatThrownBy`, `assertThatCode`, `assertThatExceptionOfType`, `catchThrowable(OfType)`, `fail` | | **2.0** |
| Throwable long tail: typed shortcuts (`assertThatIllegalArgumentException()`...), `hasMessageContainingAll`, suppressed exceptions, `hasStackTraceContaining`, `hasCause(Throwable)`, `catchXxxException` | | 2.4 |
| java.time: before/after/between for `Instant`, `LocalDate`, `LocalDateTime`, `LocalTime`, `ZonedDateTime`, `OffsetDateTime`; closeness by `Duration` | | **2.0** |
| java.time full set: `OffsetTime`, `YearMonth`, `Period`, `Duration` asserts; `hasYear`...`hasNano`; `isEqualToIgnoringNanos`...; `isToday`, `isInThePast`, `isInTheFuture`; String-parsing overloads; `within(amount, unit)`, `byLessThan`; `isCloseToUtcNow`; `java.util.Date` | | 2.3 |
| Path / File: existence, kind, permissions, name, extension, size, text and binary content | | **2.0** |
| Path / File / InputStream full set: `hasSameTextualContentAs`, `hasSameBinaryContentAs`, `hasDigest`, directory content (glob, predicate, recursive), parents, absolute/relative/normalized/canonical, symbolic links, `InputStream` content, `contentOf`/`linesOf` | | 2.5 |
| Class: kind, modifiers, assignability, superclass, annotation | | **2.0**; fields, methods, record components, permitted subclasses, visibility, package 2.5 |
| URI / URL: scheme, host, port, path, query, fragment | | **2.0**; parameters, user info, authority 2.5 |
| Custom assertions, extension guide | `AbstractAssert`, entry point | **2.0** |
| Soft assertions: `SoftAssertions`, `assertAll`, `assertSoftly`, auto-closeable, JUnit 5 extension with field and parameter injection, custom soft providers, collection callback | | Replaced by the collecting mode (section 14.3); the JUnit extension is dropped |
| Assumptions: `assumeThat...` | | Dropped (section 6.5) |
| `Condition`, `allOf`/`anyOf`/`not`, `is`/`has`/`are`/`have`/`areAtLeast`... | | 2.1 |
| Comparison strategies: `usingComparator`, `usingElementComparator`, `usingComparatorForType`, `usingEquals` | | 2.1 |
| `InstanceOfAssertFactories` | constants for generic targets | 2.1 |
| Recursive comparison and recursive assertion | | 2.2 |
| `Future`, `CompletableFuture`, `CompletionStage` | | 2.5 |
| `Stream`, `IntStream`..., `Iterator`, `Spliterator` | | 2.5 |
| `Predicate` and primitive predicates | `accepts`, `rejects` | 2.5 |
| `java.util.regex.Matcher` | | 2.5 |
| Atomic types, `LongAdder` | | 2.5 |
| Configuration: stack-trace filtering, max elements and line length, `Configuration` via `ServiceLoader`, description consumer, `withThreadDumpOnError` | | Discovery and the mechanism: **2.0** (section 15). The other settings: not planned |

Not planned in any phase, with the reason:

| AssertJ feature | Reason |
|---|---|
| BDD aliases (`then`, `BDDSoftAssertions`, `BDDAssumptions`), `WithAssertions` / `WithAssumptions` interfaces | A second name for every entry point; contradicts "one name per check". |
| `Java6Assertions` and the other legacy entry classes, JUnit 4 rules | Baseline is Java 17 and JUnit Jupiter. |
| Hamcrest bridge (`HamcrestCondition`) | A dependency on another assertion vocabulary. |
| Methods AssertJ itself deprecated (`isEqualToComparingFieldByField...`, `isXmlEqualTo`, `usingElementComparatorOnFields`, ...) | Superseded upstream by recursive comparison. |
| Assertions generator | A separate tool, not a core feature. |
| Guava, Joda-Time, DB, Swing modules | Not core. |

### 6.2 Release 2.0.0: core

The contents are the rows marked **2.0** above, plus the architecture of section 4 (extension API, representation,
message formatter, failure-handler seam) and, rev. 2026-12-10, the production corrections of section 14. Rule for the cut: every type that had an assert in 1.0.0 keeps one, and
the assertions that make up day-to-day use of AssertJ are present and correct. Nothing in 2.0.0 is a partial
implementation of a feature: recursive comparison, soft assertions and comparators are whole features and each gets
its own release instead of a reduced version here.

### 6.3 Roadmap

Rev. 2026-12-10. The first release is 2.0.0 and contains every module. It is built in seven work packages, each of
which leaves the build green (section 18; the executable plan is
`/private/tmp/claude-501/s/036994914475/scratchpad/assertions-restructure-plan.md`).

| Work package | Contents | Depends on |
|---|---|---|
| 1 | Core: family packages, module descriptor, `AssertException` and `ExceptionFactory`, discovered and programmatic configuration | — |
| 2 | Core: collecting mode (`Asserts.collect`, `Asserts.checkAll`, `Violations`), error codes, masking | 1 |
| 3 | `assertions-benchmarks`; the allocation rules of section 14.2 applied to the hot families | 1 |
| 4 | `build-logic`; `assertions-korea` | 2 |
| 5 | `assertions-kotlin`, `assertions-korea-kotlin` | 2, 4 |
| 6 | `assertions-spring-boot` | 2 |
| 7 | `assertions-bom`, documentation, CI, release of 2.0.0 | all |

After 2.0.0 (order open; each is a minor release that only adds, section 4.8):

| Theme | Contents |
|---|---|
| Comparison strategies | `usingComparator`, `usingElementComparator`; reusable named rules (`Condition` with `allOf` / `anyOf` / `not`) |
| Time and text | `Duration`, `Period`, `YearMonth`, `OffsetTime` asserts; `hasYear`...; the string checks validation uses (`isBase64`, digits, ASCII, case, `hasLineCount`) |
| Groups and maps | `containsOnlyNulls`, `doesNotContainSequence`, map `containsExactly`, `hasKeySatisfying`, `hasValueSatisfying` |
| A second domain module | Money and currency, following section 17.2 |

### 6.4 What happens to each 1.0.0 feature

| 1.0.0 | 2.0.0 | |
|---|---|---|
| `Asserts.that(x)` | same | kept |
| `AssertsForType.that(x)` | `Asserts.that(x)` | removed duplicate |
| `isNull`, `isNotNull`, `isSameAs`, `isNotSameAs`, `isEqualTo`, `isNotEqualTo`, `isInstanceOf`, `isNotInstanceOf`, `returns` | same names; null-safe; arrays by content | kept |
| `is(Predicate)` / `isNot(Predicate)` | `matches` / `doesNotMatch` | renamed: `is` is a Kotlin keyword and AssertJ uses it for conditions |
| `as(String, Object...)` | same name; prefixes instead of replacing | kept, behavior changed |
| message replacement (what `as` did) | `withFailMessage(String, Object...)` | kept under a new name |
| `as(Description)` | `as(String, Object...)` | removed overload |
| `configure(Formattable)` | `withMessageFormatter(MessageFormatter)`, `withRepresentation(Representation)`, process defaults | redesigned: always applies, sees all facts |
| `DefaultTextFormatter`, `SimpleTextFormatter`, `Colors` | none | dropped: ANSI codes in CI logs; write a `MessageFormatter` if wanted |
| Byte, Short, Integer, Long, Float, Double asserts | same class names in `...number`; all methods kept | kept |
| `isNotOdd` / `isNotEven` | `isEven` / `isOdd` | dropped synonyms |
| `isCloseTo(expected, Offset)` | `isCloseTo(expected, within(x))` | renamed factory |
| `isCloseTo(expected, Double percentage)` | `isCloseTo(expected, withinPercentage(p))`; base is `expected` | renamed, corrected |
| `CharacterAssert` (`isLowerCase`, `isDigit`, ...) | same | kept |
| `CharSequenceAssert`, `StringAssert` | same; `isEqualToIgnoreCase` -> `isEqualToIgnoringCase`; `hasText` -> `isNotBlank`; `hasSameLength(s)` -> `hasLength(s.length())` | kept, three renames |
| `BooleanAssert` | same | kept |
| `ClassAssert` | same class; `isFinalClass` -> `isFinal`, `isAbstractClass` -> `isAbstract`, `isSubclassOf(X)` -> `isAssignableTo(X)` or `hasSuperclass(X)`, `isSuperclassOf(X)` -> `isAssignableFrom(X)`, `isTypeOf(obj)` -> `that(obj).isInstanceOf(C)` | kept, corrected |
| `UrlAssert` (`hasHost`, `hasPort`, `hasPath`, `doesNotHave...`) | `UrlAssert` and `UriAssert`; `doesNotHaveX()` -> `hasNoX()`; no default-port substitution | kept, corrected |
| `FileAssert` | `FileAssert` and `PathAssert`; `isFile` -> `isRegularFile`, `canRead` -> `isReadable`, ...; negatives -> `doesNotMatch(File::canRead)` | kept, renamed |
| File size comparison against another file | `hasSize(bytes)` | replaced: it compared path names |
| `LocalDateAssert`, `LocalDateTimeAssert`, `LocalTimeAssert`, `MonthAssert`, `MonthDayAssert`, `YearAssert` | same class names; `isBefore`...`isAfterOrEqualTo`, `isLeapYear`, `isNotLeapYear`, `isMidnight`, `isNoon`, `isBeforeNoon` kept; `isAfternoon` -> `isAfterNoon`; `isBeforeOrEqualToNoon` -> `isBeforeOrEqualTo(LocalTime.NOON)` | kept |
| `ArrayAssert`, `CollectionAssert` | `ObjectArrayAssert`, `CollectionAssert` (+ `ListAssert`, `IterableAssert`); `containsAll(a, b)` -> `contains(a, b)`; `containsAny` -> `containsAnyOf`; `isNotNullOrNotEmpty` -> `isNotEmpty` | kept, three renames |
| Size comparison against another collection, array or map (`isLargerThan(c)`, `isShorterThan(arr)`, `isBetweenSizeOf(a, b)`) | `hasSizeGreaterThan(int)` family, `hasSameSizeAs(other)` | replaced: read as value comparisons |
| `ListAssert`, `SetAssert`, `QueueAssert`, `StackAssert` (unreachable) | `that(collection)` | `ListAssert` is now real; the others are `CollectionAssert` |
| `NumberArrayAssert`: `isMax`, `isMin`, `isSum` | compute, then assert: `that(Collections.max(list)).isEqualTo(n)` | dropped: an aggregate is not an assertion; candidate for 2.4 as `hasSum`/`hasMin`/`hasMax` on numeric groups if wanted |
| `MapAssert`; `containsAllKey(map)`, `containsAllValue(map)` | `MapAssert`; `containsKeys(k...)`, `containsValues(v...)` | kept, renamed |
| `AssertException` | `io.github.ones1kk.assertion.failure.AssertException` (rev. 2026-12-10) | kept as the default failure type, in a new package, carrying a `Failure` |
| commons-lang3, commons-io, maven-resources-plugin on the classpath | not provided | dropped |

### 6.5 What production use removes from the plan

Rev. 2026-12-10. The criterion: a feature stays if code that validates input or state at run time would call it.

| Item of 6.1 or of the first roadmap | Decision | Reason |
|---|---|---|
| Assumptions (`Assumes`, `TestAbortedException`) | Dropped | Aborting a test has no meaning outside a test. |
| `assertions-junit-jupiter` (injection of soft assertions) | Dropped | A test framework extension. |
| `SoftAsserts` | Replaced by the collecting mode | The same seam, with a result type and one exception instead of a test report (section 14.3). |
| Recursive comparison, recursive assertion, field access by name | Not planned | Comparing object graphs by reflection is a test technique; validation states rules about known properties. |
| `Stream`, `Iterator`, `Spliterator` asserts | Not planned | Asserting on them consumes them. |
| `Future`, `CompletableFuture`, atomics, `Matcher`, `Predicate` asserts | Not planned | No validation use was identified. |
| File and directory content, digests, `InputStream` content | Not planned | The existing path checks (exists, readable, size, extension) cover preconditions on files. |
| `AssertFactories` constants, typed exception shortcuts, stack-trace filtering, thread dumps, description consumer | Not planned | Test ergonomics. |
| `thatThrownBy`, `thatCode`, `thatExceptionOfType`, `catchThrowable` (implemented in 2.0) | Kept, not extended | Already written and tested; they serve the tests of code that uses this library. Removing them is an owner decision. |
| `usingComparator`, `Condition`, the time and text long tails | Kept, after 2.0.0 | Validation code uses them. |
| Kotlin module | Kept, redesigned for production use | Section 17.3. |

## 7. Kotlin

`assertions-kotlin` is part of 2.0.0 (section 17.3, which replaces 7.2). This section records how the Java API was
shaped for it.

### 7.1 Choices made in the Java API

| Concern | Choice |
|---|---|
| Nullability | JSpecify `@NullMarked` packages and `@Nullable` (3.3). Kotlin sees `that(actual: String?)`, a non-null lambda parameter in `matches { it.length }`, and `List<String?>` as an element type that allows null. |
| Keywords | No public method is named with a Kotlin hard keyword except `as`, which has the keyword-free twin `describedAs`. 1.0.0 `is(Predicate)` becomes `matches`. `Condition` (2.1) will be used through `satisfies(Condition)`, not only `is(...)`. No `in`, `object`, `when`, `fun`, `val` method names. |
| Lambdas | Every functional parameter is a functional interface (SAM) and is the last parameter. |
| Varargs of lambdas | `satisfies(a, b)` takes `ThrowingConsumer...`; Kotlin converts several lambdas. |
| Overloads on primitive vs wrapper | `that(int)` / `that(@Nullable Integer)`: Kotlin selects by nullability. |
| Collecting mode | Instance-based (`Validation`), no thread-local state, so a collecting block can suspend and resume on another thread. |
| Module boundaries | Kotlin code lives in `io.github.ones1kk.assertion.kotlin`; it needs no access to package-private Java members. Custom asserts written in Kotlin use the same protected API. |

### 7.2 Sketch of `assertions-kotlin`

Rev. 2026-12-10: section 17.3 replaces this list. The test-style functions below (`thatThrows`, `assertSoftly`,
`shouldEqual`) are not built; null-checking with a contract, reified type checks and a collecting DSL are.

Depends on `assertions` (api) and `kotlin-stdlib`. No coroutine library dependency: entry functions that take a block
are `inline`, so the block may call suspend functions when the caller is suspending.

```kotlin
// reified type parameters
inline fun <reified T : Any> AbstractAssert<*, *>.isInstanceOf(): ObjectAssert<T>
inline fun <reified T : Throwable> thatThrows(block: () -> Unit): ThrowableAssert<T>

// scope block on one subject
inline fun <S : AbstractAssert<S, *>> S.and(block: S.() -> Unit): S      // that(user).and { isNotNull(); returns("k") { it.name } }

// soft assertions as a receiver block (needs 2.1)
inline fun assertSoftly(block: SoftAsserts.() -> Unit)

// infix forms for terse tests
infix fun <T> T.shouldEqual(expected: T)

// Kotlin types
fun <T> that(actual: Sequence<T>?): ListAssert<T>
fun <T> that(actual: Result<T>?): ResultAssert<T>                         // isSuccess, isFailure, value(), exception()
fun AbstractCharSequenceAssert<*, *>.matches(regex: Regex)
fun <A : Comparable<A>> AbstractComparableAssert<*, A>.isIn(range: ClosedRange<A>)
fun fail(message: String): Nothing
```

Also planned: null-checking with a contract (`val v = x.shouldNotBeNull()` smart-casts), `kotlin.time.Duration`,
unsigned integers, `Pair`/`Triple`. The exact list is decided in that release's own design.

### 7.3 What was checked

A Kotlin 2.5.0 module with `allWarningsAsErrors` compiled against the Java stub (section 12):

- `that(5)` is an `IntegerAssert`, `that(nullableInt)` too; `that(listOf(..))`, `setOf`, `mapOf`, `arrayOf`,
  `intArrayOf` resolve to `ListAssert`, `CollectionAssert`, `MapAssert`, `ObjectArrayAssert`, `IntArrayAssert`.
- `that(5L).isGreaterThan(3L)` is not ambiguous between the `Long` and `long` overloads.
- Lambdas: `matches { }`, `matches("why") { }`, `satisfies({ }, { })`, `allSatisfy { }`, `thatThrownBy { }`,
  `extracting { it.name }`, `extracting(User::name, User::age)`, `first(Asserts::that)`, `that(x, ::MoneyAssert)`.
- A `Long?` argument to `isGreaterThan` is rejected at compile time; `that(listOf("a", null)).containsNull()` compiles.
- A custom assert class written in Kotlin compiles against `expect` and `Fact`.
- The sketch functions `isInstanceOf<T>()`, `thatThrows<T> { }` (also with a suspend call inside a suspend function),
  `and { }` and `shouldEqual` compile.

Known limits in Kotlin, to be documented in that release:

- `that(shortValue).isLessThan(10)` is ambiguous between `isLessThan(Short)` and `isLessThan(long)`; write `10L`.
  The same holds for `ByteAssert`. `IntegerAssert` and `LongAssert` are not affected.
- `that(1.5).isGreaterThan(1)` does not compile (Kotlin does not convert an `Int` literal to `Double`); write `1.0`.
- `as` needs backticks; use `describedAs`.

## 8. Test strategy

- **Through the public entry point.** Every assertion test calls `Asserts.that(...)`; no test constructs a built-in
  assert class (the seam contract test is the one exception). A signature that does not type-check breaks the test
  compile.
- **Per assertion method**: a passing case, a failing case, a null-actual case, argument validation, and the
  boundaries that apply.
- **Failures assert type and full message.** A helper checks that the exception class is exactly `AssertException`
  (rev. 2026-12-10) and compares `getMessage()` with a text block. "Some exception was thrown" is never accepted.
- **Boundary tables** (parameterized): `MIN_VALUE` / `MAX_VALUE`, 2^53 ± 1, `±0.0`, `NaN`, `±Infinity`, negative and
  zero in closeness, null actual, null argument, immutable (`List.of`, `Set.of`, `Map.of`) and sorted collections,
  one-shot iterables, empty varargs.
- **Seam contract** (new): every failing case in the suite is written as a function of the failure handler and run
  twice: with the throwing handler (exact error type and message) and with a collecting handler, where the call must
  return normally and the first recorded failure must carry the same message. A separate test covers skipped chains
  after a failed navigation. This is what guarantees that the collecting mode needs no change to any assert class.
  Rev. 2026-12-10: tests bind the handler with `h.on(that(x))`, a helper in the test package `...testing` that goes
  through `internal.Chain`, because a package-private `bind` is not reachable from the family packages.
- **Laziness test** (new): a value whose `toString()` throws passes through every passing assertion.
- **Regression tests** in one class, one method per review finding: (a) parity above 2^53; (b) long closeness above
  2^53 and its message; (c) closeness with negatives and zero; (d) null in equality; C1 element-typed chains; the
  `CharSequence` chain; H4 file size; H5 NaN; H6 description scope and prefix; H7 null checks on immutable
  collections; H8 failure type; M1-M4, M7, M9, M10, M11; L1, L3, L4. (e) is covered by the CI matrix.
- **Typing tests**: each `that` overload assigned to its declared result type, with a typed chain; and a test that
  compiles small sources in memory (`javax.tools`) to pin the intended compile errors of section 4.5.
- **Extension tests**: the custom assert classes of `docs/EXTENDING.md`, in a different package, using only the
  public and protected API.
- **README and guide examples** exist verbatim as tests.
- **API surface test**: the set of public types in exported packages is compared with a checked-in list, so an
  accidental public class fails the build. Rev. 2026-12-10: it also checks that every leaf assert has exactly one
  public constructor.
- **Package dependency test** (rev. 2026-12-10): section 4.6.
- **Module test** (rev. 2026-12-10): a second test suite with its own `module-info.java` runs on the module path as
  a consumer would: the module name, the exported packages, `internal` out of reach, a configuration provider found
  through `provides`, a custom assert in another module (section 16).
- **Unit tests run on the class path**, in the packages of the classes they test; they may use `internal`.
- Coverage gate: section 3.5.

## 9. Documentation

English, the language of the existing README.

- `README.md`: what it is; requirements; coordinates; quick start; supported types; the rules (null, equality, NaN,
  closeness, description); exceptions; custom assertions in ten lines with a link to the guide; overload notes;
  roadmap table; links.
- `docs/EXTENDING.md`: the extension guide. Choosing a base class; the protected API with one example each; a
  complete `MoneyAssert`; a non-`Iterable` container through `elements()`; a custom `Representation`; a custom
  `MessageFormatter`; an entry-point class for a project; what will work automatically in 2.1.
- `MIGRATION.md`: silent behavior changes first; then coordinates and Java version; then a complete old-to-new method
  table per 1.0.0 assert class.
- `CHANGELOG.md`: Keep a Changelog format.
- `docs/DESIGN.md`: this file.
- Rev. 2026-12-10: the README presents the library as runtime checks for production code (install with
  `implementation`, not `testImplementation`); `docs/CONFIGURATION.md` (section 15), `docs/DOMAIN-MODULES.md`
  (section 17.2), `docs/benchmarks.md` (section 14.2), and a README per module. Kotlin documentation is written
  Kotlin-first in `assertions-kotlin/README.md`.

## 10. Accepted trade-offs

| Trade-off | Accepted because | Revisit when |
|---|---|---|
| Same coordinates and package: no coexistence with 1.0.0, no shim | Owner requirement; a new package alone would not restore coexistence (2.2) | A user must run both versions in one module |
| Java 17 baseline drops Java 11 users | JUnit 6 and the language features used need 17 | Not planned |
| One dependency (JSpecify annotations, 4 KB, no code) | Real nullability for Kotlin and for null-checking tools. opentest4j was removed (5.6) | A strictly dependency-free POM is requested: try `compileOnlyApi` and check Maven and module-path consumers |
| Third-party publishing plugin | No official Gradle path to the Central Portal | Sonatype or Gradle ships one, or the plugin lags a Gradle release |
| About 45 final leaf classes with little or no body | Self-types need a concrete class to close `SELF`; named result types (`LongAssert`) are what users and AssertJ migrants expect | Not planned |
| `fail(...)` may return (extension authors must write `return fail(...)`) | Soft assertions without bytecode proxies; `expect` covers most assertions and has no such rule | A user-reported bug traced to this |
| `-Xlint`-clean overload set makes a few arguments ambiguous (`null`, types in two families) | A compile error with a named alternative is better than a silently chosen family | Repeated reports for one JDK type: add an explicit overload |
| Typed element parameters need a type argument for wildcard-typed actuals | Compile-time detection of `int` versus `long` mistakes | Repeated reports |
| Primitive array asserts take wrapper varargs: `that(longs).contains(1L)`, `that(bytes).contains((byte) 1)` | One implementation for eight array types; a primitive-varargs overload next to the inherited one is ambiguous | Requested: add distinctly named methods to the leaf |
| Exact closeness rejects `1.1` within `0.1` of `1.0` | One explainable rule with no rounding | Not planned; documented |
| `isEqualTo` on zoned date-times uses `equals`, not the instant (AssertJ compares instants) | One equality rule for every type | Requested: add `isAtSameInstantAs` |
| Group assertions use element equality, not the collection's own `contains` | Null-safe on every collection; one rule for iterables and arrays | Comparators in 2.1 |
| Process-wide defaults are static state | Checks run in domain code that has no container to inject from; per-chain settings exist where two parts of one process must differ | Two applications in one JVM need different defaults |
| One package cycle: {`core`, `object`, `text`} | `asString()` and `asInstanceOf(Class)` on every assert (4.6) | The owner wants zero cycles: merge the three packages |
| 56 new public or protected members (46 constructors, 5 hooks, 3 `Tolerance` factories, `accepts`, `Tuple.of`) | The price of packages by family; everything else went to the non-exported package (4.6) | Not planned |
| `internal` is hidden only on the module path | Most builds still use the class path; the package name and the documentation say "not API" (16) | A user depends on an internal class: nothing is owed to them |
| A passing check allocates the assert object, and a box for a primitive | A fluent, typed chain needs an object; the JIT removes it when the chain is inlined (14.2) | A measured hot path where it does not: add a static form for that check |
| Values are shown in messages by default | The message is for the developer; masking is one setting or one hook (14.4, precondition P5) | A deployment where the default leaked data |
| Kotlin extensions for a domain module are a separate artifact | No optional dependency inside `assertions-kotlin` (17.3) | The artifact stays under ten functions for two releases: fold it into the domain module's README as snippets or into `assertions-kotlin` |
| One name per check: some AssertJ aliases are missing | A smaller API to learn and keep | Requested alias by alias |
| `Year`/`Month`/`MonthDay` have `isBefore`/`isAfter`, not `isLessThan`/`isGreaterThan` (use `thatComparable` for those) | Keeps 1.0.0 call sites compiling; one vocabulary for all temporal types | Requested |

## 11. Not verified

- P1: the state of the `io.github.ones1kk` namespace and credentials in the Central Portal.
- `com.vanniktech.maven.publish` 0.37.0 lists Gradle 9.6.0 as the highest tested version. It configured and published
  locally on 9.9.3 for a Java and a Kotlin module; an upload to the Portal was not attempted.
- The GitHub Actions workflows were not run; action input names were not re-read for the new majors.
- Whether any published library depends on `io.github.ones1kk:assertions` 1.0.0 (2.3).
- JSpecify 1.0.1 exists (Maven Central, 2026-07-29); its changes were not reviewed. 1.0.0 is used because JUnit 6.1.3
  requires that version.
- How Java-only consumers that compile with `-Werror` and without JSpecify on the classpath react. With `api` scope it
  is always on the classpath; the question only arises if someone excludes it.
- Kotlin was checked with 2.5.0 only, by compilation; nothing was run. IDE behavior was not checked.
- Usage frequencies behind the 2.0 cut are judgment, not measurement.
- The AssertJ inventory was read from the 3.27.7 jar and guide; 4.0.0-M1 was not compared.
- The JUnit Jupiter versions the 2.1 extension must support (5.x and 6.x) and how it is compiled for both.
- IDE diff rendering from `AssertionFailedError` with custom value text was checked at the API level, not in an IDE.
  (Moot since rev. 2026-12-10.)

Rev. 2026-12-10:

- The rules of `assertions-korea` marked DE-FACTO or UNKNOWN in `assertions-korea/RULES.md`: the layout and the
  seventh digit of the resident registration number, its check digit (and whether numbers issued since
  2020-10-05 satisfy it), the business-number check digit, the corporate-number check digit (not implemented), the
  telephone number plan. The law texts on law.go.kr could not be read by the tools available (the pages load their
  text with scripts). The URL of the news report on the postal code was not kept.
- Jakarta Validation: only the way constraints are declared was read from the 3.1 specification; the violation
  API in section 14.5 is from memory.
- Guava `checkNotNull`: its exception type was beyond the part of the page that was read.
- The javadoc exclusion of `internal` was checked with the plain `javadoc` task, not with the publishing plugin's
  javadoc jar.
- `requires static transitive org.jspecify` was checked with the JSpecify jar present. A module-path consumer that
  excludes the jar was not tried.
- Kotlin Gradle plugin 2.5.0 documents Gradle 8.14 to 9.8.1 as fully supported
  (https://kotlinlang.org/docs/gradle-configure-project.html); this build uses 9.9.3. The two Kotlin modules and
  Dokka 2.3.1 build on 9.9.3 with the configuration cache and without a deprecation warning; nothing beyond the
  build was checked.
- Spring Boot: `assertions-spring-boot` compiles and its tests run against Spring Boot 4.2.0 (application context
  runner and MockMvc). It was not run inside a packaged application.
- Allocation numbers in 14.2 are one run with `ThreadMXBean`, not JMH. The allocation test with escape analysis
  switched off is a design, not a result.
- `publishAndReleaseToMavenCentral` and publishing several modules as one deployment were not run.
- Resolved by work package 1: `PackageDependencyTest`, `Chain`, the configuration loader and the exception factory
  are implemented and tested; the mechanical move and its manual fixes compile and pass the tests. The module test
  runs on JDK 17, 21 and 25 locally (`-PtestJdk`).

## 12. Probes

All in `/private/tmp/claude-501/s/036994914475/scratchpad/` (throwaway; not part of the repository). The probes of
the first version (the first six rows) were no longer in that directory on 2026-12-10.

| Probe | What it shows |
|---|---|
| `assertions-probe-v2/src` | All 74 types of 2.0.0 as compiling stubs (`javac --release 17 -Xlint:all -Werror`, JSpecify annotated). `AbstractAssert` and the message package are working code. |
| `assertions-probe-v2/usage/probe/Usage.java` | Result type of every entry-point overload; typed chains; `Asserts::that` as an `AssertFactory`. |
| `assertions-probe-v2/negative/N1..N10.java` | The intended compile errors (N8 is the one file that compiles: a boxed `Integer` argument to a `ShortAssert` goes through the `long` overload). |
| `assertions-probe-v2/ext` | Four custom assert classes in another package; a run of the failure pipeline with description, message override, custom representation, custom formatter, lazy rendering, and a collecting handler. |
| `gradle-probe-v2` | Multi-module build on Gradle 9.9.3 with the version catalog; `assertions-core` published as `assertions`; a Kotlin 2.5.0 module with the interop cases of 7.3. |
| `num-probe`, `gradle-probe` | From the first draft: exact closeness arithmetic; single-module build and publishing. |
| `jpms-probe` (rev. 2026-12-10) | Gradle 9.9.3, JUnit 6.1.3, Corretto 21: a reduced core with the package layers of 4.6 and a `module-info.java`, compiled with `--release 17 -Xlint:all -Werror`; unit tests on the class path; a `moduleTest` suite on the module path (named module, `internal` not exported and not reachable by reflection, a provider found through `provides`, a custom assert across modules); `[exports]` lint rejects an internal type in an API signature; javadoc without `internal`; a second Java module (`assertions-korea`) with `requires transitive`; a Kotlin 2.5.0 module with a contract-based `requireThat`. |
| `restructure/move_packages.py`, `move-probe` (rev. 2026-12-10) | The script of work package 1 run on a copy of `assertions-core`: 79 main and 48 test files moved, imports rewritten, 547 `bind` call sites rewritten; `move-probe/main-errors.txt` holds the 73 `javac` errors that section 4.6 resolves. |
| `alloc-probe/Alloc.java` (rev. 2026-12-10) | Bytes allocated per passing chain on the current code (14.2). |
| `assertj-src` (rev. 2026-12-10) | `org.assertj.core.configuration` of AssertJ 3.27.7, read for section 15. |

## 13. Out of scope

Renaming the GitHub repository; a relocation POM or a compatibility artifact for 1.0.0; formatter or static-analysis
plugins; Dependabot configuration; a documentation site; Groovy or Scala extensions. Rev. 2026-12-10, also out of
scope: a bridge to Jakarta Validation (constraint annotations backed by these checks); a properties file for the
core configuration (section 15); a WebFlux variant of the Spring handler; Spring Boot 3; default error codes for the
built-in checks; localized texts for the built-in checks.

## 14. Production use

Rev. 2026-12-10. The library runs inside production code: argument and state checks at the edge of a service, a
domain object guarding its invariants, validation of input. That changes five things.

### 14.1 Failure model

| Question | Decision | What decided it |
|---|---|---|
| Base type | `AssertException extends RuntimeException`, in `io.github.ones1kk.assertion.failure` | An `Error` passes through `catch (Exception)` boundaries and is treated as fatal by frameworks. The name is the one 1.0.0 used. |
| `IllegalArgumentException` as the base? | No | The library already uses `IllegalArgumentException` for a wrongly written assertion (5.2). A failed check must be distinguishable from that bug, and a state check is not an argument error. Callers who want it write `withException(IllegalArgumentException::new)`. |
| Who chooses the exception | The caller: per chain, or one default for the process (section 15) | Applications have their own exception hierarchy and their own mapping to HTTP status or error codes. |
| When it is chosen | Before the checks: `that(x).withException(...).isPositive()` | Checks throw at once. A terminal `orElseThrow(...)` would mean that a chain without it checks nothing, silently; in production that is a hole, not a failed test. |
| What the exception carries | A `Failure`: code, description, message, and the facts as label and rendered text | Handlers need data, not a string to parse. Rendered text only: the exception is serializable, and a masked value is masked everywhere (14.4). |
| opentest4j | Removed | Its only uses were the failure type and the IDE diff. |

```java
package io.github.ones1kk.assertion.failure;

public class AssertException extends RuntimeException {
    public AssertException(Failure failure, @Nullable Throwable cause);   // getMessage() is failure.message()
    public Failure failure();
}

public record Failure(@Nullable String code, @Nullable String description, String message, List<Detail> details)
        implements Serializable {
    public record Detail(String label, @Nullable String value) implements Serializable { }   // value is null for a bare statement
}

@FunctionalInterface
public interface ExceptionFactory {
    RuntimeException create(Failure failure, @Nullable Throwable cause);
    static ExceptionFactory standard();                                             // AssertException
    static ExceptionFactory ofMessage(Function<? super String, ? extends RuntimeException> constructor);
}
```

On every assert (`AbstractAssert`):

```java
SELF withExceptionFactory(ExceptionFactory factory);
SELF withException(Function<? super String, ? extends RuntimeException> constructor);   // withException(IllegalStateException::new)
SELF withCode(String code);                                                             // work package 2
```

Two method names because a method reference to an overloaded constructor cannot choose between two functional
parameter types. Derived asserts (`first()`, `extracting(...)`) inherit the factory and the code.

Nested requirements (`satisfies`, `allSatisfy`, `hasEntrySatisfying`) run user lambdas whose own chains throw. The
outer chain must tell "a nested check failed" from "the lambda has a bug", and can no longer do it by type, because
the nested chain may throw the application's exception. The pipeline remembers the exception it threw last on the
current thread, and the outer chain compares by identity. The write happens only when a check fails.

`Asserts.fail(message, args...)` and `catchThrowableOfType` go through the process default factory.

### 14.2 The cost of a passing check

Measured on the current code (`alloc-probe`, one run, Corretto 21, C2, `ThreadMXBean.getThreadAllocatedBytes`):

| Chain | Bytes per call |
|---|---|
| `that(object).isNotNull()`, `that(string).startsWith("hello").hasLength(11)`, `that(5).isPositive()` | 0 |
| `that(i + 1000).isGreaterThan(3)` / `.isPositive()` | 16 / 56 |
| `that(longValue).isLessThan(Long.MAX_VALUE)` | 24 |
| `that(string).isNotBlank()` | 112 |
| `that(list).isNotEmpty()` / `.hasSize(3).contains("a")` | 88 / 112 |

Zero is the best case: the JIT inlined the chain and removed the assert object, the lambda and the facts. Without
that (interpreter, C1, a call site too large to inline) the same call allocates the assert object, its `Context`
with two empty arrays, a capturing lambda, a `Fact` with its own lambda, a varargs array and a list. Group asserts
copy the whole collection into a snapshot on first use. None of this is acceptable as the designed cost.

Rules, in the order they are applied:

1. **No per-chain state until it is needed.** `AbstractAssert` holds `actual` and a nullable `Chain`. The `Chain` is
   created by `as`, `withFailMessage`, `withRepresentation`, `withMessageFormatter`, `withException...`, `withCode`,
   by binding a failure handler, or by a failure. (Work package 1, with the move of the state to `internal.Chain`.)
2. **A check is an inline condition; facts are built only on failure.**

   ```java
   public SELF isGreaterThan(A other) {
       checkArgument(other, "other");
       A a = actual;
       if (a != null && !unordered(a) && compare(a, other) > 0) {
           return self();
       }
       return fail(Fact.of("expected to be greater than", other));
   }
   ```

   `fail` does nothing on a skipped chain, and a skipped chain has a null `actual`, so the calls to `skipped()` in
   the family packages disappear with this form. (Work package 3: `lang`, `number`, `text`, `object`, then
   `collection`, `optional`. `time`, `io` and `throwable` may keep `expect`.)
3. **No copy of a `Collection` or an array.** A `List` is read in place, another `Collection` through its iterator
   and `size()`, an array through a view. Only an `Iterable` that is not a `Collection` is still read once into a
   snapshot, because it may be one-shot. Primitive arrays are not boxed element by element for size and emptiness.
   (Work package 3.)
4. **`expect` and `expectValue` stay** in the extension API. They are the safe form and they allocate; the guide
   says so and shows the inline form next to them.
5. **What is left:** the assert object, and the box of a primitive actual outside the `Integer` cache. Both are
   stated in the README. A primitive-specialized assert hierarchy is not planned (trade-off, section 10).

Verification is section 17.5: JMH with the GC profiler against a hand-written `if`, Guava, Spring and Commons Lang;
and a deterministic allocation test that runs with escape analysis switched off.

On the failure path the cost is an exception with a stack trace. The collecting mode creates no exception per
violation.

### 14.3 Collecting every violation

Validation of input should report every problem at once. The failure-handler seam that the first version built for
soft assertions does this; what changes is the API around it.

```java
Violations violations = Asserts.collect(v -> {                 // never throws for a violation
    v.that(order.amount()).as("amount").withCode("order.amount.positive").isPositive();
    v.that(order.items()).as("items").isNotEmpty();
    v.that(order.customerRrn(), ResidentRegistrationNumberAssert::new).isValid();
});
if (!violations.isEmpty()) { ... violations.list() ... }

Asserts.checkAll(v -> { ... });                                // throws one ViolationsException if any check failed
```

- `Validation` (root package): instance methods `that(...)` mirroring every `Asserts.that` overload, and
  `that(value, factory)` for custom and domain asserts. A reflection test keeps the two overload sets in step.
- `Violations` (`failure`): an immutable list of `Failure`; `isEmpty()`, `list()`, `throwIfAny()`.
- `ViolationsException extends AssertException` (`failure`): `failures()`; its message lists every failure. The
  process default `ExceptionFactory` is not consulted for it; `throwIfAny(Function<Violations, RuntimeException>)`
  is the way to throw something else.
- Inside a collecting block a failed navigation (`first()` on an empty list) yields one violation and a skipped
  chain, as the seam contract already guarantees.
- No thread-local state: the block receives the `Validation` instance.
- `checkAll` is the form the documentation shows first, because its result cannot be ignored by accident.

### 14.4 Messages: codes, localization, masking

**Error codes.** `withCode("order.amount.positive")` sets `Failure.code` for the rest of the chain. The built-in
checks have no default code: several hundred names would be frozen. Domain modules do give their checks a default
code through `failWithCode` (17.2), and `withCode` overrides it.

**Localization.** Two different texts are involved, and only one belongs to this library:

- The message for the end user is the application's. It is found by `Failure.code` in the application's message
  source; `assertions-spring-boot` does that lookup (17.4). The core stores the code and does not resolve it.
- The library's own text (`expected to be greater than: 10`) is English and is meant for logs and developers. A
  `MessageFormatter` receives the description and every fact with its label, so it can replace the layout or look
  the labels up in a bundle. The core ships no translations and no bundle lookup.

**Values in messages.** Messages end up in production logs and in HTTP responses.

- `Representation.masked()`: every value is printed as its type in angle brackets (`<String>`), `null` as `null`.
  Per chain with `withRepresentation(Representation.masked())`, for the process through the configuration.
- `Representation.standard().withMasked(Card.class, ...)` masks by type; `withType(Card.class, c -> ...)` already
  allows a partial form.
- `shownActual()` lets an assert class mask its own subject whatever representation is active. The resident
  registration number assert prints `900101-1******`.
- A `Failure` and an exception hold only rendered text, so there is one place where a value can leak.
- Default: values are shown, as today (precondition P5). What decides it: the message is read by developers, and
  the three libraries of 14.5 also print whatever the caller formats. A deployment that handles personal data sets
  `masked()` as the process default and opens individual types with `withType`.

### 14.5 Compared with the libraries it stands next to

Read on 2026-12-10 from the linked pages unless marked.

| | Spring `Assert` | Guava `Preconditions` | Commons Lang `Validate` | Jakarta Validation | This library |
|---|---|---|---|---|---|
| Source | Spring Framework 7.1.0 javadoc [1] | Guava javadoc [2] | Commons Lang 3.22.0 javadoc [3] | Specification 3.1 [4] | |
| Form | Static methods, `void` | Static methods | Static methods; several return the validated value | Constraint annotations on types, fields, methods, parameters | A typed fluent chain per value |
| Exception | `IllegalArgumentException`; `state` throws `IllegalStateException` | `checkArgument`: `IllegalArgumentException`; `checkState`: `IllegalStateException` | null: `NullPointerException`; otherwise `IllegalArgumentException`; index: `IndexOutOfBoundsException` | `ConstraintViolationException` (not verified) | `AssertException` or the caller's |
| Message | Written by the caller: a `String` or a `Supplier<String>` | Caller's template, `%s` only, formatted only on failure | Caller's `String.format` template; fixed defaults | Template per constraint, interpolated (not verified) | Built from the check: expectation, diagnostics, actual value; the caller adds a description or replaces it |
| Checks offered | 15 method names: null, text, emptiness, type | Boolean expression, null, index | Null, emptiness, blank, range, pattern, index, type, NaN / finite | Built-in constraint annotations, custom validators | Several hundred, by type |
| Structured failure, code | No | No | No | Violations with path and template (not verified) | `Failure` with code and facts |
| All violations at once | No | No | No | Yes | `Asserts.collect` / `checkAll` |
| Cost of a passing check | A static call | A static call; primitive overloads exist to avoid boxing and varargs arrays | A static call | Reflection and a validator provider at run time | An assert object unless the JIT removes it (14.2) |
| Stated scope | "Mainly for internal use within the framework"; points to Commons Lang and Guava | Preconditions of the caller only; `Verify` for the rest | Method arguments | Declarative validation of object models | Preconditions, state checks and input validation in application code |

[1] https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/util/Assert.html
[2] https://guava.dev/releases/snapshot-jre/api/docs/com/google/common/base/Preconditions.html
[3] https://commons.apache.org/proper/commons-lang/apidocs/org/apache/commons/lang3/Validate.html
[4] https://jakarta.ee/specifications/bean-validation/3.1/jakarta-validation-spec-3.1

What this library offers that the first three do not: the check knows the type, so the message needs no writing and
cannot be wrong; the exception type, a code and the facts are data; all violations can be collected; values can be
masked; a domain type gets its own checks with the same behavior. What it does not offer: the zero-allocation
guarantee of a static call, and the declarative integration of Jakarta Validation with persistence and web
frameworks. It is not a replacement for Jakarta Validation on object models that are already annotated.

### 14.6 What changes in the existing 2.0 code

| Place | Change |
|---|---|
| `AbstractAssert` | `build`, `report`, `reportNested`, `Context` move to `internal.Chain`; `AssertionFailedError` and `ValueWrapper` go; `failComparing(expected, actualValue, facts...)` keeps its signature and ignores the pair beyond the facts; `check` catches by identity (14.1); `satisfies`, `satisfiesAnyOf` use `RuntimeException` for a nested failure |
| `AbstractElementsAssert`, `AbstractMapAssert` (also its own `catch (AssertionError e)`), `OptionalAssert` | Nested failures typed `RuntimeException` |
| `FailureHandler` | `void handle(Failure failure, @Nullable Throwable cause, ExceptionFactory factory)` |
| `Asserts` | `fail`, `catchThrowableOfType` throw through the default factory; `setDefaultExceptionFactory`, `loadConfiguration` added; the import of `AssertionFailedError` goes |
| 314 `@throws AssertionError` javadoc lines | `@throws AssertException` (the documented default) |
| `build.gradle.kts`, `libs.versions.toml` | `api(libs.opentest4j)` and its catalog entries removed (JUnit still brings opentest4j to the test class path) |
| Tests: `TestSupport` and 16 other files (68 occurrences of `AssertionError` / `AssertionFailedError`) | The expected class becomes `AssertException`; the collecting handler receives `Failure` |
| `ReviewRegressionTest`, finding H8 | Inverted: a failure is a `RuntimeException`, is caught by `catch (Exception e)`, and is an `AssertException` |
| `CompileErrorTest` | The compile class path loses the opentest4j jar; the source text imports `io.github.ones1kk.assertion.Asserts` |
| `ApiSurfaceTest` | Lists exported packages only; expects one public constructor per leaf |
| `README.md`, `MIGRATION.md`, `CHANGELOG.md`, `docs/EXTENDING.md` | "for Java tests" and `testImplementation` / `<scope>test</scope>` become production wording and `implementation`; MIGRATION row 6 and the `AssertException` row; EXTENDING line "Do not throw `AssertionError` yourself" |

## 15. Global configuration

Rev. 2026-12-10. The settings: the default `Representation`, `MessageFormatter` and `ExceptionFactory`. New settings
are added as methods with a default.

**Where it lives: the core.** A check runs in a constructor, a static factory, a domain service called from a batch
job. None of these has a container to ask. The configuration must be reachable from static code, must not depend on
start-up order, and must work for applications that do not use Spring. `assertions-spring-boot` (17.4) feeds this
mechanism from application properties; it does not replace it.

**Precedence, highest first.**

1. The chain: `withRepresentation`, `withMessageFormatter`, `withExceptionFactory`.
2. Programmatic, process-wide: `Asserts.setDefaultRepresentation`, `setDefaultMessageFormatter`,
   `setDefaultExceptionFactory`. `Asserts.resetDefaults()` clears this layer only.
3. Discovered: implementations of `AssertionsConfiguration` found with `ServiceLoader`.
4. Built-in: `Representation.standard()`, `MessageFormatter.standard()`, `ExceptionFactory.standard()`.

```java
package io.github.ones1kk.assertion.config;

public interface AssertionsConfiguration {
    default int priority() { return 0; }                                    // higher wins
    default @Nullable Representation representation() { return null; }      // null: no opinion
    default @Nullable MessageFormatter messageFormatter() { return null; }
    default @Nullable ExceptionFactory exceptionFactory() { return null; }
}
```

Registered in `META-INF/services/io.github.ones1kk.assertion.config.AssertionsConfiguration` on the class path, or
with `provides ... with ...` in a module descriptor.

**Discovery.**

- Several providers are allowed. They are ordered by `priority()` descending, then by class name; each setting is
  taken from the first provider that returns a value. A library can ship defaults at priority 0 and an application
  overrides one setting at priority 10. There is no "ambiguous configuration" error to hit in production.
- Each provider method is called once; the results are kept for the life of the process.
- Loader: the thread context class loader; if it is null or yields no provider, the loader of the library.
- When: on first need, which is the first failure or the first call of `Asserts.loadConfiguration()`. Applications
  call `loadConfiguration()` at start-up; it throws if a provider cannot be instantiated. If discovery fails while
  a failure is being reported, that failure is reported with the built-in defaults and the error is kept for the
  next `loadConfiguration()` call: a broken configuration must not turn a validation error into a different
  exception.

**Thread safety.** The programmatic layer is three `volatile` fields; the discovered layer is published once under
a lock. Settings are read when a failure is built, so a change applies to chains created before it.

**Isolation.** The programmatic layer is process-wide. Code that needs a different behavior in one place uses the
chain; tests that set a default call `resetDefaults()` afterwards, which returns to the discovered configuration,
not to the built-in one. The library's own unit tests register no provider; they test discovery with class loaders
built in the test.

**Compared with AssertJ.** `org.assertj.core.configuration.Configuration` is documented at
https://docs.assertj.dev/assertj-core/3.27/assertions-guide/configuration/ ; the behavior below was read from the
sources of 3.27.7 (`ConfigurationProvider`, `Services`).

| | AssertJ | Here | Reason |
|---|---|---|---|
| Type | A class with setters, subclassed | An interface with default methods | Nothing to mutate; adding a setting is a new default method. |
| Layers | One: a discovered configuration is copied into the static setters by `apply()` | Two below the chain: programmatic over discovered | In AssertJ a later `apply()` overwrites earlier setters and there is no way back to the discovered values; `loadRegisteredConfiguration()` exists to control that order. Here `resetDefaults()` has a defined result. |
| Several providers | Falls back to the default configuration and prints to `System.err` | Merged by priority | Silent fallback is the worst outcome for a setting like masking. |
| Output | Prints the applied configuration to `System.out` | Prints nothing | A library in production code does not write to standard output. |
| Loader | The loader of the AssertJ class | Context loader, then the library's | Application servers and fat jars load the library and the application with different loaders. |
| Representation SPI | A second SPI with priorities, combined with the configuration's | One SPI | One mechanism. Per-type contributions are `withType` on the representation the provider returns. |

**Not included.** An `assertions.properties` file: the three settings are objects, so a file could only name
classes, which `ServiceLoader` does better and the module system understands. Revisit when two settings are plain
values. System properties: same.

## 16. Java module system

Rev. 2026-12-10. Checked on the probe (section 12) with Gradle 9.9.3, JUnit 6.1.3, Corretto 21, `--release 17`.

```java
/** Fluent, typed runtime checks. */
module io.github.ones1kk.assertion {
    requires static transitive org.jspecify;

    exports io.github.ones1kk.assertion;
    exports io.github.ones1kk.assertion.collection;
    exports io.github.ones1kk.assertion.config;
    exports io.github.ones1kk.assertion.core;
    exports io.github.ones1kk.assertion.failure;
    exports io.github.ones1kk.assertion.io;
    exports io.github.ones1kk.assertion.lang;
    exports io.github.ones1kk.assertion.message;
    exports io.github.ones1kk.assertion.number;
    exports io.github.ones1kk.assertion.object;
    exports io.github.ones1kk.assertion.optional;
    exports io.github.ones1kk.assertion.text;
    exports io.github.ones1kk.assertion.throwable;
    exports io.github.ones1kk.assertion.time;

    uses io.github.ones1kk.assertion.config.AssertionsConfiguration;
}
```

- `io.github.ones1kk.assertion.internal` is not exported and not opened.
- `org.jspecify`: JSpecify 1.0.0 is a multi-release jar with a module descriptor (`module org.jspecify`) under
  `META-INF/versions/9`. `static`: the annotations are not needed at run time. `transitive`: they appear in
  exported signatures. JUnit Jupiter 6.1.3 declares the same (`requires static transitive org.jspecify`).
- `org.opentest4j` 1.3.0 is a named module too, but it is no longer required (5.6).
- `uses` is needed for `ServiceLoader` when the library is a named module; without it the call fails there and
  works on the class path, which is why the module test exists.
- The `Automatic-Module-Name` manifest entry is removed. The old name was `io.github.ones1kk.assertion.core`; the
  module is `io.github.ones1kk.assertion`.

**Class path and module path, stated plainly.** On the class path the descriptor is ignored: every public class of
`internal` can be imported, and nothing but the package name, its `package-info` text and the documentation says
"not API". Most builds use the class path, including Gradle's own test runs. On the module path `internal` is not
visible at compile time ("package ... is not visible"), its members are "not accessible" even through a value
obtained elsewhere, and reflection fails with `IllegalAccessException`. The guarantee the library gives is about
compatibility, not about access: nothing in `internal` is kept stable.

**Build.** `javac` compiles `module-info.java` with `--release 17` like any other source; Gradle puts the
dependencies of a source set on the module path when the source set contains a module descriptor.

**Tests.** Three ways were considered:

| Setup | What it takes | Verdict |
|---|---|---|
| Unit tests on the class path (no descriptor in `src/test/java`) | Nothing; Gradle does this by default | **Chosen** for the 353 unit tests. They stay in the packages of the classes they test and use `internal` freely. They do not exercise the descriptor. |
| A second suite with its own descriptor, on the module path | A `jvm-test-suite` named `moduleTest`; `opens` of the test package to `org.junit.platform.commons` | **Chosen** for a handful of tests that check what only the module path shows: exports, `uses`, reflection, an extension in another module. |
| Unit tests patched into the module (`--patch-module`) | Compiler and JVM arguments that IDEs do not pick up (Gradle's guide says so) | Rejected: more setup than the two above, for no check they do not already make. |

**Javadoc.** The `javadoc` task documents every source file it is given, including `internal`. It is excluded from
the task's sources and the source directory is passed as `-sourcepath` so that references still resolve.

**Other modules.** `assertions-korea` has a descriptor (`io.github.ones1kk.assertion.korea`, `requires transitive
io.github.ones1kk.assertion`). The Kotlin and Spring modules use `Automatic-Module-Name`: a Kotlin module needs
`module-info.java` compiled by `javac` against Kotlin output, and Spring's own jars are automatic modules. No
module gets a qualified export of `internal`; the sibling modules use the public API only, which is the test of
that API.

## 17. Modules beyond the core

Rev. 2026-12-10.

### 17.1 Layout

| Gradle project | Artifact | Module name | Root package | Depends on (api) |
|---|---|---|---|---|
| `assertions-core` | `assertions` | `io.github.ones1kk.assertion` (descriptor) | `io.github.ones1kk.assertion` | `org.jspecify:jspecify` |
| `assertions-korea` | `assertions-korea` | `io.github.ones1kk.assertion.korea` (descriptor) | `...assertion.korea` | core |
| `assertions-kotlin` | `assertions-kotlin` | `io.github.ones1kk.assertion.kotlin` (automatic) | `...assertion.kotlin` | core, `kotlin-stdlib` |
| `assertions-korea-kotlin` | `assertions-korea-kotlin` | `io.github.ones1kk.assertion.korea.kotlin` (automatic) | `...assertion.korea.kotlin` | korea, kotlin |
| `assertions-spring-boot` | `assertions-spring-boot` | `io.github.ones1kk.assertion.spring.boot` (automatic) | `...assertion.spring.boot` | core; Spring Boot as `compileOnly` plus what auto-configuration needs |
| `assertions-bom` | `assertions-bom` | — | — | constraints on all of the above |
| `assertions-benchmarks` | not published | — | `...assertion.benchmarks` | core, korea; Guava, Spring, Commons Lang for comparison |

Direction: core <- korea <- korea-kotlin; core <- kotlin <- korea-kotlin; core <- spring-boot. No module depends on
`assertions-spring-boot` or on the benchmarks. All modules share one version and are released together.

### 17.2 Domain modules, and `assertions-korea`

A domain module adds checks for values of one domain using only the public extension API of the core, from another
named module. The pattern, written down in `docs/DOMAIN-MODULES.md` for the next module (money and currency):

- Artifact `assertions-<domain>`, module and package `io.github.ones1kk.assertion.<domain>`.
- One entry class `<Domain>Asserts` with static `thatXxx(value)` methods. The values are usually strings, so the
  entry methods are named, not overloads of `that`.
- One final assert class per value type, with a public constructor, so `XxxAssert::new` is an `AssertFactory` for
  `Asserts.that(value, factory)` and for `Validation.that(value, factory)`.
- The assert class extends the base of its representation (`AbstractCharSequenceAssert<SELF, String>`), so the text
  checks remain available.
- Checks are written in the inline form of 14.2 and fail with `failWithCode("<domain>.<value>.<rule>", facts...)`.
- A value that identifies a person overrides `shownActual()` and prints a masked form.
- The rules themselves are static functions in a package-private class, tested by tables of valid and invalid
  values taken from the source of the rule.
- No dependency other than the core.

`assertions-korea`, package `io.github.ones1kk.assertion.korea`, entry class `KoreaAsserts`:

| Assert | Checks | Status of the rules |
|---|---|---|
| `ResidentRegistrationNumberAssert` (주민등록번호) | `isWellFormed` (13 digits, optional hyphen after the sixth, seventh digit 1-8); `hasValidBirthDate`; `isValid` (both); `hasValidChecksum` as a separate check, never part of `isValid`; masked as `900101-1******` | Layout and seventh digit DE-FACTO; the end of area codes in October 2020 VERIFIED (news); the check digit DE-FACTO, and whether numbers issued since 2020-10-05 satisfy it UNKNOWN |
| `ForeignerRegistrationNumberAssert` (외국인등록번호) | The same checks, seventh digit 5-8 | DE-FACTO |
| `BusinessRegistrationNumberAssert` (사업자등록번호) | `isValid` (10 digits, optional hyphens 3-2-5); `hasValidChecksum` | DE-FACTO; the National Tax Service publishes no algorithm |
| `CorporateRegistrationNumberAssert` (법인등록번호) | `isValid` (13 digits, optional hyphen 6-7); no check digit | Structure VERIFIED from a quoted extract of the 대법원규칙; check digit UNKNOWN, not implemented |
| `PhoneNumberAssert` | `isMobile`, `isLandline`, `isValid`; with or without hyphens; the middle group masked | DE-FACTO; the 전기통신번호관리세칙 was not read |
| `PostalCodeAssert` (우편번호) | `isValid`: five digits | VERIFIED from a news report |
| `HangulAssert` | `containsOnlySyllables` (AC00..D7A3), `containsOnlyJamo` (compatibility jamo 3131..318E), `containsOnlyChoseong`, `containsHangul`, `matchesChoseong` | VERIFIED against Unicode `Blocks.txt` and the JDK's Unicode data |
| Bank account numbers | — | **Excluded.** Formats differ per bank and no public rule is known. |

Sources, dates and the status of every rule: `assertions-korea/RULES.md`. VERIFIED means read in an official or
near-official source; DE-FACTO means only blog posts, open-source validators and common practice; UNKNOWN rules are
not implemented. The package documentation points to `RULES.md`, and the Javadoc of every `hasValidChecksum` says
that its formula is unofficial.

### 17.3 Kotlin

`assertions-kotlin`, Kotlin 2.5.0, `explicitApi()`, JVM target 17, `kotlin-stdlib` as the only added dependency.
Production use changes what it offers (section 7.2 listed test helpers):

```kotlin
// checks and returns the value as non-null (contract: returns() implies value != null)
inline fun <T : Any> requireThat(value: T?, block: ObjectAssert<T>.() -> Unit = {}): T
inline fun requireThat(value: String?, block: StringAssert.() -> Unit = {}): String       // and Int, Long, collections ...

// reified type check with a smart cast (contract: returns() implies value is T)
inline fun <reified T : Any> requireIs(value: Any?): T
inline fun <reified T : Any> AbstractAssert<*, *>.isInstanceOf(): ObjectAssert<T>

// scope block on one subject
inline fun <S : AbstractAssert<S, *>> S.and(block: S.() -> Unit): S

// collecting DSL
inline fun collect(block: Validation.() -> Unit): Violations
inline fun checkAll(block: Validation.() -> Unit)

// Kotlin types
fun <A : Comparable<A>> AbstractComparableAssert<*, A>.isIn(range: ClosedRange<A>)
fun AbstractCharSequenceAssert<*, *>.matches(regex: Regex)
infix fun <S : AbstractAssert<S, *>> S.describedAs(description: String): S                 // that(x) describedAs "amount"
```

- A contract-based `requireThat(value: String?) { isNotEmpty() }` with a smart cast after it compiled and ran on
  the probe.
- Infix is used where it reads as a sentence and takes one argument; checks themselves stay ordinary calls, so
  that a chain is still a chain.
- `assertions-korea-kotlin`: `requireResidentRegistrationNumber(value)`, `String?.isValidBusinessRegistrationNumber()`
  style helpers and `Validation` extensions (`residentRegistrationNumber(value)`), in their own artifact so that
  `assertions-kotlin` has no optional dependency. The same split applies to later domain modules.
- Documentation: `assertions-kotlin/README.md` is written Kotlin-first and every snippet in it is a compiled test.

As built, three names differ from the sketch above. `requireThat` with a block cannot be overloaded on `List`,
`Collection` and `Map` next to the generic `T : Any` form (the call is ambiguous), so those are `requireThatList`,
`requireThatCollection` and `requireThatMap`. `isIn(range)` would be hidden by the member `isIn(vararg)`, so the
range form is `isInRange`. `collect` and `checkAll` are inline and create the `Validation` themselves, through its
public constructor, so that the block may call suspend functions. KDoc is checked by Dokka with
`reportUndocumented` and `failOnWarning`; the Kotlin modules have no coverage gate, because JaCoCo does not
attribute inline functions.

### 17.4 Spring Boot

`assertions-spring-boot`, built against Spring Boot 4.2.0 (Java 17 or later, Spring Framework 7.1.0:
https://docs.spring.io/spring-boot/system-requirements.html). It does three things the core cannot do, because
they need a container:

| Feature | Design |
|---|---|
| Configuration from application properties | `assertions.values = shown \| masked`; `assertions.web.enabled`, `assertions.web.status` (default 400). An auto-configuration applies them through `Asserts.setDefault...` when the context starts and calls `Asserts.loadConfiguration()`. Beans of type `Representation`, `MessageFormatter` or `ExceptionFactory`, if the application defines them, are applied the same way. |
| Messages by code | A `Failure` with a code is resolved through the application's `MessageSource` with the request locale; the library's English text is the fallback and the log message. |
| HTTP mapping | A `@RestControllerAdvice` turns `AssertException` into a `ProblemDetail` (RFC 9457; https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html) with the code and, for a `ViolationsException`, a `violations` array of code, description and message. Off unless `assertions.web.enabled=true`: the library cannot know whether a failed check was the client's fault or an internal invariant. |

Limits that the module documents: the defaults are static, so two application contexts in one JVM share them and
the last one started wins; checks that run before the context starts use the discovered configuration. Web support
is Spring MVC only and is conditional on its classes.

As built: `FailureMessages` resolves a code with the description as `{0}` and the shown value as `{1}`;
`FailureProblemDetails` maps any `FailureCarrier` to a `ProblemDetail`, for applications whose own exceptions carry
the failure; the advice, `AssertExceptionHandler`, handles `AssertException` only and is ordered at `0`. Closing the
context calls `Asserts.resetDefaults()`. Every bean except the one that applies the defaults backs off when the
application defines its own.

### 17.5 Benchmarks

`assertions-benchmarks`, not published and not part of `check`:

- JMH 1.37 with the `java` plugin, the annotation processor `jmh-generator-annprocess` and a `JavaExec` task
  `jmh`. No Gradle plugin: `me.champeau.jmh` 0.7.4 exists but was not checked against Gradle 9.9.3.
- Benchmarks: null, text, number range and collection checks, each as a hand-written `if`, as
  `Objects.requireNonNull` where it applies, with Guava 33.8.0-jre, Spring Framework 7.1.0, Commons Lang 3.22.0,
  and with this library (one check, a chain of three, with a description, a collecting block, a failing check).
- Each is run with `-prof gc`; the reported numbers are time and `gc.alloc.rate.norm`. A second run uses
  `-XX:-DoEscapeAnalysis` to show the designed cost rather than the optimized one.
- Results go to `docs/benchmarks.md` with the machine, JDK and commit.
- A deterministic gate, in the core's `check`: a test task that runs with `-XX:-DoEscapeAnalysis` and asserts, with
  `ThreadMXBean.getThreadAllocatedBytes`, that listed chains allocate no more than the assert object (and a box
  where the actual is a primitive). Not verified: that the counter is exact enough for an equality assertion; if
  it is not, the test asserts an upper bound.

### 17.6 BOM

`assertions-bom` (`java-platform`) lists every published module at the project version. It is published because
five artifacts share one version. The release workflow publishes all six artifacts from one tag with
`publishAndReleaseToMavenCentral`.

## 18. Order of work

Rev. 2026-12-10. Each step ends with `./gradlew build` passing. The steps, files and commands are in the plan
(`/private/tmp/claude-501/s/036994914475/scratchpad/assertions-restructure-plan.md`).

1. Core: move to the packages of 4.6 (script, then the manual edits of the table in 4.6); `module-info.java` and
   the module test; `AssertException`, `Failure`, `ExceptionFactory`, removal of opentest4j; `Chain` created
   lazily; `AssertionsConfiguration` and the loader.
2. Core: `Validation`, `Violations`, `ViolationsException`; `withCode`, `failWithCode`; `Representation.masked()`.
3. `assertions-benchmarks`; the inline form and the collection rules of 14.2; the allocation test.
4. `build-logic`; `assertions-korea` after its rules are confirmed.
5. `assertions-kotlin`, `assertions-korea-kotlin`.
6. `assertions-spring-boot`.
7. `assertions-bom`; README per module, `docs/`; CI for all modules; release.
