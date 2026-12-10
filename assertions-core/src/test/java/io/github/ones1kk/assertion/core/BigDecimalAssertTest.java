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
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class BigDecimalAssertTest {

    private static final BigDecimal ONE_0 = new BigDecimal("1.0");

    private static final BigDecimal ONE_00 = new BigDecimal("1.00");

    @Test
    void scaleAwareEquality() {
        assertFails("""
                expected: 1.00
                but was : 1.0""", h -> that(ONE_0).bind(h).isEqualTo(ONE_00));
        that(ONE_0).isEqualByComparingTo(ONE_00).isEqualByComparingTo("1.000").isNotEqualByComparingTo("2")
                .isNotEqualByComparingTo(BigDecimal.TEN);
        assertFails("""
                expected to be equal by comparison to: 2
                but was                              : 1.0""", h -> that(ONE_0).bind(h).isEqualByComparingTo("2"));
        assertFails("""
                expected not to be equal by comparison to: 1.00
                but was                                  : 1.0""", h -> that(ONE_0).bind(h).isNotEqualByComparingTo("1.00"));
        assertFails("""
                expected to be equal by comparison to: 1
                but was                              : null""", h -> that((BigDecimal) null).bind(h).isEqualByComparingTo("1"));
    }

    @Test
    void signAndCloseness() {
        that(new BigDecimal("0.00")).isZero();
        that(new BigDecimal("1.3")).isCloseTo(ONE_0, within(0.3)).isCloseTo(new BigDecimal("1.29"), within(new BigDecimal("0.01")))
                .isNotCloseTo(new BigDecimal("1.28"), within(new BigDecimal("0.01")));
        that(ONE_00).isOne();
        assertFails("""
                expected to be close to: 1.0
                tolerance              : 0.2
                difference             : 0.3
                but was                : 1.3""", h -> that(new BigDecimal("1.3")).bind(h).isCloseTo(ONE_0, within(0.2)));
    }

    @Test
    void scale() {
        that(ONE_00).hasScale(2);
        assertFails("""
                expected scale: 2
                actual scale  : 1
                but was       : 1.0""", h -> that(ONE_0).bind(h).hasScale(2));
        assertFails("""
                expected scale: 2
                but was       : null""", h -> that((BigDecimal) null).bind(h).hasScale(2));
    }

    @Test
    void textArguments() {
        assertUsageError("expected must not be null", () -> that((BigDecimal) null).isEqualByComparingTo((String) null));
        assertUsageError("other must not be null", () -> that(ONE_0).isNotEqualByComparingTo((String) null));
        assertThrows(NumberFormatException.class, () -> that(ONE_0).isEqualByComparingTo("one"));
    }
}
