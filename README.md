# assertions

[한국어](README.ko.md)

Fluent, typed runtime checks for Java production code: preconditions, state checks and input validation.
`Asserts.that(actual)` returns a typed assert for the value; a failed check throws an `AssertException` (a
`RuntimeException`, or an exception of your choice) whose message shows what was expected and what was found.

![build](https://github.com/ones1kk/assertions/actions/workflows/build.yml/badge.svg)
[![Codacy Badge](https://app.codacy.com/project/badge/Grade/f78d2672bc9e4c9cb77eadfa4bd4f59f)](https://www.codacy.com/gh/ones1kk/assertions/dashboard?utm_source=github.com&amp;utm_medium=referral&amp;utm_content=ones1kk/assertions&amp;utm_campaign=Badge_Grade)
[![codecov](https://codecov.io/gh/ones1kk/assertions/branch/master/graph/badge.svg?token=IL6PDN0HUS)](https://codecov.io/gh/ones1kk/assertions)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.ones1kk/assertions)](https://central.sonatype.com/artifact/io.github.ones1kk/assertions)

## Why

- It takes the place of Spring's `Assert`, Guava's `Preconditions` or Commons Lang's `Validate`, with checks that
  know the type: lists get list checks, numbers get number checks, and a wrong element type is a compile error.
- The message is built from the check: the expectation and the actual value, aligned, with your description. You do
  not write it, so it cannot be wrong.
- The failure is data: `AssertException` carries a `Failure` with the description, the message and every fact. The
  exception type is yours to choose, per check or for the process.
- Defined behavior for null, NaN, signed zero and large numbers. Closeness and parity are computed exactly.
- Your own types get the same machinery: one small class per type (see [Custom assertions](#custom-assertions)).

## Requirements

Java 17 or later. One runtime dependency: [JSpecify](https://jspecify.dev) (annotations only).

## Modules

All modules share one version and are released together.

| Artifact | Contents | Documentation |
|---|---|---|
| `assertions` | The core: every check on this page | this page |
| `assertions-kotlin` | Kotlin: `requireThat` with smart casts, reified type checks, a collecting DSL that may suspend | [README](assertions-kotlin/README.md) |
| `assertions-spring-boot` | Spring Boot: defaults from properties, messages by code, `ProblemDetail` responses | [README](assertions-spring-boot/README.md) |
| `assertions-bom` | The versions of all of the above | [Install](#install) |

A Spring Boot application that uses the library in its service code, with requests and responses:
[examples/spring-boot-orders](examples/spring-boot-orders/README.md). It is built and tested with the modules and
is not published.

## Install

Maven:

```xml
<dependency>
    <groupId>io.github.ones1kk</groupId>
    <artifactId>assertions</artifactId>
    <version>2.0.0</version>
</dependency>
```

Gradle:

```kotlin
implementation("io.github.ones1kk:assertions:2.0.0")
```

With more than one module, import the BOM and leave the versions out:

```kotlin
implementation(platform("io.github.ones1kk:assertions-bom:2.0.0"))
implementation("io.github.ones1kk:assertions")
implementation("io.github.ones1kk:assertions-spring-boot")
```

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.github.ones1kk</groupId>
            <artifactId>assertions-bom</artifactId>
            <version>2.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

## Quick start

```java
import static io.github.ones1kk.assertion.Asserts.*;
```

A check in a service method:

```java
public void transfer(Account from, Account to, long amount) {
    that(amount).as("amount").isPositive();
    that(from).as("source account").isNotEqualTo(to);
    // ...
}
```

Strings:

```java
that("Hello, world").startsWith("Hello").contains("world").hasLength(12);
```

Numbers:

```java
that(0.1 + 0.2).isCloseTo(0.3, within(1e-9));
that(105).isCloseTo(100, withinPercentage(5));
that(5L).isGreaterThan(3).isBetween(1, 9).isOdd();
```

Lists:

```java
List<User> users = List.of(new User("kim", 30), new User("lee", 25));
that(users).hasSize(2)
        .extracting(User::name, User::age)
        .containsExactly(tuple("kim", 30), tuple("lee", 25));
that(users).first().returns("kim", User::name);
```

Maps and optionals:

```java
that(Map.of("host", "localhost", "port", "8080")).containsEntry("host", "localhost").containsKeys("host", "port");
```

```java
that(Optional.of("token")).isPresent().value(Asserts::that).startsWith("tok");
```

Objects:

```java
that(new User("kim", 30))
        .returns("kim", User::name)
        .satisfies(u -> that(u.age()).isPositive());
```

A failure:

```java
that(5).as("order total").isGreaterThan(10);
```

```
io.github.ones1kk.assertion.failure.AssertException: [order total]
expected to be greater than: 10
but was                    : 5
```

## Supported types

| Argument of `that(...)` | Assert | Notable methods |
|---|---|---|
| `boolean`, `Boolean` | `BooleanAssert` | `isTrue`, `isFalse` |
| `byte`, `short`, `int`, `long` and wrappers, `BigInteger` | `ByteAssert`, `ShortAssert`, `IntegerAssert`, `LongAssert`, `BigIntegerAssert` | `isPositive`, `isZero`, `isEven`, `isOdd`, `isLessThan`, `isBetween`, `isCloseTo` |
| `float`, `double` and wrappers | `FloatAssert`, `DoubleAssert` | the above plus `isNaN`, `isFinite`, `isInfinite` |
| `BigDecimal` | `BigDecimalAssert` | `isEqualByComparingTo`, `hasScale`, `isCloseTo` |
| `char`, `Character` | `CharacterAssert` | `isLowerCase`, `isDigit`, `isWhitespace`, ... |
| `String`; `CharSequence`, `StringBuilder`, `StringBuffer` | `StringAssert`; `CharSequenceAssert` | `contains`, `startsWith`, `matches`, `isBlank`, `hasLength`, `isEqualToIgnoringCase`, ... |
| `List`; `Collection` (sets, queues); other `Iterable` | `ListAssert<E>`; `CollectionAssert<E>`; `IterableAssert<E>` | `contains`, `containsExactly`, `containsExactlyInAnyOrder`, `allSatisfy`, `first`, `extracting`, `filteredOn`, `isSorted`, ... |
| `E[]`; `int[]`, `long[]`, ... | `ObjectArrayAssert<E>`; `IntArrayAssert`, `LongArrayAssert`, ... | the same as lists |
| `Map` | `MapAssert<K, V>` | `containsKey`, `containsEntry`, `containsOnlyKeys`, `extractingByKey`, ... |
| `Optional`, `OptionalInt`, `OptionalLong`, `OptionalDouble` | `OptionalAssert<T>`, ... | `isPresent`, `isEmpty`, `hasValue`, `value()` |
| any `Throwable` | `ThrowableAssert<T>` | `hasMessage`, `hasCauseInstanceOf`, `hasRootCauseMessage`, `cause()` |
| `Instant`, `LocalDate`, `LocalDateTime`, `LocalTime`, `ZonedDateTime`, `OffsetDateTime`, `Year`, `Month`, `MonthDay` | one assert each | `isBefore`, `isAfter`, `isBetween`, `isCloseTo(expected, Duration)`, `isLeapYear`, ... |
| `Path`, `File` | `PathAssert`, `FileAssert` | `exists`, `isDirectory`, `hasExtension`, `hasSize`, `hasContent`, `content()` |
| `Class` | `ClassAssert` | `isInterface`, `isFinal`, `isAssignableTo`, `hasAnnotation` |
| `URI`, `URL` | `UriAssert`, `UrlAssert` | `hasHost`, `hasPort`, `hasNoPort`, `hasPath`, `hasQuery` |
| enums, `Duration`, `YearMonth`, `UUID`, any other `Comparable` | `ComparableAssert<T>` | `isLessThan`, `isBetween`, `isEqualByComparingTo` |
| anything else | `ObjectAssert<T>` | `isEqualTo`, `isInstanceOf`, `matches`, `satisfies`, `returns`, `extracting` |

Every assert also has the object assertions: `isNull`, `isEqualTo`, `isSameAs`, `isIn`, `isInstanceOf`, `matches`,
`satisfies`, `satisfiesAnyOf`.

## Rules

**Null.** A null actual value fails every assertion, with the normal message ending in `but was: null`. The
exceptions are the assertions about null itself (`isNull`, `isEqualTo(null)`, `isNullOrEmpty`, ...). A null argument
where null makes no sense (a bound, a predicate, a tolerance) is an `IllegalArgumentException`, not a failure.

**Equality.** `isEqualTo` uses `Objects.deepEquals`: arrays are equal by content, and everything else uses the
type's own `equals`. So `0.0` is not equal to `-0.0`, `Integer 5` is not equal to `Long 5`, and `BigDecimal` `1.0`
is not equal to `1.00`. Number asserts add `isEqualTo(long)` and `isEqualTo(double)`, which compare numerically.

```java
that(new int[] {1, 2}).isEqualTo(new int[] {1, 2});        // arrays by content
that(5).isEqualTo(5L);                                     // numeric overload
that(new BigDecimal("1.0")).isEqualByComparingTo("1.00");  // scale ignored
```

**NaN and signed zero.** A NaN actual fails every ordering, sign and closeness assertion. A NaN argument is an
`IllegalArgumentException`. `-0.0` is zero and not negative.

```java
that(Double.NaN).isNaN();
that(-0.0).isZero();
```

**Closeness.** `within(t)` accepts `|actual - expected| <= t`, `byLessThan(t)` accepts `< t`, and
`withinPercentage(p)` accepts `<= |expected| * p / 100` (the percentage is of `expected`). Values of any sign and
zero are valid. The comparison is exact on the values as stored, so the binary rounding of a `double` shows:

```java
that(1.1).isNotCloseTo(1.0, within(0.1));  // the double nearest to 1.1 is a little above 1.1
that(1.1).isCloseTo(1.0, within(0.11));
```

**Descriptions.** `as(...)` (or `describedAs(...)`, the same method) puts a description line above the message of
every later failure in the chain. `withFailMessage(...)` replaces the facts of the message; the description line
stays. Both take `{}` placeholders; `%` is printed as is.

```java
that(user.age()).as("age of {}", user.name()).isPositive();
that(user.age()).withFailMessage("user {} has no age", user.name()).isPositive();
```

## Choosing the exception

A failed check throws `io.github.ones1kk.assertion.failure.AssertException`, a `RuntimeException`. A wrongly
written check (a null bound, an empty list of candidates) throws `IllegalArgumentException` instead: that is a bug
in the calling code, not a failed check.

Throw your own exception for one chain, before the checks:

```java
that(order.status()).withException(IllegalStateException::new).isEqualTo(OrderStatus.PAID);
```

or for the whole process. `withExceptionFactory` and `setDefaultExceptionFactory` receive the `Failure`, so the
exception can carry it:

```java
Asserts.setDefaultExceptionFactory((failure, cause) -> new InvalidRequestException(failure.message(), cause));
```

An exception of your own that already extends your application's base exception implements `FailureCarrier`, so
that error handlers can read the code and the details of any failed check ([docs/EXTENDING.md](docs/EXTENDING.md),
section 14).

Asserts derived from a chain (`first()`, `extracting(...)`, `asString()`) keep its exception, description and
representation.

## Error codes and values in messages

`withCode` gives the failures of a chain a code, `Failure.code()`, for an application to look up its own message
or map the failure to a response:

```java
that(order.amount()).withCode("order.amount.positive").isPositive();
```

The built-in checks have no code of their own. An assert class can give its checks a default code with
`failWithCode`, which `withCode` overrides.

Messages show the values they check, and messages end up in logs. `Representation.masked()` prints every value as
its type, `<String>`, and `null` as `null`; `Representation.standard().withMasked(CardNumber.class)` masks chosen
types only:

```java
that(customer.phone()).withRepresentation(Representation.masked()).as("phone").startsWith("010");
```

```
[phone]
expected to start with: <String>
but was               : <String>
```

Set it for the process with `Asserts.setDefaultRepresentation(Representation.masked())`, and open types that are
safe to print with `Representation.masked().withType(OrderId.class, OrderId::toString)`. A `Failure` and the
exception hold only the rendered text, so a masked value appears nowhere in them.

## Cost when passing

A passing check is an inline condition: no message, no lambda and no fact is built unless the check fails. When the
JIT inlines the chain, which it does for short chains, a passing check costs what a hand-written `if` costs and
allocates nothing. When it does not, a passing check allocates the assert object (24 bytes), plus the box of a
primitive value outside the JDK caches, plus 56 bytes for a description (and its argument array when it has `{}`
arguments). A `List` and an array are read in place and the size of a `Collection` comes from `size()`; only an
`Iterable` that is not a `Collection` is copied.

Local measurements on one machine (Apple M2, Corretto 21.0.7, JMH 1.37, `-prof gc`), passing checks, time and bytes
per operation:

| Check | `if` | Guava | Spring | Commons Lang | assertions | assertions, escape analysis off |
|---|---|---|---|---|---|---|
| not null | 0.5 ns, 0 B | 0.4 ns, 0 B | 0.6 ns, 0 B | 0.4 ns, 0 B | 0.4 ns, 0 B | 1.8 ns, 24 B |
| not blank | 1.2 ns, 0 B | 1.2 ns, 0 B | 1.2 ns, 0 B | 1.0 ns, 0 B | 1.1 ns, 0 B | 1.9 ns, 24 B |
| list not empty | 0.6 ns, 0 B | 0.6 ns, 0 B | 0.6 ns, 0 B | 0.6 ns, 0 B | 0.6 ns, 0 B | 1.9 ns, 24 B |
| three checks, with a description | 1.4 ns, 0 B | 1.4 ns, 0 B | 1.3 ns, 0 B | 1.1 ns, 0 B | 1.1 ns, 0 B | 5.2 ns, 80 B |

A failing check costs about 1 µs, mostly the exception and its stack trace. All numbers, the setup and the
allocation test that keeps them: [docs/benchmarks.md](docs/benchmarks.md).

## Compared with other libraries

| | Spring `Assert` | Guava `Preconditions` | Commons Lang `Validate` | assertions |
|---|---|---|---|---|
| Form | static `void` methods | static methods | static methods | a typed chain per value |
| Message | written by the caller | caller's `%s` template | caller's template | built from the check, with your description |
| Exception | `IllegalArgumentException`, `IllegalStateException` | `IllegalArgumentException`, `IllegalStateException`, `NullPointerException`, ... | `NullPointerException`, `IllegalArgumentException`, ... | `AssertException` or yours, per check or per process |
| Structured failure, error code | no | no | no | `Failure` with code and facts |
| Every violation at once | no | no | no | `Asserts.collect`, `Asserts.checkAll` |
| Cost of a passing check | a static call | a static call | a static call | the same once inlined by the JIT; otherwise one small object |

Jakarta Validation validates annotated object models declaratively; this library is for checks written in code and
does not replace it. The sources of this comparison are listed in [docs/DESIGN.md](docs/DESIGN.md), section 14.5.
A longer comparison, with Jakarta Validation, Yavi, Konform and Kotlin's `require`, the same check written in each
and the benchmark numbers: [docs/COMPARISON.md](docs/COMPARISON.md).

## Configuration

Process-wide defaults for the representation, the message formatter and the exception factory can be set in code
(`Asserts.setDefaultRepresentation`, `setDefaultMessageFormatter`, `setDefaultExceptionFactory`) or discovered with
`ServiceLoader` from an implementation of `io.github.ones1kk.assertion.config.AssertionsConfiguration`:

```java
public final class AppAssertionsConfiguration implements AssertionsConfiguration {
    @Override
    public ExceptionFactory exceptionFactory() {
        return (failure, cause) -> new InvalidRequestException(failure.message(), cause);
    }
}
```

Register it in `META-INF/services/io.github.ones1kk.assertion.config.AssertionsConfiguration`, or with
`provides ... with ...` in your module descriptor, and call `Asserts.loadConfiguration()` at start-up so that a
broken configuration fails there. The chain's own setting wins over the code default, which wins over the
discovered one. Details: [docs/CONFIGURATION.md](docs/CONFIGURATION.md).

## Java modules

The jar is the named module `io.github.ones1kk.assertion`:

```java
module com.example.app {
    requires io.github.ones1kk.assertion;
}
```

It exports the root package and the family packages (`core`, `object`, `lang`, `text`, `number`, `collection`,
`optional`, `time`, `io`, `throwable`, `message`, `failure`, `config`). The package
`io.github.ones1kk.assertion.internal` is not exported. On the class path it can be imported, but it is not API:
nothing in it is kept compatible between releases.

## Collecting every violation

Input validation should report every problem at once. `Asserts.checkAll` runs every check of the block and throws
one `ViolationsException` with all failures:

```java
Asserts.checkAll(v -> {
    v.that(request.name()).as("name").isNotBlank();
    v.that(request.age()).as("age").isBetween(0, 150);
    v.that(request.email(), EmailAssert::new).isValid();
});
```

```
io.github.ones1kk.assertion.failure.ViolationsException: 2 checks failed
1) [name]
   expected not to be blank
   but was: ""
2) [age]
   expected to be between: 0 and 150 (inclusive)
   but was               : 200
```

`Asserts.collect` returns the failures instead of throwing:

```java
Violations violations = Asserts.collect(v -> {
    v.that(request.name()).as("name").isNotBlank();
    v.that(request.age()).as("age").isBetween(0, 150);
});
if (!violations.isEmpty()) {
    return badRequest(violations.list());
}
```

`Validation` (the `v`) has every `that` overload of `Asserts`, and `that(value, factory)` for your own assert classes.
Only failed checks are collected: a wrongly written check (`IllegalArgumentException`) and any other exception
propagate. A failed navigation (`first()` on an empty list) is one failure, and the checks after it on that chain do
nothing. `violations.throwIfAny(v -> new InvalidRequestException(v.list()))` throws an exception of your own.

In a test, JUnit's `assertAll` reports every failing check as well:

```java
assertAll(
        () -> that(user.name()).isEqualTo("kim"),
        () -> that(user.age()).isEqualTo(30));
```

## Custom assertions

Extend the base class of the family your type belongs to and write each assertion as one call:

```java
public static final class MoneyAssert extends AbstractComparableAssert<MoneyAssert, Money> {

    public MoneyAssert(Money actual) {
        super(actual);
    }

    public MoneyAssert hasCurrency(String code) {
        return expectValue("currency", code, Money::currency);
    }
}
```

```java
that(new Money(5, "KRW"), MoneyAssert::new).hasCurrency("KRW").isGreaterThan(new Money(1, "KRW"));
```

Values can be printed your way, per chain or for the whole process:

```java
Representation money = Representation.standard().withType(Money.class, m -> m.amount() + " " + m.currency());
that(List.of(new Money(5, "KRW"))).withRepresentation(money).hasSize(1);
```

The full guide, with base classes, navigation and custom message formats: [docs/EXTENDING.md](docs/EXTENDING.md).

## Notes on overloads

```java
thatObject(null).isNull();
List<? extends Number> numbers = List.of(1, 2L);
Asserts.<Number>that(numbers).contains(1, 2L);
that(new long[] {1, 2}).contains(1L);
thatCharSequence(CharBuffer.wrap("abc")).hasLength(3);
```

- `that(null)` does not compile (it matches every overload); use `thatObject(null)`.
- A collection typed with a wildcard (`List<? extends Number>`) needs a type argument for the element-typed methods.
  Methods that do not take elements (`hasSize`, `allMatch`) work without it.
- Primitive arrays take values of the element type: `that(longs).contains(1L)`, not `contains(1)`.
- A type that belongs to two families (a `CharBuffer`, a class that is both `Comparable` and `Iterable`) does not
  compile with `that`; choose with `thatObject`, `thatComparable`, `thatIterable` or `thatCharSequence`.

## Kotlin

The library can be used from Kotlin as it is; `as` is a keyword there, so use `describedAs`.
[`assertions-kotlin`](assertions-kotlin/README.md) adds `requireThat(value) { ... }`, which returns the value with a
smart cast to non-null, `requireIs<T>(value)`, and `collect { }` / `checkAll { }` blocks that may call suspend
functions.

## Testing code that throws

These helpers are for the tests of code that uses this library:

```java
thatThrownBy(() -> Integer.parseInt("x"))
        .isInstanceOf(NumberFormatException.class)
        .hasMessageContaining("\"x\"");
thatCode(() -> Integer.parseInt("1")).doesNotThrowAnyException();
thatExceptionOfType(IOException.class)
        .isThrownBy(() -> Files.readString(Path.of("missing.txt")))
        .hasMessageContaining("missing.txt");
Throwable thrown = catchThrowable(() -> Integer.parseInt("x"));
```

## Roadmap

After 2.0.0: comparators and reusable conditions, more `java.time` and text checks, more group and map checks, a
money and currency module ([docs/DOMAIN-MODULES.md](docs/DOMAIN-MODULES.md) is the procedure for domain modules).
The design and its reasons: [docs/DESIGN.md](docs/DESIGN.md).

## Migrating from 1.0.0

See [MIGRATION.md](MIGRATION.md). Changes per release: [CHANGELOG.md](CHANGELOG.md).

## License

[Apache License 2.0](LICENSE).

Inspired by [AssertJ](https://assertj.github.io/doc/).
