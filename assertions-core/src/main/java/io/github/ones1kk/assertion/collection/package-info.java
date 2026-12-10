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
/**
 * Asserts for groups of elements: {@code Iterable}, {@code Collection}, {@code List}, object and primitive arrays,
 * and {@code Map}.
 *
 * <p>A random-access {@code List} and an array are read in place and the size of a {@code Collection} comes from
 * {@code size()}; only an iterable that is not a collection is read once into a copy, so a one-shot iterable can be
 * checked several times in one chain. Elements are compared with {@code Objects.deepEquals}. Navigation methods ({@code first()},
 * {@code element(int)}, {@code extracting(...)}, {@code filteredOn(...)}) move the chain to an element or to derived
 * values and keep its description, representation and exception.
 *
 * <pre>{@code
 * that(order.lines()).isNotEmpty().allSatisfy(line -> that(line.quantity()).isPositive());
 * that(headers).containsKey("Content-Type");
 * }</pre>
 *
 * <p>Extend {@link io.github.ones1kk.assertion.collection.AbstractElementsAssert} for a container that is not an
 * {@code Iterable}, and {@link io.github.ones1kk.assertion.collection.AbstractMapAssert} for a domain map.
 */
@org.jspecify.annotations.NullMarked
package io.github.ones1kk.assertion.collection;
