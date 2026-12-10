# Design: assertions 2.0

Status: proposal, not implemented. Written 2026-12-09 against `master` @ 321af65 (`develop` is the same commit).
Scope: a ground-up rewrite of the code behind the existing name. The library stays `io.github.ones1kk:assertions`, the
entry point stays `Asserts.that(...)`. Source and binary compatibility with 1.0.0 are broken; every break is listed in
`MIGRATION.md` (section 9).

What follows the existing repository, and what is new to it:

| Kept from 1.0.0 | New to this repository |
|---|---|
| groupId `io.github.ones1kk`, artifactId `assertions` | Multi-module Gradle build in Kotlin DSL, version catalog |
| Root package `io.github.ones1kk.assertion.core`, class `Asserts`, method `that` | Runtime dependencies on opentest4j and JSpecify |
| The `AbstractXxxAssert<SELF, ACTUAL>` + `XxxAssert` pair as the shape of an assert class | A failure pipeline (`Fact` -> `MessageFormatter` -> failure handler) shared by every assert |
| `as(String, Object...)` with `{}` placeholders | `Representation` as a public extension point |
| The idea of a pluggable message format (`configure(Formattable)`) | A third-party publishing plugin (Central Portal) |
| Apache-2.0 header, English docs | |

## 0. Preconditions

Nothing blocks implementation. Two items must be settled before the first release, because published coordinates and
dependencies cannot be withdrawn.

| # | Precondition | Blocks | State |
|---|---|---|---|
| P1 | Maven Central Portal access: the namespace `io.github.ones1kk` is visible at central.sonatype.com, a Portal user token exists, and a GPG key is available as GitHub secrets. | Release only | Not verified |
| P2 | The owner accepts the consequences of keeping coordinates and package (section 2.2): 1.0.0 and 2.0.0 cannot be used side by side in one module, and there is no compatibility layer. | Release only | Open |

## 1. Why a rewrite

The 1.0.0 code has 198 main source files for about 25 asserted types. Its main entry point does not compile for collections,
arrays and maps; numeric logic goes through `double`; failures are `RuntimeException`; nulls throw
`NullPointerException`; the build does not run on current JDKs (review: 1 critical, 8 high, 13 medium findings). The
structure causes the defects: five files per type, 73 interfaces of which about 46 have exactly one implementation,
numeric code copy-pasted six times, and no single place where a failure is built.

Goals, in priority order:

1. Assertions are correct and type-check through the public entry point.
2. Every failure message shows what was expected and what the value was, without effort from the user.
3. No surprises from `null`, `NaN`, signed zero, or numbers above 2^53.
4. Users can add assertions for their own types that behave exactly like the built-in ones: same chaining, same
   description handling, same message layout, same failure modes.
5. Feature parity with AssertJ core, reached in releasable phases (section 6). Breadth never comes before 1-3.

## 2. Identity, coordinates and migration

### 2.1 Decisions

| Thing | 1.0.0 | 2.0 | Reason |
|---|---|---|---|
| groupId / artifactId | `io.github.ones1kk` / `assertions` | unchanged | Owner requirement. Releases up to 1.0.0 exist under these coordinates (git tags 0.0.2 to 1.0.0); 2.0.0 is the next version of the same artifact. |
| Version | 1.0.0 | 2.0.0 | Breaking release of the same artifact. |
| Root package | `io.github.ones1kk.assertion.core` | unchanged | See 2.2. With a Kotlin module coming, `core` now names a real module. |
| Entry point | `Asserts.that(x)` (+ duplicate `AssertsForType`) | `Asserts.that(x)` | Owner requirement. `AssertsForType` is removed. |
| Related entry methods | none | `thatThrownBy`, `thatCode`, `thatExceptionOfType`, `catchThrowable`, `thatObject`, `thatComparable`, `thatIterable`, `thatCharSequence` | All start with `that`, so `Asserts.` completion lists them together and none collides with JUnit or AssertJ static imports. |
| Module names | one project | `assertions-core` (publishes `assertions`), later `assertions-junit-jupiter`, `assertions-kotlin` | Section 3.2. |
| Kotlin package (later) | — | `io.github.ones1kk.assertion.kotlin` | One package root per module, so the modules never split a package (required by JPMS). |
| Sub-packages | 40, one per JDK type | 2: `...core` and `...core.message` | Section 4.6. |
| Failure type | `AssertException` (RuntimeException) | `org.opentest4j.AssertionFailedError` | Section 5.6. |
| Tolerance | `Offset.offset(x)`, `Double` percentage | `Asserts.within(x)`, `byLessThan(x)`, `withinPercentage(p)` returning `Tolerance` | Reads as a sentence: `isCloseTo(10, within(2))`. One non-generic class replaces two generic ones. |

