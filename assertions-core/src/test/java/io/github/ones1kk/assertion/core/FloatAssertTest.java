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
package io.github.ones1kk.assertion.core;

import static io.github.ones1kk.assertion.core.Asserts.that;
import static io.github.ones1kk.assertion.core.Asserts.within;
import static io.github.ones1kk.assertion.core.TestSupport.assertFails;
import static io.github.ones1kk.assertion.core.TestSupport.assertUsageError;

import org.junit.jupiter.api.Test;

class FloatAssertTest {

    @Test
    void nanActualFails() {
        assertFails("""
                expected to be positive
                but was: NaNf""", h -> that(Float.NaN).bind(h).isPositive());
        assertFails("""
                expected to be zero or positive
                but was: NaNf""", h -> that(Float.NaN).bind(h).isNotNegative());
        assertFails("""
                expected to be less than: 1.0f
                but was                 : NaNf""", h -> that(Float.NaN).bind(h).isLessThan(1.0));
        assertFails("""
                expected to be greater than: 1.0f
                but was                    : NaNf""", h -> that(Float.NaN).bind(h).isGreaterThan((Float) 1.0f));
        assertFails("""
                expected not to be close to: 1.0f
                tolerance                  : 1
                but was                    : NaNf""", h -> that(Float.NaN).bind(h).isNotCloseTo(1.0, within(1)));
        assertUsageError("other must not be NaN", () -> that(1.0f).isLessThan(Float.NaN));
        that(Float.NaN).isNaN().isEqualTo(Double.NaN);
    }

    @Test
    void doubleArguments() {
        that(1.5f).isEqualTo(1.5).isLessThan(2).isCloseTo(1.4, within(0.2));
        assertFails("""
                expected: 0.1
                but was : 0.1f""", h -> that(0.1f).bind(h).isEqualTo(0.1));
        assertFails("""
                expected to be less than: 1.0f
                but was                 : 1.5f""", h -> that(1.5f).bind(h).isLessThan(1.0));
        assertFails("""
                expected to be less than: 1.1
                but was                 : 1.5f""", h -> that(1.5f).bind(h).isLessThan(1.1));
    }

    @Test
    void infinitiesAndZero() {
        that(Float.POSITIVE_INFINITY).isInfinite().isGreaterThan(Float.MAX_VALUE);
        that(-0.0f).isZero();
        assertFails("""
                expected to be negative
                but was: -0.0f""", h -> that(-0.0f).bind(h).isNegative());
        assertFails("""
                expected: 0.0f
                but was : -0.0f""", h -> that(-0.0f).bind(h).isEqualTo(0.0));
    }
}
