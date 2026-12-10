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

/**
 * Hangul character classes and initial-consonant (초성, choseong) extraction, following the Unicode Hangul blocks and
 * the syllable composition of the Unicode Standard, section 3.12.
 *
 * <ul>
 *   <li>A <em>syllable</em> is a precomposed Hangul syllable, U+AC00 to U+D7A3 (가 to 힣), 11,172 characters.</li>
 *   <li>A <em>compatibility jamo</em> is a letter of the Hangul Compatibility Jamo block, U+3131 to U+318E (ㄱ to ㆎ):
 *   the jamo typed on a keyboard.</li>
 *   <li>A <em>choseong</em> is one of the 19 compatibility jamo that can begin a syllable:
 *   ㄱ ㄲ ㄴ ㄷ ㄸ ㄹ ㅁ ㅂ ㅃ ㅅ ㅆ ㅇ ㅈ ㅉ ㅊ ㅋ ㅌ ㅍ ㅎ.</li>
 * </ul>
 *
 * <p>Conjoining jamo (U+1100 to U+11FF) and the extended jamo blocks are not syllables or compatibility jamo here; a
 * text in decomposed form (NFD) should be composed ({@code java.text.Normalizer}, NFC) first.
 */
public final class Hangul {

    private static final char FIRST_SYLLABLE = '가';

    private static final char LAST_SYLLABLE = '힣';

    private static final char FIRST_COMPATIBILITY_JAMO = 'ㄱ';

    private static final char LAST_COMPATIBILITY_JAMO = 'ㆎ';

    // 21 medial vowels times 28 finals (including none)
    private static final int SYLLABLES_PER_CHOSEONG = 588;

    // the 19 initial consonants in syllable order (U+1100 to U+1112), as compatibility jamo
    private static final String CHOSEONG = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ";

    private Hangul() {
    }

    /**
     * Returns whether {@code c} is a precomposed Hangul syllable, U+AC00 to U+D7A3.
     *
     * @param c the character
     * @return whether it is a syllable
     */
    public static boolean isSyllable(char c) {
        return c >= FIRST_SYLLABLE && c <= LAST_SYLLABLE;
    }

    /**
     * Returns whether {@code c} is a Hangul compatibility jamo, U+3131 to U+318E.
     *
     * @param c the character
     * @return whether it is a compatibility jamo
     */
    public static boolean isCompatibilityJamo(char c) {
        return c >= FIRST_COMPATIBILITY_JAMO && c <= LAST_COMPATIBILITY_JAMO;
    }

    /**
     * Returns whether {@code c} is one of the 19 compatibility jamo that begin a syllable.
     *
     * @param c the character
     * @return whether it is a choseong
     */
    public static boolean isChoseong(char c) {
        return CHOSEONG.indexOf(c) >= 0;
    }

    /**
     * Returns the choseong of each syllable of {@code text}; other characters are kept: {@code "한글 2.0"} becomes
     * {@code "ㅎㄱ 2.0"}.
     *
     * @param text the text
     * @return the text with each syllable replaced by its initial consonant
     * @throws IllegalArgumentException if {@code text} is null
     */
    public static String choseong(CharSequence text) {
        if (text == null) {
            throw new IllegalArgumentException("text must not be null");
        }
        StringBuilder result = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            result.append(choseongOf(text.charAt(i)));
        }
        return result.toString();
    }

    /**
     * Returns whether {@code query} occurs in {@code text}, where a choseong in the query matches a syllable that
     * begins with it (or the same choseong) and any other character matches only itself. This is the usual 초성 search:
     * {@code "ㅎㄱ"} and {@code "한ㄱ"} match {@code "대한민국 한글"}; the empty query matches every text.
     *
     * @param text the text to search
     * @param query the query, typically choseong only
     * @return whether the query occurs in the text
     * @throws IllegalArgumentException if {@code text} or {@code query} is null
     */
    public static boolean matchesChoseong(CharSequence text, CharSequence query) {
        if (text == null) {
            throw new IllegalArgumentException("text must not be null");
        }
        if (query == null) {
            throw new IllegalArgumentException("query must not be null");
        }
        int last = text.length() - query.length();
        for (int start = 0; start <= last; start++) {
            if (matchesAt(text, start, query)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesAt(CharSequence text, int start, CharSequence query) {
        for (int i = 0; i < query.length(); i++) {
            char q = query.charAt(i);
            char t = text.charAt(start + i);
            if (q != t && !(isChoseong(q) && choseongOf(t) == q)) {
                return false;
            }
        }
        return true;
    }

    private static char choseongOf(char c) {
        return isSyllable(c) ? CHOSEONG.charAt((c - FIRST_SYLLABLE) / SYLLABLES_PER_CHOSEONG) : c;
    }
}
