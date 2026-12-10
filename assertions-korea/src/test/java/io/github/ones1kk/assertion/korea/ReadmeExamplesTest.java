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

import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatHangul;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.ViolationsException;
import org.junit.jupiter.api.Test;

class ReadmeExamplesTest {

    record User(String name, String nickname) {
    }

    record Product(String name) {
    }

    private final User user = new User("홍길동", "길동");

    @Test
    void quickStart() {
        thatHangul(user.name()).containsOnlySyllables();
    }

    @Test
    void failure() {
        AssertException e = Failures.failure(() -> thatHangul("hong").containsOnlySyllables());
        assertEquals("""
                expected only Hangul syllables (U+AC00 to U+D7A3)
                but was: "hong\"""", e.getMessage());
        assertEquals("korea.hangul.syllables", e.failure().code());
    }

    @Test
    void collectingBlock() {
        Asserts.checkAll(v -> {
            v.that(user.name(), HangulAssert::new).as("name").containsOnlySyllables();
            v.that(user.nickname(), HangulAssert::new).as("nickname").containsHangul();
        });
        User bad = new User("hong", "gildong");
        ViolationsException e = (ViolationsException) Asserts.catchThrowable(() -> Asserts.checkAll(v -> {
            v.that(bad.name(), HangulAssert::new).as("name").containsOnlySyllables();
            v.that(bad.nickname(), HangulAssert::new).as("nickname").containsHangul();
        }));
        assertEquals(2, e.failures().size());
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
