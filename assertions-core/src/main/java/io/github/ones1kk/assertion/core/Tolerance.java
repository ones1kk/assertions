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

import java.math.BigDecimal;

/**
 * How far apart two numbers may be. Created by {@code Asserts.within}, {@code Asserts.byLessThan} and
 * {@code Asserts.withinPercentage}.
 */
public final class Tolerance {

    private final BigDecimal amount;

    private final boolean percentage;

    private final boolean strict;

    Tolerance(BigDecimal amount, boolean percentage, boolean strict) {
        this.amount = amount;
        this.percentage = percentage;
        this.strict = strict;
    }

    /** Whether {@code actual} is close enough to {@code expected}; finite values only. */
    boolean accepts(BigDecimal actual, BigDecimal expected) {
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
