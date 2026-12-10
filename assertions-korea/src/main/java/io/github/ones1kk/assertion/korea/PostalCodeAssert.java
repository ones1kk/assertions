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
package io.github.ones1kk.assertion.korea;

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.text.AbstractCharSequenceAssert;
import org.jspecify.annotations.Nullable;

/**
 * Checks on a postal code (우편번호): the five-digit code (국가기초구역번호) in use since 2015-08-01. Only the format is
 * checked; whether a code is assigned is not.
 */
public final class PostalCodeAssert extends AbstractCharSequenceAssert<PostalCodeAssert, String> {

    /**
     * Creates an assert object for {@code actual}. {@code KoreaAsserts.thatPostalCode(...)} is the usual way to create
     * one; the constructor serves as an {@code AssertFactory}, for example {@code PostalCodeAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public PostalCodeAssert(@Nullable String actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value is five ASCII digits. The six-digit codes used before 2015-08-01 are rejected.
     * Error code {@code korea.postal-code.format}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not five digits
     */
    public PostalCodeAssert isValid() {
        String a = actual;
        if (a != null && KoreaRules.isPostalCode(a)) {
            return self();
        }
        return failWithCode("korea.postal-code.format", Fact.statement("expected a postal code of five digits"));
    }
}
