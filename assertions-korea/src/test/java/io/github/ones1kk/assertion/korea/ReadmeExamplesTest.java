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

import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatBusinessRegistrationNumber;
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatHangul;
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatPhoneNumber;
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatPostalCode;
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatResidentRegistrationNumber;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.ViolationsException;
import org.junit.jupiter.api.Test;

/** The snippets of README.md and README.ko.md, compiled and run. */
class ReadmeExamplesTest {

    record Request(String rrn, String phone) {
    }

    record Company(String brn) {
    }

    record User(String name, String phone) {
    }

    record Address(String zip) {
    }

    record Product(String name) {
    }

    private final Request request = new Request("900101-1234568", "010-1234-5678");

    private final Company company = new Company("123-45-67891");

    private final User user = new User("홍길동", "010-1234-5678");

    private final Address address = new Address("06236");

    @Test
    void quickStart() {
        thatResidentRegistrationNumber(request.rrn()).isValid();
        thatBusinessRegistrationNumber(company.brn()).isValid();
        thatPhoneNumber(user.phone()).isMobile();
        thatPostalCode(address.zip()).isValid();
        thatHangul(user.name()).containsOnlySyllables();
    }

    @Test
    void failure() {
        AssertException e = Failures.failure(() -> thatResidentRegistrationNumber("900230-1234567").isValid());
        assertEquals("""
                expected the first six digits to be a real date of birth (YYMMDD)
                but was: "900230-1******\"""", e.getMessage());
        assertEquals("korea.resident-registration-number.birth-date", e.failure().code());
    }

    @Test
    void collectingBlock() {
        Asserts.checkAll(v -> {
            v.that(request.rrn(), ResidentRegistrationNumberAssert::new).as("rrn").isValid();
            v.that(request.phone(), PhoneNumberAssert::new).as("phone").isMobile();
        });
        Request bad = new Request("900101-123", "02-123-4567");
        ViolationsException e = (ViolationsException) Asserts.catchThrowable(() -> Asserts.checkAll(v -> {
            v.that(bad.rrn(), ResidentRegistrationNumberAssert::new).as("rrn").isValid();
            v.that(bad.phone(), PhoneNumberAssert::new).as("phone").isMobile();
        }));
        assertEquals(2, e.failures().size());
    }

    @Test
    void masking() {
        assertEquals("900101-1******", KoreaMasks.registrationNumber("900101-1234568"));
        assertEquals("010-****-5678", KoreaMasks.phoneNumber("010-1234-5678"));
    }

    @Test
    void hangul() {
        assertEquals("ㅎㄱ 2.0", Hangul.choseong("한글 2.0"));
        assertTrue(Hangul.matchesChoseong("대한민국 한글", "ㅎㄱ"));
        Product product = new Product("대한민국 한글");
        String query = "ㅎㄱ";
        thatHangul(product.name()).matchesChoseong(query);
    }
}
