# Example: an order service with Spring Boot

[한국어](README.ko.md)

A small Spring Boot 4.2 MVC application that checks its input and its business rules with `assertions` and
[`assertions-spring-boot`](../../assertions-spring-boot/README.md). It is built and tested with the library's modules
and is not published.

What it shows, and where:

| Feature | Where |
|---|---|
| Every violation of a request in one pass (`Asserts.checkAll`), answered as a `ProblemDetail` with a `violations` array | `OrderService.place`, `assertions.web.enabled=true` in `application.properties` |
| Guard clauses with error codes: `Asserts.that(request.quantity()).withCode("order.quantity.positive").isPositive()` | `OrderService.changeQuantity` |
| The application's own exception hierarchy: `OrderRuleException extends BusinessException implements FailureCarrier`, thrown through `withExceptionFactory(OrderRuleException::new)` and mapped with `FailureProblemDetails` | `OrderService.requirePlaced`, `requireStock`; `ApiExceptionHandler` |
| A card number and an email address that never appear in a message, a response or a log line | `OrderService` (`Representation.masked()` on those two chains) |
| Messages for clients by error code and locale | `messages.properties`, `messages_ko.properties` |

The JSON on this page is the JSON that `OrderApiTest` expects (formatted here; the field order is the order the
application writes).

## Run

```shell
./gradlew :examples:spring-boot-orders:run
```

The application listens on port 8080 and keeps orders in memory. The catalog has `BOOK-1` (stock 10) and `PEN-1`
(stock 3).

## 1. Invalid input: every violation at once

`OrderService.place` validates the whole request before it does anything:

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

Every check runs. The failures are thrown together as one `ViolationsException`, and `assertions-spring-boot`
answers it, because `application.properties` has `assertions.web.enabled=true`:

```shell
curl -s -X POST localhost:8080/orders -H 'Content-Type: application/json' -H 'Accept-Language: en' \
  -d '{"customerEmail": "kim@example", "cardNumber": "4111-1111-1111-1111", "productCode": "", "quantity": 0}'
```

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

- `code` is the `withCode(...)` of the check, `description` its `as(...)`: a client can put each message next to
  its field.
- `message` is looked up by `code` in `messages.properties`. `{1}` in a message is the value as the failure shows
  it: `order.quantity.positive=The quantity must be at least 1, but was {1}.`
- `detail` is the message code `assertions.violations`, with `{0}` the number of failures.

With `Accept-Language: ko` the same request is answered from `messages_ko.properties`:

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

### The card number and the email address stay out of logs

The two chains use `Representation.masked()`, which prints every value as its type. The message of the
`ViolationsException`, which is what a log line shows, is:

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

The `Failure` and the exception hold only this rendered text, so the values are nowhere in them. To mask every value
of every check instead, set `assertions.values=masked`. `PlaceOrderRequest` overrides `toString()` for the same
reason.

## 2. A valid order

```shell
curl -s -i -X POST localhost:8080/orders -H 'Content-Type: application/json' \
  -d '{"customerEmail": "kim@example.com", "cardNumber": "4111111111111111", "productCode": "BOOK-1", "quantity": 2}'
```

`201 Created` with `Location: /orders/1`:

```json
{"id": 1, "productCode": "BOOK-1", "quantity": 2, "status": "PLACED"}
```

## 3. A guard clause

`OrderService.changeQuantity` starts with one check. No `withExceptionFactory`, so a failure throws the library's
`AssertException`:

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

## 4. A broken business rule: the application's own exception

A request can be valid and still conflict with the state of the system. Those checks throw the application's
exception, which already extends its base exception `BusinessException`:

```java
Asserts.that(quantity).as("quantity").withCode("order.quantity.in-stock")
        .withExceptionFactory(OrderRuleException::new)
        .isLessThanOrEqualTo(catalog.stockOf(productCode));
```

```java
public final class OrderRuleException extends BusinessException implements FailureCarrier {
    public OrderRuleException(Failure failure, Throwable cause) { ... }   // an ExceptionFactory
    public Failure failure() { ... }                                      // the failure of the check
    public HttpStatus status() { return HttpStatus.CONFLICT; }
}
```

`FailureCarrier` lets the application's handler read the failure. `ApiExceptionHandler` uses the library's
`FailureProblemDetails`, so the response has the same shape and the same message lookup as above, with the status
of the exception:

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

More than the stock:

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

Cancelling an order twice (the first call answers `200` with `"status": "CANCELLED"`):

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

An exception of the hierarchy that no check throws, `OrderNotFoundException`, carries no failure and keeps its own
message:

```shell
curl -s localhost:8080/orders/999
```

```json
{"detail": "Order 999 was not found.", "status": 404, "title": "Not Found"}
```

## Files

```
src/main/java/io/github/ones1kk/examples/orders/
  OrderService.java          the checks
  OrderController.java       the HTTP API, without checks of its own
  ApiExceptionHandler.java   BusinessException -> ProblemDetail
  BusinessException.java, OrderRuleException.java, OrderNotFoundException.java
  Order.java, OrderStatus.java, PlaceOrderRequest.java, ChangeQuantityRequest.java
  Catalog.java, OrderRepository.java, OrdersApplication.java
src/main/resources/
  application.properties     assertions.web.enabled=true
  messages.properties, messages_ko.properties
src/test/java/io/github/ones1kk/examples/orders/
  OrderApiTest.java          MockMvc tests of every response on this page
```
