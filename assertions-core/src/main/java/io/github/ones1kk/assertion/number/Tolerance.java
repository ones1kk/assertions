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

import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Numbers;
import java.math.BigDecimal;

/**
 * How far apart two numbers may be. Created by {@code Asserts.within}, {@code Asserts.byLessThan} and
 * {@code Asserts.withinPercentage}, or by the factories of this class.
 */
public final class Tolerance {

    private final BigDecimal amount;

    private final boolean percentage;

    private final boolean strict;

    private Tolerance(BigDecimal amount, boolean percentage, boolean strict) {
        this.amount = amount;
        this.percentage = percentage;
        this.strict = strict;
    }

    /**
     * A tolerance that accepts {@code |actual - expected| <= tolerance}.
     *
     * @param tolerance the allowed difference
     * @return the tolerance
     * @throws IllegalArgumentException if {@code tolerance} is null or negative
     */
    public static Tolerance within(BigDecimal tolerance) {
        Args.notNull(tolerance, "tolerance");
        Args.check(tolerance.signum() >= 0, "tolerance must be a finite number >= 0 but was: " + tolerance);
        return new Tolerance(tolerance, false, false);
    }

    /**
     * A tolerance that accepts {@code |actual - expected| < tolerance}.
     *
     * @param tolerance the bound of the difference
     * @return the tolerance
     * @throws IllegalArgumentException if {@code tolerance} is null or not positive
     */
    public static Tolerance byLessThan(BigDecimal tolerance) {
        Args.notNull(tolerance, "tolerance");
        Args.check(tolerance.signum() > 0, "tolerance must be a finite number > 0 but was: " + tolerance);
        return new Tolerance(tolerance, false, true);
    }

    /**
     * A tolerance that accepts {@code |actual - expected| <= |expected| * percentage / 100}. With {@code expected}
     * zero only zero is close.
     *
     * @param percentage the allowed difference in percent of {@code expected}
     * @return the tolerance
     * @throws IllegalArgumentException if {@code percentage} is null or negative
     */
    public static Tolerance withinPercentage(BigDecimal percentage) {
        Args.notNull(percentage, "percentage");
        Args.check(percentage.signum() >= 0, "percentage must be a finite number >= 0 but was: " + percentage);
        return new Tolerance(percentage, true, false);
    }

    /**
     * Whether {@code actual} is close enough to {@code expected}.
     *
     * @param actual the actual value
     * @param expected the expected value
     * @return whether the difference is within this tolerance
     * @throws IllegalArgumentException if an argument is null
     */
    public boolean accepts(BigDecimal actual, BigDecimal expected) {
        Args.notNull(actual, "actual");
        Args.notNull(expected, "expected");
        BigDecimal difference = actual.subtract(expected).abs();
        BigDecimal allowed = percentage ? expected.abs().multiply(amount).movePointLeft(2) : amount;
        return strict ? difference.compareTo(allowed) < 0 : difference.compareTo(allowed) <= 0;
    }

    /**
     * Describes the tolerance as shown in failure messages: {@code 10}, {@code 5%} or {@code less than 10}.
     *
     * @return the description
     */
    @Override
    public String toString() {
        String text = Numbers.plain(amount) + (percentage ? "%" : "");
        return strict ? "less than " + text : text;
    }
}
