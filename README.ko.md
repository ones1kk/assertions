# assertions

[English](README.md)

Java 운영 코드에서 쓰는 타입 기반 런타임 검사 라이브러리입니다. 사전 조건, 상태 검사, 입력값 검증에 씁니다.
`Asserts.that(actual)`은 값의 타입에 맞는 assert를 돌려주고, 검사에 실패하면 무엇을 기대했고 실제 값이 무엇이었는지
보여 주는 `AssertException`(`RuntimeException`, 또는 직접 고른 예외)이 발생합니다.

![build](https://github.com/ones1kk/assertions/actions/workflows/build.yml/badge.svg)
[![Codacy Badge](https://app.codacy.com/project/badge/Grade/f78d2672bc9e4c9cb77eadfa4bd4f59f)](https://www.codacy.com/gh/ones1kk/assertions/dashboard?utm_source=github.com&amp;utm_medium=referral&amp;utm_content=ones1kk/assertions&amp;utm_campaign=Badge_Grade)
[![codecov](https://codecov.io/gh/ones1kk/assertions/branch/master/graph/badge.svg?token=IL6PDN0HUS)](https://codecov.io/gh/ones1kk/assertions)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.ones1kk/assertions)](https://central.sonatype.com/artifact/io.github.ones1kk/assertions)

## 왜 쓰나

- Spring의 `Assert`, Guava의 `Preconditions`, Commons Lang의 `Validate` 자리에 씁니다. 검사가 타입을 알기 때문에
  리스트에는 리스트 검사가, 숫자에는 숫자 검사가 붙고, 원소 타입이 틀리면 컴파일 오류가 납니다.
- 메시지는 검사에서 만들어집니다. 기대한 것과 실제 값을 정렬해서 보여 주고, 붙인 설명도 함께 나옵니다. 직접 쓰지
  않으니 틀릴 일이 없습니다.
- 실패는 데이터입니다. `AssertException`은 설명, 메시지, 모든 fact를 담은 `Failure`를 가집니다. 어떤 예외를 던질지는
  검사마다 또는 프로세스 전체에서 정할 수 있습니다.
- null, NaN, 부호 있는 0, 큰 수의 동작이 정해져 있습니다. 근사 비교와 홀짝은 정확하게 계산합니다.
- 직접 만든 타입도 같은 방식으로 검사할 수 있습니다. 타입마다 작은 클래스 하나면 됩니다([직접 만드는 검사](#직접-만드는-검사)).

## 요구 사항

Java 17 이상. 런타임 의존성은 [JSpecify](https://jspecify.dev)(애너테이션만) 하나입니다.

## 모듈

모든 모듈은 같은 버전을 쓰고 함께 배포됩니다.

| 아티팩트 | 내용 | 문서 |
|---|---|---|
| `assertions` | core. 이 문서의 모든 검사 | 이 문서 |
| `assertions-kotlin` | Kotlin: 스마트 캐스트되는 `requireThat`, reified 타입 검사, suspend 가능한 수집 DSL | [README](assertions-kotlin/README.ko.md) |
| `assertions-spring-boot` | Spring Boot: 속성으로 기본값 설정, 코드로 메시지 찾기, `ProblemDetail` 응답 | [README](assertions-spring-boot/README.ko.md) |
| `assertions-bom` | 위 모듈 전체의 버전 | [설치](#설치) |

라이브러리를 서비스 코드에서 쓰는 Spring Boot 애플리케이션과 그 요청·응답은
[examples/spring-boot-orders](examples/spring-boot-orders/README.ko.md)에 있습니다. 모듈과 함께 빌드하고 테스트하며,
배포하지 않습니다.

## 설치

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

모듈을 여러 개 쓸 때는 BOM을 가져오고 버전을 생략합니다.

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

## 빠른 시작

```java
import static io.github.ones1kk.assertion.Asserts.*;
```

서비스 메서드 안의 검사:

```java
public void transfer(Account from, Account to, long amount) {
    that(amount).as("amount").isPositive();
    that(from).as("source account").isNotEqualTo(to);
    // ...
}
```

문자열:

```java
that("Hello, world").startsWith("Hello").contains("world").hasLength(12);
```

숫자:

```java
that(0.1 + 0.2).isCloseTo(0.3, within(1e-9));
that(105).isCloseTo(100, withinPercentage(5));
that(5L).isGreaterThan(3).isBetween(1, 9).isOdd();
```

리스트:

```java
List<User> users = List.of(new User("kim", 30), new User("lee", 25));
that(users).hasSize(2)
        .extracting(User::name, User::age)
        .containsExactly(tuple("kim", 30), tuple("lee", 25));
that(users).first().returns("kim", User::name);
```

Map과 Optional:

```java
that(Map.of("host", "localhost", "port", "8080")).containsEntry("host", "localhost").containsKeys("host", "port");
```

```java
that(Optional.of("token")).isPresent().value(Asserts::that).startsWith("tok");
```

객체:

```java
that(new User("kim", 30))
        .returns("kim", User::name)
        .satisfies(u -> that(u.age()).isPositive());
```

실패하면:

```java
that(5).as("order total").isGreaterThan(10);
```

```
io.github.ones1kk.assertion.failure.AssertException: [order total]
expected to be greater than: 10
but was                    : 5
```

## 지원하는 타입

| `that(...)`의 인자 | Assert | 주요 메서드 |
|---|---|---|
| `boolean`, `Boolean` | `BooleanAssert` | `isTrue`, `isFalse` |
| `byte`, `short`, `int`, `long`과 wrapper, `BigInteger` | `ByteAssert`, `ShortAssert`, `IntegerAssert`, `LongAssert`, `BigIntegerAssert` | `isPositive`, `isZero`, `isEven`, `isOdd`, `isLessThan`, `isBetween`, `isCloseTo` |
| `float`, `double`과 wrapper | `FloatAssert`, `DoubleAssert` | 위의 메서드와 `isNaN`, `isFinite`, `isInfinite` |
| `BigDecimal` | `BigDecimalAssert` | `isEqualByComparingTo`, `hasScale`, `isCloseTo` |
| `char`, `Character` | `CharacterAssert` | `isLowerCase`, `isDigit`, `isWhitespace`, ... |
| `String`; `CharSequence`, `StringBuilder`, `StringBuffer` | `StringAssert`; `CharSequenceAssert` | `contains`, `startsWith`, `matches`, `isBlank`, `hasLength`, `isEqualToIgnoringCase`, ... |
| `List`; `Collection`(Set, Queue); 그 밖의 `Iterable` | `ListAssert<E>`; `CollectionAssert<E>`; `IterableAssert<E>` | `contains`, `containsExactly`, `containsExactlyInAnyOrder`, `allSatisfy`, `first`, `extracting`, `filteredOn`, `isSorted`, ... |
| `E[]`; `int[]`, `long[]`, ... | `ObjectArrayAssert<E>`; `IntArrayAssert`, `LongArrayAssert`, ... | 리스트와 같음 |
| `Map` | `MapAssert<K, V>` | `containsKey`, `containsEntry`, `containsOnlyKeys`, `extractingByKey`, ... |
| `Optional`, `OptionalInt`, `OptionalLong`, `OptionalDouble` | `OptionalAssert<T>`, ... | `isPresent`, `isEmpty`, `hasValue`, `value()` |
| 모든 `Throwable` | `ThrowableAssert<T>` | `hasMessage`, `hasCauseInstanceOf`, `hasRootCauseMessage`, `cause()` |
| `Instant`, `LocalDate`, `LocalDateTime`, `LocalTime`, `ZonedDateTime`, `OffsetDateTime`, `Year`, `Month`, `MonthDay` | 타입마다 하나씩 | `isBefore`, `isAfter`, `isBetween`, `isCloseTo(expected, Duration)`, `isLeapYear`, ... |
| `Path`, `File` | `PathAssert`, `FileAssert` | `exists`, `isDirectory`, `hasExtension`, `hasSize`, `hasContent`, `content()` |
| `Class` | `ClassAssert` | `isInterface`, `isFinal`, `isAssignableTo`, `hasAnnotation` |
| `URI`, `URL` | `UriAssert`, `UrlAssert` | `hasHost`, `hasPort`, `hasNoPort`, `hasPath`, `hasQuery` |
| enum, `Duration`, `YearMonth`, `UUID`, 그 밖의 `Comparable` | `ComparableAssert<T>` | `isLessThan`, `isBetween`, `isEqualByComparingTo` |
| 그 밖의 모든 값 | `ObjectAssert<T>` | `isEqualTo`, `isInstanceOf`, `matches`, `satisfies`, `returns`, `extracting` |

모든 assert에는 객체 검사(`isNull`, `isEqualTo`, `isSameAs`, `isIn`, `isInstanceOf`, `matches`, `satisfies`,
`satisfiesAnyOf`)도 있습니다.

## 규칙

**null.** 실제 값이 null이면 모든 검사가 실패하고, 메시지는 평소처럼 `but was: null`로 끝납니다. null 자체를 다루는
검사(`isNull`, `isEqualTo(null)`, `isNullOrEmpty`, ...)는 예외입니다. null이 의미 없는 자리(범위, predicate, 허용
오차)에 null 인자를 넘기면 검사 실패가 아니라 `IllegalArgumentException`입니다.

**동등성.** `isEqualTo`는 `Objects.deepEquals`를 씁니다. 배열은 내용으로 비교하고, 그 밖에는 타입의 `equals`를
씁니다. 그래서 `0.0`과 `-0.0`은 다르고, `Integer 5`와 `Long 5`도 다르며, `BigDecimal` `1.0`과 `1.00`도 다릅니다.
숫자 assert에는 숫자로 비교하는 `isEqualTo(long)`, `isEqualTo(double)`이 따로 있습니다.

```java
that(new int[] {1, 2}).isEqualTo(new int[] {1, 2});        // arrays by content
that(5).isEqualTo(5L);                                     // numeric overload
that(new BigDecimal("1.0")).isEqualByComparingTo("1.00");  // scale ignored
```

**NaN과 부호 있는 0.** 실제 값이 NaN이면 순서, 부호, 근사 비교 검사가 모두 실패합니다. NaN 인자는
`IllegalArgumentException`입니다. `-0.0`은 0이고 음수가 아닙니다.

```java
that(Double.NaN).isNaN();
that(-0.0).isZero();
```

**근사 비교.** `within(t)`는 `|actual - expected| <= t`, `byLessThan(t)`는 `< t`, `withinPercentage(p)`는
`<= |expected| * p / 100`(백분율의 기준은 `expected`)을 통과시킵니다. 부호와 0에 상관없이 쓸 수 있습니다. 저장된 값
그대로 정확히 비교하므로 `double`의 이진 반올림이 드러납니다.

```java
that(1.1).isNotCloseTo(1.0, within(0.1));  // the double nearest to 1.1 is a little above 1.1
that(1.1).isCloseTo(1.0, within(0.11));
```

**설명.** `as(...)`(같은 메서드인 `describedAs(...)`)는 체인에서 이후 실패하는 모든 메시지 위에 설명 줄을 붙입니다.
`withFailMessage(...)`는 메시지의 fact를 바꾸고, 설명 줄은 남깁니다. 둘 다 `{}` 자리표시자를 쓰고 `%`는 그대로
출력합니다.

```java
that(user.age()).as("age of {}", user.name()).isPositive();
that(user.age()).withFailMessage("user {} has no age", user.name()).isPositive();
```

## 예외 고르기

검사에 실패하면 `RuntimeException`인 `io.github.ones1kk.assertion.failure.AssertException`이 발생합니다. 검사를
잘못 쓴 경우(범위가 null, 후보 목록이 비어 있음)에는 대신 `IllegalArgumentException`이 발생합니다. 검사 실패가 아니라
호출하는 코드의 버그이기 때문입니다.

체인 하나에서만 다른 예외를 던지려면 검사 전에 지정합니다.

```java
that(order.status()).withException(IllegalStateException::new).isEqualTo(OrderStatus.PAID);
```

프로세스 전체에 적용할 수도 있습니다. `withExceptionFactory`와 `setDefaultExceptionFactory`는 `Failure`를 받으므로
예외에 담을 수 있습니다.

```java
Asserts.setDefaultExceptionFactory((failure, cause) -> new InvalidRequestException(failure.message(), cause));
```

애플리케이션의 기본 예외를 이미 상속한 예외라면 `FailureCarrier`를 구현하세요. 그러면 에러 핸들러가 어떤 검사
실패든 코드와 세부 내용을 읽을 수 있습니다([docs/EXTENDING.md](docs/EXTENDING.md) 14절).

체인에서 파생된 assert(`first()`, `extracting(...)`, `asString()`)는 원래 체인의 예외, 설명, 표현 방식을
그대로 이어받습니다.

## 에러 코드와 메시지 속 값

`withCode`는 체인의 실패에 코드(`Failure.code()`)를 붙입니다. 애플리케이션이 이 코드로 자기 메시지를 찾거나 응답에
매핑할 수 있습니다.

```java
that(order.amount()).withCode("order.amount.positive").isPositive();
```

기본 검사에는 코드가 없습니다. assert 클래스는 `failWithCode`로 검사에 기본 코드를 줄 수 있고, `withCode`가 그
코드를 덮어씁니다.

메시지는 검사한 값을 보여 주고, 메시지는 로그에 남습니다. `Representation.masked()`는 모든 값을 타입
(`<String>`)으로, `null`은 `null`로 출력합니다. `Representation.standard().withMasked(CardNumber.class)`는 고른
타입만 가립니다.

```java
that(customer.phone()).withRepresentation(Representation.masked()).as("phone").startsWith("010");
```

```
[phone]
expected to start with: <String>
but was               : <String>
```

프로세스 전체에는 `Asserts.setDefaultRepresentation(Representation.masked())`로 설정하고, 출력해도 안전한 타입은
`Representation.masked().withType(OrderId.class, OrderId::toString)`으로 엽니다. `Failure`와 예외에는 출력된
텍스트만 들어가므로 가린 값은 어디에도 남지 않습니다.

## 통과할 때의 비용

통과하는 검사는 인라인 조건문입니다. 검사가 실패하기 전에는 메시지도, 람다도, fact도 만들지 않습니다. JIT이 체인을
인라인하면(짧은 체인은 인라인됩니다) 통과하는 검사의 비용은 직접 쓴 `if`와 같고 할당도 없습니다. 인라인되지 않으면
assert 객체(24바이트), JDK 캐시 밖의 primitive 값을 담는 박싱 객체, 설명이 있으면 56바이트(설명에 `{}` 인자가 있으면
인자 배열도)를 할당합니다. `List`와 배열은 그 자리에서 읽고, `Collection`의 크기는 `size()`로 얻습니다.
`Collection`이 아닌 `Iterable`만 복사합니다.

한 대의 기기(Apple M2, Corretto 21.0.7, JMH 1.37, `-prof gc`)에서 측정한 값입니다. 통과하는 검사의 연산당 시간과
바이트:

| 검사 | `if` | Guava | Spring | Commons Lang | assertions | assertions, escape analysis 끔 |
|---|---|---|---|---|---|---|
| not null | 0.5 ns, 0 B | 0.4 ns, 0 B | 0.6 ns, 0 B | 0.4 ns, 0 B | 0.4 ns, 0 B | 1.8 ns, 24 B |
| not blank | 1.2 ns, 0 B | 1.2 ns, 0 B | 1.2 ns, 0 B | 1.0 ns, 0 B | 1.1 ns, 0 B | 1.9 ns, 24 B |
| list not empty | 0.6 ns, 0 B | 0.6 ns, 0 B | 0.6 ns, 0 B | 0.6 ns, 0 B | 0.6 ns, 0 B | 1.9 ns, 24 B |
| 설명이 붙은 검사 세 개 | 1.4 ns, 0 B | 1.4 ns, 0 B | 1.3 ns, 0 B | 1.1 ns, 0 B | 1.1 ns, 0 B | 5.2 ns, 80 B |

실패하는 검사는 1 µs 정도이고, 대부분 예외와 스택 트레이스 비용입니다. 전체 수치, 측정 환경, 이 수치를 지키는
할당 테스트는 [docs/benchmarks.md](docs/benchmarks.md)에 있습니다.

## 다른 라이브러리와 비교

| | Spring `Assert` | Guava `Preconditions` | Commons Lang `Validate` | assertions |
|---|---|---|---|---|
| 형태 | static `void` 메서드 | static 메서드 | static 메서드 | 값마다 타입이 있는 체인 |
| 메시지 | 호출하는 쪽이 작성 | 호출하는 쪽의 `%s` 템플릿 | 호출하는 쪽의 템플릿 | 검사에서 생성, 설명을 덧붙임 |
| 예외 | `IllegalArgumentException`, `IllegalStateException` | `IllegalArgumentException`, `IllegalStateException`, `NullPointerException`, ... | `NullPointerException`, `IllegalArgumentException`, ... | `AssertException` 또는 직접 고른 예외(검사마다, 프로세스마다) |
| 구조화된 실패, 에러 코드 | 없음 | 없음 | 없음 | 코드와 fact를 담은 `Failure` |
| 위반을 한 번에 모두 | 없음 | 없음 | 없음 | `Asserts.collect`, `Asserts.checkAll` |
| 통과하는 검사의 비용 | static 호출 | static 호출 | static 호출 | JIT이 인라인하면 같음. 아니면 작은 객체 하나 |

Jakarta Validation은 애너테이션을 붙인 객체 모델을 선언적으로 검증합니다. 이 라이브러리는 코드로 쓰는 검사용이고
Jakarta Validation을 대신하지 않습니다. 비교의 출처는 [docs/DESIGN.md](docs/DESIGN.md) 14.5절에 있습니다.
Jakarta Validation, Yavi, Konform, Kotlin `require`까지 넣고 같은 검사를 각각으로 쓴 코드와 벤치마크 수치를 담은
자세한 비교는 [docs/COMPARISON.ko.md](docs/COMPARISON.ko.md)에 있습니다.

## 설정

표현 방식, 메시지 포매터, 예외 팩터리의 프로세스 기본값은 코드로 설정하거나
(`Asserts.setDefaultRepresentation`, `setDefaultMessageFormatter`, `setDefaultExceptionFactory`),
`io.github.ones1kk.assertion.config.AssertionsConfiguration` 구현을 `ServiceLoader`로 찾게 할 수 있습니다.

```java
public final class AppAssertionsConfiguration implements AssertionsConfiguration {
    @Override
    public ExceptionFactory exceptionFactory() {
        return (failure, cause) -> new InvalidRequestException(failure.message(), cause);
    }
}
```

`META-INF/services/io.github.ones1kk.assertion.config.AssertionsConfiguration`에 등록하거나 모듈 기술자에
`provides ... with ...`로 등록하고, 시작할 때 `Asserts.loadConfiguration()`을 호출하면 설정이 잘못됐을 때 그 자리에서
실패합니다. 우선순위는 체인의 설정, 코드로 정한 기본값, 찾은 설정 순입니다. 자세한 내용은
[docs/CONFIGURATION.md](docs/CONFIGURATION.md)에 있습니다.

## Java 모듈

jar는 이름 있는 모듈 `io.github.ones1kk.assertion`입니다.

```java
module com.example.app {
    requires io.github.ones1kk.assertion;
}
```

루트 패키지와 패밀리 패키지(`core`, `object`, `lang`, `text`, `number`, `collection`, `optional`, `time`, `io`,
`throwable`, `message`, `failure`, `config`)를 export합니다. `io.github.ones1kk.assertion.internal` 패키지는
export하지 않습니다. 클래스패스에서는 import할 수 있지만 API가 아니므로 릴리스 사이에 호환을 보장하지 않습니다.

## 위반을 모두 모으기

입력값 검증은 문제를 한 번에 모두 알려 줘야 합니다. `Asserts.checkAll`은 블록의 검사를 모두 실행하고, 실패를 모두
담은 `ViolationsException` 하나를 던집니다.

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

`Asserts.collect`는 던지지 않고 실패 목록을 돌려줍니다.

```java
Violations violations = Asserts.collect(v -> {
    v.that(request.name()).as("name").isNotBlank();
    v.that(request.age()).as("age").isBetween(0, 150);
});
if (!violations.isEmpty()) {
    return badRequest(violations.list());
}
```

`Validation`(`v`)에는 `Asserts`의 `that` 오버로드가 모두 있고, 직접 만든 assert 클래스용 `that(value, factory)`도
있습니다. 실패한 검사만 모읍니다. 검사를 잘못 쓴 경우(`IllegalArgumentException`)와 그 밖의 예외는 그대로
전파됩니다. 실패한 이동(빈 리스트에 `first()`)은 실패 하나로 남고, 그 체인의 이후 검사는 아무것도 하지 않습니다.
`violations.throwIfAny(v -> new InvalidRequestException(v.list()))`로 직접 만든 예외를 던질 수 있습니다.

테스트에서는 JUnit의 `assertAll`도 실패한 검사를 모두 알려 줍니다.

```java
assertAll(
        () -> that(user.name()).isEqualTo("kim"),
        () -> that(user.age()).isEqualTo(30));
```

## 직접 만드는 검사

타입이 속한 패밀리의 기반 클래스를 상속하고, 검사 하나를 호출 하나로 씁니다.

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

값의 출력 방식은 체인마다 또는 프로세스 전체에서 바꿀 수 있습니다.

```java
Representation money = Representation.standard().withType(Money.class, m -> m.amount() + " " + m.currency());
that(List.of(new Money(5, "KRW"))).withRepresentation(money).hasSize(1);
```

기반 클래스, 이동, 메시지 형식 바꾸기까지 다룬 전체 안내는 [docs/EXTENDING.md](docs/EXTENDING.md)에 있습니다.
금액·통화처럼 한 분야의 검사를 모듈로 묶는 방법은 [docs/DOMAIN-MODULES.md](docs/DOMAIN-MODULES.md)에 있습니다.

## 오버로드에 관해

```java
thatObject(null).isNull();
List<? extends Number> numbers = List.of(1, 2L);
Asserts.<Number>that(numbers).contains(1, 2L);
that(new long[] {1, 2}).contains(1L);
thatCharSequence(CharBuffer.wrap("abc")).hasLength(3);
```

- `that(null)`은 모든 오버로드에 맞아서 컴파일되지 않습니다. `thatObject(null)`을 쓰세요.
- 와일드카드 타입의 컬렉션(`List<? extends Number>`)에서 원소를 받는 메서드를 쓰려면 타입 인자가 필요합니다. 원소를
  받지 않는 메서드(`hasSize`, `allMatch`)는 그대로 됩니다.
- primitive 배열에는 원소 타입의 값을 넘깁니다. `contains(1)`이 아니라 `that(longs).contains(1L)`입니다.
- 두 패밀리에 속하는 타입(`CharBuffer`, `Comparable`이면서 `Iterable`인 클래스)은 `that`으로 컴파일되지 않습니다.
  `thatObject`, `thatComparable`, `thatIterable`, `thatCharSequence` 중에서 고르세요.

## Kotlin

Kotlin에서도 그대로 쓸 수 있습니다. `as`는 Kotlin 키워드이므로 `describedAs`를 씁니다.
[`assertions-kotlin`](assertions-kotlin/README.ko.md)은 값을 non-null로 스마트 캐스트해서 돌려주는
`requireThat(value) { ... }`, `requireIs<T>(value)`, suspend 함수를 부를 수 있는 `collect { }` / `checkAll { }`
블록을 더합니다.

## 예외를 던지는 코드 테스트하기

아래 도우미는 이 라이브러리를 쓰는 코드의 테스트용입니다.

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

## 로드맵

2.0.0 이후: comparator와 재사용 가능한 조건, `java.time`과 문자열 검사 추가, 그룹과 Map 검사 추가, 금액·통화 모듈
([docs/DOMAIN-MODULES.md](docs/DOMAIN-MODULES.md)가 도메인 모듈을 만드는 절차입니다). 설계와 그 이유는
[docs/DESIGN.md](docs/DESIGN.md)에 있습니다.

## 1.0.0에서 옮겨 오기

[MIGRATION.md](MIGRATION.md)를 보세요. 릴리스별 변경 사항은 [CHANGELOG.md](CHANGELOG.md)에 있습니다.

## 라이선스

[Apache License 2.0](LICENSE).

[AssertJ](https://assertj.github.io/doc/)에서 영감을 받았습니다.
