# assertions-kotlin

[English](README.md)

[`assertions`](../README.md)용 Kotlin 확장입니다. 검사한 값을 스마트 캐스트와 함께 돌려주는 함수, reified 타입
검사, 블록 안에서 suspend 함수를 부를 수 있는 수집 DSL을 제공합니다. 이 문서의 코드는 모두
`src/test/kotlin/io/github/ones1kk/assertion/kotlin/ReadmeExamplesTest.kt`에서 컴파일하고 실행합니다.

## 설치

```kotlin
implementation("io.github.ones1kk:assertions-kotlin:2.0.0")
```

Kotlin 2.5 이상, Java 17 이상. `assertions`와 `kotlin-stdlib`만 함께 들어옵니다.

```kotlin
import io.github.ones1kk.assertion.Asserts.that
import io.github.ones1kk.assertion.kotlin.*
```

## 검사하고 값 받기

`requireThat`은 값이 null이 아닌지 확인하고, 블록의 검사를 실행한 뒤 값을 돌려줍니다. `requireNotNull`처럼
contract가 있어서 호출 뒤에는 컴파일러가 값을 non-null로 압니다.

```kotlin
fun register(request: SignUpRequest): Member {
    val name = requireThat(request.name) { isNotBlank().hasLengthBetween(1, 50) }   // String
    val age = requireThat(request.age) { isBetween(14, 150) }                       // Int
    requireThat(request.email)
    return Member(name, age, request.email)                                         // 여기서 email은 String
}
```

| 값 타입 | 함수 | 블록의 receiver |
|---|---|---|
| `String` | `requireThat` | `StringAssert` |
| `Int`, `Long`, `Double`, `BigDecimal` | `requireThat` | `IntegerAssert`, `LongAssert`, `DoubleAssert`, `BigDecimalAssert` |
| 그 밖의 타입 | `requireThat` | `ObjectAssert<T>` |
| `List`, `Collection`, `Map` | `requireThatList`, `requireThatCollection`, `requireThatMap` | `ListAssert`, `CollectionAssert`, `MapAssert` |

컬렉션용 함수는 이름이 따로 있습니다. 제네릭 `requireThat`의 오버로드로 두면 블록을 넘기는 호출이 모호해지기
때문입니다.

검사에 실패하면 `AssertException`이 발생합니다. 체인이나 프로세스에서 예외를 바꿨다면(`withException(...)`,
`AssertionsConfiguration`) 그 예외가 발생합니다.

```kotlin
requireThat(request.quantity) { withException(::IllegalArgumentException).isPositive() }
```

## 타입

`requireIs<T>`는 타입을 확인하고 스마트 캐스트합니다. `isInstanceOf<T>()`는 `T` 타입으로 체인을 이어 갑니다.

```kotlin
val card = requireIs<CardPayment>(payment)
that(payment).isInstanceOf<CardPayment>().returns("VISA") { it.brand }
```

primitive 타입은 wrapper로 확인합니다. `requireIs<Int>(value)`는 `Integer`를 통과시킵니다.

## 위반을 모두 모으기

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

`checkAll`은 실패를 모두 담은 `ViolationsException` 하나를 던집니다. 두 함수 모두 `inline`이라서 suspend 함수
안에서 호출하면 블록 안에서도 suspend 함수를 부를 수 있습니다.

```kotlin
suspend fun validate(order: Order) = checkAll {
    that(customers.find(order.customerId)).describedAs("customer").isNotNull()   // find는 suspend 함수
}
```

## 그 밖의 확장

```kotlin
that(user).and {
    isNotNull()
    returns("kim") { it.name }
}
that(age).isInRange(0..150)
that(code).matches(Regex("[A-Z]{3}"))
that(amount) describedAs "amount"
```

`isInRange`를 `isIn`이라고 하지 않은 것은 모든 assert에 멤버 `isIn(vararg values)`가 있어서 Kotlin이 멤버를 먼저
고르기 때문입니다.

## 알려진 제약

- `that(shortValue).isLessThan(10)`은 `isLessThan(Short)`과 `isLessThan(Long)` 사이에서 모호합니다. `10L`로 쓰세요.
  `Byte`도 같습니다.
- `that(1.5).isGreaterThan(1)`은 컴파일되지 않습니다. Kotlin은 `Int` 리터럴을 `Double`로 바꾸지 않으므로 `1.0`으로
  씁니다.
- `as`는 키워드입니다. `describedAs`를 쓰세요.

## 한국 값

`assertions-korea-kotlin`은 [`assertions-korea`](../assertions-korea/README.ko.md) 위에
`requireResidentRegistrationNumber(value)`, `"...".isValidBusinessRegistrationNumber()`, `Validation` 확장을
더합니다. [README](../assertions-korea-kotlin/README.ko.md)를 보세요.

## 라이선스

Apache License 2.0.
