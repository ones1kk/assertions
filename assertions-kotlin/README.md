# assertions-kotlin

[한국어](README.ko.md)

Kotlin extensions for [`assertions`](../README.md): checks that return the checked value with a smart cast, reified
type checks, and a collecting DSL whose block may suspend. Every snippet on this page is compiled and run by
`src/test/kotlin/io/github/ones1kk/assertion/kotlin/ReadmeExamplesTest.kt`.

## Install

```kotlin
implementation("io.github.ones1kk:assertions-kotlin:2.0.0")
```

Kotlin 2.5 or later, Java 17 or later. `assertions` and `kotlin-stdlib` come with it; nothing else.

```kotlin
import io.github.ones1kk.assertion.Asserts.that
import io.github.ones1kk.assertion.kotlin.*
```

## Checked values

`requireThat` checks that a value is not null, runs further checks in a block and returns the value. A contract tells
the compiler that the value is not null afterwards, as `requireNotNull` does:

```kotlin
fun register(request: SignUpRequest): Member {
    val name = requireThat(request.name) { isNotBlank().hasLengthBetween(1, 50) }   // String
    val age = requireThat(request.age) { isBetween(14, 150) }                       // Int
    requireThat(request.email)
    return Member(name, age, request.email)                                         // email is a String here
}
```

| Value type | Function | Block receiver |
|---|---|---|
| `String` | `requireThat` | `StringAssert` |
| `Int`, `Long`, `Double`, `BigDecimal` | `requireThat` | `IntegerAssert`, `LongAssert`, `DoubleAssert`, `BigDecimalAssert` |
| any other type | `requireThat` | `ObjectAssert<T>` |
| `List`, `Collection`, `Map` | `requireThatList`, `requireThatCollection`, `requireThatMap` | `ListAssert`, `CollectionAssert`, `MapAssert` |

The collection forms have their own names: as overloads of the generic `requireThat`, a call with a block would be
ambiguous.

A failed check throws `AssertException`, or what the chain or the process configured (`withException(...)`,
`AssertionsConfiguration`):

```kotlin
requireThat(request.quantity) { withException(::IllegalArgumentException).isPositive() }
```

## Types

`requireIs<T>` checks the type and smart-casts; `isInstanceOf<T>()` continues a chain typed as `T`:

```kotlin
val card = requireIs<CardPayment>(payment)
that(payment).isInstanceOf<CardPayment>().returns("VISA") { it.brand }
```

A primitive type is checked as its wrapper: `requireIs<Int>(value)` accepts an `Integer`.

## Collecting every violation

```kotlin
val violations = collect {
    that(order.amount).describedAs("amount").isPositive()
    that(order.items).describedAs("items").isNotEmpty()
}

checkAll {
    that(request.name).describedAs("name").isNotBlank()
    that(request.age).describedAs("age").isBetween(0, 150)
}
```

`checkAll` throws one `ViolationsException` with every failure. Both functions are `inline`, so the block may call
suspend functions in a suspending caller:

```kotlin
suspend fun validate(order: Order) = checkAll {
    that(customers.find(order.customerId)).describedAs("customer").isNotNull()   // find is a suspend function
}
```

## Small things

```kotlin
that(user).and {
    isNotNull()
    returns("kim") { it.name }
}
that(age).isInRange(0..150)
that(code).matches(Regex("[A-Z]{3}"))
that(amount) describedAs "amount"
```

`isInRange` is not called `isIn` because every assert has a member `isIn(vararg values)`, which Kotlin would pick.

## Known limits

- `that(shortValue).isLessThan(10)` is ambiguous between `isLessThan(Short)` and `isLessThan(Long)`; write `10L`. The
  same holds for `Byte`.
- `that(1.5).isGreaterThan(1)` does not compile: Kotlin does not convert an `Int` literal to `Double`. Write `1.0`.
- `as` is a keyword; use `describedAs`.

## Korean values

`assertions-korea-kotlin` adds `requireResidentRegistrationNumber(value)`, `"...".isValidBusinessRegistrationNumber()`
and `Validation` extensions on top of [`assertions-korea`](../assertions-korea/README.md). See
[its README](../assertions-korea-kotlin/README.md).

## License

Apache License 2.0.
