# Changelog

All notable changes to this project are documented in this file. The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [2.0.0] - Unreleased

A rewrite, for runtime checks in production code. See [MIGRATION.md](MIGRATION.md) for every change that affects
existing code.

### Breaking

- Java 17 is required.
- `as(...)` prefixes a description line and stays for the rest of the chain; `withFailMessage(...)` replaces the
  message.
- A null actual value fails every assertion except the ones about null.
- Percentage closeness is relative to `expected`; closeness is exact and accepts zero and negative values.
- NaN fails every ordering, sign and closeness assertion.
- Arrays are equal by content in `isEqualTo`.
- `AssertException` moved to `io.github.ones1kk.assertion.failure`; it stays a `RuntimeException` and carries a
  `Failure`.
- URL ports are compared with `URL.getPort()`; `hasNoPort()` replaces `doesNotHavePort()`.
- Messages are plain text without ANSI colors.
- `Asserts` moved to `io.github.ones1kk.assertion`; the assert classes moved to one package per family under
  `io.github.ones1kk.assertion` (`core`, `object`, `lang`, `text`, `number`, `collection`, `optional`, `time`, `io`,
  `throwable`); `AssertsForType`, `Offset`, `Description`,
  `Formattable` and the text formatters were removed; several methods were renamed (MIGRATION.md, section 2).
- commons-lang3 and commons-io are no longer dependencies; the only dependency is JSpecify.
- The jar is the named module `io.github.ones1kk.assertion`; the package `io.github.ones1kk.assertion.internal` is
  not exported.

### Added

- New artifacts, released together at one version:
  - `assertions-kotlin`: `requireThat` with smart casts, `requireIs<T>`, `isInstanceOf<T>()`, `and { }`,
    `isInRange(range)`, `matches(Regex)`, infix `describedAs`, and `collect { }` / `checkAll { }` blocks that may
    call suspend functions.
  - `assertions-spring-boot`: Spring Boot 4.2 auto-configuration. `assertions.values`, and `Representation`,
    `MessageFormatter` and `ExceptionFactory` beans, as the process defaults; `FailureMessages` resolves error codes
    through the `MessageSource`; with `assertions.web.enabled=true`, `ProblemDetail` responses for `AssertException`.
  - `assertions-bom`: the versions of all of the above.
- `Validation` has a public constructor, for code that cannot run its checks inside a `Consumer` (a Kotlin inline
  function whose block suspends).
- A passing check allocates the assert object only (and a box for a primitive actual value outside the JDK caches):
  checks are inline conditions that build their facts on failure, and the state of a chain is created by `as`,
  `with...` or a failure. A random-access `List` and an array are read in place and the size of a `Collection` comes
  from `size()`; only an iterable that is not a collection is copied. Measured in `docs/benchmarks.md`; an allocation
  test in the build keeps it.
- `as(String)`, `describedAs(String)` and `withFailMessage(String)`, next to the forms with `{}` arguments: a
  constant description or message creates no argument array, so a described passing chain allocates the assert
  object and the chain state only (80 bytes with escape analysis off, 96 through the varargs form). The Kotlin infix
  `describedAs` calls the new member.
- `withCode(...)` and, for assert classes, `failWithCode(...)`: an error code in `Failure.code()`.
- `Representation.masked()` and `StandardRepresentation.withMasked(...)`: messages without the checked values.
- `Asserts.checkAll(v -> ...)` and `Asserts.collect(v -> ...)`: every check of the block runs, and the failures are
  thrown together as one `ViolationsException` or returned as `Violations`. `Validation` has every `that` overload
  of `Asserts`.
- A module descriptor (`module io.github.ones1kk.assertion`).
- `ExceptionFactory`, `withExceptionFactory`, `withException(IllegalStateException::new)` and
  `Asserts.setDefaultExceptionFactory`: the exception a failed check throws is chosen per chain or for the process.
  `Failure` holds the code, description, message and facts of a failure as text. `FailureCarrier` lets an
  application exception that extends another base class expose the `Failure`; `AssertException` implements it and
  can be extended (`AssertException(Failure)`, `AssertException(Failure, Throwable)`).
- `AssertionsConfiguration`, discovered with `ServiceLoader`, and `Asserts.loadConfiguration()`; `resetDefaults()`
  returns to the discovered configuration.
- Public constructors on the leaf assert classes (`LongAssert::new` is an `AssertFactory`); `Tolerance.within`,
  `Tolerance.byLessThan`, `Tolerance.withinPercentage`, `Tolerance.accepts` and `Tuple.of`.
