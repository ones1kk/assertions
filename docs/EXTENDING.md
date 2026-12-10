# Writing your own assertions

This guide shows how to add assertions for your own types. Every class and snippet below is compiled and run by
`assertions-core/src/test/java/io/github/ones1kk/assertion/example/ExtendingGuideTest.java`.

## 1. Do you need an assert class?

Often you do not. For a one-off check, use what every assert already has:

```java
that(order).matches("is paid", o -> o.paidAt() != null);
that(order).satisfies(o -> that(o.total()).isPositive(), o -> that(o.lines()).isNotEmpty());
that(order).returns(OrderStatus.PAID, Order::status);
```

Write an assert class when the same checks repeat across your code, or when you want messages in the words of your
domain (`expected currency: "USD"` rather than `expected extracted value: "USD"`).

## 2. Choosing a base class

| Your type | Base class | What you get for free |
|---|---|---|
| any object | `AbstractObjectAssert` | equality, null, type, `matches`, `satisfies`, `returns`, `extracting` |
| a `Comparable` value | `AbstractComparableAssert` | the above plus `isLessThan`, `isBetween`, `isEqualByComparingTo`, ... |
| a `Number` | `AbstractNumberAssert` | the above plus sign checks and `isCloseTo`; override `toBigDecimal` when `toString()` is not a plain decimal |
| text | `AbstractCharSequenceAssert` | every `String` assertion |
| an `Iterable` | `AbstractIterableAssert` | every group assertion (`contains`, `containsExactly`, `allSatisfy`, `first`, `extracting`, ...) |
| a container that is not `Iterable` | `AbstractElementsAssert` | every group assertion, from one method `elements(actual)` |
| a `Map` | `AbstractMapAssert` | every map assertion |
| an exception | `AbstractThrowableAssert` | every throwable assertion |
| something with a file-system path | `AbstractPathAssert` | every path assertion, from one method `path(actual)` |

Each base class is in the package of its family: `io.github.ones1kk.assertion.object.AbstractObjectAssert`,
`...lang.AbstractComparableAssert`, `...number.AbstractNumberAssert`, `...text.AbstractCharSequenceAssert`,
`...collection.AbstractIterableAssert`, `...throwable.AbstractThrowableAssert`, `...io.AbstractPathAssert`;
`AbstractAssert` is in `io.github.ones1kk.assertion.core`, `Fact` in `io.github.ones1kk.assertion.message`.

Advanced: `AbstractIntegralAssert`, `AbstractFloatingPointAssert`, `AbstractTemporalAssert` and
`AbstractTimeBasedAssert` also have protected constructors. `AbstractPrimitiveArrayAssert` and `AbstractUriAssert`
cannot be extended.

## 3. The class

The examples use this type:

```java
public record Money(long amount, String currency) implements Comparable<Money> {
    @Override
    public int compareTo(Money other) {
        return Long.compare(amount, other.amount);
    }
}
```

The complete assert class:

```java
public static final class MoneyAssert extends AbstractComparableAssert<MoneyAssert, Money> {

    public MoneyAssert(Money actual) {
        super(actual);
    }

    public static MoneyAssert assertThat(Money actual) {
        return new MoneyAssert(actual);
    }

    public MoneyAssert hasCurrency(String code) {
        if (code == null) {
            throw new IllegalArgumentException("code must not be null");
        }
        return expectValue("currency", code, Money::currency);
    }

    public MoneyAssert isZero() {
        return expect(m -> m.amount() == 0, Fact.statement("expected to be zero"));
    }

    public MoneyAssert hasAmountAtLeast(long min) {
        Money m = actual;
        if (m != null && m.amount() >= min) {
            return self();
        }
        return fail(Fact.of("expected amount at least", min));
    }

    public MoneyAssert hasAmountBelow(long limit) {
        return expect(m -> m.amount() < limit,
                List.of(Fact.of("expected amount below", limit)),
                m -> List.of(Fact.of("actual amount", m.amount())));
    }

    public MoneyAssert isSettledIn(String... currencies) {
        if (actual != null && !List.of(currencies).contains(actual.currency())) {
            return fail(Fact.of("expected one of the currencies", List.of(currencies)),
                    Fact.of("actual currency", actual.currency()));
        }
        return isNotNull();
    }

    public MoneyAssert hasSameAmountAs(Money other) {
        if (other == null) {
            throw new IllegalArgumentException("other must not be null");
        }
        if (actual != null && !areEqual(actual.amount(), other.amount())) {
            return failComparing(other.amount(), actual.amount(), Fact.of("expected amount", other.amount()));
        }
        return isNotNull();
    }

    public LongAssert amount() {
        return navigate(m -> true, Money::amount, Asserts::that, Fact.statement("expected not to be null"));
    }
}
```

