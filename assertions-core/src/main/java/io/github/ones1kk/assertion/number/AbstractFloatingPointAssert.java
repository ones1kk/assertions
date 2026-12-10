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
import io.github.ones1kk.assertion.message.Fact;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Base class for {@code Float} and {@code Double}. A NaN actual value fails every ordering, sign and closeness
 * assertion. The {@code double} overloads let literals widen: {@code that(1.5f).isLessThan(2)}.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 */
public abstract class AbstractFloatingPointAssert<SELF extends AbstractFloatingPointAssert<SELF, A>, A extends Number & Comparable<? super A>>
        extends AbstractNumberAssert<SELF, A> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractFloatingPointAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value is NaN.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not NaN
     */
    public SELF isNaN() {
        A a = actual;
        if (a != null && Numbers.isNaN(a)) {
            return self();
        }
        return fail(Fact.statement("expected to be NaN"));
    }

    /**
     * Verifies that the actual value is not NaN.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or NaN
     */
    public SELF isNotNaN() {
        A a = actual;
        if (a != null && !Numbers.isNaN(a)) {
            return self();
        }
        return fail(Fact.statement("expected not to be NaN"));
    }

    /**
     * Verifies that the actual value is neither NaN nor infinite.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or infinite
     */
    public SELF isFinite() {
        A a = actual;
        if (a != null && Numbers.isFinite(a)) {
            return self();
        }
        return fail(Fact.statement("expected to be finite"));
    }

    /**
     * Verifies that the actual value is positive or negative infinity.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not infinite
     */
    public SELF isInfinite() {
        A a = actual;
        if (a != null && Double.isInfinite(a.doubleValue())) {
            return self();
        }
        return fail(Fact.statement("expected to be infinite"));
    }

    /**
     * Verifies that the actual value equals {@code expected} by {@link Double#compare}: NaN equals NaN, and
     * {@code 0.0} differs from {@code -0.0}. {@code that(1.5f).isEqualTo(1.5)} passes.
     *
     * @param expected the expected value
     * @return this assert
     * @throws AssertException if the actual value is null or differs
     */
    public SELF isEqualTo(double expected) {
        A a = actual;
        if (a != null && Double.compare(a.doubleValue(), expected) == 0) {
            return self();
        }
        Number shown = Numbers.shown(expected, a);
        return failComparing(shown, a, Fact.of("expected", shown));
    }

    /**
     * Verifies that the actual value differs from {@code other} by {@link Double#compare}. A null actual value
     * passes.
     *
     * @param other the value the actual value must differ from
     * @return this assert
     * @throws AssertException if the values are equal
     */
    public SELF isNotEqualTo(double other) {
        A a = actual;
        if (a == null || Double.compare(a.doubleValue(), other) != 0) {
            return self();
        }
        return fail(Fact.of("expected not to be equal to", Numbers.shown(other, a)));
    }

    /**
     * Verifies that the actual value is less than {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or not less than {@code other}
     * @throws IllegalArgumentException if {@code other} is NaN
     */
    public SELF isLessThan(double other) {
        notNaN(other, "other");
        A a = actual;
        if (a != null && !unordered(a) && compareTo(a, other) < 0) {
            return self();
        }
        return fail(Fact.of("expected to be less than", Numbers.shown(other, actual)));
    }

    /**
     * Verifies that the actual value is less than or equal to {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or greater than {@code other}
     * @throws IllegalArgumentException if {@code other} is NaN
     */
    public SELF isLessThanOrEqualTo(double other) {
        notNaN(other, "other");
        A a = actual;
        if (a != null && !unordered(a) && compareTo(a, other) <= 0) {
            return self();
        }
        return fail(Fact.of("expected to be less than or equal to", Numbers.shown(other, actual)));
    }

    /**
     * Verifies that the actual value is greater than {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or not greater than {@code other}
     * @throws IllegalArgumentException if {@code other} is NaN
     */
    public SELF isGreaterThan(double other) {
        notNaN(other, "other");
        A a = actual;
        if (a != null && !unordered(a) && compareTo(a, other) > 0) {
            return self();
        }
        return fail(Fact.of("expected to be greater than", Numbers.shown(other, actual)));
    }

    /**
     * Verifies that the actual value is greater than or equal to {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or less than {@code other}
     * @throws IllegalArgumentException if {@code other} is NaN
     */
    public SELF isGreaterThanOrEqualTo(double other) {
        notNaN(other, "other");
        A a = actual;
        if (a != null && !unordered(a) && compareTo(a, other) >= 0) {
            return self();
        }
        return fail(Fact.of("expected to be greater than or equal to", Numbers.shown(other, actual)));
    }

    /**
     * Verifies that the actual value is between {@code start} and {@code end}, both included.
     *
     * @param start the lower bound
     * @param end the upper bound
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or outside the range
     * @throws IllegalArgumentException if a bound is NaN or {@code start} is greater than {@code end}
     */
    public SELF isBetween(double start, double end) {
        notNaN(start, "start");
        notNaN(end, "end");
        Args.check(Numbers.compare(start, end) <= 0, "start must not be greater than end");
        Number s = Numbers.shown(start, actual);
        Number e = Numbers.shown(end, actual);
        A a = actual;
        if (a != null && !unordered(a) && compareTo(a, start) >= 0 && compareTo(a, end) <= 0) {
            return self();
        }
        return fail(Fact.rendered("expected to be between", r -> r.toStringOf(s) + " and " + r.toStringOf(e) + " (inclusive)"));
    }

    /**
     * Verifies that the actual value is between {@code start} and {@code end}, both excluded.
     *
     * @param start the lower bound
     * @param end the upper bound
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or outside the range
     * @throws IllegalArgumentException if a bound is NaN or {@code start} is not less than {@code end}
     */
    public SELF isStrictlyBetween(double start, double end) {
        notNaN(start, "start");
        notNaN(end, "end");
        Args.check(Numbers.compare(start, end) < 0, "start must be less than end");
        Number s = Numbers.shown(start, actual);
        Number e = Numbers.shown(end, actual);
        A a = actual;
        if (a != null && !unordered(a) && compareTo(a, start) > 0 && compareTo(a, end) < 0) {
            return self();
        }
        return fail(Fact.rendered("expected to be strictly between",
                        r -> r.toStringOf(s) + " and " + r.toStringOf(e) + " (exclusive)"));
    }

    /**
     * Verifies that the actual value is within {@code tolerance} of {@code expected}, computed exactly on the values
     * as represented: {@code that(1.1).isCloseTo(1.0, within(0.1))} fails.
     *
     * @param expected the expected value
     * @param tolerance the allowed difference
     * @return this assert
     * @throws AssertException if the actual value is null, NaN or not close
     * @throws IllegalArgumentException if {@code expected} is NaN or {@code tolerance} is null
     */
    public SELF isCloseTo(double expected, Tolerance tolerance) {
        notNaN(expected, "expected");
        Args.notNull(tolerance, "tolerance");
        A a = actual;
        if (a != null && !unordered(a) && close(a, expected, tolerance)) {
            return self();
        }
        List<Fact> facts = new ArrayList<>(List.of(Fact.of("expected to be close to", Numbers.shown(expected, actual)), Fact.text("tolerance", tolerance.toString())));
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
     * @throws IllegalArgumentException if {@code expected} is NaN or {@code tolerance} is null
     */
    public SELF isNotCloseTo(double expected, Tolerance tolerance) {
        notNaN(expected, "expected");
        Args.notNull(tolerance, "tolerance");
        A a = actual;
        if (a != null && !unordered(a) && !close(a, expected, tolerance)) {
            return self();
        }
        List<Fact> facts = new ArrayList<>(List.of(Fact.of("expected not to be close to", Numbers.shown(expected, actual)), Fact.text("tolerance", tolerance.toString())));
        if (a != null) {
            facts.addAll(difference(a, expected));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * NaN has no place in the order: a NaN actual value fails every ordering check, and a NaN argument is a usage
     * error.
     *
     * @param value a non-null value
     * @return whether {@code value} is NaN
     */
    @Override
    protected boolean unordered(A value) {
        return Numbers.isNaN(value);
    }

    private static void notNaN(double value, String name) {
        Args.check(!Double.isNaN(value), name + " must not be NaN");
    }

    private int compareTo(A a, double other) {
        if (Numbers.isFinite(a) && Double.isFinite(other)) {
            return toBigDecimal(a).compareTo(new BigDecimal(other));
        }
        return Double.compare(a.doubleValue(), other);
    }

    private boolean close(A a, double expected, Tolerance tolerance) {
        if (!Numbers.isFinite(a) || !Double.isFinite(expected)) {
            return a.doubleValue() == expected;
        }
        return tolerance.accepts(toBigDecimal(a), new BigDecimal(expected));
    }

    private List<Fact> difference(A a, double expected) {
        if (!Numbers.isFinite(a) || !Double.isFinite(expected)) {
            return List.of();
        }
        return Numbers.differenceFact(toBigDecimal(a), new BigDecimal(expected));
    }
}
