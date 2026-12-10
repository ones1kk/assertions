# 다른 런타임 검증 도구와 비교

[English](COMPARISON.md)

다른 라이브러리의 버전, 날짜, 동작은 각 절 아래에 링크한 자료를 2026-12-10에 읽고 적었습니다. 확인하지 못한 내용은
"확인하지 못함"으로 표시하거나 뺐습니다.

## 1. 이 라이브러리의 자리

`assertions`는 운영 코드에 쓰는 검사를 위한 라이브러리입니다. 메서드의 사전 조건, 도메인 객체의 불변식, 서비스의
규칙, 요청 검증에 씁니다. 두 부류의 도구 사이에 있습니다.

**서비스 계층의 규칙에는 Bean Validation보다 가볍습니다.** "접수된 주문만 취소할 수 있다", "수량이 재고를 넘으면 안
된다" 같은 규칙은 DTO 필드 하나가 아니라 시스템 상태에 달려 있습니다. 이런 규칙을 적용하는 자리에 한 줄로 쓰고,
애너테이션, 제약 클래스, validator 인스턴스가 필요 없습니다.

**Spring `Assert`, Guava `Preconditions`, Commons Lang `Validate`, Kotlin `require`보다 많은 것을 줍니다.** 이들은
메시지 문자열을 담은 JDK 예외를 던집니다. 이 라이브러리는 다음을 더합니다.

- 검사마다 에러 코드(`withCode`)를 붙이고, 예외에 구조화된 `Failure`(코드, 설명, 메시지, fact 목록)를 담습니다.
  예외는 애플리케이션 예외로 바꿀 수 있습니다(`withExceptionFactory`, `FailureCarrier`).
- 위반 사항을 한 번에 모두 모으는 모드(`Asserts.checkAll`, `Asserts.collect`).
- 검사에서 만들어지는 메시지. 값은 가릴 수 있습니다(`Representation.masked()`).
- `assertions-spring-boot`를 쓰면 `MessageSource`에서 에러 코드로 찾는 메시지와 `ProblemDetail` 응답.

[examples/spring-boot-orders](../examples/spring-boot-orders/README.ko.md)가 이 모두를 애플리케이션 하나로 보여
줍니다.

**다른 도구가 더 나은 경우:**

- **Bean Validation**(Jakarta Validation, 구현체 Hibernate Validator)은 객체 모델의 필드에 선언하는 제약의
  표준입니다. 애너테이션을 붙인 DTO와 이 표준을 기반으로 한 도구에는 Bean Validation을 쓰세요. 이 라이브러리는
  그것을 대신하지 않습니다. 위반 정보에는 메시지, 메시지 템플릿(i18n 키), 속성 경로, 잘못된 값이 들어 있습니다.
- **Yavi**와 **Konform**은 위반 사항을 모두 모아 결과를 값으로 돌려주는 검증 라이브러리로 자리를 잡았습니다.
  Yavi는 리플렉션이나 런타임 애너테이션 없이 validator를 만들고 필수 런타임 의존성이 없습니다. 0.18부터는 Java 21이
  필요합니다. Konform은 의존성 없는 Kotlin 멀티플랫폼 라이브러리입니다. validator를 값으로 다루고 조합하고 싶다면
  이쪽을 먼저 보세요.
- **Spring `Assert`**와 **Guava `Preconditions`**는 애플리케이션이 이미 Spring이나 Guava를 쓰면 의존성을 더할 필요가
  없습니다. Guava의 검사는 인자 개수별 오버로드로 varargs와 boxing을 피하고, 메시지는 실패할 때만 만듭니다. Spring
  문서는 `Assert`를 "mainly for internal use within the framework"라고 설명합니다.
- **Kotlin `require` / `check`**는 표준 라이브러리에 있고 contract로 스마트 캐스트를 지원합니다.

