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

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Chain;
import io.github.ones1kk.assertion.message.Fact;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * Base class for assertions on text. Case-insensitive comparisons follow {@link String#equalsIgnoreCase}.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 */
public abstract class AbstractCharSequenceAssert<SELF extends AbstractCharSequenceAssert<SELF, A>, A extends CharSequence>
        extends AbstractAssert<SELF, A> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractCharSequenceAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Verifies that the actual text is empty.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not empty
     */
    public SELF isEmpty() {
        return expect(a -> a.length() == 0, Fact.statement("expected to be empty"));
    }

    /**
     * Verifies that the actual text is not empty.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or empty
     */
    public SELF isNotEmpty() {
        return expect(a -> a.length() > 0, Fact.statement("expected not to be empty"));
    }

    /**
     * Verifies that the actual text is null or empty.
     *
     * @return this assert
     * @throws AssertException if the actual value is not empty
     */
    public SELF isNullOrEmpty() {
        A a = actual;
        if (Chain.skipped(this) || a == null || a.length() == 0) {
            return self();
        }
        return fail(Fact.statement("expected to be null or empty"));
    }

    /**
     * Verifies that the actual text is empty or contains only whitespace ({@link Character#isWhitespace(int)}).
     *
     * @return this assert
     * @throws AssertException if the actual value is null or contains a non-whitespace character
     */
    public SELF isBlank() {
        return expect(AbstractCharSequenceAssert::blank, Fact.statement("expected to be blank"));
    }

    /**
     * Verifies that the actual text contains a non-whitespace character.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or blank
     */
    public SELF isNotBlank() {
        return expect(a -> !blank(a), Fact.statement("expected not to be blank"));
    }

    /**
     * Verifies that the actual text has {@code expected} characters.
     *
     * @param expected the expected length
     * @return this assert
     * @throws AssertException if the actual value is null or has another length
     * @throws IllegalArgumentException if {@code expected} is negative
     */
    public SELF hasLength(int expected) {
        Args.notNegative(expected, "expected");
        return expectValue("length", expected, CharSequence::length);
    }

    /**
     * Verifies that the length of the actual text is between {@code min} and {@code max}, both included.
     *
     * @param min the minimum length
     * @param max the maximum length
     * @return this assert
     * @throws AssertException if the actual value is null or its length is outside the range
     * @throws IllegalArgumentException if a bound is negative or {@code min} is greater than {@code max}
     */
    public SELF hasLengthBetween(int min, int max) {
        Args.notNegative(min, "min");
        Args.notNegative(max, "max");
        Args.check(min <= max, "min must not be greater than max");
        return expect(a -> a.length() >= min && a.length() <= max,
                List.of(Fact.text("expected length to be between", min + " and " + max + " (inclusive)")),
                a -> List.of(Fact.of("actual length", a.length())));
    }

    /**
     * Verifies that the actual text equals {@code expected}, ignoring case. Null equals only null.
     *
     * @param expected the expected text; may be null
     * @return this assert
     * @throws AssertException if the texts differ
     */
    public SELF isEqualToIgnoringCase(@Nullable CharSequence expected) {
        return equalOrFail(expected, equalIgnoringCase(actual, expected), "expected (ignoring case)");
    }

    /**
     * Verifies that the actual text differs from {@code other}, ignoring case.
     *
     * @param other the text the actual value must differ from; may be null
     * @return this assert
     * @throws AssertException if the texts are equal ignoring case
     */
    public SELF isNotEqualToIgnoringCase(@Nullable CharSequence other) {
        if (Chain.skipped(this) || !equalIgnoringCase(actual, other)) {
            return self();
        }
        return fail(Fact.of("expected not to be equal to (ignoring case)", other));
    }

    /**
     * Verifies that the actual text equals {@code expected} after all whitespace is removed from both.
     *
     * @param expected the expected text; may be null
     * @return this assert
     * @throws AssertException if the texts differ
     */
    public SELF isEqualToIgnoringWhitespace(@Nullable CharSequence expected) {
        A a = actual;
        boolean equal = a == null || expected == null ? a == expected
                : removeWhitespace(a).equals(removeWhitespace(expected));
        return equalOrFail(expected, equal, "expected (ignoring whitespace)");
    }

    /**
     * Verifies that the actual text equals {@code expected} after both are trimmed and each run of whitespace is
     * replaced by one space.
     *
     * @param expected the expected text; may be null
     * @return this assert
     * @throws AssertException if the texts differ
     */
    public SELF isEqualToNormalizingWhitespace(@Nullable CharSequence expected) {
        A a = actual;
        boolean equal = a == null || expected == null ? a == expected
                : normalizeWhitespace(a).equals(normalizeWhitespace(expected));
        return equalOrFail(expected, equal, "expected (normalizing whitespace)");
    }

    /**
     * Verifies that the actual text contains every one of {@code values}.
     *
     * @param values the expected substrings
     * @return this assert
     * @throws AssertException if the actual value is null or a value is missing
     * @throws IllegalArgumentException if {@code values} is null, empty or contains null
     */
    public SELF contains(CharSequence... values) {
        checkValues(values);
        if (values.length == 1) {
            CharSequence value = values[0];
            return expect(a -> a.toString().contains(value), Fact.of("expected to contain", value));
        }
        List<CharSequence> list = Arrays.asList(values);
        return expect(a -> missing(a, list).isEmpty(), List.of(Fact.of("expected to contain", list)),
                a -> List.of(Fact.of("missing", missing(a, list))));
    }

    /**
     * Verifies that the actual text contains at least one of {@code values}.
     *
     * @param values the candidate substrings
     * @return this assert
     * @throws AssertException if the actual value is null or contains none of the values
     * @throws IllegalArgumentException if {@code values} is null, empty or contains null
     */
    public SELF containsAnyOf(CharSequence... values) {
        checkValues(values);
        List<CharSequence> list = Arrays.asList(values);
        return expect(a -> missing(a, list).size() < list.size(), Fact.of("expected to contain any of", list));
    }

    /**
     * Verifies that the actual text contains {@code value} exactly once.
     *
     * @param value the substring
     * @return this assert
     * @throws AssertException if the actual value is null or contains the value zero times or more than once
     * @throws IllegalArgumentException if {@code value} is null or empty
     */
    public SELF containsOnlyOnce(CharSequence value) {
        Args.notNull(value, "value");
        Args.check(value.length() > 0, "value must not be empty");
        return expect(a -> occurrences(a, value) == 1, List.of(Fact.of("expected to contain only once", value)),
                a -> List.of(Fact.of("occurrences", occurrences(a, value))));
    }

    /**
     * Verifies that the actual text contains {@code value}, ignoring case.
     *
     * @param value the substring
     * @return this assert
     * @throws AssertException if the actual value is null or does not contain the value
     * @throws IllegalArgumentException if {@code value} is null
     */
    public SELF containsIgnoringCase(CharSequence value) {
        Args.notNull(value, "value");
        return expect(a -> containsIgnoringCase(a, value), Fact.of("expected to contain (ignoring case)", value));
    }

    /**
     * Verifies that the actual text contains none of {@code values}.
     *
     * @param values the forbidden substrings
     * @return this assert
     * @throws AssertException if the actual value is null or contains one of the values
     * @throws IllegalArgumentException if {@code values} is null, empty or contains null
     */
    public SELF doesNotContain(CharSequence... values) {
        checkValues(values);
        if (values.length == 1) {
            CharSequence value = values[0];
            return expect(a -> !a.toString().contains(value), Fact.of("expected not to contain", value));
        }
        List<CharSequence> list = Arrays.asList(values);
        return expect(a -> found(a, list).isEmpty(), List.of(Fact.of("expected not to contain", list)),
                a -> List.of(Fact.of("found", found(a, list))));
    }

    /**
     * Verifies that the actual text does not contain {@code value}, ignoring case.
     *
     * @param value the forbidden substring
     * @return this assert
     * @throws AssertException if the actual value is null or contains the value
     * @throws IllegalArgumentException if {@code value} is null
     */
    public SELF doesNotContainIgnoringCase(CharSequence value) {
        Args.notNull(value, "value");
        return expect(a -> !containsIgnoringCase(a, value), Fact.of("expected not to contain (ignoring case)", value));
    }

    /**
     * Verifies that the actual text starts with {@code prefix}.
     *
     * @param prefix the prefix
     * @return this assert
     * @throws AssertException if the actual value is null or does not start with the prefix
     * @throws IllegalArgumentException if {@code prefix} is null
     */
    public SELF startsWith(CharSequence prefix) {
        Args.notNull(prefix, "prefix");
        return expect(a -> a.toString().startsWith(prefix.toString()), Fact.of("expected to start with", prefix));
    }

    /**
     * Verifies that the actual text does not start with {@code prefix}.
     *
     * @param prefix the prefix
     * @return this assert
     * @throws AssertException if the actual value is null or starts with the prefix
     * @throws IllegalArgumentException if {@code prefix} is null
     */
    public SELF doesNotStartWith(CharSequence prefix) {
        Args.notNull(prefix, "prefix");
        return expect(a -> !a.toString().startsWith(prefix.toString()), Fact.of("expected not to start with", prefix));
    }

    /**
     * Verifies that the actual text starts with {@code prefix}, ignoring case.
     *
     * @param prefix the prefix
     * @return this assert
     * @throws AssertException if the actual value is null or does not start with the prefix
     * @throws IllegalArgumentException if {@code prefix} is null
     */
    public SELF startsWithIgnoringCase(CharSequence prefix) {
        Args.notNull(prefix, "prefix");
        return expect(a -> regionMatches(a, 0, prefix), Fact.of("expected to start with (ignoring case)", prefix));
    }

    /**
     * Verifies that the actual text ends with {@code suffix}.
     *
     * @param suffix the suffix
     * @return this assert
     * @throws AssertException if the actual value is null or does not end with the suffix
     * @throws IllegalArgumentException if {@code suffix} is null
     */
    public SELF endsWith(CharSequence suffix) {
        Args.notNull(suffix, "suffix");
        return expect(a -> a.toString().endsWith(suffix.toString()), Fact.of("expected to end with", suffix));
    }

    /**
     * Verifies that the actual text does not end with {@code suffix}.
     *
     * @param suffix the suffix
     * @return this assert
     * @throws AssertException if the actual value is null or ends with the suffix
     * @throws IllegalArgumentException if {@code suffix} is null
     */
    public SELF doesNotEndWith(CharSequence suffix) {
        Args.notNull(suffix, "suffix");
        return expect(a -> !a.toString().endsWith(suffix.toString()), Fact.of("expected not to end with", suffix));
    }

    /**
     * Verifies that the actual text ends with {@code suffix}, ignoring case.
     *
     * @param suffix the suffix
     * @return this assert
     * @throws AssertException if the actual value is null or does not end with the suffix
     * @throws IllegalArgumentException if {@code suffix} is null
     */
    public SELF endsWithIgnoringCase(CharSequence suffix) {
        Args.notNull(suffix, "suffix");
        return expect(a -> a.length() >= suffix.length() && regionMatches(a, a.length() - suffix.length(), suffix),
                Fact.of("expected to end with (ignoring case)", suffix));
    }

    /**
     * Verifies that the whole actual text matches the regular expression {@code regex}.
     *
     * @param regex the regular expression
     * @return this assert
     * @throws AssertException if the actual value is null or does not match
     * @throws IllegalArgumentException if {@code regex} is null or invalid
     */
    public SELF matches(String regex) {
        Args.notNull(regex, "regex");
        return matches(Pattern.compile(regex));
    }

    /**
     * Verifies that the whole actual text matches {@code pattern}.
     *
     * @param pattern the pattern
     * @return this assert
     * @throws AssertException if the actual value is null or does not match
     * @throws IllegalArgumentException if {@code pattern} is null
     */
    public SELF matches(Pattern pattern) {
        Args.notNull(pattern, "pattern");
        return expect(a -> pattern.matcher(a).matches(), Fact.of("expected to match", pattern.pattern()));
    }

    /**
     * Verifies that the whole actual text does not match the regular expression {@code regex}.
     *
     * @param regex the regular expression
     * @return this assert
     * @throws AssertException if the actual value is null or matches
     * @throws IllegalArgumentException if {@code regex} is null or invalid
     */
    public SELF doesNotMatch(String regex) {
        Args.notNull(regex, "regex");
        return doesNotMatch(Pattern.compile(regex));
    }

    /**
     * Verifies that the whole actual text does not match {@code pattern}.
     *
     * @param pattern the pattern
     * @return this assert
     * @throws AssertException if the actual value is null or matches
     * @throws IllegalArgumentException if {@code pattern} is null
     */
    public SELF doesNotMatch(Pattern pattern) {
        Args.notNull(pattern, "pattern");
        return expect(a -> !pattern.matcher(a).matches(), Fact.of("expected not to match", pattern.pattern()));
    }

    /**
     * Verifies that a part of the actual text matches the regular expression {@code regex}.
     *
     * @param regex the regular expression
     * @return this assert
     * @throws AssertException if the actual value is null or contains no match
     * @throws IllegalArgumentException if {@code regex} is null or invalid
     */
    public SELF containsPattern(String regex) {
        Args.notNull(regex, "regex");
        return containsPattern(Pattern.compile(regex));
    }

    /**
     * Verifies that a part of the actual text matches {@code pattern}.
     *
     * @param pattern the pattern
     * @return this assert
     * @throws AssertException if the actual value is null or contains no match
     * @throws IllegalArgumentException if {@code pattern} is null
     */
    public SELF containsPattern(Pattern pattern) {
        Args.notNull(pattern, "pattern");
        return expect(a -> pattern.matcher(a).find(), Fact.of("expected to contain a match of", pattern.pattern()));
    }

    /**
     * Verifies that no part of the actual text matches the regular expression {@code regex}.
     *
     * @param regex the regular expression
     * @return this assert
     * @throws AssertException if the actual value is null or contains a match
     * @throws IllegalArgumentException if {@code regex} is null or invalid
     */
    public SELF doesNotContainPattern(String regex) {
        Args.notNull(regex, "regex");
        return doesNotContainPattern(Pattern.compile(regex));
    }

    /**
     * Verifies that no part of the actual text matches {@code pattern}.
     *
     * @param pattern the pattern
     * @return this assert
     * @throws AssertException if the actual value is null or contains a match
     * @throws IllegalArgumentException if {@code pattern} is null
     */
    public SELF doesNotContainPattern(Pattern pattern) {
        Args.notNull(pattern, "pattern");
        return expect(a -> !pattern.matcher(a).find(), Fact.of("expected not to contain a match of", pattern.pattern()));
    }

    private SELF equalOrFail(@Nullable CharSequence expected, boolean equal, String label) {
        if (Chain.skipped(this) || equal) {
            return self();
        }
        return failComparing(expected, actual, Fact.of(label, expected));
    }

    private static void checkValues(CharSequence[] values) {
        Args.notEmpty(values, "values");
        Args.noNullElements(values, "values");
    }

    private static boolean blank(CharSequence text) {
        return text.chars().allMatch(Character::isWhitespace);
    }

    private static boolean equalIgnoringCase(@Nullable CharSequence a, @Nullable CharSequence b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.toString().equalsIgnoreCase(b.toString());
    }

    private static boolean regionMatches(CharSequence text, int offset, CharSequence part) {
        return text.toString().regionMatches(true, offset, part.toString(), 0, part.length());
    }

    private static boolean containsIgnoringCase(CharSequence text, CharSequence part) {
        for (int i = 0; i + part.length() <= text.length(); i++) {
            if (regionMatches(text, i, part)) {
                return true;
            }
        }
        return false;
    }

    private static int occurrences(CharSequence text, CharSequence part) {
        String s = text.toString();
        String p = part.toString();
        int count = 0;
        for (int at = s.indexOf(p); at >= 0; at = s.indexOf(p, at + p.length())) {
            count++;
        }
        return count;
    }

    private static List<CharSequence> missing(CharSequence text, List<CharSequence> values) {
        List<CharSequence> result = new ArrayList<>();
        for (CharSequence value : values) {
            if (!text.toString().contains(value)) {
                result.add(value);
            }
        }
        return result;
    }

    private static List<CharSequence> found(CharSequence text, List<CharSequence> values) {
        List<CharSequence> result = new ArrayList<>();
        for (CharSequence value : values) {
            if (text.toString().contains(value)) {
                result.add(value);
            }
        }
        return result;
    }

    private static String removeWhitespace(CharSequence text) {
        StringBuilder out = new StringBuilder();
        text.codePoints().filter(c -> !Character.isWhitespace(c)).forEach(out::appendCodePoint);
        return out.toString();
    }

    private static String normalizeWhitespace(CharSequence text) {
        StringBuilder out = new StringBuilder();
        boolean pendingSpace = false;
        for (int c : text.toString().strip().codePoints().toArray()) {
            if (Character.isWhitespace(c)) {
                pendingSpace = true;
            } else {
                if (pendingSpace) {
                    out.append(' ');
                }
                pendingSpace = false;
                out.appendCodePoint(c);
            }
        }
        return out.toString();
    }
}
