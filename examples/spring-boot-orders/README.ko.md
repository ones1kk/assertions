# 예제: Spring Boot 주문 서비스

[English](README.md)

입력값과 비즈니스 규칙을 `assertions`와 [`assertions-spring-boot`](../../assertions-spring-boot/README.ko.md)로
검사하는 작은 Spring Boot 4.2 MVC 애플리케이션입니다. 라이브러리 모듈과 함께 빌드하고 테스트하며, 배포하지 않습니다.

보여 주는 것과 위치:

| 기능 | 위치 |
|---|---|
| 요청의 위반 사항을 한 번에 모두 모아(`Asserts.checkAll`) `violations` 배열이 있는 `ProblemDetail`로 응답 | `OrderService.place`, `application.properties`의 `assertions.web.enabled=true` |
| 에러 코드를 붙인 guard clause: `Asserts.that(request.quantity()).withCode("order.quantity.positive").isPositive()` | `OrderService.changeQuantity` |
| 애플리케이션 예외 계층: `OrderRuleException extends BusinessException implements FailureCarrier`를 `withExceptionFactory(OrderRuleException::new)`로 던지고 `FailureProblemDetails`로 응답 | `OrderService.requirePlaced`, `requireStock`; `ApiExceptionHandler` |
| 카드 번호와 이메일 주소가 메시지, 응답, 로그 어디에도 나오지 않음 | `OrderService`(두 체인에 `Representation.masked()`) |
| 에러 코드와 로케일로 찾는 클라이언트용 메시지 | `messages.properties`, `messages_ko.properties` |

이 문서의 JSON은 `OrderApiTest`가 기대하는 JSON입니다. 보기 좋게 줄을 나눴고, 필드 순서는 애플리케이션이 쓰는
순서 그대로입니다.

## 실행

```shell
./gradlew :examples:spring-boot-orders:run
```

8080 포트에서 뜨고 주문은 메모리에 둡니다. 카탈로그에는 `BOOK-1`(재고 10)과 `PEN-1`(재고 3)이 있습니다.

## 1. 잘못된 입력: 위반 사항을 한 번에 모두

`OrderService.place`는 다른 일을 하기 전에 요청 전체를 검사합니다.

```java
Asserts.checkAll(v -> {
    v.that(request.customerEmail()).as("customerEmail").withCode("order.email.format")
            .withRepresentation(MASKED).matches(EMAIL);
    v.that(request.cardNumber()).as("cardNumber").withCode("order.card-number.format")
            .withRepresentation(MASKED).matches(CARD_NUMBER);
    v.that(request.productCode()).as("productCode").withCode("order.product-code.required").isNotBlank();
    v.that(request.quantity()).as("quantity").withCode("order.quantity.positive").isPositive();
});
```

모든 검사가 실행되고, 실패는 `ViolationsException` 하나로 모여 던져집니다. `application.properties`에
`assertions.web.enabled=true`가 있으므로 `assertions-spring-boot`가 응답합니다.

```shell
curl -s -X POST localhost:8080/orders -H 'Content-Type: application/json' -H 'Accept-Language: ko' \
  -d '{"customerEmail": "kim@example", "cardNumber": "4111-1111-1111-1111", "productCode": "", "quantity": 0}'
```

```json
{
  "detail": "4개 항목이 올바르지 않습니다.",
  "status": 400,
  "title": "Bad Request",
  "violations": [
    {"code": "order.email.format", "description": "customerEmail", "message": "이메일 주소를 확인해 주세요."},
    {"code": "order.card-number.format", "description": "cardNumber", "message": "카드 번호는 16자리 숫자여야 합니다."},
    {"code": "order.product-code.required", "description": "productCode", "message": "상품을 선택해 주세요."},
    {"code": "order.quantity.positive", "description": "quantity", "message": "수량은 1 이상이어야 합니다. 입력값: 0"}
  ]
}
```

- `code`는 검사의 `withCode(...)`, `description`은 `as(...)`입니다. 클라이언트는 메시지를 해당 입력 필드 옆에
  보여 줄 수 있습니다.
- `message`는 `messages_ko.properties`에서 `code`로 찾습니다. 메시지의 `{1}`은 실패 메시지에 보이는 값입니다:
  `order.quantity.positive=수량은 1 이상이어야 합니다. 입력값: {1}`
- `detail`은 메시지 코드 `assertions.violations`이고 `{0}`은 실패 개수입니다.

`Accept-Language: en`이면 같은 요청에 `messages.properties`로 응답합니다.

```json
{
  "detail": "4 fields are invalid.",
  "status": 400,
  "title": "Bad Request",
  "violations": [
    {"code": "order.email.format", "description": "customerEmail", "message": "Enter a valid email address."},
    {"code": "order.card-number.format", "description": "cardNumber", "message": "The card number must be 16 digits."},
    {"code": "order.product-code.required", "description": "productCode", "message": "Choose a product."},
    {"code": "order.quantity.positive", "description": "quantity", "message": "The quantity must be at least 1, but was 0."}
  ]
}
```

### 카드 번호와 이메일 주소는 로그에 남지 않습니다

두 체인은 모든 값을 타입으로만 보여 주는 `Representation.masked()`를 씁니다. 로그에 찍히는 `ViolationsException`의
메시지는 다음과 같습니다.

