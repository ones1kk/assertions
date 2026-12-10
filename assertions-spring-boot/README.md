# assertions-spring-boot

[한국어](README.ko.md)

Spring Boot auto-configuration for [`assertions`](../README.md): the process defaults from application properties,
failure messages looked up by error code in your `MessageSource`, and, if you turn it on, RFC 9457 `ProblemDetail`
responses for failed checks in Spring MVC.

Built against Spring Boot 4.2.0 (Spring Framework 7.1). Spring Boot is not a dependency of this artifact: your
application brings it.

```kotlin
implementation("io.github.ones1kk:assertions-spring-boot:2.0.0")
```

## Properties

| Property | Default | Effect |
|---|---|---|
| `assertions.values` | unset | `shown` or `masked`: how failure messages show values (`Representation.standard()` or `Representation.masked()`). Unset keeps the process default. |
| `assertions.web.enabled` | `false` | Map `AssertException` to a `ProblemDetail` response in Spring MVC. |
| `assertions.web.status` | `400` | The status of those responses, 400 to 599. |

If the application defines a bean of type `Representation`, `MessageFormatter` or `ExceptionFactory`, it becomes the
process default when the context starts. A `Representation` bean wins over `assertions.values`.

```java
@Bean
ExceptionFactory assertionsExceptionFactory() {
    return ExceptionFactory.ofMessage(InvalidRequestException::new);
}
```

At startup the module also calls `Asserts.loadConfiguration()`, so a broken `AssertionsConfiguration` provider stops
the application instead of being reported at the first failed check.

## Messages by code

The library's messages are English and meant for logs. For end users, give a check a code and put the text in your
message source:

```java
that(order.amount()).as("주문 금액").withCode("order.amount.positive").isPositive();
```

```properties
# messages_ko.properties
order.amount.positive={0}은(는) 0보다 커야 합니다. 입력값: {1}
korea.resident-registration-number.birth-date=주민등록번호의 생년월일이 올바르지 않습니다.
```

`{0}` is the description of the chain, `{1}` the value as the failure shows it (masked where the check masks it).
The checks of [`assertions-korea`](../assertions-korea/README.md) have codes of their own.

`FailureMessages` does the lookup: `messages.message(failure)` uses the request's locale, `message(failure, locale)`
a given one. A failure without a code, or with a code the message source lacks, keeps the English message.

## ProblemDetail responses

Off by default, because a failed check may be the client's fault or a broken invariant of your application, and only
you can tell. With `assertions.web.enabled=true`, a request whose handler throws `AssertException` is answered:

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "주문 금액은(는) 0보다 커야 합니다. 입력값: -1",
  "code": "order.amount.positive",
  "description": "주문 금액"
}
```

A `ViolationsException` (from `Asserts.checkAll`) lists every failure:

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

The `detail` of a `ViolationsException` is the message code `assertions.violations` with `{0}` the count.

The handler, `AssertExceptionHandler`, is ordered at `0`, before advice without an order. It handles
`AssertException` only. If your own exception carries a failure (`FailureCarrier`, for example through
`withExceptionFactory(OrderException::new)`), map it in your own handler with the same mapper:

```java
@ExceptionHandler(OrderException.class)
ResponseEntity<ProblemDetail> handle(OrderException e, Locale locale) {
    ProblemDetail problem = problemDetails.of(e, locale);   // FailureProblemDetails bean
    return ResponseEntity.status(problem.getStatus()).body(problem);
}
```

`FailureProblemDetails` is a bean only when web support is on; otherwise create one with
`new FailureProblemDetails(failureMessages, HttpStatusCode.valueOf(400))`. Every bean of this module except the one
that applies the defaults backs off when you define your own. Spring MVC only; WebFlux is not supported.

## Limits

- The defaults are static. Several application contexts in one JVM (some test setups) share them, and the last one
  started wins. Closing a context calls `Asserts.resetDefaults()`.
- Checks that run before the context starts use the configuration discovered through `ServiceLoader`, not the
  properties.

## License

Apache License 2.0.
