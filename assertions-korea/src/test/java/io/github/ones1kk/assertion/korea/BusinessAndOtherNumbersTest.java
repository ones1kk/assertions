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
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatBusinessRegistrationNumber;
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatCorporateRegistrationNumber;
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatPostalCode;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BusinessAndOtherNumbersTest {

    @ParameterizedTest
    @ValueSource(strings = {"123-45-67891", "1234567891", "220-81-12341", "101-81-02033", "123-45-67890"})
    void businessNumberFormat(String value) {
        thatBusinessRegistrationNumber(value).isValid();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "", "123456789", "12345678901", "123-4567891", "12345-67891", "123-45-6789", "1234-5-67891", "123 45 67891",
        "123-45-6789a",
    })
    void malformedBusinessNumbers(String value) {
        assertFailsWithCode("korea.business-registration-number.format",
                () -> thatBusinessRegistrationNumber(value).isValid());
        assertFailsWithCode("korea.business-registration-number.format",
                () -> thatBusinessRegistrationNumber(value).hasValidChecksum());
    }

    @Test
    void businessChecksum() {
        // 1234567891: weighted sum 165, plus 9 * 5 / 10 = 4, 169; (10 - 9) % 10 = 1
        thatBusinessRegistrationNumber("123-45-67891").hasValidChecksum();
        thatBusinessRegistrationNumber("1234567891").hasValidChecksum();
        thatBusinessRegistrationNumber("220-81-12341").hasValidChecksum();
        thatBusinessRegistrationNumber("101-81-02033").hasValidChecksum();
        assertFails("korea.business-registration-number.checksum", """
                expected the last digit to be the check digit
                but was: "123-45-67890\"""", () -> thatBusinessRegistrationNumber("123-45-67890").hasValidChecksum());
    }

    @Test
    void businessMessages() {
        assertFails("korea.business-registration-number.format", """
                expected a business registration number: 10 digits, with or without hyphens as 3-2-5
                but was: null""", () -> thatBusinessRegistrationNumber(null).isValid());
    }

    @ParameterizedTest
    @ValueSource(strings = {"110111-1234567", "1101111234567", "000000-0000000"})
    void corporateNumberFormat(String value) {
        thatCorporateRegistrationNumber(value).isValid();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "110111-123456", "11011-11234567", "110111 1234567", "110111-123456x"})
    void malformedCorporateNumbers(String value) {
        assertFailsWithCode("korea.corporate-registration-number.format",
                () -> thatCorporateRegistrationNumber(value).isValid());
    }

    @Test
    void corporateMessage() {
        assertFails("korea.corporate-registration-number.format", """
                expected a corporate registration number: 13 digits, with or without a hyphen after the sixth
                but was: "11011\"""", () -> thatCorporateRegistrationNumber("11011").isValid());
    }

    @ParameterizedTest
    @ValueSource(strings = {"06236", "63309", "00000", "99999"})
    void postalCodes(String value) {
        thatPostalCode(value).isValid();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1234", "123456", "135-080", "1234a", "１２３４５"})
    void invalidPostalCodes(String value) {
        assertFailsWithCode("korea.postal-code.format", () -> thatPostalCode(value).isValid());
    }

    @Test
    void postalCodeMessage() {
        assertFails("korea.postal-code.format", """
                expected a postal code of five digits
                but was: "135-080\"""", () -> thatPostalCode("135-080").isValid());
        assertFails("korea.postal-code.format", """
                expected a postal code of five digits
                but was: null""", () -> thatPostalCode(null).isValid());
    }
}