- Protected hooks for assert classes: `shownActual()`, `failureCause()`, and `compare`, `unordered`,
  `checkArgument` on `AbstractComparableAssert`.
- Custom assertions: the extension API of `AbstractAssert` (`expect`, `expectValue`, `fail`, `failComparing`,
  `areEqual`, `derive`, `navigate`), `AssertFactory` and `Asserts.that(value, factory)`. Guide: `docs/EXTENDING.md`.
- `Representation` (with `StandardRepresentation.withType`) and `MessageFormatter`, per chain and process-wide;
  `withFailMessage`.
- Objects: `isIn`, `isNotIn`, `isInstanceOfAny`, `isExactlyInstanceOf`, `hasSameClassAs`, `hasToString`,
  `hasSameHashCodeAs`, `matches(description, predicate)`, `satisfies`, `satisfiesAnyOf`, `extracting`,
  `asInstanceOf`, `asString`.
- Comparables: `ComparableAssert` for enums, `Duration`, `YearMonth`, `UUID` and any other `Comparable`;
  `isStrictlyBetween`, `isEqualByComparingTo`.
- Numbers: `BigIntegerAssert`, `BigDecimalAssert` (`isEqualByComparingTo`, `hasScale`), `isOne`, `byLessThan`,
  `isEqualTo(long)` and `isEqualTo(double)` that compare numerically, `long` and `double` overloads for literals.
- Text: `CharSequenceAssert` (`StringBuilder`, `StringBuffer`), case-insensitive and whitespace-insensitive
  comparisons, `containsOnlyOnce`, `containsPattern`, `hasLengthBetween`.
- Groups: `IterableAssert`, `CollectionAssert`, `ListAssert`, object and primitive array asserts with the same
  methods: `containsExactly`, `containsExactlyInAnyOrder`, `containsOnly`, `containsSequence`,
  `containsSubsequence`, `isSorted`, `allSatisfy`, `anySatisfy`, `satisfiesExactly`, `first`, `last`, `element`,
  `singleElement`, `filteredOn`, `extracting` with `Tuple`, `flatExtracting`.
- Maps: `containsEntry`, `containsOnlyKeys`, `containsOnly`, `hasEntrySatisfying`, `allSatisfy`, `extractingByKey`.
- Optionals: `OptionalAssert`, `OptionalIntAssert`, `OptionalLongAssert`, `OptionalDoubleAssert`.
- Exceptions: `ThrowableAssert`, `thatThrownBy`, `thatCode`, `thatExceptionOfType`, `catchThrowable`,
  `catchThrowableOfType`.
- `java.time`: `InstantAssert`, `ZonedDateTimeAssert`, `OffsetDateTimeAssert`; `isBetween`, `isStrictlyBetween`,
  `isCloseTo(expected, Duration)`.
- Files, classes, URIs: `PathAssert`, `hasContent`, `content()`, `isEmptyDirectory`, `hasSize`; `isRecord`,
  `isAssignableTo`, `hasSuperclass`, `hasAnnotation`; `UriAssert`.

### Fixed

- Parity and closeness of `long` values above 2^53 are exact.
- Closeness works with zero and negative values.
- Null in `isEqualTo` / `isNotEqualTo` no longer throws `NullPointerException`.
- Element-typed collection, array and map assertions compile through `Asserts.that`.
- Chaining keeps the assert type on `CharSequence` values.
- File size assertions compare sizes, not path names.
- NaN is no longer positive or greater than every number; a NaN tolerance is rejected.
- Descriptions no longer replace the message, and `%` in a description no longer crashes.
- Null checks on immutable and sorted collections no longer throw.
- Inverted and wrong failure messages (null or empty, `isNotCloseTo`, `hasLength`, `hasPort`, `canRead`, `hasSize`).
- Arrays print their content in messages and are compared by content.
- The published POM no longer pulls a Maven plugin onto the test classpath.
- The build runs on current JDKs. It is a multi-module build with shared convention plugins in `build-logic`.

### Removed

- `AssertsForType`, `Offset`, `Percentage`, `Description`, `Formattable`, `DefaultTextFormatter`,
  `SimpleTextFormatter`, `Colors`, and the 1.x `core.exception.AssertException` (2.0.0 has a new
  `failure.AssertException`, a `RuntimeException` that carries a `Failure`).
- `SetAssert`, `QueueAssert`, `StackAssert`, `NumberArrayAssert` (`isMax`, `isMin`, `isSum`), and the size
  comparisons against another group or file.

## [1.0.0] - 2023

Last release of the original implementation.
