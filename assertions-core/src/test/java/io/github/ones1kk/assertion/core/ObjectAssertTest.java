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
import static io.github.ones1kk.assertion.core.Asserts.thatObject;
import static io.github.ones1kk.assertion.core.TestSupport.assertFails;
import static io.github.ones1kk.assertion.core.TestSupport.assertFailsMatching;
import static io.github.ones1kk.assertion.core.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

class ObjectAssertTest {

    record User(String name, int age) {
    }

    @Test
    void isNullAndIsNotNull() {
        thatObject(null).isNull();
        that(new User("a", 1)).isNotNull();
        assertFails("""
                expected: null
                but was : "a\"""", h -> thatObject("a").bind(h).isNull());
        assertFails("""
                expected not to be null
                but was: null""", h -> thatObject(null).bind(h).isNotNull());
    }

    @Test
    void isEqualToWithNulls() {
        thatObject(null).isEqualTo(null);
        assertFails("""
                expected: "a"
                but was : null""", h -> thatObject(null).bind(h).isEqualTo("a"));
        assertFails("""
                expected: null
                but was : "a\"""", h -> thatObject("a").bind(h).isEqualTo(null));
    }

    @Test
    void isEqualToComparesArraysByContent() {
        that(new int[] {1, 2}).isEqualTo(new int[] {1, 2});
        that(new String[][] {{"a"}, {"b"}}).isEqualTo(new String[][] {{"a"}, {"b"}});
        thatObject(new int[] {1}).isEqualTo(new int[] {1});
        assertFails("""
                expected: [2]
                but was : [1]""", h -> thatObject(new int[] {1}).bind(h).isEqualTo(new int[] {2}));
    }

    @Test
    void isEqualToCarriesExpectedAndActual() {
        AssertionFailedError e = assertFails("""
                expected: "abd"
                but was : "abc\"""", h -> thatObject("abc").bind(h).isEqualTo("abd"));
        assertEquals("\"abd\"", e.getExpected().getStringRepresentation());
        assertEquals("\"abc\"", e.getActual().getStringRepresentation());
    }

    @Test
    void isEqualToWithIdenticalRenderingShowsTypes() {
        AssertionFailedError e = assertFailsMatching("expected: 5 \\(java.lang.Short@[0-9a-f]+\\)\n"
                + "but was : 5 \\(java.lang.Integer@[0-9a-f]+\\)", h -> thatObject(5).bind(h).isEqualTo((short) 5));
        assertEquals("5", e.getExpected().getStringRepresentation());
        assertEquals(Short.class, e.getExpected().getValue().getClass());
        assertFailsMatching("expected: null\nbut was : \"x\" \\(java.lang.String@[0-9a-f]+\\)",
                h -> thatObject("x").bind(h).withRepresentation(v -> "\"x\"").isEqualTo(null));
    }

    @Test
    void isNotEqualTo() {
        thatObject(null).isNotEqualTo("a");
        thatObject("a").isNotEqualTo(null);
        assertFails("""
                expected not to be equal to: "a"
                but was                    : "a\"""", h -> thatObject("a").bind(h).isNotEqualTo("a"));
    }

    @Test
    void isSameAs() {
        String a = "a";
        thatObject(a).isSameAs(a);
        thatObject(null).isSameAs(null);
        assertFailsMatching("expected to be the same instance as: \"a\" \\(java.lang.String@[0-9a-f]+\\)\n"
                + "but was                            : \"a\" \\(java.lang.String@[0-9a-f]+\\)",
                h -> thatObject(new String("a")).bind(h).isSameAs(a));
        assertFailsMatching("expected to be the same instance as: \"a\" \\(java.lang.String@[0-9a-f]+\\)\n"
                + "but was                            : null", h -> thatObject(null).bind(h).isSameAs(a));
    }

    @Test
    void isNotSameAs() {
        thatObject(new String("a")).isNotSameAs("a");
        assertFails("""
                expected not to be the same instance as: "a"
                but was                                : "a\"""", h -> thatObject("a").bind(h).isNotSameAs("a"));
        assertFails("""
                expected not to be the same instance as: null
                but was                                : null""", h -> thatObject(null).bind(h).isNotSameAs(null));
    }