```
4 checks failed
1) [customerEmail]
   expected to match: <String>
   but was          : <String>
2) [cardNumber]
   expected to match: <String>
   but was          : <String>
3) [productCode]
   expected not to be blank
   but was: ""
4) [quantity]
   expected to be positive
   but was: 0
```

`Failure`와 예외에는 이렇게 만들어진 텍스트만 들어가므로 값은 어디에도 남지 않습니다. 모든 검사의 값을 가리려면
`assertions.values=masked`를 설정합니다. `PlaceOrderRequest`가 `toString()`을 재정의한 것도 같은 이유입니다.

## 2. 올바른 주문

```shell
curl -s -i -X POST localhost:8080/orders -H 'Content-Type: application/json' \
  -d '{"customerEmail": "kim@example.com", "cardNumber": "4111111111111111", "productCode": "BOOK-1", "quantity": 2}'
```

`201 Created`, `Location: /orders/1`:

```json
{"id": 1, "productCode": "BOOK-1", "quantity": 2, "status": "PLACED"}
```

## 3. guard clause

`OrderService.changeQuantity`는 검사 하나로 시작합니다. `withExceptionFactory`가 없으므로 실패하면 라이브러리의
`AssertException`이 던져집니다.

```java
Asserts.that(request.quantity()).as("quantity").withCode("order.quantity.positive").isPositive();
```

```shell
curl -s -X PATCH localhost:8080/orders/1 -H 'Content-Type: application/json' -H 'Accept-Language: en' \
  -d '{"quantity": 0}'
```

```json
{
  "detail": "The quantity must be at least 1, but was 0.",
  "status": 400,
  "title": "Bad Request",
  "code": "order.quantity.positive",
  "description": "quantity"
}
```

## 4. 비즈니스 규칙 위반: 애플리케이션 예외

요청 자체는 올바르지만 시스템 상태와 맞지 않을 수 있습니다. 이런 검사는 애플리케이션의 기본 예외
`BusinessException`을 상속한 애플리케이션 예외를 던집니다.

```java
Asserts.that(quantity).as("quantity").withCode("order.quantity.in-stock")
        .withExceptionFactory(OrderRuleException::new)
        .isLessThanOrEqualTo(catalog.stockOf(productCode));
```

```java
public final class OrderRuleException extends BusinessException implements FailureCarrier {
    public OrderRuleException(Failure failure, Throwable cause) { ... }   // ExceptionFactory로 쓰는 생성자
    public Failure failure() { ... }                                      // 검사의 실패 정보
    public HttpStatus status() { return HttpStatus.CONFLICT; }
}
```

`FailureCarrier` 덕분에 애플리케이션의 핸들러가 실패 정보를 읽을 수 있습니다. `ApiExceptionHandler`는 라이브러리의
`FailureProblemDetails`를 쓰므로, 응답 형태와 메시지 찾는 방식은 위와 같고 상태 코드만 예외가 정합니다.

```java
@ExceptionHandler(BusinessException.class)
public ResponseEntity<ProblemDetail> handle(BusinessException exception, Locale locale) {
    ProblemDetail problem = exception instanceof FailureCarrier carrier
            ? problemDetails.of(carrier, locale)
            : ProblemDetail.forStatusAndDetail(exception.status(), exception.getMessage());
    problem.setStatus(exception.status());
    return ResponseEntity.status(exception.status()).body(problem);
}
```

재고보다 많이 주문하면:

```shell
curl -s -X PATCH localhost:8080/orders/1 -H 'Content-Type: application/json' -H 'Accept-Language: en' \
  -d '{"quantity": 50}'
```

```json
{
  "detail": "Not enough stock for a quantity of 50.",
  "status": 409,
  "title": "Conflict",
  "code": "order.quantity.in-stock",
  "description": "quantity"
}
```

주문을 두 번 취소하면(첫 호출은 `"status": "CANCELLED"`와 함께 `200`으로 응답합니다):

```shell
curl -s -X POST localhost:8080/orders/1/cancel
curl -s -X POST localhost:8080/orders/1/cancel -H 'Accept-Language: ko'
```

```json
{
  "detail": "접수된 주문만 바꾸거나 취소할 수 있습니다. 현재 상태: CANCELLED",
  "status": 409,
  "title": "Conflict",
  "code": "order.status.placed",
  "description": "status"
}
```

같은 계층이지만 검사가 던지지 않는 `OrderNotFoundException`은 실패 정보가 없으므로 자기 메시지를 그대로 씁니다.

```shell
curl -s localhost:8080/orders/999
```

```json
{"detail": "Order 999 was not found.", "status": 404, "title": "Not Found"}
```

## 파일

```
src/main/java/io/github/ones1kk/examples/orders/
  OrderService.java          검사
  OrderController.java       HTTP API. 자체 검사 없음
  ApiExceptionHandler.java   BusinessException -> ProblemDetail
  BusinessException.java, OrderRuleException.java, OrderNotFoundException.java
  Order.java, OrderStatus.java, PlaceOrderRequest.java, ChangeQuantityRequest.java
  Catalog.java, OrderRepository.java, OrdersApplication.java
src/main/resources/
  application.properties     assertions.web.enabled=true
  messages.properties, messages_ko.properties
src/test/java/io/github/ones1kk/examples/orders/
  OrderApiTest.java          이 문서의 모든 응답을 확인하는 MockMvc 테스트
```
