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
import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.Asserts.within;
import static io.github.ones1kk.assertion.Asserts.withinPercentage;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
                but was: 1""", h -> h.on(that(1)).isZero());
        assertFails("""
                expected not to be zero
                but was: 0""", h -> h.on(that(0)).isNotZero());
        assertFails("""
                expected to be one
                but was: 2""", h -> h.on(that(2)).isOne());
        assertFails("""
                expected to be positive
                but was: 0""", h -> h.on(that(0)).isPositive());
        assertFails("""
                expected to be negative
                but was: 0""", h -> h.on(that(0)).isNegative());
        assertFails("""
                expected to be zero or negative
                but was: 1""", h -> h.on(that(1)).isNotPositive());
        assertFails("""
                expected to be zero or positive
                but was: -1""", h -> h.on(that(-1)).isNotNegative());
        assertFails("""
                expected to be even
                but was: -3""", h -> h.on(that(-3)).isEven());
        assertFails("""
                expected to be odd
                but was: 4""", h -> h.on(that(4)).isOdd());
        assertFails("""
                expected to be positive
                but was: null""", h -> h.on(that((Integer) null)).isPositive());
    }

    @Test
    void numericEquality() {
        that(5).isEqualTo(5L).isEqualTo(5);
        AssertException e = assertFails("""
                expected: 5
                but was : 6""", h -> h.on(that(6)).isEqualTo(5));
        assertEquals(List.of(new Failure.Detail("expected", "5"), new Failure.Detail("but was", "6")), e.failure().details());
        assertFails("""
                expected: 5L
                but was : 5""", h -> h.on(that(5)).isEqualTo((Object) 5L));
        assertFails("""
                expected: 5L
                but was : null""", h -> h.on(that((Integer) null)).isEqualTo(5));
        assertFails("""
                expected: 3000000000L
                but was : 5""", h -> h.on(that(5)).isEqualTo(3_000_000_000L));
        that((Integer) null).isNotEqualTo(1);
        assertFails("""
                expected not to be equal to: 5
                but was                    : 5""", h -> h.on(that(5)).isNotEqualTo(5));
    }

    @Test
    void longOverloadFailures() {
        assertFails("""
                expected to be less than: 3
                but was                 : 5""", h -> h.on(that(5)).isLessThan(3));
        assertFails("""
                expected to be less than or equal to: 3
                but was                             : 5""", h -> h.on(that(5)).isLessThanOrEqualTo(3));
        assertFails("""
                expected to be greater than: 10
                but was                    : 5""", h -> h.on(that(5)).isGreaterThan(10));
        assertFails("""
                expected to be greater than or equal to: 10
                but was                                : 5""", h -> h.on(that(5)).isGreaterThanOrEqualTo(10));
        assertFails("""
                expected to be between: 6 and 9 (inclusive)
                but was               : 5""", h -> h.on(that(5)).isBetween(6, 9));
        assertFails("""
                expected to be strictly between: 5 and 9 (exclusive)
                but was                        : 5""", h -> h.on(that(5)).isStrictlyBetween(5, 9));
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
                but was                : 5""", h -> h.on(that(5)).isCloseTo(6, byLessThan(1)));
        that(5).isCloseTo(6, within(1)).isNotCloseTo(7, within(1)).isNotCloseTo((Integer) 7, within(1));
        assertFails("""
                expected not to be close to: 6
                tolerance                  : 1
                difference                 : 1
                but was                    : 5""", h -> h.on(that(5)).isNotCloseTo(6, within(1)));
        assertFails("""
                expected not to be close to: 6
                tolerance                  : 1
                difference                 : 1
                but was                    : 5""", h -> h.on(that(5)).isNotCloseTo((Integer) 6, within(1)));
        assertFails("""
                expected to be close to: 8
                tolerance              : 1
                difference             : 3
                but was                : 5""", h -> h.on(that(5)).isCloseTo((Integer) 8, within(1)));
        assertFails("""
                expected to be close to: 8L
                tolerance              : 1
                but was                : null""", h -> h.on(that((Integer) null)).isCloseTo(8, within(1)));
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
                but was                : 106""", h -> h.on(that(106)).isCloseTo(100, withinPercentage(5)));
        assertFails("""
                expected to be close to: 0
                tolerance              : 5%
                difference             : 1
                but was                : 1""", h -> h.on(that(1)).isCloseTo(0, withinPercentage(5)));
    }
}