The first type argument (`SELF`) is the class itself. Every inherited method returns it, so `isLessThan(...)` gives
back a `MoneyAssert` and the chain can continue with `hasCurrency(...)`. Declare the class `final` and give it a
public constructor. (The classes in this guide are nested and `static` because they live in a test class.)

## 4. Writing assertions

Each assertion is one call to a protected method of the base class. These methods handle a null actual value (the
assertion fails with `but was: null`), the description set with `as(...)`, the message set with
`withFailMessage(...)` and the representation of values.

`expectValue(what, expected, extractor)` compares one property. Most "has property X" assertions are this one call:

```java
public MoneyAssert hasCurrency(String code) {
    if (code == null) {
        throw new IllegalArgumentException("code must not be null");
    }
    return expectValue("currency", code, Money::currency);
}
```

```
[order 7]
expected currency: "USD"
actual currency  : "KRW"
but was          : Money[amount=5, currency=KRW]
```

`expect(condition, facts...)` fails with the given facts unless the actual value is non-null and satisfies the
condition. The condition never sees null:

```java
public MoneyAssert isZero() {
    return expect(m -> m.amount() == 0, Fact.statement("expected to be zero"));
}
```

`expect(condition, expectation, diagnostics)` adds facts computed from the failing value. `diagnostics` runs only on
failure:

```java
public MoneyAssert hasAmountBelow(long limit) {
    return expect(m -> m.amount() < limit,
            List.of(Fact.of("expected amount below", limit)),
            m -> List.of(Fact.of("actual amount", m.amount())));
}
```

```
expected amount below: 3L
actual amount        : 5L
but was              : Money[amount=5, currency=KRW]
```

`expect` is the safe form, and it allocates: a lambda, the facts and their array, on every call, even when the check
passes, unless the JIT removes them. The library's own checks use the inline form, so that a passing check allocates
at most the assert object ([benchmarks.md](benchmarks.md)). For a check on a hot path write the condition inline and
build the facts only on failure. `fail` does nothing on a chain that is skipped after a failed navigation, and such a chain has a null
`actual`, so the inline form needs no other guard:

```java
public MoneyAssert hasAmountAtLeast(long min) {
    Money m = actual;
    if (m != null && m.amount() >= min) {
        return self();
    }
    return fail(Fact.of("expected amount at least", min));
}
```

```
expected amount at least: 10L
but was                 : Money[amount=5, currency=KRW]
```

A check with a stable error code reports through `failWithCode(code, facts...)`, the same as `fail` with a code
that `withCode` on the chain replaces:

```java
public MoneyAssert isSettled() {
    Money m = actual;
    if (m != null && m.amount() >= 0) {
        return self();
    }
    return failWithCode("money.unsettled", Fact.statement("expected to be settled"));
}
```

`fail(facts...)` fails unconditionally. When failures are collected instead of thrown, `fail` returns normally, so
always write `return fail(...)`. `actual` is the value under test and may be null:

```java
public MoneyAssert isSettledIn(String... currencies) {
    if (actual != null && !List.of(currencies).contains(actual.currency())) {
        return fail(Fact.of("expected one of the currencies", List.of(currencies)),
                Fact.of("actual currency", actual.currency()));
    }
    return isNotNull();
}
```

`failComparing(expected, actualValue, facts...)` is the same as `fail(facts...)`; it names the compared values for
the reader of the code. The exception carries only the facts as text (`AssertException.failure().details()`).
`areEqual(a, b)` is the equality of the chain; use it instead of `equals`:

