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
import io.github.ones1kk.assertion.message.Fact;
import java.time.LocalDateTime;
import java.util.Comparator;
import org.jspecify.annotations.Nullable;

/** Assertions on {@link LocalDateTime} values. */
public final class LocalDateTimeAssert extends AbstractTimeBasedAssert<LocalDateTimeAssert, LocalDateTime> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code LocalDateTimeAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public LocalDateTimeAssert(@Nullable LocalDateTime actual) {
        super(actual, Comparator.naturalOrder());
    }

    /**
     * Verifies that the actual value is in a leap year.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not in a leap year
     */
    public LocalDateTimeAssert isLeapYear() {
        return expect(a -> a.toLocalDate().isLeapYear(), Fact.statement("expected to be in a leap year"));
    }

    /**
     * Verifies that the actual value is not in a leap year.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or in a leap year
     */
    public LocalDateTimeAssert isNotLeapYear() {
        return expect(a -> !a.toLocalDate().isLeapYear(), Fact.statement("expected not to be in a leap year"));
    }
}
