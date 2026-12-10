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
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** The snippets of README.md and README.ko.md, compiled and run. */
class ReadmeExamplesTest {

    data class Request(val name: String?, val nickname: String?)

    private val request = Request("홍길동", "길동")

    @Test
    fun collectingBlock() {
        checkAll {
            hangul(request.name).describedAs("name").containsOnlySyllables()
            hangul(request.nickname).describedAs("nickname").containsHangul()
        }
        val bad = Request("hong", null)
        val e = assertThrows<ViolationsException> {
            checkAll {
                hangul(bad.name).describedAs("name").containsOnlySyllables()
                hangul(bad.nickname).describedAs("nickname").containsHangul()
            }
        }
        assertEquals(listOf("name", "nickname"), e.failures().map { it.description() })
    }
}
