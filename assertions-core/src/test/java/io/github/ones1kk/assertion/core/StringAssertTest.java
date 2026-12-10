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
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.AssertionFailedError;

class StringAssertTest {

    private static final String NULL = null;

    static List<Arguments> nullActual() {
        return List.of(
                row("expected to be empty", StringAssert::isEmpty),
                row("expected not to be empty", StringAssert::isNotEmpty),
                row("expected to be blank", StringAssert::isBlank),
                row("expected not to be blank", StringAssert::isNotBlank),
                row("expected length: 1", a -> a.hasLength(1)),
                row("expected length to be between: 1 and 2 (inclusive)", a -> a.hasLengthBetween(1, 2)),
                row("expected (ignoring whitespace): \"a\"", a -> a.isEqualToIgnoringWhitespace("a")),
                row("expected (normalizing whitespace): \"a\"", a -> a.isEqualToNormalizingWhitespace("a")),
                row("expected to contain: \"a\"", a -> a.contains("a")),
                row("expected to contain any of: [\"a\"]", a -> a.containsAnyOf("a")),
                row("expected to contain only once: \"a\"", a -> a.containsOnlyOnce("a")),
                row("expected to contain (ignoring case): \"a\"", a -> a.containsIgnoringCase("a")),
                row("expected not to contain: \"a\"", a -> a.doesNotContain("a")),
                row("expected not to contain (ignoring case): \"a\"", a -> a.doesNotContainIgnoringCase("a")),
                row("expected to start with: \"a\"", a -> a.startsWith("a")),
                row("expected not to start with: \"a\"", a -> a.doesNotStartWith("a")),
                row("expected to start with (ignoring case): \"a\"", a -> a.startsWithIgnoringCase("a")),
                row("expected to end with: \"a\"", a -> a.endsWith("a")),
                row("expected not to end with: \"a\"", a -> a.doesNotEndWith("a")),
                row("expected to end with (ignoring case): \"a\"", a -> a.endsWithIgnoringCase("a")),
                row("expected to match: \"a\"", a -> a.matches("a")),
                row("expected to match: \"a\"", a -> a.matches(Pattern.compile("a"))),
                row("expected not to match: \"a\"", a -> a.doesNotMatch("a")),
                row("expected not to match: \"a\"", a -> a.doesNotMatch(Pattern.compile("a"))),
                row("expected to contain a match of: \"a\"", a -> a.containsPattern("a")),
                row("expected to contain a match of: \"a\"", a -> a.containsPattern(Pattern.compile("a"))),
                row("expected not to contain a match of: \"a\"", a -> a.doesNotContainPattern("a")),
                row("expected not to contain a match of: \"a\"", a -> a.doesNotContainPattern(Pattern.compile("a"))));
    }

    private static Arguments row(String firstFact, Function<StringAssert, Object> assertion) {
        return Arguments.of(firstFact, assertion);
    }

    @ParameterizedTest
    @MethodSource("nullActual")
    void nullActualFailsEveryMethod(String firstFact, Function<StringAssert, Object> assertion) {
        AssertionFailedError e = TestSupport.assertFailsMatching(".*", h -> assertion.apply(that(NULL).bind(h)));
        String[] lines = e.getMessage().split("\n");
        assertEquals(2, lines.length, e.getMessage());
        assertEquals(firstFact, lines[0].replaceFirst(" *: ", ": "));
        assertEquals("but was: null", lines[1].replaceFirst(" *: ", ": "));
    }

    @Test
    void emptiness() {
        that("").isEmpty().isNullOrEmpty().isBlank();
        that(NULL).isNullOrEmpty();
        that("a").isNotEmpty().isNotBlank();
        that(" \t\n").isBlank();
        that(" ").isNotBlank();
        assertFails("""
                expected to be empty
                but was: "a\"""", h -> that("a").bind(h).isEmpty());
        assertFails("""
                expected not to be empty
                but was: "\"""", h -> that("").bind(h).isNotEmpty());
        assertFails("""
                expected to be null or empty
                but was: "a\"""", h -> that("a").bind(h).isNullOrEmpty());
        assertFails("""
                expected to be blank
                but was: " a\"""", h -> that(" a").bind(h).isBlank());
        assertFails("""
                expected not to be blank
                but was: " \"""", h -> that(" ").bind(h).isNotBlank());
    }

    @Test
    void length() {
        that("abc").hasLength(3).hasLengthBetween(3, 3).hasLengthBetween(0, 5);
        assertFails("""
                expected length: 5
                actual length  : 3
                but was        : "abc\"""", h -> that("abc").bind(h).hasLength(5));
        assertFails("""
                expected length to be between: 4 and 5 (inclusive)
                actual length                : 3
                but was                      : "abc\"""", h -> that("abc").bind(h).hasLengthBetween(4, 5));
        assertUsageError("expected must not be negative", () -> that(NULL).hasLength(-1));
        assertUsageError("min must not be negative", () -> that("a").hasLengthBetween(-1, 2));
        assertUsageError("max must not be negative", () -> that("a").hasLengthBetween(0, -2));
        assertUsageError("min must not be greater than max", () -> that("a").hasLengthBetween(3, 2));
    }

