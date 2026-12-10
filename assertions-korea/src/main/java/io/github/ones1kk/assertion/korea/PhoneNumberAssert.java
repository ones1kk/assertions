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
 * Checks on a Korean phone number, written with hyphens ({@code 010-1234-5678}) or as digits only
 * ({@code 01012345678}). No spaces, parentheses or country code.
 *
 * <p>The formats are the ones in common use; the numbering plan itself (전기통신번호관리세칙) was not read, so they
 * are de facto:
 *
 * <table>
 *   <caption>Accepted formats</caption>
 *   <tr><th>Kind</th><th>Prefix</th><th>Middle</th><th>Last</th></tr>
 *   <tr><td>mobile</td><td>010</td><td>4 digits</td><td>4 digits</td></tr>
 *   <tr><td>mobile, older numbers</td><td>011, 016, 017, 018, 019</td><td>3 or 4 digits</td><td>4 digits</td></tr>
 *   <tr><td>landline, Seoul</td><td>02</td><td>3 or 4 digits</td><td>4 digits</td></tr>
 *   <tr><td>landline</td><td>031 to 033, 041 to 044, 051 to 055, 061 to 064</td><td>3 or 4 digits</td>
 *   <td>4 digits</td></tr>
 *   <tr><td>internet phone</td><td>070</td><td>4 digits beginning with 4, 7 or 8</td><td>4 digits</td></tr>
 *   <tr><td>business number</td><td>15xx, 16xx, 18xx</td><td>none</td><td>4 digits</td></tr>
 * </table>
 *
 * <p>In failure messages the middle group is masked: {@code 010-****-5678} ({@link KoreaMasks#phoneNumber}).
 */
public final class PhoneNumberAssert extends AbstractCharSequenceAssert<PhoneNumberAssert, String> {

    private static final String CODE = "korea.phone-number.";

    /**
     * Creates an assert object for {@code actual}. {@code KoreaAsserts.thatPhoneNumber(...)} is the usual way to create
     * one; the constructor serves as an {@code AssertFactory}, for example {@code PhoneNumberAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public PhoneNumberAssert(@Nullable String actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value has one of the formats in the table of this class. Error code
     * {@code korea.phone-number.format}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has none of the formats
     */
    public PhoneNumberAssert isValid() {
        String a = actual;
        if (a != null && KoreaRules.phoneKind(a) != null) {
            return self();
        }
        return failWithCode(CODE + "format",
                Fact.statement("expected a phone number: mobile, landline with an area code, 070, or 15xx, 16xx,"
                        + " 18xx; with or without hyphens"));
    }

    /**
     * Verifies that the actual value is a mobile number: 010, or one of the older prefixes 011 and 016 to 019. Error
     * code {@code korea.phone-number.mobile}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not a mobile number
     */
    public PhoneNumberAssert isMobile() {
        String a = actual;
        if (a != null && KoreaRules.phoneKind(a) == KoreaRules.PhoneKind.MOBILE) {
            return self();
        }
        return failWithCode(CODE + "mobile",
                Fact.statement("expected a mobile phone number: 010, or 011, 016 to 019; with or without hyphens"));
    }

    /**
     * Verifies that the actual value is a landline number with an area code: 02, or 031 to 033, 041 to 044, 051 to
     * 055, 061 to 064. Error code {@code korea.phone-number.landline}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not a landline number
     */
    public PhoneNumberAssert isLandline() {
        String a = actual;
        if (a != null && KoreaRules.phoneKind(a) == KoreaRules.PhoneKind.LANDLINE) {
            return self();
        }
        return failWithCode(CODE + "landline",
                Fact.statement("expected a landline phone number with an area code; with or without hyphens"));
    }

    /**
     * Shows the value with its middle group masked: {@code 010-****-5678}.
     *
     * @return the masked value, or null
     */
    @Override
    protected @Nullable Object shownActual() {
        String a = actual;
        return a == null ? null : KoreaMasks.phoneNumber(a);
    }
}
