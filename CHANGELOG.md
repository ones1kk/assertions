# Changelog

All notable changes to this project are documented in this file. The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [2.0.0] - Unreleased

A rewrite. See [MIGRATION.md](MIGRATION.md) for every change that affects existing tests.

### Breaking

- Java 17 is required.
- `as(...)` prefixes a description line and stays for the rest of the chain; `withFailMessage(...)` replaces the
  message.
- A null actual value fails every assertion except the ones about null.
- Percentage closeness is relative to `expected`; closeness is exact and accepts zero and negative values.
- NaN fails every ordering, sign and closeness assertion.
- Arrays are equal by content in `isEqualTo`.
- Failures are `org.opentest4j.AssertionFailedError` instead of `AssertException`.
- URL ports are compared with `URL.getPort()`; `hasNoPort()` replaces `doesNotHavePort()`.
- Messages are plain text without ANSI colors.
- All assert classes moved to `io.github.ones1kk.assertion.core`; `AssertsForType`, `Offset`, `Description`,
  `Formattable` and the text formatters were removed; several methods were renamed (MIGRATION.md, section 2).
- commons-lang3 and commons-io are no longer dependencies.

### Added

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
- Failures are `AssertionError`s.
- Inverted and wrong failure messages (null or empty, `isNotCloseTo`, `hasLength`, `hasPort`, `canRead`, `hasSize`).
- Arrays print their content in messages and are compared by content.
- The published POM no longer pulls a Maven plugin onto the test classpath.
- The build runs on current JDKs.

### Removed

- `AssertsForType`, `Offset`, `Percentage`, `Description`, `Formattable`, `DefaultTextFormatter`,
  `SimpleTextFormatter`, `Colors`, `AssertException`.
- `SetAssert`, `QueueAssert`, `StackAssert`, `NumberArrayAssert` (`isMax`, `isMin`, `isSum`), and the size
  comparisons against another group or file.

## [1.0.0] - 2023

Last release of the original implementation.
