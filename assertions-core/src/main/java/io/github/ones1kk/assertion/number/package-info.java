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
 * Asserts for numbers: the eight primitive wrappers, {@code BigInteger} and {@code BigDecimal}, and
 * {@link io.github.ones1kk.assertion.number.Tolerance} for closeness.
 *
 * <p>Ordering, sign and closeness are exact: values are compared as {@code long}s or {@code BigDecimal}s, never through
 * a rounding conversion. NaN fails every ordering, sign and closeness check, and {@code -0.0} is zero.
 *
 * <pre>{@code
 * that(price).isNotNegative().isCloseTo(expected, within(new BigDecimal("0.01")));
 * }</pre>
 */
@org.jspecify.annotations.NullMarked
package io.github.ones1kk.assertion.number;
