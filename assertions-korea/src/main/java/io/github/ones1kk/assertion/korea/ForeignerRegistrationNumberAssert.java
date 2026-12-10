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
 * Checks on a foreigner registration number (외국인등록번호): {@code YYMMDD-GNNNNNN} like a resident registration
 * number, with a seventh digit {@code G} from 5 to 8: 5 and 6 for a foreigner born in the 1900s, 7 and 8 in the 2000s.
 *
 * <p>{@link #isValid()} is the check to use: the format, the seventh digit and the date of birth. The check digit is
 * a separate, unofficial check, {@link #hasValidChecksum()}.
 *
 * <p>In failure messages the value is masked as {@code 900101-5******} ({@link KoreaMasks#registrationNumber}).
 */
public final class ForeignerRegistrationNumberAssert
        extends AbstractCharSequenceAssert<ForeignerRegistrationNumberAssert, String> {

    private static final String CODE = "korea.foreigner-registration-number.";

    /**
     * Creates an assert object for {@code actual}. {@code KoreaAsserts.thatForeignerRegistrationNumber(...)} is the
     * usual way to create one; the constructor serves as an {@code AssertFactory}, for example
     * {@code ForeignerRegistrationNumberAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public ForeignerRegistrationNumberAssert(@Nullable String actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value has the format of a registration number: 13 ASCII digits, or 6 digits, a hyphen
     * and 7 digits. Error code {@code korea.foreigner-registration-number.format}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has another format
     */
    public ForeignerRegistrationNumberAssert isWellFormed() {
        String a = actual;
        if (a != null && KoreaRules.isThirteenDigits(a)) {
            return self();
        }
        return failFormat();
    }

    /**
     * Verifies that the first six digits are a real date of birth ({@code YYMMDD}) in the century the seventh digit
     * gives: 1900 for 5 and 6, 2000 for 7 and 8. Leap years count; a date in the future is not rejected. Error code
     * {@code korea.foreigner-registration-number.birth-date}, or the code of the format or the seventh digit when
     * those fail first.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, malformed, has a seventh digit other than 5 to 8 or no real
     *     date
     */
    public ForeignerRegistrationNumberAssert hasValidBirthDate() {
        String a = actual;
        if (a != null && KoreaRules.isThirteenDigits(a) && KoreaRules.isForeignerSeventhDigit(KoreaRules.digit(a, 6))
                && KoreaRules.hasRealBirthDate(a)) {
            return self();
        }
        return failFirstRule();
    }

    /**
     * Verifies the format ({@link #isWellFormed()}), a seventh digit from 5 to 8 and the date of birth
     * ({@link #hasValidBirthDate()}). The check digit is not checked. The error code is the one of the first rule that
     * fails: {@code format}, {@code seventh-digit} or {@code birth-date} after
     * {@code korea.foreigner-registration-number.}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or breaks one of the rules
     */
    public ForeignerRegistrationNumberAssert isValid() {
        return hasValidBirthDate();
    }

    /**
     * Verifies the check digit, the last digit, with the formula in common use: the first twelve digits are weighted
     * 2, 3, 4, 5, 6, 7, 8, 9, 2, 3, 4, 5, {@code c = (11 - sum % 11) % 10}, and the last digit is {@code c} or
     * {@code (c + 2) % 10}. Error code {@code korea.foreigner-registration-number.checksum}, or the format code for a
     * malformed value.
     *
     * <p><b>Unofficial.</b> The formula is not published by the government and a real number may fail it. Do not
     * reject a person for it; use {@link #isValid()} for that.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, malformed or fails the formula
     */
    public ForeignerRegistrationNumberAssert hasValidChecksum() {
        String a = actual;
        if (a == null || !KoreaRules.isThirteenDigits(a)) {
            return failFormat();
        }
        if (KoreaRules.hasForeignerCheckDigit(a)) {
            return self();
        }
        return failWithCode(CODE + "checksum", Fact.statement("expected the last digit to be the check digit"));
    }

    /**
     * Shows the value masked: {@code 900101-5******}.
     *
     * @return the masked value, or null
     */
    @Override
    protected @Nullable Object shownActual() {
        String a = actual;
        return a == null ? null : KoreaMasks.registrationNumber(a);
    }

    private ForeignerRegistrationNumberAssert failFirstRule() {
        String a = actual;
        if (a == null || !KoreaRules.isThirteenDigits(a)) {
            return failFormat();
        }
        if (!KoreaRules.isForeignerSeventhDigit(KoreaRules.digit(a, 6))) {
            return failWithCode(CODE + "seventh-digit", Fact.statement("expected a seventh digit from 5 to 8"));
        }
        return failWithCode(CODE + "birth-date",
                Fact.statement("expected the first six digits to be a real date of birth (YYMMDD)"));
    }

    private ForeignerRegistrationNumberAssert failFormat() {
        return failWithCode(CODE + "format",
                Fact.statement("expected a foreigner registration number: 13 digits, with or without a hyphen after"
                        + " the sixth"));
    }
}
