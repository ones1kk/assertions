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

import static io.github.ones1kk.assertion.core.Asserts.byLessThan;
import static io.github.ones1kk.assertion.core.Asserts.that;
import static io.github.ones1kk.assertion.core.Asserts.within;
import static io.github.ones1kk.assertion.core.Asserts.withinPercentage;
import static io.github.ones1kk.assertion.core.TestSupport.assertFails;
import static io.github.ones1kk.assertion.core.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.opentest4j.AssertionFailedError;

class IntegerAssertTest {

    @Test
    void boundaries() {
        that(Integer.MAX_VALUE).isPositive().isNotNegative().isOdd().isGreaterThan(Integer.MAX_VALUE - 1).isEqualTo(2147483647L);
        that(Integer.MIN_VALUE).isNegative().isNotPositive().isEven().isLessThan(0).isLessThanOrEqualTo(Integer.MIN_VALUE);
        that(0).isZero().isNotPositive().isNotNegative().isEven();
        that(-1).isNegative().isOdd().isNotZero();
        that(1).isOne();
        that(Integer.valueOf(7)).isGreaterThanOrEqualTo(7).isBetween(7, 7).isStrictlyBetween(6, 8).isNotEqualTo(8);
    }

    @Test
    void signAndParityFailures() {
        assertFails("""
                expected to be zero
                but was: 1""", h -> that(1).bind(h).isZero());
        assertFails("""
                expected not to be zero
                but was: 0""", h -> that(0).bind(h).isNotZero());
        assertFails("""
                expected to be one
                but was: 2""", h -> that(2).bind(h).isOne());
        assertFails("""
                expected to be positive
                but was: 0""", h -> that(0).bind(h).isPositive());
        assertFails("""
                expected to be negative
                but was: 0""", h -> that(0).bind(h).isNegative());
        assertFails("""
                expected to be zero or negative
                but was: 1""", h -> that(1).bind(h).isNotPositive());
        assertFails("""
                expected to be zero or positive
                but was: -1""", h -> that(-1).bind(h).isNotNegative());
        assertFails("""
                expected to be even
                but was: -3""", h -> that(-3).bind(h).isEven());
        assertFails("""
                expected to be odd
                but was: 4""", h -> that(4).bind(h).isOdd());
        assertFails("""
                expected to be positive
                but was: null""", h -> that((Integer) null).bind(h).isPositive());
    }

    @Test
    void numericEquality() {
        that(5).isEqualTo(5L).isEqualTo(5);
        AssertionFailedError e = assertFails("""
                expected: 5
                but was : 6""", h -> that(6).bind(h).isEqualTo(5));
        assertEquals("5", e.getExpected().getStringRepresentation());
        assertEquals("6", e.getActual().getStringRepresentation());
        assertFails("""
                expected: 5L
                but was : 5""", h -> that(5).bind(h).isEqualTo((Object) 5L));
        assertFails("""
                expected: 5L
                but was : null""", h -> that((Integer) null).bind(h).isEqualTo(5));
        assertFails("""
                expected: 3000000000L
                but was : 5""", h -> that(5).bind(h).isEqualTo(3_000_000_000L));
        that((Integer) null).isNotEqualTo(1);
        assertFails("""
                expected not to be equal to: 5
                but was                    : 5""", h -> that(5).bind(h).isNotEqualTo(5));
    }

    @Test
    void longOverloadFailures() {
        assertFails("""
                expected to be less than: 3
                but was                 : 5""", h -> that(5).bind(h).isLessThan(3));
        assertFails("""
                expected to be less than or equal to: 3
                but was                             : 5""", h -> that(5).bind(h).isLessThanOrEqualTo(3));
        assertFails("""
                expected to be greater than: 10
                but was                    : 5""", h -> that(5).bind(h).isGreaterThan(10));
        assertFails("""
                expected to be greater than or equal to: 10
                but was                                : 5""", h -> that(5).bind(h).isGreaterThanOrEqualTo(10));
        assertFails("""
                expected to be between: 6 and 9 (inclusive)
                but was               : 5""", h -> that(5).bind(h).isBetween(6, 9));
        assertFails("""
                expected to be strictly between: 5 and 9 (exclusive)
                but was                        : 5""", h -> that(5).bind(h).isStrictlyBetween(5, 9));
        assertUsageError("start must not be greater than end", () -> that((Integer) null).isBetween(10, 1));
        assertUsageError("start must be less than end", () -> that(5).isStrictlyBetween(5, 5));
    }

    @Test
    void boxedArguments() {
        Integer three = 3;
        that(5).isGreaterThan(three).isBetween(three, (Integer) 9).isCloseTo((Integer) 6, within(1));
        assertUsageError("other must not be null", () -> that(5).isLessThan((Integer) null));
        assertUsageError("other must not be null", () -> that((Integer) null).isLessThan((Integer) null));
        assertUsageError("expected must not be null", () -> that(5).isCloseTo((Integer) null, within(1)));
        assertUsageError("tolerance must not be null", () -> that(5).isCloseTo((Integer) 5, null));
        assertUsageError("tolerance must not be null", () -> that(5).isCloseTo(5, null));
        assertUsageError("tolerance must not be null", () -> that(5).isNotCloseTo(5, null));
        assertUsageError("expected must not be null", () -> that(5).isNotCloseTo((Integer) null, within(1)));
    }

    @ParameterizedTest
    @CsvSource({"-5, -6, 1", "0, 0, 0", "-1, 1, 2", "100, 105, 5"})
    void closeWithin(int actual, int expected, int tolerance) {
        that(actual).isCloseTo(expected, within(tolerance)).isCloseTo((Integer) expected, within(tolerance));
    }

    @Test
    void closeness() {
        assertFails("""
                expected to be close to: 6
                tolerance              : less than 1
                difference             : 1
                but was                : 5""", h -> that(5).bind(h).isCloseTo(6, byLessThan(1)));
        that(5).isCloseTo(6, within(1)).isNotCloseTo(7, within(1)).isNotCloseTo((Integer) 7, within(1));
        assertFails("""
                expected not to be close to: 6
                tolerance                  : 1
                difference                 : 1
                but was                    : 5""", h -> that(5).bind(h).isNotCloseTo(6, within(1)));
        assertFails("""
                expected not to be close to: 6
                tolerance                  : 1
                difference                 : 1
                but was                    : 5""", h -> that(5).bind(h).isNotCloseTo((Integer) 6, within(1)));
        assertFails("""
                expected to be close to: 8
                tolerance              : 1
                difference             : 3
                but was                : 5""", h -> that(5).bind(h).isCloseTo((Integer) 8, within(1)));
        assertFails("""
                expected to be close to: 8L
                tolerance              : 1
                but was                : null""", h -> that((Integer) null).bind(h).isCloseTo(8, within(1)));
    }

    @Test
    void percentage() {
        that(0).isCloseTo(0, withinPercentage(5));
        that(105).isCloseTo(100, withinPercentage(5));
        that(-105).isCloseTo(-100, withinPercentage(5));
        assertFails("""
                expected to be close to: 100
                tolerance              : 5%
                difference             : 6
                but was                : 106""", h -> that(106).bind(h).isCloseTo(100, withinPercentage(5)));
        assertFails("""
                expected to be close to: 0
                tolerance              : 5%
                difference             : 1
                but was                : 1""", h -> that(1).bind(h).isCloseTo(0, withinPercentage(5)));
    }
}
