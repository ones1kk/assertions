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

/**
 * An order, as stored and as returned by the API. Immutable: {@link OrderService} checks the rules and stores the
 * changed copy. The customer's email address and card number are not kept.
 */
public record Order(long id, String productCode, int quantity, OrderStatus status) {

    Order withQuantity(int quantity) {
        return new Order(id, productCode, quantity, status);
    }

    Order cancelled() {
        return new Order(id, productCode, quantity, OrderStatus.CANCELLED);
    }
}