### 2.2 Can the package stay? Yes, and it should

What decides it: whether a different package would buy anything once the coordinates stay the same.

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
  by name must fix the imports (`...core.LongAssert`).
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
  6. Failures are `AssertionError`s: `catch (Exception e)` no longer swallows them.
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
| Dependency (api) | `org.opentest4j:opentest4j:1.3.0` | 5.6 |
| Dependency (api) | `org.jspecify:jspecify:1.0.0` | 3.3 |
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
├─ assertions-core/                 publishes io.github.ones1kk:assertions        (2.0.0)
├─ assertions-junit-jupiter/        publishes ...:assertions-junit-jupiter        (2.1.0, section 6.3)
└─ assertions-kotlin/               publishes ...:assertions-kotlin               (section 7)
```

- The core module's directory and Gradle project are named `assertions-core`; its artifactId is set to `assertions`.
  The directory name says what the module is next to its siblings; the artifactId is the one users already have.
- The root project is named `assertions-root` so that no Gradle project shares the identity
  `io.github.ones1kk:assertions` with the published artifact.
- All modules share one version, set in `gradle.properties`.
- **Version catalog: yes.** The first draft said "no catalog until a second module appears". A second and third
  module are now planned, and the catalog is one file.
- **Convention plugins: not yet.** With one module, a `build-logic` build would be a layer with one user. The shared
  configuration (toolchain, `--release 17`, lint flags, JaCoCo, publishing POM) moves into a convention plugin in the
  release that adds the second published module (2.1.0).
- Compiler flags for main sources: `-Xlint:all -Werror`.
- `Automatic-Module-Name: io.github.ones1kk.assertion.core`. No `module-info.java` (section 11).

### 3.3 JSpecify

Both packages are `@NullMarked`; every parameter and return type that may be null is `@Nullable`. This is done now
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
- `./gradlew publishToMavenCentral` uploads a deployment that the owner releases by hand in the Portal.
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
        ├─ AssertionFailedError         carries expected/actual for IDE diffs where there is a pair
        └─ FailureHandler               throw now (2.0) | collect (soft, 2.1) | abort the test (assumptions, 2.1)
```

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
`ThrowableTypeAssert`; in `core.message`: `Fact`, `Representation`, `StandardRepresentation`, `MessageFormatter`.

73 public types (1.0.0: 198 files for a quarter of the coverage). The count is not a goal; the rule in 4.3 is.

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
| `FailureHandler` (package-private interface) | throw; a collector in tests | The seam for soft assertions and assumptions. Not public in 2.0. Shipped now, with a second implementation in the test suite, so that the contract "a failure may not throw" is exercised by every assertion before 2.1 depends on it. |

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
| `areEqual(a, b)` | The equality of this chain (5.1). Always used instead of `equals`, so that comparator support (2.1) changes one method. |

An assertion written with `expect` or `expectValue` cannot throw `NullPointerException` on a null actual, cannot
forget the description, and cannot bypass soft mode. That is the point of making these the only primitives.

Bases with a hook: `AbstractElementsAssert.elements(actual)` (a container that is not `Iterable` gets all group
assertions from this one method), `AbstractPathAssert.path(actual)`, `AbstractNumberAssert.toBigDecimal(value)`
(for a `Number` type whose `toString()` is not a plain decimal).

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
The failure handler is not public until 2.1. Package-private hooks (`compare`, `unordered`, URI getters) are
library-internal.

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

