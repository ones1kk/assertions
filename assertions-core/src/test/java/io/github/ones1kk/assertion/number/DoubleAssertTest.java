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
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.testing.TestSupport;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DoubleAssertTest {

    private static final double NAN = Double.NaN;

    static List<Arguments> nanFailures() {
        return List.of(
                Arguments.of("expected to be positive", (Function<DoubleAssert, Object>) DoubleAssert::isPositive),
                Arguments.of("expected to be zero or negative", (Function<DoubleAssert, Object>) DoubleAssert::isNotPositive),
                Arguments.of("expected to be negative", (Function<DoubleAssert, Object>) DoubleAssert::isNegative),
                Arguments.of("expected to be zero or positive", (Function<DoubleAssert, Object>) DoubleAssert::isNotNegative),
                Arguments.of("expected to be zero", (Function<DoubleAssert, Object>) DoubleAssert::isZero),
                Arguments.of("expected not to be zero", (Function<DoubleAssert, Object>) DoubleAssert::isNotZero),
                Arguments.of("expected to be one", (Function<DoubleAssert, Object>) DoubleAssert::isOne),
                Arguments.of("expected to be less than: 1.0", (Function<DoubleAssert, Object>) a -> a.isLessThan(1.0)),
                Arguments.of("expected to be less than: 1.0", (Function<DoubleAssert, Object>) a -> a.isLessThan((Double) 1.0)),
                Arguments.of("expected to be greater than: 1.0", (Function<DoubleAssert, Object>) a -> a.isGreaterThan(1.0)),
                Arguments.of("expected to be greater than: 1.0", (Function<DoubleAssert, Object>) a -> a.isGreaterThan((Double) 1.0)),
                Arguments.of("expected to be between: 0.0 and 1.0 (inclusive)", (Function<DoubleAssert, Object>) a -> a.isBetween(0.0, 1.0)),
                Arguments.of("expected to be between: 0.0 and 1.0 (inclusive)",
                        (Function<DoubleAssert, Object>) a -> a.isBetween((Double) 0.0, (Double) 1.0)),
                Arguments.of("expected to be close to: 1.0\ntolerance: 1", (Function<DoubleAssert, Object>) a -> a.isCloseTo(1.0, within(1))),
                Arguments.of("expected to be close to: 1.0\ntolerance: 1",
                        (Function<DoubleAssert, Object>) a -> a.isCloseTo((Double) 1.0, within(1))),
                Arguments.of("expected not to be close to: 1.0\ntolerance: 1",
                        (Function<DoubleAssert, Object>) a -> a.isNotCloseTo(1.0, within(1))),
                Arguments.of("expected not to be close to: 1.0\ntolerance: 1",
                        (Function<DoubleAssert, Object>) a -> a.isNotCloseTo((Double) 1.0, within(1))));
    }

    @ParameterizedTest
    @MethodSource("nanFailures")
    void nanActualFails(String facts, Function<DoubleAssert, Object> assertion) {
        AssertException e = TestSupport.assertFailsMatching(".*", h -> assertion.apply(h.on(that(NAN))));
        String[] lines = e.getMessage().split("\n");
        String[] factLines = facts.split("\n");
        for (int i = 0; i < factLines.length; i++) {
            assertEquals(factLines[i].replace(": ", ""), lines[i].replaceAll(" *: ", ""));
        }
        assertEquals("but was: NaN", lines[lines.length - 1].replaceAll(" +:", ":"));
    }

    @Test
    void nanMessageLayout() {
        assertFails("""
                expected to be positive
                but was: NaN""", h -> h.on(that(NAN)).isPositive());
        assertFails("""
                expected to be close to: 1.0
                tolerance              : 1
                but was                : NaN""", h -> h.on(that(NAN)).isCloseTo(1.0, within(1)));
    }

    @Test
    void nanArgumentIsAUsageError() {
        assertUsageError("other must not be NaN", () -> that(1.0).isLessThan(NAN));
        assertUsageError("other must not be NaN", () -> that((Double) null).isLessThan(NAN));
        assertUsageError("other must not be NaN", () -> that(1.0).isLessThan((Double) NAN));
        assertUsageError("other must not be NaN", () -> that(1.0).isLessThanOrEqualTo(NAN));
        assertUsageError("other must not be NaN", () -> that(1.0).isGreaterThan(NAN));
        assertUsageError("other must not be NaN", () -> that(1.0).isGreaterThanOrEqualTo(NAN));
        assertUsageError("start must not be NaN", () -> that(1.0).isBetween(NAN, 2.0));
        assertUsageError("end must not be NaN", () -> that(1.0).isBetween(0.0, NAN));
        assertUsageError("start must not be NaN", () -> that(1.0).isStrictlyBetween(NAN, 2.0));
        assertUsageError("end must not be NaN", () -> that(1.0).isStrictlyBetween(0.0, NAN));
        assertUsageError("expected must not be NaN", () -> that(1.0).isCloseTo(NAN, within(1)));
        assertUsageError("expected must not be NaN", () -> that(1.0).isNotCloseTo(NAN, within(1)));
        assertUsageError("tolerance must not be null", () -> that(1.0).isCloseTo(1.0, null));
        assertUsageError("tolerance must not be null", () -> that(1.0).isNotCloseTo(1.0, null));
        assertUsageError("start must not be greater than end", () -> that(1.0).isBetween(2.0, 0.0));
        assertUsageError("start must be less than end", () -> that(1.0).isStrictlyBetween(1.0, 1.0));
        assertUsageError("other must not be null", () -> that(1.0).isLessThan((Double) null));
    }

    @Test
    void nanChecks() {
        that(NAN).isNaN().isEqualTo(NAN).isNotEqualTo(1.0);
        that(1.0).isNotNaN().isFinite().isNotEqualTo(NAN);
        that(Double.POSITIVE_INFINITY).isInfinite().isNotNaN();
        assertFails("""
                expected to be NaN
                but was: 1.0""", h -> h.on(that(1.0)).isNaN());
        assertFails("""
                expected not to be NaN
                but was: NaN""", h -> h.on(that(NAN)).isNotNaN());
        assertFails("""
                expected to be finite
                but was: Infinity""", h -> h.on(that(Double.POSITIVE_INFINITY)).isFinite());
        assertFails("""
                expected to be finite
                but was: NaN""", h -> h.on(that(NAN)).isFinite());
        assertFails("""
                expected to be infinite
                but was: 1.0""", h -> h.on(that(1.0)).isInfinite());
        assertFails("""
                expected to be NaN
                but was: null""", h -> h.on(that((Double) null)).isNaN());
    }

    @Test
    void infinities() {
        double inf = Double.POSITIVE_INFINITY;
        that(inf).isGreaterThan(Double.MAX_VALUE).isPositive().isCloseTo(inf, within(0)).isNotCloseTo(1.0, within(1));
        that(Double.NEGATIVE_INFINITY).isLessThan(-Double.MAX_VALUE).isNegative().isLessThan(inf);
        that(1.0).isLessThan(inf).isNotCloseTo(inf, within(1e300));
        assertFails("""
                expected to be close to: Infinity
                tolerance              : 1
                but was                : 1.0""", h -> h.on(that(1.0)).isCloseTo(inf, within(1)));
        assertFails("""
                expected to be less than: -Infinity
                but was                 : Infinity""", h -> h.on(that(inf)).isLessThan(Double.NEGATIVE_INFINITY));
    }

    @Test
    void negativeZero() {
        that(-0.0).isZero().isNotPositive().isNotNegative().isEqualTo((Double) (-0.0)).isLessThanOrEqualTo(0.0);
        assertFails("""
                expected to be negative
                but was: -0.0""", h -> h.on(that(-0.0)).isNegative());
        assertFails("""
                expected: 0.0
                but was : -0.0""", h -> h.on(that(-0.0)).isEqualTo(0.0));
        assertFails("""
                expected to be less than: 0.0
                but was                 : -0.0""", h -> h.on(that(-0.0)).isLessThan(0.0));
    }

    @Test
    void equality() {
        that(1.5).isEqualTo(1.5).isNotEqualTo(1.6);
        that((Double) null).isNotEqualTo(1.0);
        AssertException e = assertFails("""
                expected: 1.6
                but was : 1.5""", h -> h.on(that(1.5)).isEqualTo(1.6));
        assertEquals(new Failure.Detail("expected", "1.6"), e.failure().details().get(0));
        assertFails("""
                expected not to be equal to: 1.5
                but was                    : 1.5""", h -> h.on(that(1.5)).isNotEqualTo(1.5));
        assertFails("""
                expected: 1.5
                but was : null""", h -> h.on(that((Double) null)).isEqualTo(1.5));
    }

    @Test
    void closeness() {
        assertFails("""
                expected to be close to: 1.0
                tolerance              : 0.1
                difference             : 0.100000000000000088817841970012523233890533447265625
                but was                : 1.1""", h -> h.on(that(1.1)).isCloseTo(1.0, within(0.1)));
        that(0.1 + 0.2).isCloseTo(0.3, within(1e-15)).isNotCloseTo(0.3, within(0));
        that(0.0).isCloseTo(0.0, within(0.1));
        that(-10.0).isNotCloseTo(100.0, within(1.0));
        that(1.5).isCloseTo(1, within(1)).isCloseTo((Double) 1.4, byLessThan(0.2));
        assertFails("""
                expected not to be close to: 1.0
                tolerance                  : 1
                difference                 : 0.5
                but was                    : 1.5""", h -> h.on(that(1.5)).isNotCloseTo(1.0, within(1)));
    }

    @Test
    void ordering() {
        that(1.0).isLessThan(2).isLessThanOrEqualTo(1.0).isGreaterThan(0.5).isGreaterThanOrEqualTo(1.0).isBetween(1.0, 1.0)
                .isStrictlyBetween(0.0, 2.0).isGreaterThan(-1);
        assertFails("""
                expected to be less than or equal to: 0.5
                but was                             : 1.0""", h -> h.on(that(1.0)).isLessThanOrEqualTo(0.5));
        assertFails("""
                expected to be greater than or equal to: 1.5
                but was                                : 1.0""", h -> h.on(that(1.0)).isGreaterThanOrEqualTo(1.5));
        assertFails("""
                expected to be strictly between: 1.0 and 2.0 (exclusive)
                but was                        : 1.0""", h -> h.on(that(1.0)).isStrictlyBetween(1.0, 2.0));
        assertFails("""
                expected to be greater than: 1.0
                but was                    : null""", h -> h.on(that((Double) null)).isGreaterThan(1.0));
    }
}
