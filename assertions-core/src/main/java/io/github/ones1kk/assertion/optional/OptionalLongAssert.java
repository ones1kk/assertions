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
package io.github.ones1kk.assertion.optional;

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.message.Fact;
import java.util.OptionalLong;
import org.jspecify.annotations.Nullable;

/** Assertions on {@link OptionalLong}s. */
public final class OptionalLongAssert extends AbstractAssert<OptionalLongAssert, OptionalLong> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code OptionalLongAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public OptionalLongAssert(@Nullable OptionalLong actual) {
        super(actual);
    }

    /**
     * Verifies that a value is present.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or empty
     */
    public OptionalLongAssert isPresent() {
        OptionalLong a = actual;
        if (a != null && a.isPresent()) {
            return self();
        }
        return fail(Fact.statement("expected to be present"));
    }

    /**
     * Verifies that no value is present.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or present
     */
    public OptionalLongAssert isEmpty() {
        OptionalLong a = actual;
        if (a != null && a.isEmpty()) {
            return self();
        }
        return fail(Fact.statement("expected to be empty"));
    }

    /**
     * Verifies that the value {@code expected} is present.
     *
     * @param expected the expected value
     * @return this assert
     * @throws AssertException if the actual value is null, empty or holds another value
     */
    public OptionalLongAssert hasValue(long expected) {
        OptionalLong a = actual;
        Fact expectation = Fact.of("expected to have value", expected);
        if (a == null || a.isEmpty()) {
            return fail(expectation);
        }
        long value = a.getAsLong();
        return value == expected ? self() : failComparing(expected, value, expectation);
    }
}