| Package | Contents |
|---|---|
| `io.github.ones1kk.assertion.core` | `Asserts`, every assert class, the functional interfaces, `Tolerance`, `Tuple`; package-private helpers (`Args`, `Templates`, `Numbers`, `Elements`, `Defaults`, `FailureHandler`) |
| `io.github.ones1kk.assertion.core.message` | `Fact`, `Representation`, `StandardRepresentation`, `MessageFormatter` |

All assert classes share one package so that helpers and hooks can stay package-private and unreachable by users. A
package per JDK type (1.0.0) would force every helper and hook to be public. The message types are separate because
they are self-contained and are what a user imports when customizing output, without the sixty assert classes around
them. Revisit when a second module needs a helper: it then moves to a package that is not part of the API.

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

Assertion failures are `org.opentest4j.AssertionFailedError`, a subclass of `AssertionError`.

- Not caught by `catch (Exception)` in code under test; reported as a failure by every runner.
- For equality-style assertions the error carries expected and actual, which IDEs use for their diff view.
- Cost: a 14 KB dependency already present in every JUnit 5 or 6 project. It also provides `TestAbortedException` and
  `MultipleFailuresError`, which assumptions and soft assertions need in 2.1.
- Usage errors are `IllegalArgumentException`, never the failure type. I/O problems in path assertions are
  `UncheckedIOException`.
- Failures of throwable asserts attach the asserted throwable as the cause.
- A failure is built and handed to the chain's failure handler. In 2.0 the handler always throws.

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

| Area (AssertJ) | Main content | Phase |
|---|---|---|
| Common: `isEqualTo`, `isSameAs`, `isIn`, `isInstanceOf...`, `hasToString`, `hasSameClassAs`, `matches`, `satisfies`, `satisfiesAnyOf`, `asInstanceOf`, `asString` | | **2.0** |
| Description, `withFailMessage`, representation (per assertion, global) | | **2.0**; `ServiceLoader` discovery 2.5 |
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
| Soft assertions: `SoftAssertions`, `assertAll`, `assertSoftly`, auto-closeable, JUnit 5 extension with field and parameter injection, custom soft providers, collection callback | | 2.1 |
| Assumptions: `assumeThat...` | | 2.1 |
| `Condition`, `allOf`/`anyOf`/`not`, `is`/`has`/`are`/`have`/`areAtLeast`... | | 2.1 |
| Comparison strategies: `usingComparator`, `usingElementComparator`, `usingComparatorForType`, `usingEquals` | | 2.1 |
| `InstanceOfAssertFactories` | constants for generic targets | 2.1 |
| Recursive comparison and recursive assertion | | 2.2 |
| `Future`, `CompletableFuture`, `CompletionStage` | | 2.5 |
| `Stream`, `IntStream`..., `Iterator`, `Spliterator` | | 2.5 |
| `Predicate` and primitive predicates | `accepts`, `rejects` | 2.5 |
| `java.util.regex.Matcher` | | 2.5 |
| Atomic types, `LongAdder` | | 2.5 |
| Configuration: stack-trace filtering, max elements and line length, `Configuration` via `ServiceLoader`, description consumer, `withThreadDumpOnError` | | 2.5 |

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
message formatter, failure-handler seam). Rule for the cut: every type that had an assert in 1.0.0 keeps one, and
the assertions that make up day-to-day use of AssertJ are present and correct. Nothing in 2.0.0 is a partial
implementation of a feature: recursive comparison, soft assertions and comparators are whole features and each gets
its own release instead of a reduced version here.

### 6.3 Roadmap

Each release is usable on its own. Later releases only add (4.8).

