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

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Numbers;
import io.github.ones1kk.assertion.lang.AbstractComparableAssert;
import io.github.ones1kk.assertion.message.Fact;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Base class for assertions on numbers. Comparisons and closeness are exact: values are compared as
 * {@link BigDecimal}s, never through {@code double}.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 */
public abstract class AbstractNumberAssert<SELF extends AbstractNumberAssert<SELF, A>, A extends Number & Comparable<? super A>>
        extends AbstractComparableAssert<SELF, A> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractNumberAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value is zero ({@code -0.0} included).
     *
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or not zero
     */
    public SELF isZero() {
        A a = actual;
        if (a != null && !unordered(a) && sign(a) == 0) {
            return self();
        }
        return fail(Fact.statement("expected to be zero"));
    }

    /**
     * Verifies that the actual value is not zero.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or zero
     */
    public SELF isNotZero() {
        A a = actual;
        if (a != null && !unordered(a) && sign(a) != 0) {
            return self();
        }
        return fail(Fact.statement("expected not to be zero"));
    }

    /**
     * Verifies that the actual value is one.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or not one
     */
    public SELF isOne() {
        A a = actual;
        if (a != null && !unordered(a) && Numbers.isFinite(a) && toBigDecimal(a).compareTo(BigDecimal.ONE) == 0) {
            return self();
        }
        return fail(Fact.statement("expected to be one"));
    }

    /**
     * Verifies that the actual value is greater than zero.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or not positive
     */
    public SELF isPositive() {
        A a = actual;
        if (a != null && !unordered(a) && sign(a) > 0) {
            return self();
        }
        return fail(Fact.statement("expected to be positive"));
    }

    /**
     * Verifies that the actual value is less than zero.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or not negative
     */
    public SELF isNegative() {
        A a = actual;
        if (a != null && !unordered(a) && sign(a) < 0) {
            return self();
        }
        return fail(Fact.statement("expected to be negative"));
    }

    /**
     * Verifies that the actual value is zero or negative.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or positive
     */
    public SELF isNotPositive() {
        A a = actual;
        if (a != null && !unordered(a) && sign(a) <= 0) {
            return self();
        }
        return fail(Fact.statement("expected to be zero or negative"));
    }

    /**
     * Verifies that the actual value is zero or positive.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or negative
     */
    public SELF isNotNegative() {
        A a = actual;
        if (a != null && !unordered(a) && sign(a) >= 0) {
            return self();
        }
        return fail(Fact.statement("expected to be zero or positive"));
    }

    /**
     * Verifies that the actual value is within {@code tolerance} of {@code expected}.
     *
     * @param expected the expected value
     * @param tolerance the allowed difference
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or not close
     * @throws IllegalArgumentException if an argument is null or {@code expected} is NaN
     */
    public SELF isCloseTo(A expected, Tolerance tolerance) {
        checkArgument(expected, "expected");
        Args.notNull(tolerance, "tolerance");
        A a = actual;
        if (a != null && !unordered(a) && close(a, expected, tolerance)) {
            return self();
        }
        List<Fact> facts = new ArrayList<>(List.of(Fact.of("expected to be close to", expected), Fact.text("tolerance", tolerance.toString())));
        if (a != null) {
            facts.addAll(difference(a, expected));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * Verifies that the actual value is not within {@code tolerance} of {@code expected}.
     *
     * @param expected the value the actual value must be far from
     * @param tolerance the difference that counts as close
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or close
     * @throws IllegalArgumentException if an argument is null or {@code expected} is NaN
     */
    public SELF isNotCloseTo(A expected, Tolerance tolerance) {
        checkArgument(expected, "expected");
        Args.notNull(tolerance, "tolerance");
        A a = actual;
        if (a != null && !unordered(a) && !close(a, expected, tolerance)) {
            return self();
        }
        List<Fact> facts = new ArrayList<>(List.of(Fact.of("expected not to be close to", expected), Fact.text("tolerance", tolerance.toString())));
        if (a != null) {
            facts.addAll(difference(a, expected));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * The exact value of a finite number. Handles the JDK number types; any other type is parsed from
     * {@code toString()}. Override for a {@code Number} type whose {@code toString()} is not a plain decimal.
     *
     * @param value a finite, non-null value
     * @return its exact value
     */
    protected BigDecimal toBigDecimal(A value) {
        return Numbers.exact(value);
    }

    /**
     * Compares numerically and exactly: integral values as {@code long}s, finite values as {@link BigDecimal}s, so
     * {@code 0.0} and {@code -0.0} are equal and no {@code long} is rounded through {@code double}. Infinities use
     * {@link Double#compare}.
     *
     * @param a a non-NaN value
     * @param b another non-NaN value
     * @return a negative number, zero or a positive number as {@code a} is less than, equal to or greater than {@code b}
     */
    @Override
    protected int compare(A a, A b) {
        if (Numbers.isLongBacked(a) && Numbers.isLongBacked(b)) {
            return Long.compare(a.longValue(), b.longValue());
        }
        if (Numbers.isFinite(a) && Numbers.isFinite(b)) {
            return toBigDecimal(a).compareTo(toBigDecimal(b));
        }
        return Double.compare(a.doubleValue(), b.doubleValue());
    }

    final int sign(A a) {
        return Numbers.isFinite(a) ? toBigDecimal(a).signum() : (int) Math.signum(a.doubleValue());
    }

    private boolean close(A a, A expected, Tolerance tolerance) {
        if (!Numbers.isFinite(a) || !Numbers.isFinite(expected)) {
            return a.doubleValue() == expected.doubleValue();
        }
        return tolerance.accepts(toBigDecimal(a), toBigDecimal(expected));
    }

    private List<Fact> difference(A a, A expected) {
        if (!Numbers.isFinite(a) || !Numbers.isFinite(expected)) {
            return List.of();
        }
        return Numbers.differenceFact(toBigDecimal(a), toBigDecimal(expected));
    }
}
