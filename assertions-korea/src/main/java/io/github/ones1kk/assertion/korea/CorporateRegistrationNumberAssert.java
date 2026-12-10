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
 * Checks on a corporate registration number (법인등록번호): 13 digits, written {@code 110111-1234567} or without the
 * hyphen. The digits are a registry office code (4), a kind of corporation (2), a serial number (6) and a check digit
 * (1).
 *
 * <p>Only the format is checked. The check digit formula is not confirmed by any source, so this class has no
 * checksum check. The number identifies a corporation and is shown unmasked in failure messages.
 */
public final class CorporateRegistrationNumberAssert
        extends AbstractCharSequenceAssert<CorporateRegistrationNumberAssert, String> {

    /**
     * Creates an assert object for {@code actual}. {@code KoreaAsserts.thatCorporateRegistrationNumber(...)} is the
     * usual way to create one; the constructor serves as an {@code AssertFactory}, for example
     * {@code CorporateRegistrationNumberAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public CorporateRegistrationNumberAssert(@Nullable String actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value is 13 ASCII digits, or 6 digits, a hyphen and 7 digits. Error code
     * {@code korea.corporate-registration-number.format}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has another format
     */
    public CorporateRegistrationNumberAssert isValid() {
        String a = actual;
        if (a != null && KoreaRules.isThirteenDigits(a)) {
            return self();
        }
        return failWithCode("korea.corporate-registration-number.format",
                Fact.statement("expected a corporate registration number: 13 digits, with or without a hyphen after"
                        + " the sixth"));
    }
}
