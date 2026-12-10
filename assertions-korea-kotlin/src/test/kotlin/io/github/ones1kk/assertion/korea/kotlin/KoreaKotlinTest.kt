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

import io.github.ones1kk.assertion.failure.ViolationsException
import io.github.ones1kk.assertion.kotlin.checkAll
import io.github.ones1kk.assertion.kotlin.collect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class KoreaKotlinTest {

    @Test
    fun validationExtensions() {
        val violations = collect {
            hangul("홍길동").containsOnlySyllables()
            hangul("hong").describedAs("name").containsHangul()
            hangul("가").containsOnlyJamo()
        }
        assertEquals(
            listOf("korea.hangul.contains", "korea.hangul.jamo"),
            violations.list().map { it.code() },
        )
        assertEquals("name", violations.list()[0].description())

        val e = assertThrows<ViolationsException> {
            checkAll { hangul("hong").describedAs("name").containsOnlySyllables() }
        }
        assertEquals("korea.hangul.syllables", e.failures().single().code())
    }
}
