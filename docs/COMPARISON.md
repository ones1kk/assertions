# Comparison with other runtime validation tools

[한국어](COMPARISON.ko.md)

Versions, dates and behavior of the other libraries were read from the sources linked under each section on
2026-12-10. Where a point could not be confirmed it is marked "not verified" or left out.

## 1. Where this library fits

`assertions` is for checks written in production code: preconditions of a method, invariants of a domain object,
the rules of a service and the validation of a request. It sits between two groups of tools.

**Lighter than Bean Validation for rules in the service layer.** A rule such as "only a placed order can be
cancelled" or "the quantity must not exceed the stock" depends on the state of the system, not on one field of a
DTO. It is one line at the place where the rule applies, with no annotation, no constraint class and no validator
instance.

**More than Spring `Assert`, Guava `Preconditions`, Commons Lang `Validate` or Kotlin `require`.** Those throw a JDK
exception with a message string. This library adds:

- an error code per check (`withCode`) and a structured `Failure` (code, description, message, facts) on the
  exception, which may be the application's own exception (`withExceptionFactory`, `FailureCarrier`);
- a collecting mode that reports every violation at once (`Asserts.checkAll`, `Asserts.collect`);
- messages built from the check, with values that can be masked (`Representation.masked()`);
- with `assertions-spring-boot`, messages by error code from the `MessageSource` and `ProblemDetail` responses.

[examples/spring-boot-orders](../examples/spring-boot-orders/README.md) shows all of these in one application.

**Where the others are the better choice:**

- **Bean Validation** (Jakarta Validation, implemented by Hibernate Validator) is the standard for declarative
  constraints on fields of an object model. For annotated DTOs and the tools built around the standard, use it;
  this library does not replace it. Its violations carry the message, the message template (an i18n key), the
  property path and the invalid value.
- **Yavi** and **Konform** are established validators that collect every violation and return the result as a
  value. Yavi builds validators without reflection or runtime annotations and has no required runtime dependency;
  from 0.18 it needs Java 21. Konform is a Kotlin multiplatform library without dependencies. If you want
  validators as values and composition of them, look at these first.
- **Spring `Assert`** and **Guava `Preconditions`** need no new dependency when the application already uses Spring
  or Guava. Guava's checks have fixed-arity overloads that avoid varargs and boxing and format the message only on
  failure. Spring's own documentation describes `Assert` as "mainly for internal use within the framework".
- **Kotlin `require` / `check`** are in the standard library and use contracts for smart casts.

