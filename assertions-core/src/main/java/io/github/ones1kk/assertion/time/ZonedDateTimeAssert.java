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

import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import org.jspecify.annotations.Nullable;

/** Assertions on {@link ZonedDateTime} values. */
public final class ZonedDateTimeAssert extends AbstractTimeBasedAssert<ZonedDateTimeAssert, ZonedDateTime> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code ZonedDateTimeAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public ZonedDateTimeAssert(@Nullable ZonedDateTime actual) {
        super(actual, ChronoZonedDateTime.timeLineOrder());
    }
}
