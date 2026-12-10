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

import java.util.Map;
import org.springframework.stereotype.Component;

/** The stock per product. Fixed for the example: placing an order does not reserve stock. */
@Component
public class Catalog {

    private final Map<String, Integer> stock = Map.of("BOOK-1", 10, "PEN-1", 3);

    /** Returns the stock of {@code productCode}; a product the catalog does not know has none. */
    public int stockOf(String productCode) {
        return stock.getOrDefault(productCode, 0);
    }
}