    @Test
    void ignoringCase() {
        that("ABC").isEqualToIgnoringCase("abc").isNotEqualToIgnoringCase("abd").containsIgnoringCase("b")
                .doesNotContainIgnoringCase("x").startsWithIgnoringCase("ab").endsWithIgnoringCase("bC");
        that(NULL).isEqualToIgnoringCase(null).isNotEqualToIgnoringCase("a");
        that("a").isNotEqualToIgnoringCase(null);
        assertEquals("İ".equalsIgnoreCase("i"), Asserts.catchThrowable(() -> that("İ").isEqualToIgnoringCase("i")) == null);
        assertEquals("ı".equalsIgnoreCase("I"), Asserts.catchThrowable(() -> that("ı").isEqualToIgnoringCase("I")) == null);
        AssertionFailedError e = assertFails("""
                expected (ignoring case): "x"
                but was                 : "a\"""", h -> that("a").bind(h).isEqualToIgnoringCase("x"));
        assertEquals("\"x\"", e.getExpected().getStringRepresentation());
        assertFails("""
                expected (ignoring case): "a"
                but was                 : null""", h -> that(NULL).bind(h).isEqualToIgnoringCase("a"));
        assertFails("""
                expected (ignoring case): null
                but was                 : "a\"""", h -> that("a").bind(h).isEqualToIgnoringCase(null));
        assertFails("""
                expected not to be equal to (ignoring case): "A"
                but was                                    : "a\"""", h -> that("a").bind(h).isNotEqualToIgnoringCase("A"));
        assertFails("""
                expected not to be equal to (ignoring case): null
                but was                                    : null""", h -> that(NULL).bind(h).isNotEqualToIgnoringCase(null));
        assertFails("""
                expected to contain (ignoring case): "x"
                but was                            : "abc\"""", h -> that("abc").bind(h).containsIgnoringCase("x"));
        assertFails("""
                expected not to contain (ignoring case): "B"
                but was                                : "abc\"""", h -> that("abc").bind(h).doesNotContainIgnoringCase("B"));
        assertFails("""
                expected to start with (ignoring case): "b"
                but was                               : "abc\"""", h -> that("abc").bind(h).startsWithIgnoringCase("b"));
        assertFails("""
                expected to end with (ignoring case): "b"
                but was                             : "abc\"""", h -> that("abc").bind(h).endsWithIgnoringCase("b"));
        assertFails("""
                expected to start with (ignoring case): "abcd"
                but was                               : "abc\"""", h -> that("abc").bind(h).startsWithIgnoringCase("abcd"));
    }

    @Test
    void whitespace() {
        that(" a\tb\nc ").isEqualToIgnoringWhitespace("abc").isEqualToNormalizingWhitespace("a b c");
        that(NULL).isEqualToIgnoringWhitespace(null).isEqualToNormalizingWhitespace(null);
        assertFails("""
                expected (ignoring whitespace): "abd"
                but was                       : "a b c\"""", h -> that("a b c").bind(h).isEqualToIgnoringWhitespace("abd"));
        assertFails("""
                expected (normalizing whitespace): "ab c"
                but was                          : "a  b c\"""", h -> that("a  b c").bind(h).isEqualToNormalizingWhitespace("ab c"));
        assertFails("""
                expected (ignoring whitespace): null
                but was                       : "a\"""", h -> that("a").bind(h).isEqualToIgnoringWhitespace(null));
    }

    @Test
    void containment() {
        that("abcabc").contains("a").contains("a", "c").containsAnyOf("x", "b").containsOnlyOnce("abca").doesNotContain("x")
                .doesNotContain("x", "y");
        assertFails("""
                expected to contain: "x"
                but was            : "abc\"""", h -> that("abc").bind(h).contains("x"));
        assertFails("""
                expected to contain: ["a", "x", "y"]
                missing            : ["x", "y"]
                but was            : "abc\"""", h -> that("abc").bind(h).contains("a", "x", "y"));
        assertFails("""
                expected to contain any of: ["x", "y"]
                but was                   : "abc\"""", h -> that("abc").bind(h).containsAnyOf("x", "y"));
        assertFails("""
                expected not to contain: "b"
                but was                : "abc\"""", h -> that("abc").bind(h).doesNotContain("b"));
        assertFails("""
                expected not to contain: ["b", "x", "c"]
                found                  : ["b", "c"]
                but was                : "abc\"""", h -> that("abc").bind(h).doesNotContain("b", "x", "c"));
        assertUsageError("values must not be null", () -> that(NULL).contains((CharSequence[]) null));
        assertUsageError("values must not be empty", () -> that("a").contains());
        assertUsageError("values must not contain null", () -> that("a").contains("a", null));
        assertUsageError("values must not be empty", () -> that("a").containsAnyOf());
        assertUsageError("values must not contain null", () -> that("a").doesNotContain((CharSequence) null));
    }

