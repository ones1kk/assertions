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

import org.jspecify.annotations.Nullable;

/**
 * Entry point for the checks on Korean values. Each method creates the assert for one kind of value; the asserts also
 * have every text check of {@code StringAssert}.
 *
 * <pre>{@code
 * import static io.github.ones1kk.assertion.korea.KoreaAsserts.*;
 *
 * thatResidentRegistrationNumber(request.rrn()).isValid();
 * thatBusinessRegistrationNumber(company.brn()).isValid();
 * thatPhoneNumber(user.phone()).isMobile();
 * }</pre>
 *
 * <p>In a collecting block, pass the constructor as the factory:
 * {@code v.that(request.rrn(), ResidentRegistrationNumberAssert::new).isValid()}.
 */
public final class KoreaAsserts {

    private KoreaAsserts() {
    }

    /**
     * Creates an assert on a resident registration number (주민등록번호).
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static ResidentRegistrationNumberAssert thatResidentRegistrationNumber(@Nullable String actual) {
        return new ResidentRegistrationNumberAssert(actual);
    }

    /**
     * Creates an assert on a foreigner registration number (외국인등록번호).
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static ForeignerRegistrationNumberAssert thatForeignerRegistrationNumber(@Nullable String actual) {
        return new ForeignerRegistrationNumberAssert(actual);
    }

    /**
     * Creates an assert on a business registration number (사업자등록번호).
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static BusinessRegistrationNumberAssert thatBusinessRegistrationNumber(@Nullable String actual) {
        return new BusinessRegistrationNumberAssert(actual);
    }

    /**
     * Creates an assert on a corporate registration number (법인등록번호).
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static CorporateRegistrationNumberAssert thatCorporateRegistrationNumber(@Nullable String actual) {
        return new CorporateRegistrationNumberAssert(actual);
    }

    /**
     * Creates an assert on a phone number.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static PhoneNumberAssert thatPhoneNumber(@Nullable String actual) {
        return new PhoneNumberAssert(actual);
    }

    /**
     * Creates an assert on a postal code (우편번호).
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static PostalCodeAssert thatPostalCode(@Nullable String actual) {
        return new PostalCodeAssert(actual);
    }

    /**
     * Creates an assert on Hangul text.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static HangulAssert thatHangul(@Nullable String actual) {
        return new HangulAssert(actual);
    }
}
