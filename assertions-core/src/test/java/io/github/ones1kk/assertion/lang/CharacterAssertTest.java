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
package io.github.ones1kk.assertion.lang;

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;

import org.junit.jupiter.api.Test;

class CharacterAssertTest {

    @Test
    void kinds() {
        that('a').isLowerCase().isNotUpperCase().isLetter().isNotDigit().isNotWhitespace();
        that(Character.valueOf('A')).isUpperCase().isNotLowerCase();
        that('1').isDigit().isNotLetter();
        that(' ').isWhitespace();
    }

    @Test
    void failures() {
        assertFails("""
                expected to be lower case
                but was: 'A'""", h -> h.on(that('A')).isLowerCase());
        assertFails("""
                expected not to be lower case
                but was: 'a'""", h -> h.on(that('a')).isNotLowerCase());
        assertFails("""
                expected to be upper case
                but was: 'a'""", h -> h.on(that('a')).isUpperCase());
        assertFails("""
                expected not to be upper case
                but was: 'A'""", h -> h.on(that('A')).isNotUpperCase());
        assertFails("""
                expected to be a letter
                but was: '1'""", h -> h.on(that('1')).isLetter());
        assertFails("""
                expected not to be a letter
                but was: 'a'""", h -> h.on(that('a')).isNotLetter());
        assertFails("""
                expected to be a digit
                but was: 'a'""", h -> h.on(that('a')).isDigit());
        assertFails("""
                expected not to be a digit
                but was: '1'""", h -> h.on(that('1')).isNotDigit());
        assertFails("""
                expected to be whitespace
                but was: 'a'""", h -> h.on(that('a')).isWhitespace());
        assertFails("""
                expected not to be whitespace
                but was: ' '""", h -> h.on(that(' ')).isNotWhitespace());
        assertFails("""
                expected to be a digit
                but was: null""", h -> h.on(that((Character) null)).isDigit());
    }

    @Test
    void ordering() {
        that('a').isLessThan('b').isBetween('a', 'z').isGreaterThanOrEqualTo('a');
        assertFails("""
                expected to be greater than: 'b'
                but was                    : 'a'""", h -> h.on(that('a')).isGreaterThan('b'));
    }
}
