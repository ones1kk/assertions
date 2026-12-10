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
package io.github.ones1kk.assertion.core;

import static io.github.ones1kk.assertion.core.Asserts.that;
import static io.github.ones1kk.assertion.core.TestSupport.assertFails;
import static io.github.ones1kk.assertion.core.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

class OptionalAssertTest {

    private static final Optional<String> NULL = null;

    @Test
    void presence() {
        that(Optional.of("a")).isPresent().hasValue("a").hasValueMatching(s -> s.length() == 1).hasValueSatisfying(s -> that(s).isEqualTo("a"));
        that(Optional.empty()).isEmpty();
        assertFails("""
                expected to be present
                but was: Optional.empty""", h -> that(Optional.empty()).bind(h).isPresent());
        assertFails("""
                expected to be empty
                but was: Optional["a"]""", h -> that(Optional.of("a")).bind(h).isEmpty());
        assertFails("""
                expected to be present
                but was: null""", h -> that(NULL).bind(h).isPresent());
        assertFails("""
                expected to be empty
                but was: null""", h -> that(NULL).bind(h).isEmpty());
    }

    @Test
    void hasValue() {
        AssertionFailedError e = assertFails("""
                expected to have value: "b"
                but was               : Optional["a"]""", h -> that(Optional.of("a")).bind(h).hasValue("b"));
        assertEquals("\"b\"", e.getExpected().getStringRepresentation());
        assertEquals("\"a\"", e.getActual().getStringRepresentation());
        assertFails("""
                expected to have value: "b"
                but was               : Optional.empty""", h -> that(Optional.<String>empty()).bind(h).hasValue("b"));
        assertFails("""
                expected to have value: "b"
                but was               : null""", h -> that(NULL).bind(h).hasValue("b"));
        assertUsageError("expected must not be null", () -> that(NULL).hasValue(null));
    }

    @Test
    void conditions() {
        assertFails("""
                expected value to match the given condition
                but was: Optional["a"]""", h -> that(Optional.of("a")).bind(h).hasValueMatching(String::isEmpty));
        assertFails("""
                expected value to match the given condition
                but was: Optional.empty""", h -> that(Optional.<String>empty()).bind(h).hasValueMatching(String::isEmpty));
        assertFails("""
                expected value to satisfy the given requirements
                value  : "a"
                  expected to be empty
                  but was: "a"
                but was: Optional["a"]""", h -> that(Optional.of("a")).bind(h).hasValueSatisfying(s -> that(s).isEmpty()));
        assertFails("""
                expected to be present
                but was: Optional.empty""", h -> that(Optional.<String>empty()).bind(h).hasValueSatisfying(s -> that(s).isEmpty()));
        assertUsageError("condition must not be null", () -> that(NULL).hasValueMatching(null));
        assertUsageError("requirements must not be null", () -> that(NULL).hasValueSatisfying(null));
    }

    @Test
    void value() {
        that(Optional.of("a")).value().isEqualTo("a");
        that(Optional.of("abc")).value(Asserts::that).startsWith("ab");
        assertFails("""
                expected to be present
                but was: Optional.empty""", h -> that(Optional.<String>empty()).bind(h).value().isEqualTo("a"));
        assertFails("""
                expected to start with: "x"
                but was               : "abc\"""", h -> that(Optional.of("abc")).bind(h).value(Asserts::that).startsWith("x"));
        assertUsageError("factory must not be null", () -> that(Optional.of("a")).value(null));
    }
}
