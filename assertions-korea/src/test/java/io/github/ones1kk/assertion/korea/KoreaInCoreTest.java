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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.ViolationsException;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The asserts of this module as factories of the core: {@code Asserts.that} and a collecting block. */
class KoreaInCoreTest {

    @Test
    void constructorsAreAssertFactories() {
        Asserts.that("900101-1234568", ResidentRegistrationNumberAssert::new).isValid().hasValidChecksum();
        Asserts.that("123-45-67891", BusinessRegistrationNumberAssert::new).isValid().hasValidChecksum();
        Asserts.that("06236", PostalCodeAssert::new).isValid().hasLength(5);
    }

    @Test
    void collectingBlockKeepsCodesAndMaskedValues() {
        List<Failure> failures = Asserts.collect(v -> {
            v.that("900230-1234567", ResidentRegistrationNumberAssert::new).as("rrn").isValid();
            v.that("900101-1234568", ResidentRegistrationNumberAssert::new).as("rrn").isValid();
            v.that("010-1234-567", PhoneNumberAssert::new).as("phone").isValid();
            v.that("123-45-67891", BusinessRegistrationNumberAssert::new).isValid();
            v.that("ㄱ", HangulAssert::new).withCode("name.hangul").containsOnlySyllables();
        }).list();

        assertEquals(3, failures.size());
        assertEquals("korea.resident-registration-number.birth-date", failures.get(0).code());
        assertEquals("rrn", failures.get(0).description());
        assertEquals("korea.phone-number.format", failures.get(1).code());
        assertEquals("name.hangul", failures.get(2).code());
        for (Failure failure : failures) {
            assertFalse(failure.message().contains("1234567"), failure.message());
            failure.details().forEach(d -> assertFalse(String.valueOf(d.value()).contains("1234567"), d.toString()));
        }
        assertTrue(failures.get(0).message().contains("900230-1******"));
    }

    @Test
    void checkAllThrowsOneExceptionWithEveryFailure() {
        ViolationsException e = (ViolationsException) Asserts.catchThrowable(() -> Asserts.checkAll(v -> {
            v.that("1234", PostalCodeAssert::new).isValid();
            v.that("x", CorporateRegistrationNumberAssert::new).isValid();
        }));
        assertEquals(List.of("korea.postal-code.format", "korea.corporate-registration-number.format"),
                e.failures().stream().map(Failure::code).toList());
    }
}
