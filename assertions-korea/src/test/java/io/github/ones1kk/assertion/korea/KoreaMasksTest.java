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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KoreaMasksTest {

    @ParameterizedTest
    @CsvSource({
        "900101-1234568, 900101-1******",
        "9001011234568, 900101-1******",
        "900101-5234569, 900101-5******",
        "900101-9234567, 900101-9******",
        "900101-12345, ******-*****",
        "9001011234, **********",
        "RRN 900101 1234568, RRN ****** *******",
        "abc, abc",
    })
    void registrationNumber(String value, String masked) {
        assertEquals(masked, KoreaMasks.registrationNumber(value));
    }

    @ParameterizedTest
    @CsvSource({
        "010-1234-5678, 010-****-5678",
        "01012345678, 010****5678",
        "011-123-4567, 011-***-4567",
        "02-123-4567, 02-***-4567",
        "0212345678, 02****5678",
        "031-1234-5678, 031-****-5678",
        "070-4123-4567, 070-****-4567",
        "1588-1234, 1588-1234",
        "050-1234-5678, ***-****-****",
        "+82 10 1234 5678, +** ** **** ****",
    })
    void phoneNumber(String value, String masked) {
        assertEquals(masked, KoreaMasks.phoneNumber(value));
    }

    @Test
    void nullIsAMistake() {
        assertEquals("value must not be null",
                assertThrows(IllegalArgumentException.class, () -> KoreaMasks.registrationNumber(null)).getMessage());
        assertEquals("value must not be null",
                assertThrows(IllegalArgumentException.class, () -> KoreaMasks.phoneNumber(null)).getMessage());
    }
}
