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

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.message.Fact;
import org.jspecify.annotations.Nullable;

/** Assertions on {@code char} and {@code Character} values. */
public final class CharacterAssert extends AbstractComparableAssert<CharacterAssert, Character> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code CharacterAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public CharacterAssert(@Nullable Character actual) {
        super(actual);
    }

    /**
     * Verifies that the actual character is lower case ({@link Character#isLowerCase(char)}).
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not lower case
     */
    public CharacterAssert isLowerCase() {
        Character c = actual;
        if (c != null && Character.isLowerCase(c.charValue())) {
            return self();
        }
        return fail(Fact.statement("expected to be lower case"));
    }

    /**
     * Verifies that the actual character is not lower case.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or lower case
     */
    public CharacterAssert isNotLowerCase() {
        Character c = actual;
        if (c != null && !Character.isLowerCase(c.charValue())) {
            return self();
        }
        return fail(Fact.statement("expected not to be lower case"));
    }

    /**
     * Verifies that the actual character is upper case ({@link Character#isUpperCase(char)}).
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not upper case
     */
    public CharacterAssert isUpperCase() {
        Character c = actual;
        if (c != null && Character.isUpperCase(c.charValue())) {
            return self();
        }
        return fail(Fact.statement("expected to be upper case"));
    }

    /**
     * Verifies that the actual character is not upper case.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or upper case
     */
    public CharacterAssert isNotUpperCase() {
        Character c = actual;
        if (c != null && !Character.isUpperCase(c.charValue())) {
            return self();
        }
        return fail(Fact.statement("expected not to be upper case"));
    }

    /**
     * Verifies that the actual character is a letter ({@link Character#isLetter(char)}).
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not a letter
     */
    public CharacterAssert isLetter() {
        Character c = actual;
        if (c != null && Character.isLetter(c.charValue())) {
            return self();
        }
        return fail(Fact.statement("expected to be a letter"));
    }

    /**
     * Verifies that the actual character is not a letter.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or a letter
     */
    public CharacterAssert isNotLetter() {
        Character c = actual;
        if (c != null && !Character.isLetter(c.charValue())) {
            return self();
        }
        return fail(Fact.statement("expected not to be a letter"));
    }

    /**
     * Verifies that the actual character is a digit ({@link Character#isDigit(char)}).
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not a digit
     */
    public CharacterAssert isDigit() {
        Character c = actual;
        if (c != null && Character.isDigit(c.charValue())) {
            return self();
        }
        return fail(Fact.statement("expected to be a digit"));
    }

    /**
     * Verifies that the actual character is not a digit.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or a digit
     */
    public CharacterAssert isNotDigit() {
        Character c = actual;
        if (c != null && !Character.isDigit(c.charValue())) {
            return self();
        }
        return fail(Fact.statement("expected not to be a digit"));
    }

    /**
     * Verifies that the actual character is whitespace ({@link Character#isWhitespace(char)}).
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not whitespace
     */
    public CharacterAssert isWhitespace() {
        Character c = actual;
        if (c != null && Character.isWhitespace(c.charValue())) {
            return self();
        }
        return fail(Fact.statement("expected to be whitespace"));
    }

    /**
     * Verifies that the actual character is not whitespace.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or whitespace
     */
    public CharacterAssert isNotWhitespace() {
        Character c = actual;
        if (c != null && !Character.isWhitespace(c.charValue())) {
            return self();
        }
        return fail(Fact.statement("expected not to be whitespace"));
    }
}
