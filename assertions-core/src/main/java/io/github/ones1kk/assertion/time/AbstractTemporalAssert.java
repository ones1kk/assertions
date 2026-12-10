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
package io.github.ones1kk.assertion.time;

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.message.Fact;
import java.time.temporal.TemporalAccessor;
import java.util.Comparator;
import org.jspecify.annotations.Nullable;

/**
 * Ordering on the time-line. The comparator decides the order: natural order, or the time-line order for zoned and
 * offset date-times.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <T> the type of the value under test
 */
public abstract class AbstractTemporalAssert<SELF extends AbstractTemporalAssert<SELF, T>, T extends TemporalAccessor>
        extends AbstractAssert<SELF, T> {

    private final Comparator<? super T> order;

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     * @param order the order used by every comparison
     * @throws IllegalArgumentException if {@code order} is null
     */
    protected AbstractTemporalAssert(@Nullable T actual, Comparator<? super T> order) {
        super(actual);
        this.order = Args.notNull(order, "order");
    }

    /**
     * Verifies that the actual value is before {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or not before {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF isBefore(T other) {
        Args.notNull(other, "other");
        return expect(a -> order.compare(a, other) < 0, Fact.of("expected to be before", other));
    }

    /**
     * Verifies that the actual value is before or equal to {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or after {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF isBeforeOrEqualTo(T other) {
        Args.notNull(other, "other");
        return expect(a -> order.compare(a, other) <= 0, Fact.of("expected to be before or equal to", other));
    }

    /**
     * Verifies that the actual value is after {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or not after {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF isAfter(T other) {
        Args.notNull(other, "other");
        return expect(a -> order.compare(a, other) > 0, Fact.of("expected to be after", other));
    }

    /**
     * Verifies that the actual value is after or equal to {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or before {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF isAfterOrEqualTo(T other) {
        Args.notNull(other, "other");
        return expect(a -> order.compare(a, other) >= 0, Fact.of("expected to be after or equal to", other));
    }

    /**
     * Verifies that the actual value is between {@code start} and {@code end}, both included.
     *
     * @param start the lower bound
     * @param end the upper bound
     * @return this assert
     * @throws AssertException if the actual value is null or outside the range
     * @throws IllegalArgumentException if a bound is null or {@code start} is after {@code end}
     */
    public SELF isBetween(T start, T end) {
        Args.notNull(start, "start");
        Args.notNull(end, "end");
        Args.check(order.compare(start, end) <= 0, "start must not be after end");
        return expect(a -> order.compare(a, start) >= 0 && order.compare(a, end) <= 0,
                Fact.rendered("expected to be between", r -> r.toStringOf(start) + " and " + r.toStringOf(end) + " (inclusive)"));
    }

    /**
     * Verifies that the actual value is between {@code start} and {@code end}, both excluded.
     *
     * @param start the lower bound
     * @param end the upper bound
     * @return this assert
     * @throws AssertException if the actual value is null or outside the range
     * @throws IllegalArgumentException if a bound is null or {@code start} is not before {@code end}
     */
    public SELF isStrictlyBetween(T start, T end) {
        Args.notNull(start, "start");
        Args.notNull(end, "end");
        Args.check(order.compare(start, end) < 0, "start must be before end");
        return expect(a -> order.compare(a, start) > 0 && order.compare(a, end) < 0,
                Fact.rendered("expected to be strictly between",
                        r -> r.toStringOf(start) + " and " + r.toStringOf(end) + " (exclusive)"));
    }
}