```java
public MoneyAssert hasSameAmountAs(Money other) {
    if (other == null) {
        throw new IllegalArgumentException("other must not be null");
    }
    if (actual != null && !areEqual(actual.amount(), other.amount())) {
        return failComparing(other.amount(), actual.amount(), Fact.of("expected amount", other.amount()));
    }
    return isNotNull();
}
```

## 5. Navigation

`navigate(precondition, step, factory, facts...)` moves the chain to another value. The new assert keeps the
description, representation and formatter. When the actual value is null or the precondition does not hold, the
facts are reported instead:

```java
public LongAssert amount() {
    return navigate(m -> true, Money::amount, Asserts::that, Fact.statement("expected not to be null"));
}
```

```java
MoneyAssert.assertThat(FIVE).hasCurrency("KRW").isLessThan(new Money(9, "KRW")).as("x").isNotNull().amount().isEqualTo(5);
```

`derive(value, factory)` does the same without a precondition.

## 6. Protected hooks

| Hook | Default | Override to |
|---|---|---|
| `shownActual()` | the actual value | show another form in `but was`, for example a masked identifier |
| `failureCause()` | null | attach a cause to every failure (the throwable asserts attach the throwable) |
| `compare(a, b)` on `AbstractComparableAssert` | `a.compareTo(b)` | order a type by something other than its `compareTo` |
| `unordered(value)` on `AbstractComparableAssert` | false | exclude values without a place in the order, like NaN |
| `checkArgument(value, name)` on `AbstractComparableAssert` | rejects null and unordered arguments | (final) call it to validate the bound of your own ordering check |

## 7. Facts

A failure message is a list of facts:

| Factory | Line | Use |
|---|---|---|
| `Fact.of(label, value)` | `label: <value rendered by the representation>` | expected and actual values |
| `Fact.text(label, text)` | `label: text` | text that must not be quoted, such as a tolerance |
| `Fact.rendered(label, fn)` | `label: fn(representation)` | a value built from several rendered values |
| `Fact.statement(text)` | `text` | a sentence without a value |

Labels are lower case and have no trailing colon: `expected ...` for what the assertion wants, `actual ...` for what
was found. Pass values as they are; do not call `toString()` yourself, so that a custom representation applies and
nothing is rendered when the assertion passes. The standard formatter aligns the colons and ends with `but was`.

## 8. Rules

- Validate arguments first and throw `IllegalArgumentException` (`"code must not be null"`). A usage error is not an
  assertion failure.
- Do not throw `AssertException` yourself; use `expect`, `expectValue`, `fail` or `failComparing`. They apply the
  chain's description, message override, representation and exception, and they let a collecting chain continue.
- Do not call `toString()` or `equals` on the values directly; use facts and `areEqual`.
- Keep no state of your own. The base class carries the description, representation, formatter and failure mode.

## 9. Entry points

A static factory on the class:

```java
MoneyAssert.assertThat(FIVE).hasCurrency("KRW").isLessThan(new Money(9, "KRW")).as("x").isNotNull().amount().isEqualTo(5);
```

`Asserts.that(value, factory)` works with any assert class:

```java
that(FIVE, MoneyAssert::new).hasCurrency("KRW").hasAmountBelow(6).isSettledIn("KRW", "USD").hasSameAmountAs(new Money(5, "USD"));
```

Navigation methods take the same factories:

```java
that(List.of(FIVE)).first(MoneyAssert::new).hasCurrency("KRW");
```

A project can also define its own entry class with `that(Money)` overloads and import it next to `Asserts.that`.

