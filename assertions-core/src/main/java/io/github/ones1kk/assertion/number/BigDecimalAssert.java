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
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

/**
 * Assertions on {@link BigDecimal} values. {@code isEqualTo} follows {@code BigDecimal.equals}, which compares the
 * scale; {@code isEqualByComparingTo} ignores it.
 */
public final class BigDecimalAssert extends AbstractNumberAssert<BigDecimalAssert, BigDecimal> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code BigDecimalAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public BigDecimalAssert(@Nullable BigDecimal actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value compares equal to {@code new BigDecimal(expected)}.
     *
     * @param expected the expected value as decimal text
     * @return this assert
     * @throws AssertException if the actual value is null or does not compare equal
     * @throws IllegalArgumentException if {@code expected} is null
     * @throws NumberFormatException if {@code expected} is not a decimal number
     */
    public BigDecimalAssert isEqualByComparingTo(String expected) {
        Args.notNull(expected, "expected");
        return isEqualByComparingTo(new BigDecimal(expected));
    }

    /**
     * Verifies that the actual value does not compare equal to {@code new BigDecimal(other)}.
     *
     * @param other the value as decimal text
     * @return this assert
     * @throws AssertException if the actual value is null or compares equal
     * @throws IllegalArgumentException if {@code other} is null
     * @throws NumberFormatException if {@code other} is not a decimal number
     */
    public BigDecimalAssert isNotEqualByComparingTo(String other) {
        Args.notNull(other, "other");
        return isNotEqualByComparingTo(new BigDecimal(other));
    }

    /**
     * Verifies that the actual value has the scale {@code expected}.
     *
     * @param expected the expected scale
     * @return this assert
     * @throws AssertException if the actual value is null or has another scale
     */
    public BigDecimalAssert hasScale(int expected) {
        return expectValue("scale", expected, BigDecimal::scale);
    }
}
