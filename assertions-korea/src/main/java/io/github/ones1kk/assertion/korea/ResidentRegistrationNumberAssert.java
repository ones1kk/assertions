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
 * Checks on a resident registration number (주민등록번호): {@code YYMMDD-GNNNNNN}, 13 digits with or without the
 * hyphen after the sixth. The seventh digit {@code G} gives the century of birth and whether the holder is a Korean
 * national (1 to 4) or a foreigner (5 to 8), so this class accepts foreigner registration numbers too;
 * {@link ForeignerRegistrationNumberAssert} accepts only those.
 *
 * <p>{@link #isValid()} is the check to use: the format, the seventh digit and the date of birth. The check digit is
 * a separate check, {@link #hasValidChecksum()}, because its formula is not published officially and numbers issued
 * since 2020-10-05 may not satisfy it.
 *
 * <p>In failure messages the value is masked as {@code 900101-1******} ({@link KoreaMasks#registrationNumber}).
 * Processing resident registration numbers is restricted by law (개인정보 보호법 제24조의2); this class checks the
 * value in memory and stores nothing.
 */
public final class ResidentRegistrationNumberAssert
        extends AbstractCharSequenceAssert<ResidentRegistrationNumberAssert, String> {

    private static final String CODE = "korea.resident-registration-number.";

    /**
     * Creates an assert object for {@code actual}. {@code KoreaAsserts.thatResidentRegistrationNumber(...)} is the
     * usual way to create one; the constructor serves as an {@code AssertFactory}, for example
     * {@code ResidentRegistrationNumberAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public ResidentRegistrationNumberAssert(@Nullable String actual) {
        super(actual);
    }

    /**
     * Verifies that the actual value has the format of a registration number: 13 ASCII digits, or 6 digits, a hyphen
     * and 7 digits. Error code {@code korea.resident-registration-number.format}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has another format
     */
    public ResidentRegistrationNumberAssert isWellFormed() {
        String a = actual;
        if (a != null && KoreaRules.isThirteenDigits(a)) {
            return self();
        }
        return failFormat();
    }

    /**
     * Verifies that the first six digits are a real date of birth ({@code YYMMDD}) in the century the seventh digit
     * gives: 1900 for 1, 2, 5 and 6; 2000 for 3, 4, 7 and 8. Leap years count; a date in the future is not rejected.
     * Error code {@code korea.resident-registration-number.birth-date}, or the code of {@link #isWellFormed()} or of
     * the seventh digit ({@link #isValid()}) when those fail first.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, malformed, has an unknown seventh digit or no real date
     */
    public ResidentRegistrationNumberAssert hasValidBirthDate() {
        String a = actual;
        if (a != null && KoreaRules.isThirteenDigits(a) && KoreaRules.hasRealBirthDate(a)) {
            return self();
        }
        return failFirstRule();
    }

    /**
     * Verifies the format ({@link #isWellFormed()}), a seventh digit from 1 to 8 and the date of birth
     * ({@link #hasValidBirthDate()}). The check digit is not checked. The error code is the one of the first rule that
     * fails: {@code format}, {@code seventh-digit} or {@code birth-date} after
     * {@code korea.resident-registration-number.}.
     *
     * <p>A seventh digit of 9 or 0 (born in the 1800s) is rejected: no current source confirms its use.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or breaks one of the rules
     */
    public ResidentRegistrationNumberAssert isValid() {
        return hasValidBirthDate();
    }

    /**
     * Verifies the check digit, the last digit, with the formula in common use: the first twelve digits are weighted
     * 2, 3, 4, 5, 6, 7, 8, 9, 2, 3, 4, 5, and the check digit is {@code (11 - sum % 11) % 10}. For a seventh digit
     * from 5 to 8 the foreigner formula of {@link ForeignerRegistrationNumberAssert#hasValidChecksum()} is used.
     * Error code {@code korea.resident-registration-number.checksum}, or the format code for a malformed value.
     *
     * <p><b>Unofficial.</b> The formula is not published by the government. Since 2020-10-05 the digits after the
     * seventh are assigned without the former area code, and it is not confirmed that the last digit of numbers issued
     * since then follows this formula: a real number may fail this check. Do not reject a person for it; use
     * {@link #isValid()} for that.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, malformed or fails the formula
     */
    public ResidentRegistrationNumberAssert hasValidChecksum() {
        String a = actual;
        if (a == null || !KoreaRules.isThirteenDigits(a)) {
            return failFormat();
        }
        if (KoreaRules.hasRegistrationCheckDigit(a)) {
            return self();
        }
        return failWithCode(CODE + "checksum", Fact.statement("expected the last digit to be the check digit"));
    }

    /**
     * Shows the value masked: {@code 900101-1******}.
     *
     * @return the masked value, or null
     */
    @Override
    protected @Nullable Object shownActual() {
        String a = actual;
        return a == null ? null : KoreaMasks.registrationNumber(a);
    }

    private ResidentRegistrationNumberAssert failFirstRule() {
        String a = actual;
        if (a == null || !KoreaRules.isThirteenDigits(a)) {
            return failFormat();
        }
        if (!KoreaRules.isKnownSeventhDigit(KoreaRules.digit(a, 6))) {
            return failWithCode(CODE + "seventh-digit", Fact.statement("expected a seventh digit from 1 to 8"));
        }
        return failWithCode(CODE + "birth-date",
                Fact.statement("expected the first six digits to be a real date of birth (YYMMDD)"));
    }

    private ResidentRegistrationNumberAssert failFormat() {
        return failWithCode(CODE + "format",
                Fact.statement("expected a resident registration number: 13 digits, with or without a hyphen after"
                        + " the sixth"));
    }
}