In a collecting block the same factory form collects the failures of the class (README, "Collecting every
violation"):

```java
Violations violations = Asserts.collect(v -> v.that(FIVE, MoneyAssert::new).hasCurrency("USD").isZero());
```

Both checks run and both failures are collected, because `fail` returns normally there. This is why every
assertion method ends in `return fail(...)` or `return expect(...)`, never in code that assumes the check passed.

## 10. A container that is not `Iterable`

Implement `elements(actual)` and every group assertion works:

```java
public record Page<T>(List<T> items, int number) {
}
```

```java
public static final class PageAssert<T> extends AbstractElementsAssert<PageAssert<T>, Page<T>, T> {

    public PageAssert(Page<T> actual) {
        super(actual);
    }

    @Override
    protected List<T> elements(Page<T> actual) {
        return actual.items();
    }

    public PageAssert<T> hasNumber(int expected) {
        return expectValue("page number", expected, Page::number);
    }
}
```

```java
that(page, PageAssert::new).contains("a").containsExactly("a", "b").hasSize(2).hasNumber(1).first().isEqualTo("a");
```

A domain map works the same way with `AbstractMapAssert`:

```java
public static final class HeadersAssert extends AbstractMapAssert<HeadersAssert, Map<String, String>, String, String> {

    public HeadersAssert(Map<String, String> actual) {
        super(actual);
    }

    public HeadersAssert hasContentType(String type) {
        return containsEntry("Content-Type", type);
    }
}
```

## 11. Custom representation

`Representation.standard().withType(...)` adds a rule for one type. The rule also applies to values inside
collections, maps, arrays and optionals:

```java
static final Representation MONEY_AS_TEXT =
        Representation.standard().withType(Money.class, m -> m.amount() + " " + m.currency());
```

```java
that(List.of(FIVE)).withRepresentation(MONEY_AS_TEXT).contains(FIVE);
```

```
expected: []
but was : [5 KRW]
```

`withRepresentation` applies to one chain. `Asserts.setDefaultRepresentation` applies to the whole process, and
`Asserts.resetDefaults()` removes it again. An application usually sets it once, from an `AssertionsConfiguration`
([CONFIGURATION.md](CONFIGURATION.md)).

```java
Asserts.setDefaultRepresentation(MONEY_AS_TEXT);
```

## 12. Custom message format

A `MessageFormatter` receives the description, the facts and the representation:

```java
static final MessageFormatter ONE_LINE = (description, facts, representation) -> {
    StringBuilder line = new StringBuilder(description == null ? "" : "[" + description + "] ");
    for (Fact fact : facts) {
        line.append(fact.label());
        if (fact.hasValue()) {
            line.append('=').append(fact.valueText(representation));
        }
        line.append("; ");
    }
    return line.toString().trim();
};
```

```java
that("a").withMessageFormatter(ONE_LINE).isEqualTo("a");
```

```
expected="b"; but was="a";
```

A formatter is also the place to add ANSI colors if you want them; the standard formatter prints plain text.

## 13. Classes in other modules

Assert classes in another Java module use only the exported packages; `io.github.ones1kk.assertion.internal` is not
visible there. Everything in this guide works from another module, and the library's own module test checks it.

## 14. Your own exception type

A failed check throws `AssertException` unless the chain (`withExceptionFactory`) or the process
(`Asserts.setDefaultExceptionFactory`, an `AssertionsConfiguration`) chooses another exception. The factory receives
the `Failure`: code, description, message and details.

When your exception can extend `AssertException`, pass the failure to its constructor:

```java
public class InvalidOrderException extends AssertException {
    public InvalidOrderException(Failure failure, Throwable cause) {
        super(failure, cause);
    }
}
```

Most applications already have a base exception, and Java allows one superclass. Implement `FailureCarrier` then,
so that error handlers can read the failure from any exception a check throws:

```java
public class OrderException extends BusinessException implements FailureCarrier {
    private final Failure failure;

    public OrderException(Failure failure, Throwable cause) {
        super(failure.message(), cause);
        this.failure = failure;
    }

    @Override
    public Failure failure() {
        return failure;
    }
}

that(order.total()).withExceptionFactory(OrderException::new).isPositive();   // one chain
Asserts.setDefaultExceptionFactory(OrderException::new);                      // the process
```

`withException(IllegalStateException::new)` passes only the message, for exceptions that take a `String`; use
`withExceptionFactory` for an exception that keeps the failure. A `FailureCarrier` thrown by a check nested in
`satisfies` keeps its failure when the enclosing chain collects it.
