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
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** The snippets of README.md and README.ko.md, compiled and run. */
class ReadmeExamplesTest {

    data class Request(val rrn: String?, val brn: String?, val phone: String?, val name: String?)

    private val request = Request("900101-1234568", "123-45-67891", "010-1234-5678", "홍길동")

    @Test
    fun requireAValidValue() {
        val rrn: String = requireResidentRegistrationNumber(request.rrn)
        val brn: String = requireBusinessRegistrationNumber(request.brn) { hasValidChecksum() }
        val phone: String = requirePhoneNumber(request.phone) { isMobile() }
        assertEquals(listOf("900101-1234568", "123-45-67891", "010-1234-5678"), listOf(rrn, brn, phone))
        assertThrows<AssertException> { requirePhoneNumber("02-123-4567") { isMobile() } }
    }

    @Test
    fun askWithoutThrowing() {
        if (request.rrn.isValidResidentRegistrationNumber()) {
            println(request.rrn.length)   // smart cast to String
        }
    }

    @Test
    fun collectingBlock() {
        checkAll {
            residentRegistrationNumber(request.rrn).describedAs("rrn").isValid()
            phoneNumber(request.phone).describedAs("phone").isMobile()
            hangul(request.name).describedAs("name").containsOnlySyllables()
        }
        val bad = Request("900101-123", null, "02-123-4567", "hong")
        val e = assertThrows<ViolationsException> {
            checkAll {
                residentRegistrationNumber(bad.rrn).describedAs("rrn").isValid()
                phoneNumber(bad.phone).describedAs("phone").isMobile()
                hangul(bad.name).describedAs("name").containsOnlySyllables()
            }
        }
        assertEquals(listOf("rrn", "phone", "name"), e.failures().map { it.description() })
    }
}
