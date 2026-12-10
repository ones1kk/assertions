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

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.message.Fact;
import java.time.Duration;
import java.time.temporal.Temporal;
import java.util.Comparator;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Temporal types with a time component, for which {@link Duration#between} is defined.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <T> the type of the value under test
 */
public abstract class AbstractTimeBasedAssert<SELF extends AbstractTimeBasedAssert<SELF, T>, T extends Temporal>
        extends AbstractTemporalAssert<SELF, T> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     * @param order the order used by every comparison
     * @throws IllegalArgumentException if {@code order} is null
     */
    protected AbstractTimeBasedAssert(@Nullable T actual, Comparator<? super T> order) {
        super(actual, order);
    }

    /**
     * Verifies that the actual value is at most {@code tolerance} away from {@code expected}.
     *
     * @param expected the expected value
     * @param tolerance the allowed difference
     * @return this assert
     * @throws AssertException if the actual value is null or further away
     * @throws IllegalArgumentException if an argument is null or {@code tolerance} is negative
     */
    public SELF isCloseTo(T expected, Duration tolerance) {
        checkArguments(expected, tolerance);
        return expect(a -> difference(a, expected).compareTo(tolerance) <= 0,
                List.of(Fact.of("expected to be close to", expected), Fact.of("tolerance", tolerance)),
                a -> List.of(Fact.of("difference", difference(a, expected))));
    }

    /**
     * Verifies that the actual value is more than {@code tolerance} away from {@code expected}.
     *
     * @param expected the value the actual value must be far from
     * @param tolerance the difference that counts as close
     * @return this assert
     * @throws AssertException if the actual value is null or close
     * @throws IllegalArgumentException if an argument is null or {@code tolerance} is negative
     */
    public SELF isNotCloseTo(T expected, Duration tolerance) {
        checkArguments(expected, tolerance);
        return expect(a -> difference(a, expected).compareTo(tolerance) > 0,
                List.of(Fact.of("expected not to be close to", expected), Fact.of("tolerance", tolerance)),
                a -> List.of(Fact.of("difference", difference(a, expected))));
    }

    private static void checkArguments(@Nullable Object expected, @Nullable Duration tolerance) {
        Args.notNull(expected, "expected");
        Args.notNull(tolerance, "tolerance");
        Args.check(!tolerance.isNegative(), "tolerance must not be negative");
    }

    private static Duration difference(Temporal a, Temporal b) {
        return Duration.between(a, b).abs();
    }
}
