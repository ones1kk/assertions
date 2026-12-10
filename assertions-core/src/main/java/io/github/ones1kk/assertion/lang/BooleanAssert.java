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
package io.github.ones1kk.assertion.lang;

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.message.Fact;
import org.jspecify.annotations.Nullable;

/** Assertions on {@code boolean} and {@code Boolean} values. */
public final class BooleanAssert extends AbstractAssert<BooleanAssert, Boolean> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code BooleanAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public BooleanAssert(@Nullable Boolean actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value is {@code true}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or {@code false}
     */
    public BooleanAssert isTrue() {
        Boolean b = actual;
        if (b != null && b) {
            return self();
        }
        return fail(Fact.of("expected", true));
    }

    /**
     * Verifies that the actual value is {@code false}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or {@code true}
     */
    public BooleanAssert isFalse() {
        Boolean b = actual;
        if (b != null && !b) {
            return self();
        }
        return fail(Fact.of("expected", false));
    }
}
