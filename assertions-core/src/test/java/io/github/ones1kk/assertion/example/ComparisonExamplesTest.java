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
package io.github.ones1kk.assertion.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.Violations;
import java.util.List;
import org.junit.jupiter.api.Test;

// The snippets of this library in docs/COMPARISON.md and docs/COMPARISON.ko.md, with the results the pages show.
class ComparisonExamplesTest {

    record PlaceOrderRequest(String productCode, int quantity) {
    }

    static void checkQuantity(int quantity) {
        Asserts.that(quantity).as("quantity").withCode("order.quantity.positive").isPositive();
    }

    static Violations validate(PlaceOrderRequest request) {
        return Asserts.collect(v -> {
            v.that(request.productCode()).as("productCode").withCode("order.product-code.required").isNotBlank();
            v.that(request.quantity()).as("quantity").withCode("order.quantity.positive").isPositive();
        });
    }

    @Test
    void oneCheck() {
        AssertException e = assertThrows(AssertException.class, () -> checkQuantity(0));
        assertEquals("[quantity]\nexpected to be positive\nbut was: 0", e.getMessage());
        assertEquals("order.quantity.positive", e.failure().code());
        assertEquals("quantity", e.failure().description());
    }

    @Test
    void everyViolation() {
        List<Failure> failures = validate(new PlaceOrderRequest(" ", 0)).list();
        assertEquals(List.of("order.product-code.required", "order.quantity.positive"),
                failures.stream().map(Failure::code).toList());
        assertEquals(List.of("productCode", "quantity"), failures.stream().map(Failure::description).toList());
    }
}
