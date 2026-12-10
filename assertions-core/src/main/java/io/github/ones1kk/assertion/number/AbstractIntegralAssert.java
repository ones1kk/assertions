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
 * Base class for {@code Byte}, {@code Short}, {@code Integer}, {@code Long} and {@code BigInteger}. The {@code long}
 * overloads let literals widen: {@code that(5L).isGreaterThan(3)}.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 */
public abstract class AbstractIntegralAssert<SELF extends AbstractIntegralAssert<SELF, A>, A extends Number & Comparable<? super A>>
        extends AbstractNumberAssert<SELF, A> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractIntegralAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value is even, using integer arithmetic.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or odd
     */
    public SELF isEven() {
        A a = actual;
        if (a != null && even(a)) {
            return self();
        }
        return fail(Fact.statement("expected to be even"));
    }

    /**
     * Verifies that the actual value is odd, using integer arithmetic.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or even
     */
    public SELF isOdd() {
        A a = actual;
        if (a != null && !even(a)) {
            return self();
        }
        return fail(Fact.statement("expected to be odd"));
    }

    /**
     * Verifies that the actual value is numerically equal to {@code expected}: {@code that(5).isEqualTo(5L)} passes.
     *
     * @param expected the expected value
     * @return this assert
     * @throws AssertException if the actual value is null or differs
     */
    public SELF isEqualTo(long expected) {
        A a = actual;
        if (a != null && compareTo(a, expected) == 0) {
            return self();
        }
        Number shown = Numbers.shown(expected, a);
        return failComparing(shown, a, Fact.of("expected", shown));
    }

    /**
     * Verifies that the actual value is not numerically equal to {@code other}. A null actual value passes.
     *
     * @param other the value the actual value must differ from
     * @return this assert
     * @throws AssertException if the values are equal
     */
    public SELF isNotEqualTo(long other) {
        A a = actual;
        if (a == null || compareTo(a, other) != 0) {
            return self();
        }
        return fail(Fact.of("expected not to be equal to", Numbers.shown(other, a)));
    }

    /**
     * Verifies that the actual value is less than {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or not less than {@code other}
     */
    public SELF isLessThan(long other) {
        A a = actual;
        if (a != null && compareTo(a, other) < 0) {
            return self();
        }
        return fail(Fact.of("expected to be less than", Numbers.shown(other, actual)));
    }

    /**
     * Verifies that the actual value is less than or equal to {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or greater than {@code other}
     */
    public SELF isLessThanOrEqualTo(long other) {
        A a = actual;
        if (a != null && compareTo(a, other) <= 0) {
            return self();
        }
        return fail(Fact.of("expected to be less than or equal to", Numbers.shown(other, actual)));
    }

    /**
     * Verifies that the actual value is greater than {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or not greater than {@code other}
     */
    public SELF isGreaterThan(long other) {
        A a = actual;
        if (a != null && compareTo(a, other) > 0) {
            return self();
        }
        return fail(Fact.of("expected to be greater than", Numbers.shown(other, actual)));
    }

    /**
     * Verifies that the actual value is greater than or equal to {@code other}.
     *
     * @param other the bound
     * @return this assert
     * @throws AssertException if the actual value is null or less than {@code other}
     */
    public SELF isGreaterThanOrEqualTo(long other) {
        A a = actual;
        if (a != null && compareTo(a, other) >= 0) {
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
     * @throws AssertException if the actual value is null or outside the range
     * @throws IllegalArgumentException if {@code start} is greater than {@code end}
     */
    public SELF isBetween(long start, long end) {
        Args.check(start <= end, "start must not be greater than end");
        Number s = Numbers.shown(start, actual);
        Number e = Numbers.shown(end, actual);
        A a = actual;
        if (a != null && compareTo(a, start) >= 0 && compareTo(a, end) <= 0) {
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
     * @throws AssertException if the actual value is null or outside the range
     * @throws IllegalArgumentException if {@code start} is not less than {@code end}
     */
    public SELF isStrictlyBetween(long start, long end) {
        Args.check(start < end, "start must be less than end");
        Number s = Numbers.shown(start, actual);
        Number e = Numbers.shown(end, actual);
        A a = actual;
        if (a != null && compareTo(a, start) > 0 && compareTo(a, end) < 0) {
            return self();
        }
        return fail(Fact.rendered("expected to be strictly between",
                        r -> r.toStringOf(s) + " and " + r.toStringOf(e) + " (exclusive)"));
    }

    /**
     * Verifies that the actual value is within {@code tolerance} of {@code expected}, computed exactly.
     *
     * @param expected the expected value
     * @param tolerance the allowed difference
     * @return this assert
     * @throws AssertException if the actual value is null or not close
     * @throws IllegalArgumentException if {@code tolerance} is null
     */
    public SELF isCloseTo(long expected, Tolerance tolerance) {
        Args.notNull(tolerance, "tolerance");
        BigDecimal e = BigDecimal.valueOf(expected);
        A a = actual;
        if (a != null && tolerance.accepts(toBigDecimal(a), e)) {
            return self();
        }
        List<Fact> facts = new ArrayList<>(List.of(Fact.of("expected to be close to", Numbers.shown(expected, actual)), Fact.text("tolerance", tolerance.toString())));
        if (a != null) {
            facts.addAll(Numbers.differenceFact(toBigDecimal(a), e));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * Verifies that the actual value is not within {@code tolerance} of {@code expected}, computed exactly.
     *
     * @param expected the value the actual value must be far from
     * @param tolerance the difference that counts as close
     * @return this assert
     * @throws AssertException if the actual value is null or close
     * @throws IllegalArgumentException if {@code tolerance} is null
     */
    public SELF isNotCloseTo(long expected, Tolerance tolerance) {
        Args.notNull(tolerance, "tolerance");
        BigDecimal e = BigDecimal.valueOf(expected);
        A a = actual;
        if (a != null && !tolerance.accepts(toBigDecimal(a), e)) {
            return self();
        }
        List<Fact> facts = new ArrayList<>(List.of(Fact.of("expected not to be close to", Numbers.shown(expected, actual)), Fact.text("tolerance", tolerance.toString())));
        if (a != null) {
            facts.addAll(Numbers.differenceFact(toBigDecimal(a), e));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    private boolean even(A a) {
        if (Numbers.isLongBacked(a)) {
            return a.longValue() % 2 == 0;
        }
        return !toBigDecimal(a).toBigIntegerExact().testBit(0);
    }

    private int compareTo(A a, long other) {
        return Numbers.isLongBacked(a)
                ? Long.compare(a.longValue(), other)
                : toBigDecimal(a).compareTo(BigDecimal.valueOf(other));
    }
}
