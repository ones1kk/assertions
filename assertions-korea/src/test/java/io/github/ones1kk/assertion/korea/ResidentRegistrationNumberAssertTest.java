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
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatResidentRegistrationNumber;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ResidentRegistrationNumberAssertTest {

    private static final String CODE = "korea.resident-registration-number.";

    @ParameterizedTest
    @ValueSource(strings = {
        "900101-1234568", "9001011234568", "000229-3456781", "991231-2234561", "900101-5234569", "050505-7123454",
        // the check digit is not part of isValid
        "900101-1234567",
    })
    void validNumbers(String value) {
        thatResidentRegistrationNumber(value).isWellFormed().hasValidBirthDate().isValid();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "", "900101-123456", "900101-12345678", "90010-11234567", "900101 1234567", "900101--234567", "9001011-234567",
        "900101-123456a", "９００１０１-１２３４５６７", "٩٠٠١٠١-١٢٣٤٥٦٧",
    })
    void malformedNumbers(String value) {
        assertFailsWithCode(CODE + "format", () -> thatResidentRegistrationNumber(value).isWellFormed());
        assertFailsWithCode(CODE + "format", () -> thatResidentRegistrationNumber(value).isValid());
        assertFailsWithCode(CODE + "format", () -> thatResidentRegistrationNumber(value).hasValidBirthDate());
        assertFailsWithCode(CODE + "format", () -> thatResidentRegistrationNumber(value).hasValidChecksum());
    }

    @ParameterizedTest
    @ValueSource(strings = {"900101-9234567", "900101-0234567"})
    void seventhDigitNineOrZeroIsRejected(String value) {
        thatResidentRegistrationNumber(value).isWellFormed();
        assertFailsWithCode(CODE + "seventh-digit", () -> thatResidentRegistrationNumber(value).isValid());
        assertFailsWithCode(CODE + "seventh-digit", () -> thatResidentRegistrationNumber(value).hasValidBirthDate());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        // February 29 of 1900 (not a leap year) and of 2001
        "000229-1234567", "010229-3234567",
        "900230-1234567", "900431-1234567", "901301-1234567", "900001-1234567", "900100-1234567", "900132-2234567",
    })
    void impossibleBirthDates(String value) {
        assertFailsWithCode(CODE + "birth-date", () -> thatResidentRegistrationNumber(value).isValid());
    }

    @Test
    void checksumIsASeparateCheck() {
        thatResidentRegistrationNumber("900101-1234568").hasValidChecksum();
        thatResidentRegistrationNumber("000229-3456781").hasValidChecksum();
        // foreigner digits use the foreigner formula: c or (c + 2) % 10
        thatResidentRegistrationNumber("900101-5234569").hasValidChecksum();
        thatResidentRegistrationNumber("900101-5234561").hasValidChecksum();
        assertFailsWithCode(CODE + "checksum", () -> thatResidentRegistrationNumber("900101-1234567").hasValidChecksum());
        assertFailsWithCode(CODE + "checksum", () -> thatResidentRegistrationNumber("900101-5234560").hasValidChecksum());
    }

    @Test
    void messagesShowTheMaskedNumber() {
        assertFails(CODE + "format", """
                expected a resident registration number: 13 digits, with or without a hyphen after the sixth
                but was: "******-*****\"""", () -> thatResidentRegistrationNumber("900101-12345").isValid());
        assertFails(CODE + "seventh-digit", """
                expected a seventh digit from 1 to 8
                but was: "900101-9******\"""", () -> thatResidentRegistrationNumber("9001019234567").isValid());
        assertFails(CODE + "birth-date", """
                expected the first six digits to be a real date of birth (YYMMDD)
                but was: "900230-1******\"""", () -> thatResidentRegistrationNumber("900230-1234567").isValid());
        assertFails(CODE + "checksum", """
                expected the last digit to be the check digit
                but was: "900101-1******\"""",
                () -> thatResidentRegistrationNumber("900101-1234567").hasValidChecksum());
        assertFails(CODE + "format", """
                expected a resident registration number: 13 digits, with or without a hyphen after the sixth
                but was: null""", () -> thatResidentRegistrationNumber(null).isValid());
    }

    @Test
    void textChecksShowTheMaskedNumberToo() {
        assertFails(null, """
                expected to start with: "8"
                but was               : "900101-1******\"""", () -> thatResidentRegistrationNumber("900101-1234568").startsWith("8"));
    }

    @Test
    void theChainCodeReplacesTheDefaultCode() {
        assertFailsWithCode("signup.rrn",
                () -> thatResidentRegistrationNumber("x").withCode("signup.rrn").isValid());
    }
}