| Release | Theme | Contents | Depends on |
|---|---|---|---|
| **2.0.0** | Core | 6.2 | — |
| **2.1.0** | Failure modes and comparison strategies | `SoftAsserts` (instance `that(...)` mirroring every `Asserts.that`, `check(assert)` for custom asserts, `assertAll()`, `AutoCloseable`), `Asserts.softly(...)`; `Assumes.that(...)` (throws `TestAbortedException`); new module `assertions-junit-jupiter` with an extension that injects `SoftAsserts` as a parameter or field and calls `assertAll()` after each test; `Condition` with `allOf` / `anyOf` / `not`, `satisfies(Condition)` and the group forms; `usingComparator`, `usingElementComparator`, `usingComparatorForType`; `AssertFactories` constants; a reflection test that keeps `Asserts`, `SoftAsserts` and `Assumes` in step; shared build logic moves to a convention plugin | The failure-handler seam and `areEqual` from 2.0 |
| **2.2.0** | Object graphs | `usingRecursiveComparison()` with its configuration (ignoring fields / types / regexes / null fields / collection order, comparators and equals per field and type, strict type checking), `usingRecursiveFieldByFieldElementComparator`, `usingRecursiveAssertion()`; field and property access by name: `extracting("a.b")`, `hasFieldOrProperty(WithValue)`, `hasNoNullFieldsOrProperties(Except)`, `hasAllNullFieldsOrProperties`, `hasOnlyFields` | Comparison strategies from 2.1 |
| **Kotlin** | `assertions-kotlin` | Section 7. Released with the core version it is built against | 2.1 (soft assertions) |
| **2.3.0** | Time and text | The java.time full set and the string long tail of 6.1; `java.util.Date` | — |
| **2.4.0** | Groups, maps, numbers, exceptions: the long tail | The "long tail" rows of 6.1 for groups, maps, optionals, numbers and throwables; 2D arrays; `byte[]` conversions | `Condition` from 2.1 for `areAtLeast`... |
| **2.5.0** | I/O, concurrency, functional types, reflection, configuration | `InputStream`, file and directory content, digests; futures; streams, iterators, spliterators; predicates; `Matcher`; atomics; `Class` members; URI parameters; global configuration and `ServiceLoader` discovery; stack-trace filtering | — |

The order of 2.2 to 2.5 can change; the stated dependencies are the only constraints. Recursive comparison is placed
after 2.1 because its per-type and per-field comparators are the comparison strategies of 2.1.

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
| Byte, Short, Integer, Long, Float, Double asserts | same class names in `...core`; all methods kept | kept |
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
| `AssertException` | `AssertionFailedError` | replaced |
| commons-lang3, commons-io, maven-resources-plugin on the classpath | not provided | dropped |

## 7. Kotlin

A Kotlin release follows the Java rewrite. It is not implemented now; the Java API is shaped for it now.

### 7.1 Choices made in the Java API

| Concern | Choice |
|---|---|
| Nullability | JSpecify `@NullMarked` packages and `@Nullable` (3.3). Kotlin sees `that(actual: String?)`, a non-null lambda parameter in `matches { it.length }`, and `List<String?>` as an element type that allows null. |
| Keywords | No public method is named with a Kotlin hard keyword except `as`, which has the keyword-free twin `describedAs`. 1.0.0 `is(Predicate)` becomes `matches`. `Condition` (2.1) will be used through `satisfies(Condition)`, not only `is(...)`. No `in`, `object`, `when`, `fun`, `val` method names. |
| Lambdas | Every functional parameter is a functional interface (SAM) and is the last parameter. |
| Varargs of lambdas | `satisfies(a, b)` takes `ThrowingConsumer...`; Kotlin converts several lambdas. |
| Overloads on primitive vs wrapper | `that(int)` / `that(@Nullable Integer)`: Kotlin selects by nullability. |
| Soft assertions (2.1) | Instance-based (`SoftAsserts`), no thread-local state, so a soft block can suspend and resume on another thread. |
| Module boundaries | Kotlin code lives in `io.github.ones1kk.assertion.kotlin`; it needs no access to package-private Java members. Custom asserts written in Kotlin use the same protected API. |

### 7.2 Sketch of `assertions-kotlin`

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
- **Failures assert type and full message.** A helper checks that the error class is exactly `AssertionFailedError`
  and compares `getMessage()` with a text block. "Some exception was thrown" is never accepted.
- **Boundary tables** (parameterized): `MIN_VALUE` / `MAX_VALUE`, 2^53 ± 1, `±0.0`, `NaN`, `±Infinity`, negative and
  zero in closeness, null actual, null argument, immutable (`List.of`, `Set.of`, `Map.of`) and sorted collections,
  one-shot iterables, empty varargs.