Sources:
[Spring `Assert`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/util/Assert.html),
[Guava `Preconditions`](https://guava.dev/releases/snapshot-jre/api/docs/com/google/common/base/Preconditions.html),
[Commons Lang `Validate`](https://commons.apache.org/proper/commons-lang/apidocs/org/apache/commons/lang3/Validate.html),
[Hibernate Validator 9.1 reference](https://docs.hibernate.org/validator/9.1/reference/en-US/html_single/),
[Yavi](https://github.com/making/yavi) ([documentation](https://yavi.ik.am)),
[Konform](https://github.com/konform-kt/konform),
[Kotlin `require`](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/require.html).

## 2. At a glance

| Library | Latest version | On failure | Structured data, codes | Mode | Kotlin | Maintenance |
|---|---|---|---|---|---|---|
| Spring `Assert` | 7.1.0 (Nov 2026) | `IllegalArgumentException`; `IllegalStateException` for state | none | fail-fast | JSpecify nullness only | released with Spring Framework |
| Guava `Preconditions` / `Verify` | 33.8.0 (Nov 2026) | `IllegalArgumentException`, `IllegalStateException` (the exception of `checkNotNull` not verified) | none | fail-fast | none | release in the last two months |
| Commons Lang `Validate` | 3.22.0 (2026-11-11) | `NullPointerException`, `IllegalArgumentException`, `IndexOutOfBoundsException` | none | fail-fast | none | release in the last two months |
| Kotlin `require` / `check` | standard library | `IllegalArgumentException`, `IllegalStateException` | none | fail-fast | native, with contracts | released with Kotlin |
| Hibernate Validator (Bean Validation) | 9.2.0.Final (Nov 2026) | returns a `Set<ConstraintViolation>`; throws only if the caller does | message, template (i18n key), property path, invalid value, descriptor | collects all (a fail-fast option exists, not verified) | none documented | release in the last two months |
| Yavi | 0.18.3 (2026-12-08) | returns `Validated`; `validateToException` throws `ConstraintViolationsException` | name, message key, arguments | collects all | Kotlin integration page | release in the last week |
| Konform | 0.11.1 (2025-03-31) | returns `Valid` / `Invalid` | `ValidationError` (path, message), user context | collects all | Kotlin only, multiplatform | last release 2025-03-31 |
| Valiktor | 0.12.0 (2020-06-28) | — | — | — | Kotlin | no release in more than six years |
| **assertions** | 2.0.0 (not released) | `AssertException`, or the application's exception per check or per process | `Failure`: code, description, message, facts | fail-fast, or collects all (`checkAll`, `collect`) | `assertions-kotlin`: `requireThat` with contracts, `collect { }` / `checkAll { }` | in development |

AssertJ (3.27.7, 2026-01-24) is often compared too. It is a test library: a failed assertion throws
`AssertionError`, which is an `Error`, not an `Exception`; its collecting form is soft assertions.

Masking of checked values was not found in the documentation of the other libraries that was read; this was not
checked exhaustively.

Further sources: [Valiktor changelog](https://raw.githubusercontent.com/valiktor/valiktor/master/CHANGELOG.md),
[AssertJ releases](https://github.com/assertj/assertj/releases).

## 3. The same check, side by side

"The quantity must be positive."

Spring `Assert`:

```java
Assert.isTrue(quantity > 0, "quantity must be positive");
// IllegalArgumentException: quantity must be positive
```

Guava:

```java
Preconditions.checkArgument(quantity > 0, "quantity must be positive but was %s", quantity);
// IllegalArgumentException: quantity must be positive but was 0
```

Kotlin:

```kotlin
require(quantity > 0) { "quantity must be positive but was $quantity" }
// IllegalArgumentException: quantity must be positive but was 0
```

Bean Validation, declared on the request and checked by a `Validator`:

```java
record PlaceOrderRequest(@NotBlank String productCode, @Positive int quantity) {}

Set<ConstraintViolation<PlaceOrderRequest>> violations = validator.validate(request);
// one ConstraintViolation per broken constraint, with its property path, message and invalid value
```

assertions, one check:

```java
Asserts.that(quantity).as("quantity").withCode("order.quantity.positive").isPositive();
// AssertException: [quantity]
//                  expected to be positive
//                  but was: 0
// e.failure().code() is "order.quantity.positive"
```

assertions, every violation of a request:

```java
Violations violations = Asserts.collect(v -> {
    v.that(request.productCode()).as("productCode").withCode("order.product-code.required").isNotBlank();
    v.that(request.quantity()).as("quantity").withCode("order.quantity.positive").isPositive();
});
// violations.list(): one Failure per failed check, with its code and description
```

The snippets of this library are compiled and run by `ComparisonExamplesTest` in `assertions-core`. The Spring and
Guava snippets were compiled and run against Spring Framework 7.1.0 and Guava 33.8.0-jre; the Bean Validation
snippet was compiled against the Jakarta Validation 3.0.2 API, not run; the Kotlin snippet was not compiled.

## 4. Performance

[docs/benchmarks.md](benchmarks.md) measures a passing check against a hand-written `if`, Guava `Preconditions`,
Spring `Assert` and Commons Lang `Validate` (JMH 1.37, `-prof gc`, Corretto 21.0.7, Apple M2; one machine, one
fork, so differences below a few nanoseconds are noise). The other libraries of this page were not benchmarked.

Time and bytes allocated per operation, with escape analysis (the JVM default):

| Benchmark | `if` | Guava | Spring | Commons Lang | assertions |
|---|---|---|---|---|---|
| not null | 0.5 ns, 0 B | 0.4 ns, 0 B | 0.6 ns, 0 B | 0.4 ns, 0 B | 0.4 ns, 0 B |
| not blank | 1.2 ns, 0 B | 1.2 ns, 0 B | 1.2 ns, 0 B | 1.0 ns, 0 B | 1.1 ns, 0 B |
| three checks on one string | 1.4 ns, 0 B | 1.4 ns, 0 B | 1.3 ns, 0 B | 1.1 ns, 0 B | 1.1 ns, 0 B |
| a failing check, exception caught | 615.5 ns, 800 B | 801.5 ns, 864 B | 623.0 ns, 800 B | 831.2 ns, 1176 B | 972.0 ns, 2056 B |

Without escape analysis (`-XX:-DoEscapeAnalysis`, the cost when the JIT cannot remove the objects), a passing check
of this library allocates its assert object: 1.8 ns and 24 B for "not null", against 0.5 ns and 0 B for Guava and
2.7 ns and 40 B for Commons Lang. A failing check costs more than with the others, because its message and
`Failure` hold the facts of the check. All rows and the setup: [docs/benchmarks.md](benchmarks.md).
