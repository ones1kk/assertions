# assertions

Fluent assertions for Java tests: `Asserts.that(actual)` returns a typed assert for the value, and every failure
message shows what was expected and what was found.

![build](https://github.com/ones1kk/assertions/actions/workflows/build.yml/badge.svg)
[![Codacy Badge](https://app.codacy.com/project/badge/Grade/f78d2672bc9e4c9cb77eadfa4bd4f59f)](https://www.codacy.com/gh/ones1kk/assertions/dashboard?utm_source=github.com&amp;utm_medium=referral&amp;utm_content=ones1kk/assertions&amp;utm_campaign=Badge_Grade)
[![codecov](https://codecov.io/gh/ones1kk/assertions/branch/master/graph/badge.svg?token=IL6PDN0HUS)](https://codecov.io/gh/ones1kk/assertions)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.ones1kk/assertions)](https://central.sonatype.com/artifact/io.github.ones1kk/assertions)

## Why

- One entry point, `Asserts.that(...)`, with an assert class per type: lists get list assertions, numbers get number
  assertions, and a wrong element type is a compile error.
- Failure messages always list the expectation and the actual value, aligned, and keep your description.
- Defined behavior for null, NaN, signed zero and large numbers. Closeness and parity are computed exactly.
- Your own types get the same machinery: one small class per type (see [Custom assertions](#custom-assertions)).

## Requirements

Java 17 or later. Runtime dependencies: [opentest4j](https://github.com/ota4j-team/opentest4j) (failures are
`AssertionFailedError`s, so IDEs show a diff) and [JSpecify](https://jspecify.dev) (annotations only).

## Install

Maven:

```xml
<dependency>
    <groupId>io.github.ones1kk</groupId>
    <artifactId>assertions</artifactId>
    <version>2.0.0</version>
    <scope>test</scope>
</dependency>
```

Gradle:

```kotlin
testImplementation("io.github.ones1kk:assertions:2.0.0")
```

## Quick start

```java
import static io.github.ones1kk.assertion.core.Asserts.*;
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
[order total]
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

## Exceptions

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

## Several failures at once

Soft assertions arrive in 2.1. Until then, JUnit's `assertAll` reports every failing assertion:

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

The library can be used from Kotlin today. `as` is a keyword there, so use `describedAs`. A Kotlin module with
idiomatic extensions is planned.

## Roadmap

| Release | Contents |
|---|---|
| 2.0.0 | This release: the core assertions, the extension API, messages and representation |
| 2.1.0 | Soft assertions, assumptions, a JUnit Jupiter extension, conditions, custom comparators |
| 2.2.0 | Recursive comparison of object graphs; field and property access by name |
| Kotlin | `assertions-kotlin` module |
| 2.3.0 | More `java.time` and text assertions; `java.util.Date` |
| 2.4.0 | The long tail of group, map, optional, number and throwable assertions |
| 2.5.0 | I/O, concurrency, streams and functional types, reflection, global configuration |

## Migrating from 1.0.0

See [MIGRATION.md](MIGRATION.md). Changes per release: [CHANGELOG.md](CHANGELOG.md).

## License

[Apache License 2.0](LICENSE).

Inspired by [AssertJ](https://assertj.github.io/doc/).
