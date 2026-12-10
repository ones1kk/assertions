/*
 * Copyright (c) 2026. Wonsik Kim
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.github.ones1kk.examples.orders;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.message.Representation;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/**
 * The order rules, written as checks. Three kinds of failure, three responses:
 *
 * <ul>
 *   <li>{@link #place}: the request is validated as a whole with {@code Asserts.checkAll}; every violation is
 *   reported at once ({@code ViolationsException}, 400 with a {@code violations} array).</li>
 *   <li>guard clauses on a single value throw the library's {@code AssertException} (400 with the error code).</li>
 *   <li>business rules throw the application's {@link OrderRuleException} through {@code withExceptionFactory}
 *   (409, mapped by {@link ApiExceptionHandler}).</li>
 * </ul>
 *
 * The messages for clients are looked up by error code in {@code messages.properties} and
 * {@code messages_ko.properties}.
 */
@Service
public class OrderService {

    // A shape check only: real card validation (check digit, issuer ranges) is out of scope for the example.
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{16}");

    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    // Prints every value as its type (<String>), so the card number and the email address never reach a message,
    // a response or a log line. assertions.values=masked would do this for every check of the application.
    private static final Representation MASKED = Representation.masked();

    private final Catalog catalog;

    private final OrderRepository repository;

    public OrderService(Catalog catalog, OrderRepository repository) {
        this.catalog = catalog;
        this.repository = repository;
    }

    public Order place(PlaceOrderRequest request) {
        // Every check runs, and the failures are thrown together as one ViolationsException.
        Asserts.checkAll(v -> {
            v.that(request.customerEmail()).as("customerEmail").withCode("order.email.format")
                    .withRepresentation(MASKED).matches(EMAIL);
            v.that(request.cardNumber()).as("cardNumber").withCode("order.card-number.format")
                    .withRepresentation(MASKED).matches(CARD_NUMBER);
            v.that(request.productCode()).as("productCode").withCode("order.product-code.required").isNotBlank();
            v.that(request.quantity()).as("quantity").withCode("order.quantity.positive").isPositive();
        });
        requireStock(request.productCode(), request.quantity());
        return repository.create(request.productCode(), request.quantity());
    }

    public Order find(long id) {
        return repository.find(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    public Order changeQuantity(long id, ChangeQuantityRequest request) {
        // A guard clause: the first failed check throws AssertException, which assertions-spring-boot answers.
        Asserts.that(request.quantity()).as("quantity").withCode("order.quantity.positive").isPositive();
        Order order = find(id);
        requirePlaced(order);
        requireStock(order.productCode(), request.quantity());
        return repository.save(order.withQuantity(request.quantity()));
    }

    public Order cancel(long id) {
        Order order = find(id);
        requirePlaced(order);
        return repository.save(order.cancelled());
    }

    // Business rules: the request is valid, but the state of the system does not allow it.

    private void requirePlaced(Order order) {
        Asserts.that(order.status()).as("status").withCode("order.status.placed")
                .withExceptionFactory(OrderRuleException::new)
                .isEqualTo(OrderStatus.PLACED);
    }

    private void requireStock(String productCode, int quantity) {
        Asserts.that(quantity).as("quantity").withCode("order.quantity.in-stock")
                .withExceptionFactory(OrderRuleException::new)
                .isLessThanOrEqualTo(catalog.stockOf(productCode));
    }
}
