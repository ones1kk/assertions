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

import static io.github.ones1kk.assertion.korea.Failures.assertFails;
import static io.github.ones1kk.assertion.korea.Failures.assertFailsWithCode;
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatPhoneNumber;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PhoneNumberAssertTest {

    private static final String CODE = "korea.phone-number.";

    @ParameterizedTest
    @ValueSource(strings = {
        "010-1234-5678", "01012345678", "011-123-4567", "0111234567", "016-1234-5678", "019-123-4567", "01712345678",
    })
    void mobileNumbers(String value) {
        thatPhoneNumber(value).isValid().isMobile();
        assertFailsWithCode(CODE + "landline", () -> thatPhoneNumber(value).isLandline());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "02-123-4567", "02-1234-5678", "021234567", "0212345678", "031-123-4567", "033-1234-5678", "044-123-4567",
        "051-1234-5678", "055-123-4567", "061-123-4567", "064-1234-5678", "0641234567",
    })
    void landlineNumbers(String value) {
        thatPhoneNumber(value).isValid().isLandline();
        assertFailsWithCode(CODE + "mobile", () -> thatPhoneNumber(value).isMobile());
    }

    @ParameterizedTest
    @ValueSource(strings = {"070-4123-4567", "070-7123-4567", "07081234567", "1588-1234", "15881234", "1644-1234",
        "1899-1234"})
    void internetAndBusinessNumbers(String value) {
        thatPhoneNumber(value).isValid();
        assertFailsWithCode(CODE + "mobile", () -> thatPhoneNumber(value).isMobile());
        assertFailsWithCode(CODE + "landline", () -> thatPhoneNumber(value).isLandline());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "", "-", "010", "010-123-4567", "0101234567", "010-12345-678", "010-1234-56789", "010--12345678",
        "010-1234-567-8", "0101234-5678", "010 1234 5678", "+82-10-1234-5678", "(02)123-4567", "02-12-3456",
        "02-12345-6789", "034-123-4567", "040-123-4567", "065-123-4567", "012-1234-5678", "015-123-4567",
        "070-1234-5678", "070-123-4567", "050-1234-5678", "1577-123", "1700-1234", "1588-12345", "15-881234",
        "1588--1234", "1-5881234", "21234567", "123456789",
    })
    void invalidNumbers(String value) {
        assertFailsWithCode(CODE + "format", () -> thatPhoneNumber(value).isValid());
    }

    @Test
    void messagesMaskTheMiddleGroup() {
        assertFails(CODE + "landline", """
                expected a landline phone number with an area code; with or without hyphens
                but was: "010-****-5678\"""", () -> thatPhoneNumber("010-1234-5678").isLandline());
        assertFails(CODE + "mobile", """
                expected a mobile phone number: 010, or 011, 016 to 019; with or without hyphens
                but was: "02****5678\"""", () -> thatPhoneNumber("0212345678").isMobile());
        assertFails(CODE + "format", """
                expected a phone number: mobile, landline with an area code, 070, or 15xx, 16xx, 18xx; with or \
                without hyphens
                but was: "***-****-****\"""", () -> thatPhoneNumber("050-1234-5678").isValid());
        assertFails(CODE + "format", """
                expected a phone number: mobile, landline with an area code, 070, or 15xx, 16xx, 18xx; with or \
                without hyphens
                but was: null""", () -> thatPhoneNumber(null).isValid());
    }
}
