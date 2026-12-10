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
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatHangul;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.Normalizer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HangulTest {

    // ---- the character classes, checked against the Unicode data of the JDK ----

    @Test
    void syllablesAreTheAssignedCharactersOfTheSyllablesBlock() {
        for (int c = 0xAC00; c <= 0xD7AF; c++) {
            assertEquals(Character.isDefined(c), Hangul.isSyllable((char) c), Integer.toHexString(c));
        }
        assertFalse(Hangul.isSyllable('꯿'));
        assertEquals(11_172, 0xD7A3 - 0xAC00 + 1);
    }

    @Test
    void compatibilityJamoAreTheAssignedCharactersOfTheirBlock() {
        for (int c = 0x3130; c <= 0x318F; c++) {
            assertEquals(Character.isDefined(c), Hangul.isCompatibilityJamo((char) c), Integer.toHexString(c));
        }
        assertFalse(Hangul.isCompatibilityJamo('ᄀ'));
    }

    @Test
    void choseongAreTheCompatibilityFormsOfTheNineteenLeadingConsonants() {
        int count = 0;
        for (int c = 0x3131; c <= 0x318E; c++) {
            String decomposed = Normalizer.normalize(String.valueOf((char) c), Normalizer.Form.NFKD);
            char lead = decomposed.charAt(0);
            boolean leading = decomposed.length() == 1 && lead >= 0x1100 && lead <= 0x1112;
            assertEquals(leading, Hangul.isChoseong((char) c), Integer.toHexString(c));
            if (leading) {
                count++;
            }
        }
        assertEquals(19, count);
    }

    @Test
    void choseongOfEverySyllableMatchesItsCanonicalDecomposition() {
        for (char c = '가'; c <= '힣'; c++) {
            char lead = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD).charAt(0);
            String compatibility = Normalizer.normalize(Hangul.choseong(String.valueOf(c)), Normalizer.Form.NFKD);
            assertEquals(String.valueOf(lead), compatibility, Integer.toHexString(c));
        }
    }

    // ---- choseong ----

    @Test
    void choseongKeepsOtherCharacters() {
        assertEquals("ㅎㄱ 2.0", Hangul.choseong("한글 2.0"));
        assertEquals("ㄷㅎㅁㄱ", Hangul.choseong(new StringBuilder("대한민국")));
        assertEquals("", Hangul.choseong(""));
        assertEquals("ㄱㅏ", Hangul.choseong("ㄱㅏ"));
        assertThrows(IllegalArgumentException.class, () -> Hangul.choseong(null));
    }

    @Test
    void matchesChoseong() {
        assertTrue(Hangul.matchesChoseong("대한민국 한글", "ㅎㄱ"));
        assertTrue(Hangul.matchesChoseong("대한민국 한글", "한ㄱ"));
        assertTrue(Hangul.matchesChoseong("대한민국", "ㄷㅎㅁㄱ"));
        assertTrue(Hangul.matchesChoseong("대한민국", ""));
        assertTrue(Hangul.matchesChoseong("abc", "b"));
        assertTrue(Hangul.matchesChoseong("ㄱ", "ㄱ"));
        assertFalse(Hangul.matchesChoseong("대한민국", "ㄱㄷ"));
        assertFalse(Hangul.matchesChoseong("대한", "ㄷㅎㅁ"));
        assertFalse(Hangul.matchesChoseong("한", "ㅏ"));
        assertFalse(Hangul.matchesChoseong("대한", "대ㅎ민"));
        assertThrows(IllegalArgumentException.class, () -> Hangul.matchesChoseong(null, "a"));
        assertThrows(IllegalArgumentException.class, () -> Hangul.matchesChoseong("a", null));
    }

    // ---- HangulAssert ----

    @Test
    void containsOnlySyllables() {
        thatHangul("가힣한글").containsOnlySyllables();
        for (String value : new String[] {"", "한 글", "한글a", "ㄱ", "가"}) {
            assertFailsWithCode("korea.hangul.syllables", () -> thatHangul(value).containsOnlySyllables());
        }
        assertFails("korea.hangul.syllables", """
                expected only Hangul syllables (U+AC00 to U+D7A3)
                but was: "한 글\"""", () -> thatHangul("한 글").containsOnlySyllables());
        assertFailsWithCode("korea.hangul.syllables", () -> thatHangul(null).containsOnlySyllables());
    }

    @Test
    void containsOnlyJamo() {
        thatHangul("ㄱㅏㅎㆎ").containsOnlyJamo();
        for (String value : new String[] {"", "가", "ㄱ ", "ᄀ"}) {
            assertFailsWithCode("korea.hangul.jamo", () -> thatHangul(value).containsOnlyJamo());
        }
        assertFails("korea.hangul.jamo", """
                expected only Hangul compatibility jamo (U+3131 to U+318E)
                but was: "가\"""", () -> thatHangul("가").containsOnlyJamo());
    }

    @Test
    void containsOnlyChoseong() {
        thatHangul("ㄱㄲㅎ").containsOnlyChoseong();
        for (String value : new String[] {"", "ㅏ", "ㄳ", "가", "ㄱ "}) {
            assertFailsWithCode("korea.hangul.choseong", () -> thatHangul(value).containsOnlyChoseong());
        }
        assertFails("korea.hangul.choseong", """
                expected only initial consonants (choseong)
                but was: "ㄱㅏ\"""", () -> thatHangul("ㄱㅏ").containsOnlyChoseong());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc 한", "ㅋㅋ", "Seoul 서울"})
    void containsHangul(String value) {
        thatHangul(value).containsHangul();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "가"})
    void containsNoHangul(String value) {
        assertFailsWithCode("korea.hangul.contains", () -> thatHangul(value).containsHangul());
        assertFailsWithCode("korea.hangul.contains", () -> thatHangul(null).containsHangul());
    }

    @Test
    void matchesChoseongCheck() {
        thatHangul("대한민국").matchesChoseong("ㅎㅁ").matchesChoseong("");
        assertFails("korea.hangul.choseong-match", """
                expected to match the choseong: "ㄱㄷ"
                but was                       : "대한민국\"""", () -> thatHangul("대한민국").matchesChoseong("ㄱㄷ"));
        assertFailsWithCode("korea.hangul.choseong-match", () -> thatHangul(null).matchesChoseong("ㄱ"));
        assertThrows(IllegalArgumentException.class, () -> thatHangul("가").matchesChoseong(null));
    }
}