    @Test
    void isInAndIsNotIn() {
        thatObject("a").isIn("b", "a").isIn(List.of("a")).isNotIn("b", null).isNotIn(List.of());
        thatObject(null).isIn("a", null);
        assertFails("""
                expected to be one of: ["b", null]
                but was              : "a\"""", h -> thatObject("a").bind(h).isIn("b", null));
        assertFails("""
                expected to be one of: []
                but was              : "a\"""", h -> thatObject("a").bind(h).isIn(List.of()));
        assertFails("""
                expected not to be one of: ["a"]
                but was                  : "a\"""", h -> thatObject("a").bind(h).isNotIn("a"));
        assertFails("""
                expected not to be one of: ["a"]
                but was                  : "a\"""", h -> thatObject("a").bind(h).isNotIn(List.of("a")));
        assertUsageError("values must not be null", () -> thatObject(null).isIn((Object[]) null));
        assertUsageError("values must not be empty", () -> thatObject("a").isIn());
        assertUsageError("values must not be null", () -> thatObject("a").isIn((Iterable<?>) null));
        assertUsageError("values must not be empty", () -> thatObject("a").isNotIn());
        assertUsageError("values must not be null", () -> thatObject("a").isNotIn((Iterable<?>) null));
    }

    @Test
    void instanceOf() {
        thatObject("a").isInstanceOf(CharSequence.class).isNotInstanceOf(Integer.class)
                .isInstanceOfAny(Integer.class, String.class).isNotInstanceOfAny(Integer.class, Long.class)
                .isExactlyInstanceOf(String.class).isNotExactlyInstanceOf(CharSequence.class);
        assertFails("""
                expected to be an instance of: java.lang.String
                actual type                  : java.lang.Integer
                but was                      : 5""", h -> thatObject(5).bind(h).isInstanceOf(String.class));
        assertFails("""
                expected to be an instance of: java.lang.String
                but was                      : null""", h -> thatObject(null).bind(h).isInstanceOf(String.class));
        assertFails("""
                expected not to be an instance of: java.lang.Number
                actual type                      : java.lang.Integer
                but was                          : 5""", h -> thatObject(5).bind(h).isNotInstanceOf(Number.class));
        assertFails("""
                expected to be an instance of any of: [java.lang.String, java.lang.Long]
                actual type                         : java.lang.Integer
                but was                             : 5""", h -> thatObject(5).bind(h).isInstanceOfAny(String.class, Long.class));
        assertFails("""
                expected not to be an instance of any of: [java.lang.String, java.lang.Integer]
                actual type                             : java.lang.Integer
                but was                                 : 5""", h -> thatObject(5).bind(h).isNotInstanceOfAny(String.class, Integer.class));
        assertFails("""
                expected to be exactly an instance of: java.lang.Number
                actual type                          : java.lang.Integer
                but was                              : 5""", h -> thatObject(5).bind(h).isExactlyInstanceOf(Number.class));
        assertFails("""
                expected not to be exactly an instance of: java.lang.Integer
                actual type                              : java.lang.Integer
                but was                                  : 5""", h -> thatObject(5).bind(h).isNotExactlyInstanceOf(Integer.class));
        assertUsageError("type must not be null", () -> thatObject(null).isInstanceOf(null));
        assertUsageError("type must not be null", () -> thatObject(5).isNotInstanceOf(null));
        assertUsageError("types must not be null", () -> thatObject(5).isInstanceOfAny((Class<?>[]) null));
        assertUsageError("types must not be empty", () -> thatObject(5).isInstanceOfAny());
        assertUsageError("types must not contain null", () -> thatObject(5).isNotInstanceOfAny(String.class, null));
        assertUsageError("type must not be null", () -> thatObject(5).isExactlyInstanceOf(null));
        assertUsageError("type must not be null", () -> thatObject(5).isNotExactlyInstanceOf(null));
    }

    @Test
    void sameClass() {
        thatObject("a").hasSameClassAs("b").doesNotHaveSameClassAs(1);
        assertFails("""
                expected type: java.lang.String
                actual type  : java.lang.Integer
                but was      : 5""", h -> thatObject(5).bind(h).hasSameClassAs("b"));
        assertFails("""
                expected not to have the same type as: 6
                actual type                          : java.lang.Integer
                but was                              : 5""", h -> thatObject(5).bind(h).doesNotHaveSameClassAs(6));
        assertUsageError("other must not be null", () -> thatObject(null).hasSameClassAs(null));
        assertUsageError("other must not be null", () -> thatObject(5).doesNotHaveSameClassAs(null));
    }

