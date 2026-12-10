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
 * The body of {@code POST /orders}. Every field may be missing or wrong; {@link OrderService#place} reports all of
 * them at once.
 */
public record PlaceOrderRequest(String customerEmail, String cardNumber, String productCode, Integer quantity) {

    // The default toString would print the card number and the email address into any log line that shows the request.
    @Override
    public String toString() {
        return "PlaceOrderRequest[productCode=" + productCode + ", quantity=" + quantity + "]";
    }
}
