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

import java.math.BigDecimal;
import java.math.MathContext;
import org.junit.jupiter.api.Test;

class NumberExtensionTest {

    /** A fraction whose {@code toString()} is not a decimal number. */
    static final class Fraction extends Number implements Comparable<Fraction> {

        private static final long serialVersionUID = 1L;

        final long numerator;

        final long denominator;

        Fraction(long numerator, long denominator) {
            this.numerator = numerator;
            this.denominator = denominator;
        }

        BigDecimal decimal() {
            return BigDecimal.valueOf(numerator).divide(BigDecimal.valueOf(denominator), MathContext.DECIMAL64);
        }

        @Override
        public int compareTo(Fraction o) {
            return decimal().compareTo(o.decimal());
        }

        @Override
        public int intValue() {
            return (int) doubleValue();
        }

        @Override
        public long longValue() {
            return (long) doubleValue();
        }

        @Override
        public float floatValue() {
            return (float) doubleValue();
        }

        @Override
        public double doubleValue() {
            return (double) numerator / denominator;
        }

        @Override
        public String toString() {
            return numerator + "/" + denominator;
        }
    }

    static final class FractionAssert extends AbstractNumberAssert<FractionAssert, Fraction> {

        FractionAssert(Fraction actual) {
            super(actual);
        }

        @Override
        protected BigDecimal toBigDecimal(Fraction value) {
            return value.decimal();
        }
    }

    private static final Fraction HALF = new Fraction(1, 2);

    @Test
    void signOrderingAndCloseness() {
        that(HALF, FractionAssert::new).isPositive().isNotZero().isLessThan(new Fraction(2, 3)).isGreaterThan(new Fraction(1, 3))
                .isCloseTo(new Fraction(3, 5), within(0.1)).isNotCloseTo(new Fraction(3, 5), within(0.05));
        that(new Fraction(-1, 2), FractionAssert::new).isNegative();
        that(new Fraction(0, 2), FractionAssert::new).isZero();
        that(new Fraction(2, 2), FractionAssert::new).isOne();
        assertFails("""
                expected to be close to: 3/5
                tolerance              : 0.05
                difference             : 0.1
                but was                : 1/2""", h -> that(HALF, FractionAssert::new).bind(h).isCloseTo(new Fraction(3, 5), within(0.05)));
        assertFails("""
                expected to be negative
                but was: 1/2""", h -> that(HALF, FractionAssert::new).bind(h).isNegative());
    }
}