    @Test
    void toStringAndHashCode() {
        thatObject(new User("k", 1)).hasToString("User[name=k, age=1]").doesNotHaveToString("x")
                .hasSameHashCodeAs(new User("k", 1));
        assertFails("""
                expected toString(): "x"
                actual toString()  : "5"
                but was            : 5""", h -> thatObject(5).bind(h).hasToString("x"));
        assertFails("""
                expected toString() not to be: "5"
                but was                      : 5""", h -> thatObject(5).bind(h).doesNotHaveToString("5"));
        assertFails("""
                expected hashCode: 6
                actual hashCode  : 5
                but was          : 5""", h -> thatObject(5).bind(h).hasSameHashCodeAs(6));
        assertUsageError("expected must not be null", () -> thatObject(null).hasToString(null));
        assertUsageError("other must not be null", () -> thatObject(5).doesNotHaveToString(null));
        assertUsageError("other must not be null", () -> thatObject(5).hasSameHashCodeAs(null));
    }

    @Test
    void matchesAndDoesNotMatch() {
        thatObject(5).matches(i -> i > 0).matches("positive", i -> i > 0).doesNotMatch(i -> i < 0).doesNotMatch("negative", i -> i < 0);
        assertFails("""
                expected to match the given condition
                but was: 5""", h -> thatObject(5).bind(h).matches(i -> i < 0));
        assertFails("""
                expected to match: negative
                but was          : 5""", h -> thatObject(5).bind(h).matches("negative", i -> i < 0));
        assertFails("""
                expected not to match the given condition
                but was: 5""", h -> thatObject(5).bind(h).doesNotMatch(i -> i > 0));
        assertFails("""
                expected not to match: positive
                but was              : 5""", h -> thatObject(5).bind(h).doesNotMatch("positive", i -> i > 0));
        assertFails("""
                expected to match the given condition
                but was: null""", h -> thatObject((Integer) null).bind(h).matches(i -> i > 0));
        assertUsageError("condition must not be null", () -> thatObject(null).matches(null));
        assertUsageError("description must not be null", () -> thatObject(5).matches(null, i -> true));
        assertUsageError("condition must not be null", () -> thatObject(5).matches("d", null));
        assertUsageError("condition must not be null", () -> thatObject(5).doesNotMatch(null));
        assertUsageError("description must not be null", () -> thatObject(5).doesNotMatch(null, i -> true));
        assertUsageError("condition must not be null", () -> thatObject(5).doesNotMatch("d", null));
    }

    @Test
    void satisfies() {
        User user = new User("k", 1);
        that(user).satisfies(u -> that(u.name()).isEqualTo("k"), u -> that(u.age()).isPositive());
        assertFails("""
                expected to be negative
                but was: 1""", h -> that(user).bind(h).satisfies(u -> that(u.name()).isEqualTo("k"), u -> that(u.age()).isNegative()));
        assertFails("""
                [user]
                expected to be negative
                but was: 1""", h -> that(user).bind(h).as("user").satisfies(u -> that(u.age()).isNegative()));
        AssertionFailedError e = assertFails("""
                [user]
                wrong name""", h -> that(user).bind(h).as("user").withFailMessage("wrong name").satisfies(u -> that(u.name()).isEqualTo("x")));
        assertEquals("\"x\"", e.getExpected().getStringRepresentation());
        assertEquals(AssertionFailedError.class, e.getCause().getClass());
        assertFails("""
                [user]
                plain""", h -> that(user).bind(h).as("user").satisfies(u -> {
                    throw new AssertionError("plain");
                }));
        assertFails("""
                expected not to be null
                but was: null""", h -> thatObject((User) null).bind(h).satisfies(u -> that(u.age()).isPositive()));
        RuntimeException wrapped = assertThrows(RuntimeException.class, () -> that(user).satisfies(u -> {
            throw new IOException("io");
        }));
        assertEquals(IOException.class, wrapped.getCause().getClass());
        IllegalStateException unchecked = assertThrows(IllegalStateException.class, () -> that(user).satisfies(u -> {
            throw new IllegalStateException("ise");
        }));
        assertEquals("ise", unchecked.getMessage());
        assertUsageError("requirements must not be null", () -> thatObject(null).satisfies((ThrowingConsumer<Object>[]) null));
        assertUsageError("requirements must not be empty", () -> that(user).satisfies());
        assertUsageError("requirements must not contain null", () -> that(user).satisfies(u -> { }, null));
    }

