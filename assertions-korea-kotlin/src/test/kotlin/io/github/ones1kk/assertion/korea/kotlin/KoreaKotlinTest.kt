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
package io.github.ones1kk.assertion.korea.kotlin

import io.github.ones1kk.assertion.failure.AssertException
import io.github.ones1kk.assertion.failure.ViolationsException
import io.github.ones1kk.assertion.kotlin.checkAll
import io.github.ones1kk.assertion.kotlin.collect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class KoreaKotlinTest {

    @Test
    fun requireFunctionsReturnTheValueAsNonNull() {
        val rrn: String? = "900101-1234568"
        val checked: String = requireResidentRegistrationNumber(rrn) { hasValidChecksum() }
        assertEquals(rrn.length, checked.length)
        assertEquals("900101-5234569", requireForeignerRegistrationNumber("900101-5234569"))
        assertEquals("123-45-67891", requireBusinessRegistrationNumber("123-45-67891") { hasValidChecksum() })
        assertEquals("110111-1234567", requireCorporateRegistrationNumber("110111-1234567"))
        assertEquals("010-1234-5678", requirePhoneNumber("010-1234-5678") { isMobile() })
        assertEquals("06236", requirePostalCode("06236"))
    }

    @Test
    fun requireFunctionsFailWithTheCodeOfTheRule() {
        val e = assertThrows<AssertException> { requireResidentRegistrationNumber("900230-1234567") }
        assertEquals("korea.resident-registration-number.birth-date", e.failure().code())
        assertEquals("expected the first six digits to be a real date of birth (YYMMDD)\nbut was: \"900230-1******\"",
            e.message)
        assertEquals("korea.foreigner-registration-number.seventh-digit",
            assertThrows<AssertException> { requireForeignerRegistrationNumber("900101-1234568") }.failure().code())
        assertEquals("korea.business-registration-number.format",
            assertThrows<AssertException> { requireBusinessRegistrationNumber(null) }.failure().code())
        assertEquals("korea.corporate-registration-number.format",
            assertThrows<AssertException> { requireCorporateRegistrationNumber("1") }.failure().code())
        assertEquals("korea.phone-number.mobile",
            assertThrows<AssertException> { requirePhoneNumber("02-123-4567") { isMobile() } }.failure().code())
        assertEquals("korea.postal-code.format",
            assertThrows<AssertException> { requirePostalCode("135-080") }.failure().code())
    }

    @Test
    fun predicates() {
        val rrn: String? = "900101-1234568"
        if (rrn.isValidResidentRegistrationNumber()) {
            // smart cast by the contract
            assertEquals(14, rrn.length)
        }
        assertFalse("900230-1234567".isValidResidentRegistrationNumber())
        assertFalse((null as String?).isValidResidentRegistrationNumber())
        assertTrue("900101-5234569".isValidForeignerRegistrationNumber())
        assertFalse("900101-1234568".isValidForeignerRegistrationNumber())
        assertTrue("1234567891".isValidBusinessRegistrationNumber())
        assertFalse("123456789".isValidBusinessRegistrationNumber())
        assertTrue("1101111234567".isValidCorporateRegistrationNumber())
        assertFalse("110111-123456".isValidCorporateRegistrationNumber())
        assertTrue("1588-1234".isValidPhoneNumber())
        assertFalse("050-1234-5678".isValidPhoneNumber())
        assertTrue("06236".isValidPostalCode())
        assertFalse("0623".isValidPostalCode())
    }

    @Test
    fun validationExtensions() {
        val violations = collect {
            residentRegistrationNumber("900101-1234568").isValid()
            foreignerRegistrationNumber("900101-1234568").isValid()
            businessRegistrationNumber("123-45-67890").isValid().hasValidChecksum()
            corporateRegistrationNumber("110111-1234567").isValid()
            phoneNumber("010-1234-5678").describedAs("phone").isLandline()
            postalCode("06236").isValid()
            hangul("홍길동").containsOnlySyllables()
        }
        assertEquals(
            listOf(
                "korea.foreigner-registration-number.seventh-digit",
                "korea.business-registration-number.checksum",
                "korea.phone-number.landline",
            ),
            violations.list().map { it.code() },
        )
        assertEquals("phone", violations.list()[2].description())

        val e = assertThrows<ViolationsException> {
            checkAll { hangul("hong").describedAs("name").containsOnlySyllables() }
        }
        assertEquals("korea.hangul.syllables", e.failures().single().code())
    }
}
