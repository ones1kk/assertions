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

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.text.AbstractCharSequenceAssert;
import org.jspecify.annotations.Nullable;

/**
 * Checks on Hangul text. The character classes are those of {@link Hangul}: syllables U+AC00 to U+D7A3,
 * compatibility jamo U+3131 to U+318E, and the 19 choseong. A text in decomposed form (NFD) should be composed (NFC)
 * first.
 */
public final class HangulAssert extends AbstractCharSequenceAssert<HangulAssert, String> {

    private static final String CODE = "korea.hangul.";

    /**
     * Creates an assert object for {@code actual}. {@code KoreaAsserts.thatHangul(...)} is the usual way to create
     * one; the constructor serves as an {@code AssertFactory}, for example {@code HangulAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public HangulAssert(@Nullable String actual) {
        super(actual);
    }

    /**
     * Verifies that the actual text is not empty and every character is a precomposed syllable (가 to 힣). A space
     * fails. Error code {@code korea.hangul.syllables}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, empty or has another character
     */
    public HangulAssert containsOnlySyllables() {
        String a = actual;
        if (a != null && !a.isEmpty() && every(a, Kind.SYLLABLE)) {
            return self();
        }
        return failWithCode(CODE + "syllables", Fact.statement("expected only Hangul syllables (U+AC00 to U+D7A3)"));
    }

    /**
     * Verifies that the actual text is not empty and every character is a compatibility jamo (ㄱ, ㅏ, ...). Error code
     * {@code korea.hangul.jamo}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, empty or has another character
     */
    public HangulAssert containsOnlyJamo() {
        String a = actual;
        if (a != null && !a.isEmpty() && every(a, Kind.JAMO)) {
            return self();
        }
        return failWithCode(CODE + "jamo",
                Fact.statement("expected only Hangul compatibility jamo (U+3131 to U+318E)"));
    }

    /**
     * Verifies that the actual text is not empty and every character is one of the 19 choseong (ㄱ ㄲ ㄴ ... ㅎ). Error
     * code {@code korea.hangul.choseong}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, empty or has another character
     */
    public HangulAssert containsOnlyChoseong() {
        String a = actual;
        if (a != null && !a.isEmpty() && every(a, Kind.CHOSEONG)) {
            return self();
        }
        return failWithCode(CODE + "choseong", Fact.statement("expected only initial consonants (choseong)"));
    }

    /**
     * Verifies that the actual text has at least one syllable or compatibility jamo. Error code
     * {@code korea.hangul.contains}.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has no Hangul
     */
    public HangulAssert containsHangul() {
        String a = actual;
        if (a != null) {
            for (int i = 0; i < a.length(); i++) {
                char c = a.charAt(i);
                if (Hangul.isSyllable(c) || Hangul.isCompatibilityJamo(c)) {
                    return self();
                }
            }
        }
        return failWithCode(CODE + "contains", Fact.statement("expected to contain Hangul"));
    }

    /**
     * Verifies that {@code query} occurs in the actual text, a choseong in the query matching any syllable that begins
     * with it ({@link Hangul#matchesChoseong(CharSequence, CharSequence)}): {@code that("대한민국").matchesChoseong("ㅎㅁ")}
     * passes. Error code {@code korea.hangul.choseong-match}.
     *
     * @param query the query, typically choseong only
     * @return this assert
     * @throws AssertException if the actual value is null or the query does not occur in it
     * @throws IllegalArgumentException if {@code query} is null
     */
    public HangulAssert matchesChoseong(String query) {
        if (query == null) {
            throw new IllegalArgumentException("query must not be null");
        }
        String a = actual;
        if (a != null && Hangul.matchesChoseong(a, query)) {
            return self();
        }
        return failWithCode(CODE + "choseong-match", Fact.of("expected to match the choseong", query));
    }

    private static boolean every(String text, Kind kind) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean ok = switch (kind) {
                case SYLLABLE -> Hangul.isSyllable(c);
                case JAMO -> Hangul.isCompatibilityJamo(c);
                case CHOSEONG -> Hangul.isChoseong(c);
            };
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    private enum Kind {
        SYLLABLE,
        JAMO,
        CHOSEONG,
    }
}