    @Test
    void satisfiesAnyOf() {
        that(5).satisfiesAnyOf(i -> that(i).isNegative(), i -> that(i).isPositive());
        assertFails("""
                expected to satisfy at least one of the given requirements
                requirement [0]:\s
                  expected to be negative
                  but was: 5
                requirement [1]:\s
                  expected to be zero
                  but was: 5
                but was        : 5""", h -> that(5).bind(h).satisfiesAnyOf(i -> that(i).isNegative(), i -> that(i).isZero()));
        assertFails("""
                expected to satisfy at least one of the given requirements
                but was: null""", h -> that((Integer) null).bind(h).satisfiesAnyOf(i -> that(i).isNegative()));
        assertUsageError("requirements must not be empty", () -> that(5).satisfiesAnyOf());
        assertUsageError("requirements must not contain null", () -> that(5).satisfiesAnyOf((ThrowingConsumer<Integer>) null));
    }

    @Test
    void returns() {
        that(new User("k", 1)).returns("k", User::name).returns(1, User::age);
        AssertionFailedError e = assertFails("""
                expected extracted value: "x"
                actual extracted value  : "k"
                but was                 : User[name=k, age=1]""", h -> that(new User("k", 1)).bind(h).returns("x", User::name));
        assertEquals("\"x\"", e.getExpected().getStringRepresentation());
        assertEquals("\"k\"", e.getActual().getStringRepresentation());
        assertFails("""
                expected extracted value: "x"
                but was                 : null""", h -> thatObject((User) null).bind(h).returns("x", User::name));
        assertUsageError("extractor must not be null", () -> thatObject((User) null).returns("x", null));
    }

    @Test
    void asInstanceOf() {
        Object text = "text";
        thatObject(text).asInstanceOf(String.class).isEqualTo("text");
        thatObject(text).asInstanceOf(String.class, Asserts::that).startsWith("te");
        assertFails("""
                expected to be an instance of: java.lang.String
                but was                      : 42""", h -> thatObject(42).bind(h).asInstanceOf(String.class, Asserts::that).startsWith("x"));
        assertUsageError("type must not be null", () -> thatObject(text).asInstanceOf(null));
        assertUsageError("factory must not be null", () -> thatObject(text).asInstanceOf(String.class, null));
    }

    @Test
    void asString() {
        that(new User("k", 1)).asString().startsWith("User[");
        assertFails("""
                expected not to be null
                but was: null""", h -> thatObject(null).bind(h).asString().isEmpty());
    }

    @Test
    void extracting() {
        User user = new User("k", 1);
        that(user).extracting(User::name).isEqualTo("k");
        that(user).extracting(User::name, Asserts::that).hasLength(1);
        that(user).extracting(User::age, Asserts::that).isPositive();
        assertFails("""
                expected not to be null
                but was: null""", h -> thatObject((User) null).bind(h).extracting(User::name).isEqualTo("k"));
        assertFails("""
                expected not to be null
                but was: null""", h -> thatObject((User) null).bind(h).extracting(User::name, Asserts::that).hasLength(1));
        assertUsageError("extractor must not be null", () -> thatObject(user).extracting(null));
        assertUsageError("factory must not be null", () -> thatObject(user).extracting(User::name, null));
    }

    @Test
    @SuppressWarnings("deprecation")
    void equalsIsNotAnAssertion() {
        UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class, () -> thatObject(1).equals(1));
        assertEquals("equals() is not an assertion; use isEqualTo()", e.getMessage());
        assertEquals(1, thatObject(1).hashCode());
    }

    @Test
    void deriveRejectsBadFactories() {
        ObjectAssert<String> a = thatObject("x");
        assertUsageError("factory must not be null", () -> a.derive("y", null));
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> a.derive("y", v -> null));
        assertEquals("the factory returned null", e.getMessage());
        assertSame(IllegalStateException.class, assertThrows(IllegalStateException.class,
                () -> Asserts.that("y", v -> null)).getClass());
        assertUsageError("factory must not be null", () -> Asserts.that("y", (AssertFactory<String, StringAssert>) null));
    }
}
