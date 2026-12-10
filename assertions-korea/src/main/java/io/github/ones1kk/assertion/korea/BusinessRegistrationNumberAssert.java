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
 * Checks on a business registration number (사업자등록번호): 10 digits, written {@code 123-45-67890} or without
 * hyphens.
 *
 * <p>{@link #isValid()} checks the format. The check digit is a separate, unofficial check,
 * {@link #hasValidChecksum()}. The number identifies a business and is shown unmasked in failure messages.
 */
public final class BusinessRegistrationNumberAssert
        extends AbstractCharSequenceAssert<BusinessRegistrationNumberAssert, String> {

    private static final String CODE = "korea.business-registration-number.";

    /**
     * Creates an assert object for {@code actual}. {@code KoreaAsserts.thatBusinessRegistrationNumber(...)} is the
     * usual way to create one; the constructor serves as an {@code AssertFactory}, for example
     * {@code BusinessRegistrationNumberAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public BusinessRegistrationNumberAssert(@Nullable String actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value is 10 ASCII digits, or 3, 2 and 5 digits separated by hyphens. Error code
     * {@code korea.business-registration-number.format}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has another format
     */
    public BusinessRegistrationNumberAssert isValid() {
        String a = actual;
        if (a != null && KoreaRules.isBusinessNumber(a)) {
            return self();
        }
        return failFormat();
    }

    /**
     * Verifies the check digit, the last digit, with the formula in common use: the first nine digits are weighted
     * 1, 3, 7, 1, 3, 7, 1, 3, 5, the tens digit of (ninth digit &times; 5) is added, and the check digit is
     * {@code (10 - sum % 10) % 10}. Error code {@code korea.business-registration-number.checksum}, or the format
     * code for a malformed value.
     *
     * <p><b>Unofficial.</b> The National Tax Service does not publish the formula; a real number may fail it. To know
     * whether a business is registered, ask the National Tax Service.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, malformed or fails the formula
     */
    public BusinessRegistrationNumberAssert hasValidChecksum() {
        String a = actual;
        if (a == null || !KoreaRules.isBusinessNumber(a)) {
            return failFormat();
        }
        if (KoreaRules.hasBusinessCheckDigit(a)) {
            return self();
        }
        return failWithCode(CODE + "checksum", Fact.statement("expected the last digit to be the check digit"));
    }

    private BusinessRegistrationNumberAssert failFormat() {
        return failWithCode(CODE + "format",
                Fact.statement("expected a business registration number: 10 digits, with or without hyphens as"
                        + " 3-2-5"));
    }
}
