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
package io.github.ones1kk.assertion.number;

import static io.github.ones1kk.assertion.Asserts.byLessThan;
import static io.github.ones1kk.assertion.Asserts.within;
import static io.github.ones1kk.assertion.Asserts.withinPercentage;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.ones1kk.assertion.Asserts;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ToleranceTest {

    @Test
    void withinValidation() {
        assertUsageError("tolerance must be a finite number >= 0 but was: -1", () -> Asserts.within(-1L));
        assertUsageError("tolerance must be a finite number >= 0 but was: -1.0", () -> Asserts.within(-1.0));
        assertUsageError("tolerance must be a finite number >= 0 but was: NaN", () -> Asserts.within(Double.NaN));
        assertUsageError("tolerance must be a finite number >= 0 but was: Infinity", () -> Asserts.within(Double.POSITIVE_INFINITY));
        assertUsageError("tolerance must be a finite number >= 0 but was: -1", () -> Asserts.within(BigDecimal.ONE.negate()));
        assertUsageError("tolerance must not be null", () -> Asserts.within((BigDecimal) null));
        assertEquals("0", Asserts.within(0).toString());
    }

    @Test
    void byLessThanValidation() {
        assertUsageError("tolerance must be a finite number > 0 but was: 0", () -> Asserts.byLessThan(0L));
        assertUsageError("tolerance must be a finite number > 0 but was: -1", () -> Asserts.byLessThan(-1L));
        assertUsageError("tolerance must be a finite number > 0 but was: 0.0", () -> Asserts.byLessThan(0.0));
        assertUsageError("tolerance must be a finite number > 0 but was: NaN", () -> Asserts.byLessThan(Double.NaN));
        assertUsageError("tolerance must be a finite number > 0 but was: -Infinity", () -> Asserts.byLessThan(Double.NEGATIVE_INFINITY));
        assertUsageError("tolerance must be a finite number > 0 but was: 0", () -> Asserts.byLessThan(BigDecimal.ZERO));
        assertUsageError("tolerance must not be null", () -> Asserts.byLessThan((BigDecimal) null));
    }

    @Test
    void withinPercentageValidation() {
        assertUsageError("percentage must be a finite number >= 0 but was: -1.0", () -> Asserts.withinPercentage(-1));
        assertUsageError("percentage must be a finite number >= 0 but was: NaN", () -> Asserts.withinPercentage(Double.NaN));
        assertUsageError("percentage must be a finite number >= 0 but was: Infinity",
                () -> Asserts.withinPercentage(Double.POSITIVE_INFINITY));
    }

    @Test
    void textAndAcceptance() {
        assertEquals("10", within(10).toString());
        assertEquals("0.5", within(0.5).toString());
        assertEquals("0.01", within(new BigDecimal("0.0100")).toString());
        assertEquals("less than 10", byLessThan(10).toString());
        assertEquals("less than 0.5", byLessThan(0.5).toString());
        assertEquals("less than 2", byLessThan(new BigDecimal("2")).toString());
        assertEquals("5%", withinPercentage(5).toString());
        assertEquals("2.5%", withinPercentage(2.5).toString());
        assertEquals(true, within(1).accepts(BigDecimal.ONE, BigDecimal.ZERO));
        assertEquals(false, byLessThan(1).accepts(BigDecimal.ONE, BigDecimal.ZERO));
        assertEquals(true, withinPercentage(5).accepts(new BigDecimal("105"), new BigDecimal("100")));
        assertEquals(false, withinPercentage(5).accepts(new BigDecimal("106"), new BigDecimal("100")));
    }
}
