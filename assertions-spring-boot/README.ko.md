# assertions-spring-boot

[English](README.md)

[`assertions`](../README.md)용 Spring Boot 자동 설정입니다. 애플리케이션 속성으로 프로세스 기본값을 정하고,
`MessageSource`에서 에러 코드로 실패 메시지를 찾고, 켜면 Spring MVC에서 실패한 검사를 RFC 9457 `ProblemDetail`
응답으로 바꿉니다.

Spring Boot 4.2.0(Spring Framework 7.1) 기준으로 빌드했습니다. 이 아티팩트는 Spring Boot에 의존하지 않고,
애플리케이션의 Spring Boot를 그대로 씁니다.

```kotlin
implementation("io.github.ones1kk:assertions-spring-boot:2.0.0")
```

## 속성

| 속성 | 기본값 | 효과 |
|---|---|---|
| `assertions.values` | 없음 | `shown` 또는 `masked`. 실패 메시지에 값을 그대로 보일지(`Representation.standard()`), 타입만 보일지(`Representation.masked()`) 정합니다. 없으면 프로세스 기본값을 건드리지 않습니다. |
| `assertions.web.enabled` | `false` | Spring MVC에서 `AssertException`을 `ProblemDetail` 응답으로 바꿉니다. |
| `assertions.web.status` | `400` | 그 응답의 상태 코드, 400~599. |

애플리케이션에 `Representation`, `MessageFormatter`, `ExceptionFactory` 타입 빈이 있으면 컨텍스트가 시작될 때 그
빈이 프로세스 기본값이 됩니다. `Representation` 빈이 `assertions.values`보다 우선합니다.

```java
@Bean
ExceptionFactory assertionsExceptionFactory() {
    return ExceptionFactory.ofMessage(InvalidRequestException::new);
}
```

시작할 때 `Asserts.loadConfiguration()`도 호출하므로, 잘못된 `AssertionsConfiguration` provider가 있으면 첫 검사
실패 때가 아니라 애플리케이션 시작 시점에 멈춥니다.

## 코드로 메시지 찾기

라이브러리 메시지는 영어이고 로그용입니다. 사용자에게 보여 줄 메시지는 검사에 코드를 붙이고 메시지 소스에 둡니다.

```java
that(order.amount()).as("주문 금액").withCode("order.amount.positive").isPositive();
```

```properties
# messages_ko.properties
order.amount.positive={0}은(는) 0보다 커야 합니다. 입력값: {1}
korea.resident-registration-number.birth-date=주민등록번호의 생년월일이 올바르지 않습니다.
```

`{0}`은 체인의 설명, `{1}`은 실패 메시지에 보이는 값입니다(검사가 가리는 값은 가려진 채로 들어갑니다).
[`assertions-korea`](../assertions-korea/README.ko.md)의 검사에는 처음부터 코드가 있습니다.

조회는 `FailureMessages`가 합니다. `messages.message(failure)`는 요청의 로케일을, `message(failure, locale)`은 넘긴
로케일을 씁니다. 코드가 없거나 메시지 소스에 그 코드가 없으면 영어 메시지를 그대로 씁니다.

## ProblemDetail 응답

기본으로 꺼져 있습니다. 검사 실패가 클라이언트 잘못인지 애플리케이션 내부 불변식이 깨진 것인지는 애플리케이션만
알기 때문입니다. `assertions.web.enabled=true`로 켜면 핸들러가 `AssertException`을 던진 요청에 이렇게 응답합니다.

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "주문 금액은(는) 0보다 커야 합니다. 입력값: -1",
  "code": "order.amount.positive",
  "description": "주문 금액"
}
```

`ViolationsException`(`Asserts.checkAll`)은 실패를 모두 담습니다.

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "2 checks failed",
  "violations": [
    { "code": "signup.name", "description": "name", "message": "이름을 입력하세요." },
    { "description": "age", "message": "[age]\nexpected to be between: 0 and 150 (inclusive)\nbut was               : 200" }
  ]
}
```

`ViolationsException`의 `detail`은 메시지 코드 `assertions.violations`로 찾고, `{0}`은 실패 개수입니다.

핸들러 `AssertExceptionHandler`는 `@Order(0)`이라서 순서를 지정하지 않은 advice보다 먼저 실행되고,
`AssertException`만 처리합니다. 애플리케이션 예외가 실패 정보를 담고 있다면(`FailureCarrier`, 예를 들어
`withExceptionFactory(OrderException::new)`로 만든 예외) 같은 변환기를 직접 핸들러에서 쓰면 됩니다.

```java
@ExceptionHandler(OrderException.class)
ResponseEntity<ProblemDetail> handle(OrderException e, Locale locale) {
    ProblemDetail problem = problemDetails.of(e, locale);   // FailureProblemDetails 빈
    return ResponseEntity.status(problem.getStatus()).body(problem);
}
```

`FailureProblemDetails`는 웹 지원을 켰을 때만 빈으로 등록됩니다. 끈 상태라면
`new FailureProblemDetails(failureMessages, HttpStatusCode.valueOf(400))`로 만들어 쓰세요. 기본값을 적용하는 빈을
빼고, 이 모듈의 빈은 애플리케이션이 같은 타입 빈을 정의하면 등록되지 않습니다. Spring MVC만 지원하고 WebFlux는
지원하지 않습니다.

## 제약

- 기본값은 static입니다. 한 JVM에 애플리케이션 컨텍스트가 여러 개 있으면(일부 테스트 구성) 기본값을 공유하고,
  마지막에 시작한 컨텍스트의 값이 남습니다. 컨텍스트를 닫으면 `Asserts.resetDefaults()`를 호출합니다.
- 컨텍스트가 시작되기 전에 실행되는 검사는 속성이 아니라 `ServiceLoader`로 찾은 설정을 씁니다.

## 라이선스

Apache License 2.0.
