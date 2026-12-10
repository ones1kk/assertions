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
package io.github.ones1kk.assertion.throwable;

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Chain;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.text.StringAssert;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * Base class for assertions on throwables. Every failure has the asserted throwable as its cause.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the throwable under test
 */
public abstract class AbstractThrowableAssert<SELF extends AbstractThrowableAssert<SELF, A>, A extends Throwable>
        extends AbstractAssert<SELF, A> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the throwable under test; may be null
     */
    protected AbstractThrowableAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * The throwable under test, attached as the cause of every failure of this chain.
     *
     * @return the actual throwable; may be null
     */
    @Override
    protected @Nullable Throwable failureCause() {
        return actual;
    }

    /**
     * Verifies that the message of the throwable equals {@code expected}.
     *
     * @param expected the expected message; may be null
     * @return this assert
     * @throws AssertException if the actual value is null or its message differs
     */
    public SELF hasMessage(@Nullable String expected) {
        return expectValue("message", expected, Throwable::getMessage);
    }

    /**
     * Verifies that the message of the throwable contains {@code value}.
     *
     * @param value the expected substring
     * @return this assert
     * @throws AssertException if the actual value is null, its message is null or does not contain the value
     * @throws IllegalArgumentException if {@code value} is null
     */
    public SELF hasMessageContaining(String value) {
        Args.notNull(value, "value");
        return expectMessage(m -> m.contains(value), Fact.of("expected message to contain", value));
    }

    /**
     * Verifies that the message of the throwable does not contain {@code value}.
     *
     * @param value the forbidden substring
     * @return this assert
     * @throws AssertException if the actual value is null, its message is null or contains the value
     * @throws IllegalArgumentException if {@code value} is null
     */
    public SELF hasMessageNotContaining(String value) {
        Args.notNull(value, "value");
        return expectMessage(m -> !m.contains(value), Fact.of("expected message not to contain", value));
    }

    /**
     * Verifies that the message of the throwable starts with {@code prefix}.
     *
     * @param prefix the prefix
     * @return this assert
     * @throws AssertException if the actual value is null, its message is null or starts otherwise
     * @throws IllegalArgumentException if {@code prefix} is null
     */
    public SELF hasMessageStartingWith(String prefix) {
        Args.notNull(prefix, "prefix");
        return expectMessage(m -> m.startsWith(prefix), Fact.of("expected message to start with", prefix));
    }

    /**
     * Verifies that the message of the throwable ends with {@code suffix}.
     *
     * @param suffix the suffix
     * @return this assert
     * @throws AssertException if the actual value is null, its message is null or ends otherwise
     * @throws IllegalArgumentException if {@code suffix} is null
     */
    public SELF hasMessageEndingWith(String suffix) {
        Args.notNull(suffix, "suffix");
        return expectMessage(m -> m.endsWith(suffix), Fact.of("expected message to end with", suffix));
    }

    /**
     * Verifies that the whole message of the throwable matches the regular expression {@code regex}.
     *
     * @param regex the regular expression
     * @return this assert
     * @throws AssertException if the actual value is null, its message is null or does not match
     * @throws IllegalArgumentException if {@code regex} is null or invalid
     */
    public SELF hasMessageMatching(String regex) {
        Args.notNull(regex, "regex");
        return hasMessageMatching(Pattern.compile(regex));
    }

    /**
     * Verifies that the whole message of the throwable matches {@code pattern}.
     *
     * @param pattern the pattern
     * @return this assert
     * @throws AssertException if the actual value is null, its message is null or does not match
     * @throws IllegalArgumentException if {@code pattern} is null
     */
    public SELF hasMessageMatching(Pattern pattern) {
        Args.notNull(pattern, "pattern");
        return expectMessage(m -> pattern.matcher(m).matches(), Fact.of("expected message to match", pattern.pattern()));
    }

    /**
     * Verifies that the throwable has no cause.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has a cause
     */
    public SELF hasNoCause() {
        return expect(t -> t.getCause() == null, List.of(Fact.statement("expected to have no cause")),
                t -> List.of(Fact.of("actual cause", t.getCause())));
    }

    /**
     * Verifies that the cause of the throwable is an instance of {@code type}.
     *
     * @param type the expected type
     * @return this assert
     * @throws AssertException if the actual value is null or its cause is absent or of another type
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF hasCauseInstanceOf(Class<? extends Throwable> type) {
        Args.notNull(type, "type");
        return expect(t -> type.isInstance(t.getCause()), List.of(Fact.of("expected cause to be an instance of", type)),
                t -> List.of(described("actual cause", t.getCause())));
    }

    /**
     * Verifies that the class of the cause of the throwable is exactly {@code type}.
     *
     * @param type the expected type
     * @return this assert
     * @throws AssertException if the actual value is null or its cause is absent or of another class
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF hasCauseExactlyInstanceOf(Class<? extends Throwable> type) {
        Args.notNull(type, "type");
        return expect(t -> t.getCause() != null && t.getCause().getClass() == type,
                List.of(Fact.of("expected cause to be exactly an instance of", type)),
                t -> List.of(described("actual cause", t.getCause())));
    }

    /**
     * Verifies that the root cause, the last throwable of the cause chain, is an instance of {@code type}.
     *
     * @param type the expected type
     * @return this assert
     * @throws AssertException if the actual value is null, has no cause or its root cause is of another type
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF hasRootCauseInstanceOf(Class<? extends Throwable> type) {
        Args.notNull(type, "type");
        return expect(t -> type.isInstance(rootCauseOf(t)), List.of(Fact.of("expected root cause to be an instance of", type)),
                t -> List.of(described("actual root cause", rootCauseOf(t))));
    }

    /**
     * Verifies that the message of the root cause equals {@code expected}.
     *
     * @param expected the expected message; may be null
     * @return this assert
     * @throws AssertException if the actual value is null, has no cause or the root cause message differs
     */
    public SELF hasRootCauseMessage(@Nullable String expected) {
        return expect(t -> {
            Throwable root = rootCauseOf(t);
            return root != null && areEqual(root.getMessage(), expected);
        }, List.of(Fact.of("expected root cause message", expected)), t -> {
            Throwable root = rootCauseOf(t);
            return List.of(root == null ? Fact.text("actual root cause", "none")
                    : Fact.of("actual root cause message", root.getMessage()));
        });
    }

    /**
     * Verifies that the throwable has no suppressed exceptions.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has suppressed exceptions
     */
    public SELF hasNoSuppressedExceptions() {
        return expect(t -> t.getSuppressed().length == 0, List.of(Fact.statement("expected to have no suppressed exceptions")),
                t -> List.of(Fact.of("suppressed", Arrays.asList(t.getSuppressed()))));
    }

    /**
     * Verifies that nothing was thrown: passes only when the actual value is null. Use with
     * {@code Asserts.thatCode(...)}.
     *
     * @return this assert
     * @throws AssertException if a throwable was thrown
     */
    public SELF doesNotThrowAnyException() {
        if (Chain.skipped(this) || actual == null) {
            return self();
        }
        Chain.of(this).report(new Fact[] {Fact.statement("expected no exception to be thrown"), Fact.of("but was", actual)},
                null, actual);
        return self();
    }

    /**
     * Returns an assert on the cause of the throwable.
     *
     * @return the new assert
     * @throws AssertException if the actual value is null or has no cause
     */
    public ThrowableAssert<Throwable> cause() {
        return navigate(t -> t.getCause() != null, Throwable::getCause, ThrowableAssert<Throwable>::new,
                Fact.statement("expected to have a cause"));
    }

    /**
     * Returns an assert on the root cause of the throwable.
     *
     * @return the new assert
     * @throws AssertException if the actual value is null or has no cause
     */
    public ThrowableAssert<Throwable> rootCause() {
        return navigate(t -> rootCauseOf(t) != null, AbstractThrowableAssert::rootCauseOf, ThrowableAssert<Throwable>::new,
                Fact.statement("expected to have a cause"));
    }

    /**
     * Returns an assert on the message of the throwable, which may be null.
     *
     * @return the new assert
     * @throws AssertException if the actual value is null
     */
    public StringAssert message() {
        return navigate(t -> true, Throwable::getMessage, StringAssert::new, Fact.statement("expected not to be null"));
    }

    private SELF expectMessage(Predicate<String> condition, Fact expectation) {
        return expect(t -> t.getMessage() != null && condition.test(t.getMessage()), List.of(expectation),
                t -> List.of(Fact.of("actual message", t.getMessage())));
    }

    private static Fact described(String label, @Nullable Throwable value) {
        return value == null ? Fact.text(label, "none") : Fact.of(label, value);
    }

    /** The last throwable of the cause chain; null when there is no cause. Stops when a throwable repeats. */
    private static @Nullable Throwable rootCauseOf(Throwable throwable) {
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        seen.add(throwable);
        Throwable current = throwable;
        Throwable root = null;
        while (current.getCause() != null && seen.add(current.getCause())) {
            current = current.getCause();
            root = current;
        }
        return root;
    }
}
