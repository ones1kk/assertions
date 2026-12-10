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

Write an assert class when the same checks repeat across tests, or when you want messages in the words of your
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

`fail(facts...)` fails unconditionally. When failures are collected (soft assertions, from 2.1) `fail` returns
normally, so always write `return fail(...)`. `actual` is the value under test and may be null:

```java
public MoneyAssert isSettledIn(String... currencies) {
    if (actual != null && !List.of(currencies).contains(actual.currency())) {
        return fail(Fact.of("expected one of the currencies", List.of(currencies)),
                Fact.of("actual currency", actual.currency()));
    }
    return isNotNull();
}
```

`failComparing(expected, actualValue, facts...)` also attaches the two values to the error, so that IDEs can show a
diff. `areEqual(a, b)` is the equality of the chain; use it instead of `equals`:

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

## 6. Facts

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

## 7. Rules

- Validate arguments first and throw `IllegalArgumentException` (`"code must not be null"`). A usage error is not an
  assertion failure.
- Do not throw `AssertionError` yourself; use `expect`, `expectValue`, `fail` or `failComparing`.
- Do not call `toString()` or `equals` on the values directly; use facts and `areEqual`.
- Keep no state of your own. The base class carries the description, representation, formatter and failure mode.

## 8. Entry points

A static factory on the class:

```java
MoneyAssert.assertThat(FIVE).hasCurrency("KRW").isLessThan(new Money(9, "KRW")).as("x").isNotNull().amount().isEqualTo(5);
```

`Asserts.that(value, factory)` works with any assert class. Soft assertions (2.1) will offer the same form:

```java
that(FIVE, MoneyAssert::new).hasCurrency("KRW").hasAmountBelow(6).isSettledIn("KRW", "USD").hasSameAmountAs(new Money(5, "USD"));
```

Navigation methods take the same factories:

```java
that(List.of(FIVE)).first(MoneyAssert::new).hasCurrency("KRW");
```

A project can also define its own entry class with `that(Money)` overloads and import it next to `Asserts.that`.

## 9. A container that is not `Iterable`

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

## 10. Custom representation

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

`withRepresentation` applies to one chain. `Asserts.setDefaultRepresentation` applies to the whole process; restore
the standard with `Asserts.resetDefaults()`. In JUnit, set the default in a `@BeforeAll` method or a
`LauncherSessionListener`.

```java
Asserts.setDefaultRepresentation(MONEY_AS_TEXT);
```

## 11. Custom message format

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

## 12. What 2.1 adds

Soft assertions, assumptions and custom comparators arrive in 2.1 and need no change to classes written as above:
soft assertions will accept any assert class (`softly.check(new MoneyAssert(m))`), because every assertion goes
through `expect` and `fail`.