출처:
[Spring `Assert`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/util/Assert.html),
[Guava `Preconditions`](https://guava.dev/releases/snapshot-jre/api/docs/com/google/common/base/Preconditions.html),
[Commons Lang `Validate`](https://commons.apache.org/proper/commons-lang/apidocs/org/apache/commons/lang3/Validate.html),
[Hibernate Validator 9.1 레퍼런스](https://docs.hibernate.org/validator/9.1/reference/en-US/html_single/),
[Yavi](https://github.com/making/yavi) ([문서](https://yavi.ik.am)),
[Konform](https://github.com/konform-kt/konform),
[Kotlin `require`](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/require.html).

## 2. 한눈에 보기

| 라이브러리 | 최신 버전 | 실패하면 | 구조화된 정보, 코드 | 방식 | Kotlin | 유지 보수 |
|---|---|---|---|---|---|---|
| Spring `Assert` | 7.1.0 (2026년 11월) | `IllegalArgumentException`, 상태 검사는 `IllegalStateException` | 없음 | 첫 실패에서 중단 | JSpecify nullness만 | Spring Framework와 함께 배포 |
| Guava `Preconditions` / `Verify` | 33.8.0 (2026년 11월) | `IllegalArgumentException`, `IllegalStateException` (`checkNotNull`의 예외는 확인하지 못함) | 없음 | 첫 실패에서 중단 | 없음 | 최근 두 달 안에 배포 |
| Commons Lang `Validate` | 3.22.0 (2026-11-11) | `NullPointerException`, `IllegalArgumentException`, `IndexOutOfBoundsException` | 없음 | 첫 실패에서 중단 | 없음 | 최근 두 달 안에 배포 |
| Kotlin `require` / `check` | 표준 라이브러리 | `IllegalArgumentException`, `IllegalStateException` | 없음 | 첫 실패에서 중단 | 기본 제공, contract | Kotlin과 함께 배포 |
| Hibernate Validator (Bean Validation) | 9.2.0.Final (2026년 11월) | `Set<ConstraintViolation>`을 돌려줌. 호출한 쪽이 던질 때만 예외 | 메시지, 템플릿(i18n 키), 속성 경로, 잘못된 값, descriptor | 모두 모음 (fail-fast 옵션이 있으나 확인하지 못함) | 문서에 없음 | 최근 두 달 안에 배포 |
| Yavi | 0.18.3 (2026-12-08) | `Validated`를 돌려줌. `validateToException`은 `ConstraintViolationsException`을 던짐 | 이름, 메시지 키, 인자 | 모두 모음 | Kotlin 연동 문서 | 최근 1주 안에 배포 |
| Konform | 0.11.1 (2025-03-31) | `Valid` / `Invalid`를 돌려줌 | `ValidationError`(경로, 메시지), user context | 모두 모음 | Kotlin 전용, 멀티플랫폼 | 마지막 배포 2025-03-31 |
| Valiktor | 0.12.0 (2020-06-28) | — | — | — | Kotlin | 6년 넘게 배포 없음 |
| **assertions** | 2.0.0 (배포 전) | `AssertException`, 또는 검사별·프로세스별로 정한 애플리케이션 예외 | `Failure`: 코드, 설명, 메시지, fact 목록 | 첫 실패에서 중단, 또는 모두 모음(`checkAll`, `collect`) | `assertions-kotlin`: contract가 있는 `requireThat`, `collect { }` / `checkAll { }` | 개발 중 |

AssertJ(3.27.7, 2026-01-24)도 자주 비교됩니다. AssertJ는 테스트 라이브러리입니다. 검사가 실패하면 `Exception`이
아니라 `Error`인 `AssertionError`를 던지고, 실패를 모으는 방식은 soft assertion입니다.

읽은 범위의 다른 라이브러리 문서에서는 검사한 값을 가리는 기능을 찾지 못했습니다. 빠짐없이 확인한 것은 아닙니다.

추가 출처: [Valiktor changelog](https://raw.githubusercontent.com/valiktor/valiktor/master/CHANGELOG.md),
[AssertJ 릴리스](https://github.com/assertj/assertj/releases).

## 3. 같은 검사를 나란히

"수량은 양수여야 한다."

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

Bean Validation. 요청에 선언하고 `Validator`로 검사합니다.

```java
record PlaceOrderRequest(@NotBlank String productCode, @Positive int quantity) {}

Set<ConstraintViolation<PlaceOrderRequest>> violations = validator.validate(request);
// 어긴 제약마다 ConstraintViolation 하나. 속성 경로, 메시지, 잘못된 값이 들어 있음
```

assertions, 검사 하나:

```java
Asserts.that(quantity).as("quantity").withCode("order.quantity.positive").isPositive();
// AssertException: [quantity]
//                  expected to be positive
//                  but was: 0
// e.failure().code()는 "order.quantity.positive"
```

assertions, 요청의 위반 사항 전체:

```java
Violations violations = Asserts.collect(v -> {
    v.that(request.productCode()).as("productCode").withCode("order.product-code.required").isNotBlank();
    v.that(request.quantity()).as("quantity").withCode("order.quantity.positive").isPositive();
});
// violations.list(): 실패한 검사마다 코드와 설명이 있는 Failure 하나
```

이 라이브러리의 코드는 `assertions-core`의 `ComparisonExamplesTest`가 컴파일하고 실행합니다. Spring과 Guava 코드는
Spring Framework 7.1.0, Guava 33.8.0-jre로 컴파일하고 실행해 봤습니다. Bean Validation 코드는 Jakarta Validation
3.0.2 API로 컴파일만 했고, Kotlin 코드는 컴파일하지 않았습니다.

## 4. 성능

[docs/benchmarks.md](benchmarks.md)는 통과하는 검사를 직접 쓴 `if`, Guava `Preconditions`, Spring `Assert`, Commons
Lang `Validate`와 비교해 측정했습니다(JMH 1.37, `-prof gc`, Corretto 21.0.7, Apple M2. 한 머신에서 fork 하나로 잰
값이므로 몇 나노초 아래 차이는 오차로 봅니다). 이 문서의 나머지 라이브러리는 측정하지 않았습니다.

연산당 시간과 할당 바이트, escape analysis 사용(JVM 기본값):

| 벤치마크 | `if` | Guava | Spring | Commons Lang | assertions |
|---|---|---|---|---|---|
| null 아님 | 0.5 ns, 0 B | 0.4 ns, 0 B | 0.6 ns, 0 B | 0.4 ns, 0 B | 0.4 ns, 0 B |
| 공백 아님 | 1.2 ns, 0 B | 1.2 ns, 0 B | 1.2 ns, 0 B | 1.0 ns, 0 B | 1.1 ns, 0 B |
| 문자열 하나에 검사 세 개 | 1.4 ns, 0 B | 1.4 ns, 0 B | 1.3 ns, 0 B | 1.1 ns, 0 B | 1.1 ns, 0 B |
| 실패하는 검사, 예외를 잡음 | 615.5 ns, 800 B | 801.5 ns, 864 B | 623.0 ns, 800 B | 831.2 ns, 1176 B | 972.0 ns, 2056 B |

escape analysis를 끄면(`-XX:-DoEscapeAnalysis`, JIT가 객체를 없애지 못할 때의 비용) 이 라이브러리의 통과하는
검사는 assert 객체를 할당합니다. "null 아님"이 1.8 ns, 24 B이고, Guava는 0.5 ns, 0 B, Commons Lang은 2.7 ns,
40 B입니다. 실패하는 검사는 메시지와 `Failure`에 검사의 fact 목록을 담으므로 다른 라이브러리보다 비쌉니다. 전체
결과와 측정 환경은 [docs/benchmarks.md](benchmarks.md)에 있습니다.
