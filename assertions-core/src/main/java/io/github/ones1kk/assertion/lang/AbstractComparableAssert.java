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
package io.github.ones1kk.assertion.lang;

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.message.Fact;
import org.jspecify.annotations.Nullable;

/**
 * Base class for assertions on {@link Comparable} values: ordering by {@code compareTo}.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 */
public abstract class AbstractComparableAssert<SELF extends AbstractComparableAssert<SELF, A>, A extends Comparable<? super A>>
        extends AbstractAssert<SELF, A> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractComparableAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value is less than {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or not less than {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF isLessThan(A other) {
        checkArgument(other, "other");
        A a = actual;
        if (a != null && !unordered(a) && compare(a, other) < 0) {
            return self();
        }
        return fail(Fact.of("expected to be less than", other));
    }

    /**
     * Verifies that the actual value is less than or equal to {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or greater than {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF isLessThanOrEqualTo(A other) {
        checkArgument(other, "other");
        A a = actual;
        if (a != null && !unordered(a) && compare(a, other) <= 0) {
            return self();
        }
        return fail(Fact.of("expected to be less than or equal to", other));
    }

    /**
     * Verifies that the actual value is greater than {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or not greater than {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF isGreaterThan(A other) {
        checkArgument(other, "other");
        A a = actual;
        if (a != null && !unordered(a) && compare(a, other) > 0) {
            return self();
        }
        return fail(Fact.of("expected to be greater than", other));
    }

    /**
     * Verifies that the actual value is greater than or equal to {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or less than {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF isGreaterThanOrEqualTo(A other) {
        checkArgument(other, "other");
        A a = actual;
        if (a != null && !unordered(a) && compare(a, other) >= 0) {
            return self();
        }
        return fail(Fact.of("expected to be greater than or equal to", other));
    }

    /**
     * Verifies that the actual value is between {@code start} and {@code end}, both included.
     *
     * @param start the lower bound
     * @param end the upper bound
     * @return this assert
     * @throws AssertException if the actual value is null or outside the range
     * @throws IllegalArgumentException if a bound is null or {@code start} is greater than {@code end}
     */
    public SELF isBetween(A start, A end) {
        checkArgument(start, "start");
        checkArgument(end, "end");
        Args.check(compare(start, end) <= 0, "start must not be greater than end");
        A a = actual;
        if (a != null && !unordered(a) && compare(a, start) >= 0 && compare(a, end) <= 0) {
            return self();
        }
        return fail(Fact.rendered("expected to be between", r -> r.toStringOf(start) + " and " + r.toStringOf(end) + " (inclusive)"));
    }

    /**
     * Verifies that the actual value is between {@code start} and {@code end}, both excluded.
     *
     * @param start the lower bound
     * @param end the upper bound
     * @return this assert
     * @throws AssertException if the actual value is null or outside the range
     * @throws IllegalArgumentException if a bound is null or {@code start} is not less than {@code end}
     */
    public SELF isStrictlyBetween(A start, A end) {
        checkArgument(start, "start");
        checkArgument(end, "end");
        Args.check(compare(start, end) < 0, "start must be less than end");
        A a = actual;
        if (a != null && !unordered(a) && compare(a, start) > 0 && compare(a, end) < 0) {
            return self();
        }
        return fail(Fact.rendered("expected to be strictly between",
                        r -> r.toStringOf(start) + " and " + r.toStringOf(end) + " (exclusive)"));
    }

    /**
     * Verifies that the actual value compares equal to {@code expected}.
     *
     * @param expected the expected value
     * @return this assert
     * @throws AssertException if the actual value is null or does not compare equal
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public SELF isEqualByComparingTo(A expected) {
        checkArgument(expected, "expected");
        A a = actual;
        if (a != null && !unordered(a) && compare(a, expected) == 0) {
            return self();
        }
        return fail(Fact.of("expected to be equal by comparison to", expected));
    }

    /**
     * Verifies that the actual value does not compare equal to {@code other}.
     *
     * @param other the value the actual value must differ from
     * @return this assert
     * @throws AssertException if the actual value is null or compares equal
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF isNotEqualByComparingTo(A other) {
        checkArgument(other, "other");
        A a = actual;
        if (a != null && !unordered(a) && compare(a, other) != 0) {
            return self();
        }
        return fail(Fact.of("expected not to be equal by comparison to", other));
    }

    /**
     * The order of this chain: {@code a.compareTo(b)}. Override for a type whose order differs from its
     * {@code compareTo}; neither value is null or {@linkplain #unordered(Comparable) unordered}.
     *
     * @param a a value
     * @param b another value
     * @return a negative number, zero or a positive number as {@code a} is less than, equal to or greater than {@code b}
     */
    protected int compare(A a, A b) {
        return a.compareTo(b);
    }

    /**
     * Whether {@code value} has no place in the order, like NaN. An unordered actual value fails every ordering
     * check, and an unordered argument is a usage error. Returns false unless overridden.
     *
     * @param value a non-null value
     * @return whether the value is unordered
     */
    protected boolean unordered(A value) {
        return false;
    }

    /**
     * Rejects an argument of an ordering check that is null or {@linkplain #unordered(Comparable) unordered}.
     *
     * @param value the argument
     * @param name the name of the argument, for the message
     * @throws IllegalArgumentException if {@code value} is null or unordered
     */
    protected final void checkArgument(@Nullable A value, String name) {
        Args.notNull(value, name);
        Args.check(!unordered(value), name + " must not be " + value);
    }
}