- **Seam contract** (new): every failing case in the suite is written as a function of the failure handler and run
  twice: with the throwing handler (exact error type and message) and with a collecting handler, where the call must
  return normally and the first recorded failure must carry the same message. A separate test covers skipped chains
  after a failed navigation. This is what guarantees that soft assertions in 2.1 need no change to any assert class.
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
- **API surface test**: the set of public types is compared with a checked-in list, so an accidental public class
  fails the build.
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

## 10. Accepted trade-offs

| Trade-off | Accepted because | Revisit when |
|---|---|---|
| Same coordinates and package: no coexistence with 1.0.0, no shim | Owner requirement; a new package alone would not restore coexistence (2.2) | A user must run both versions in one module |
| Java 17 baseline drops Java 11 users | JUnit 6 and the language features used need 17 | Not planned |
| Two dependencies (opentest4j, JSpecify) | IDE diff and standard failure types; real nullability for Kotlin | A dependency-free artifact is requested |
| Third-party publishing plugin | No official Gradle path to the Central Portal | Sonatype or Gradle ships one, or the plugin lags a Gradle release |
| About 45 final leaf classes with little or no body | Self-types need a concrete class to close `SELF`; named result types (`LongAssert`) are what users and AssertJ migrants expect | Not planned |
| `fail(...)` may return (extension authors must write `return fail(...)`) | Soft assertions without bytecode proxies; `expect` covers most assertions and has no such rule | A user-reported bug traced to this |
| `-Xlint`-clean overload set makes a few arguments ambiguous (`null`, types in two families) | A compile error with a named alternative is better than a silently chosen family | Repeated reports for one JDK type: add an explicit overload |
| Typed element parameters need a type argument for wildcard-typed actuals | Compile-time detection of `int` versus `long` mistakes | Repeated reports |
| Primitive array asserts take wrapper varargs: `that(longs).contains(1L)`, `that(bytes).contains((byte) 1)` | One implementation for eight array types; a primitive-varargs overload next to the inherited one is ambiguous | Requested: add distinctly named methods to the leaf |
| Exact closeness rejects `1.1` within `0.1` of `1.0` | One explainable rule with no rounding | Not planned; documented |
| `isEqualTo` on zoned date-times uses `equals`, not the instant (AssertJ compares instants) | One equality rule for every type | Requested: add `isAtSameInstantAs` |
| Group assertions use element equality, not the collection's own `contains` | Null-safe on every collection; one rule for iterables and arrays | Comparators in 2.1 |
| Process-wide defaults are static state | Parity with AssertJ; per-chain settings exist for tests that must not share state | Parallel-test problems reported |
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

## 12. Probes

All in `/private/tmp/claude-501/s/036994914475/scratchpad/` (throwaway; not part of the repository):

| Probe | What it shows |
|---|---|
| `assertions-probe-v2/src` | All 74 types of 2.0.0 as compiling stubs (`javac --release 17 -Xlint:all -Werror`, JSpecify annotated). `AbstractAssert` and the message package are working code. |
| `assertions-probe-v2/usage/probe/Usage.java` | Result type of every entry-point overload; typed chains; `Asserts::that` as an `AssertFactory`. |
| `assertions-probe-v2/negative/N1..N10.java` | The intended compile errors (N8 is the one file that compiles: a boxed `Integer` argument to a `ShortAssert` goes through the `long` overload). |
| `assertions-probe-v2/ext` | Four custom assert classes in another package; a run of the failure pipeline with description, message override, custom representation, custom formatter, lazy rendering, and a collecting handler. |
| `gradle-probe-v2` | Multi-module build on Gradle 9.9.3 with the version catalog; `assertions-core` published as `assertions`; a Kotlin 2.5.0 module with the interop cases of 7.3. |
| `num-probe`, `gradle-probe` | From the first draft: exact closeness arithmetic; single-module build and publishing. |

## 13. Out of scope

Renaming the GitHub repository; a relocation POM or a compatibility artifact for 1.0.0; formatter or static-analysis
plugins; Dependabot configuration; a documentation site; a BOM (reconsider when the third module is published);
Groovy or Scala extensions; implementing anything in sections 6.3 and 7 beyond 2.0.0.
