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
package io.github.ones1kk.assertion.text;

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.Asserts.thatCharSequence;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;

import java.nio.CharBuffer;
import org.junit.jupiter.api.Test;

class CharSequenceAssertTest {

    @Test
    void builders() {
        that(new StringBuilder("abc")).hasLength(3).startsWith("ab").isNotBlank();
        that(new StringBuffer("abc")).contains("b").endsWith("c");
        thatCharSequence(CharBuffer.wrap("abc")).hasLength(3).containsOnlyOnce("a");
        that((CharSequence) "abc").isNotEmpty().hasLength(3);
        assertFails("""
                expected to start with: "x"
                but was               : "abc\"""", h -> h.on(that(new StringBuilder("abc"))).startsWith("x"));
        assertFails("""
                expected length: 1
                actual length  : 3
                but was        : "abc\"""", h -> h.on(that(new StringBuffer("abc"))).hasLength(1));
        assertFails("""
                expected to be empty
                but was: null""", h -> h.on(that((StringBuilder) null)).isEmpty());
    }

    @Test
    void equalityIsByIdentityForBuilders() {
        assertFails("""
                expected (ignoring case): "ABD"
                but was                 : "abc\"""", h -> h.on(that(new StringBuilder("abc"))).isEqualToIgnoringCase("ABD"));
        that(new StringBuilder("abc")).isEqualToIgnoringCase("ABC");
    }
}
