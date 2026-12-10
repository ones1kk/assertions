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
import java.time.LocalTime;
import java.util.Comparator;
import org.jspecify.annotations.Nullable;

/** Assertions on {@link LocalTime} values. */
public final class LocalTimeAssert extends AbstractTimeBasedAssert<LocalTimeAssert, LocalTime> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code LocalTimeAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public LocalTimeAssert(@Nullable LocalTime actual) {
        super(actual, Comparator.naturalOrder());
    }

    /**
     * Verifies that the actual value is {@link LocalTime#MIDNIGHT}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or another time
     */
    public LocalTimeAssert isMidnight() {
        return expect(t -> areEqual(t, LocalTime.MIDNIGHT), Fact.statement("expected to be midnight"));
    }

    /**
     * Verifies that the actual value is {@link LocalTime#NOON}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or another time
     */
    public LocalTimeAssert isNoon() {
        return expect(t -> areEqual(t, LocalTime.NOON), Fact.statement("expected to be noon"));
    }

    /**
     * Verifies that the actual value is before noon.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or noon or later
     */
    public LocalTimeAssert isBeforeNoon() {
        return expect(t -> t.isBefore(LocalTime.NOON), Fact.statement("expected to be before noon"));
    }

    /**
     * Verifies that the actual value is after noon.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or noon or earlier
     */
    public LocalTimeAssert isAfterNoon() {
        return expect(t -> t.isAfter(LocalTime.NOON), Fact.statement("expected to be after noon"));
    }
}