    @Test
    void containsOnlyOnce() {
        that("abc").containsOnlyOnce("b");
        that("aaa").containsOnlyOnce("aa");
        assertFails("""
                expected to contain only once: "x"
                occurrences                  : 0
                but was                      : "abc\"""", h -> that("abc").bind(h).containsOnlyOnce("x"));
        assertFails("""
                expected to contain only once: "b"
                occurrences                  : 2
                but was                      : "abcb\"""", h -> that("abcb").bind(h).containsOnlyOnce("b"));
        assertUsageError("value must not be empty", () -> that(NULL).containsOnlyOnce(""));
        assertUsageError("value must not be null", () -> that("a").containsOnlyOnce(null));
        assertUsageError("value must not be null", () -> that("a").containsIgnoringCase(null));
        assertUsageError("value must not be null", () -> that("a").doesNotContainIgnoringCase(null));
    }

    @Test
    void prefixesAndSuffixes() {
        that("abc").startsWith("ab").doesNotStartWith("b").endsWith("bc").doesNotEndWith("b");
        assertFails("""
                expected to start with: "b"
                but was               : "abc\"""", h -> that("abc").bind(h).startsWith("b"));
        assertFails("""
                expected not to start with: "a"
                but was                   : "abc\"""", h -> that("abc").bind(h).doesNotStartWith("a"));
        assertFails("""
                expected to end with: "b"
                but was             : "abc\"""", h -> that("abc").bind(h).endsWith("b"));
        assertFails("""
                expected not to end with: "c"
                but was                 : "abc\"""", h -> that("abc").bind(h).doesNotEndWith("c"));
        assertUsageError("prefix must not be null", () -> that("a").startsWith(null));
        assertUsageError("prefix must not be null", () -> that("a").doesNotStartWith(null));
        assertUsageError("prefix must not be null", () -> that("a").startsWithIgnoringCase(null));
        assertUsageError("suffix must not be null", () -> that("a").endsWith(null));
        assertUsageError("suffix must not be null", () -> that("a").doesNotEndWith(null));
        assertUsageError("suffix must not be null", () -> that("a").endsWithIgnoringCase(null));
    }

    @Test
    void regex() {
        that("abc123").matches("[a-z]+\\d+").matches(Pattern.compile("\\w+")).doesNotMatch("\\d+").doesNotMatch(Pattern.compile("x"))
                .containsPattern("\\d+").containsPattern(Pattern.compile("c1")).doesNotContainPattern("x").doesNotContainPattern(Pattern.compile("z"));
        assertFails("""
                expected to match: "\\d+"
                but was          : "abc123\"""", h -> that("abc123").bind(h).matches("\\d+"));
        assertFails("""
                expected not to match: "\\w+"
                but was              : "abc\"""", h -> that("abc").bind(h).doesNotMatch(Pattern.compile("\\w+")));
        assertFails("""
                expected to contain a match of: "x"
                but was                       : "abc\"""", h -> that("abc").bind(h).containsPattern(Pattern.compile("x")));
        assertFails("""
                expected not to contain a match of: "b"
                but was                           : "abc\"""", h -> that("abc").bind(h).doesNotContainPattern("b"));
        assertThrows(PatternSyntaxException.class, () -> that("a").matches("("));
        assertThrows(PatternSyntaxException.class, () -> that("a").containsPattern("["));
        assertUsageError("regex must not be null", () -> that("a").matches((String) null));
        assertUsageError("pattern must not be null", () -> that("a").matches((Pattern) null));
        assertUsageError("regex must not be null", () -> that("a").doesNotMatch((String) null));
        assertUsageError("pattern must not be null", () -> that("a").doesNotMatch((Pattern) null));
        assertUsageError("regex must not be null", () -> that("a").containsPattern((String) null));
        assertUsageError("pattern must not be null", () -> that("a").containsPattern((Pattern) null));
        assertUsageError("regex must not be null", () -> that("a").doesNotContainPattern((String) null));
        assertUsageError("pattern must not be null", () -> that("a").doesNotContainPattern((Pattern) null));
    }

    @Test
    void stringIsAlsoComparableAndObject() {
        that("b").isEqualTo("b").isInstanceOf(String.class).hasToString("b");
    }
}
