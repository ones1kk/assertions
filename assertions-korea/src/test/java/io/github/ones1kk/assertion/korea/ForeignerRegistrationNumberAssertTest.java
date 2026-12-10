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
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatForeignerRegistrationNumber;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ForeignerRegistrationNumberAssertTest {

    private static final String CODE = "korea.foreigner-registration-number.";

    @ParameterizedTest
    @ValueSource(strings = {"900101-5234569", "9001015234569", "850615-6123457", "050505-7123454", "010101-8123451"})
    void validNumbers(String value) {
        thatForeignerRegistrationNumber(value).isWellFormed().hasValidBirthDate().isValid();
    }

    @ParameterizedTest
    @ValueSource(strings = {"900101-1234568", "000229-3456781", "900101-9234567", "900101-0234567"})
    void nationalOrUnknownSeventhDigits(String value) {
        assertFailsWithCode(CODE + "seventh-digit", () -> thatForeignerRegistrationNumber(value).isValid());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "900101-523456", "900101_5234569", "900101-52345690"})
    void malformedNumbers(String value) {
        assertFailsWithCode(CODE + "format", () -> thatForeignerRegistrationNumber(value).isWellFormed());
        assertFailsWithCode(CODE + "format", () -> thatForeignerRegistrationNumber(value).isValid());
        assertFailsWithCode(CODE + "format", () -> thatForeignerRegistrationNumber(value).hasValidChecksum());
    }

    @Test
    void impossibleBirthDates() {
        // 1900 is not a leap year; 2000 is
        assertFailsWithCode(CODE + "birth-date", () -> thatForeignerRegistrationNumber("000229-5234567").isValid());
        thatForeignerRegistrationNumber("000229-7234567").isValid();
        assertFailsWithCode(CODE + "birth-date", () -> thatForeignerRegistrationNumber("901232-6234567").isValid());
    }

    @Test
    void checksum() {
        thatForeignerRegistrationNumber("900101-5234569").hasValidChecksum();
        thatForeignerRegistrationNumber("900101-5234561").hasValidChecksum();
        assertFails(CODE + "checksum", """
                expected the last digit to be the check digit
                but was: "900101-5******\"""", () -> thatForeignerRegistrationNumber("900101-5234560").hasValidChecksum());
    }

    @Test
    void messages() {
        assertFails(CODE + "seventh-digit", """
                expected a seventh digit from 5 to 8
                but was: "900101-1******\"""", () -> thatForeignerRegistrationNumber("900101-1234568").isValid());
        assertFails(CODE + "format", """
                expected a foreigner registration number: 13 digits, with or without a hyphen after the sixth
                but was: null""", () -> thatForeignerRegistrationNumber(null).isValid());
        assertFails(CODE + "birth-date", """
                expected the first six digits to be a real date of birth (YYMMDD)
                but was: "901232-6******\"""", () -> thatForeignerRegistrationNumber("901232-6234567").isValid());
    }
}
