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

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.ViolationsException;
import java.util.List;
import org.junit.jupiter.api.Test;

class KoreaInCoreTest {

    @Test
    void constructorsAreAssertFactories() {
        Asserts.that("홍길동", HangulAssert::new).containsOnlySyllables().hasLength(3);
    }

    @Test
    void collectingBlockKeepsCodesAndDescriptions() {
        List<Failure> failures = Asserts.collect(v -> {
            v.that("홍길동", HangulAssert::new).as("name").containsOnlySyllables();
            v.that("hong", HangulAssert::new).as("name").containsOnlySyllables();
            v.that("ㄱ", HangulAssert::new).withCode("name.hangul").containsOnlySyllables();
        }).list();

        assertEquals(2, failures.size());
        assertEquals("korea.hangul.syllables", failures.get(0).code());
        assertEquals("name", failures.get(0).description());
        assertEquals("name.hangul", failures.get(1).code());
    }

    @Test
    void checkAllThrowsOneExceptionWithEveryFailure() {
        ViolationsException e = (ViolationsException) Asserts.catchThrowable(() -> Asserts.checkAll(v -> {
            v.that("hong", HangulAssert::new).containsHangul();
            v.that("가", HangulAssert::new).containsOnlyJamo();
        }));
        assertEquals(List.of("korea.hangul.contains", "korea.hangul.jamo"),
                e.failures().stream().map(Failure::code).toList());
    }
}
