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
package io.github.ones1kk.assertion.optional;

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class OptionalAssertTest {

    private static final Optional<String> NULL = null;

    @Test
    void presence() {
        that(Optional.of("a")).isPresent().hasValue("a").hasValueMatching(s -> s.length() == 1).hasValueSatisfying(s -> that(s).isEqualTo("a"));
        that(Optional.empty()).isEmpty();
        assertFails("""
                expected to be present
                but was: Optional.empty""", h -> h.on(that(Optional.empty())).isPresent());
        assertFails("""
                expected to be empty
                but was: Optional["a"]""", h -> h.on(that(Optional.of("a"))).isEmpty());
        assertFails("""
                expected to be present
                but was: null""", h -> h.on(that(NULL)).isPresent());
        assertFails("""
                expected to be empty
                but was: null""", h -> h.on(that(NULL)).isEmpty());
    }

    @Test
    void hasValue() {
        AssertException e = assertFails("""
                expected to have value: "b"
                but was               : Optional["a"]""", h -> h.on(that(Optional.of("a"))).hasValue("b"));
        assertEquals(List.of(new Failure.Detail("expected to have value", "\"b\""), new Failure.Detail("but was", "Optional[\"a\"]")),
                e.failure().details());
        assertFails("""
                expected to have value: "b"
                but was               : Optional.empty""", h -> h.on(that(Optional.<String>empty())).hasValue("b"));
        assertFails("""
                expected to have value: "b"
                but was               : null""", h -> h.on(that(NULL)).hasValue("b"));
        assertUsageError("expected must not be null", () -> that(NULL).hasValue(null));
    }

    @Test
    void conditions() {
        assertFails("""
                expected value to match the given condition
                but was: Optional["a"]""", h -> h.on(that(Optional.of("a"))).hasValueMatching(String::isEmpty));
        assertFails("""
                expected value to match the given condition
                but was: Optional.empty""", h -> h.on(that(Optional.<String>empty())).hasValueMatching(String::isEmpty));
        assertFails("""
                expected value to satisfy the given requirements
                value  : "a"
                  expected to be empty
                  but was: "a"
                but was: Optional["a"]""", h -> h.on(that(Optional.of("a"))).hasValueSatisfying(s -> that(s).isEmpty()));
        assertFails("""
                expected to be present
                but was: Optional.empty""", h -> h.on(that(Optional.<String>empty())).hasValueSatisfying(s -> that(s).isEmpty()));
        assertUsageError("condition must not be null", () -> that(NULL).hasValueMatching(null));
        assertUsageError("requirements must not be null", () -> that(NULL).hasValueSatisfying(null));
    }

    @Test
    void value() {
        that(Optional.of("a")).value().isEqualTo("a");
        that(Optional.of("abc")).value(Asserts::that).startsWith("ab");
        assertFails("""
                expected to be present
                but was: Optional.empty""", h -> h.on(that(Optional.<String>empty())).value().isEqualTo("a"));
        assertFails("""
                expected to start with: "x"
                but was               : "abc\"""", h -> h.on(that(Optional.of("abc"))).value(Asserts::that).startsWith("x"));
        assertUsageError("factory must not be null", () -> that(Optional.of("a")).value(null));
    }
}
