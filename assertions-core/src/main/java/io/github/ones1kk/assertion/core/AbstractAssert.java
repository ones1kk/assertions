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

import io.github.ones1kk.assertion.core.message.Fact;
import io.github.ones1kk.assertion.core.message.MessageFormatter;
import io.github.ones1kk.assertion.core.message.Representation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;
import org.opentest4j.AssertionFailedError;
import org.opentest4j.ValueWrapper;

/**
 * The root of every assert class. Holds the value under test, the chain's description, message override,
 * representation and formatter, and the protected API that assert classes are written with.
 *
 * <p>Write a custom assert class by extending this class or one of its {@code Abstract...Assert} subclasses:
 * {@code final class MoneyAssert extends AbstractComparableAssert<MoneyAssert, Money>}. Assertions are built with
 * {@link #expect(Predicate, Fact...)}, {@link #expectValue(String, Object, Function)}, {@link #fail(Fact...)} and
 * {@link #navigate(Predicate, Function, AssertFactory, Fact...)}.
 *
 * @param <SELF> the type of the concrete assert class, returned by every fluent method
 * @param <A> the type of the value under test
 */
public abstract class AbstractAssert<SELF extends AbstractAssert<SELF, A>, A> {

    /** The per-chain failure context. Copied into derived asserts. */
    static final class Context {

        @Nullable String description;

        @Nullable Object[] descriptionArgs = {};

        @Nullable String failMessage;

        @Nullable Object[] failMessageArgs = {};

        @Nullable Representation representation;

        @Nullable MessageFormatter formatter;

        FailureHandler handler = FailureHandler.THROWING;

        boolean skipped;

        Context copy() {
            Context c = new Context();
            c.description = description;
            c.descriptionArgs = descriptionArgs;
            c.failMessage = failMessage;
            c.failMessageArgs = failMessageArgs;
            c.representation = representation;
            c.formatter = formatter;
            c.handler = handler;
            c.skipped = skipped;
            return c;
        }
    }

    /** A failed nested requirement: what was checked and how it failed. */
    record NestedFailure(String label, @Nullable Object subject, AssertionError error) {
    }

    private static final int MAX_NESTED = 10;

    /** The value under test; may be null. */
    protected final @Nullable A actual;

    private Context context = new Context();

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractAssert(@Nullable A actual) {
        this.actual = actual;
    }

    // ---- description, message, rendering ----

    /**
     * Same as {@link #describedAs(String, Object...)}.
     *
     * @param description the description, with {@code {}} placeholders
     * @param args the values of the placeholders
     * @return this assert
     * @throws IllegalArgumentException if {@code description} is null
     */
    public SELF as(String description, Object... args) {
        return describedAs(description, args);
    }

    /**
     * Prefixes every later failure of this chain with a {@code [description]} line. Placeholders {@code {}} are
     * filled with the arguments when a failure is built.
     *
     * @param description the description, with {@code {}} placeholders
     * @param args the values of the placeholders
     * @return this assert
     * @throws IllegalArgumentException if {@code description} is null
     */
    public SELF describedAs(String description, Object... args) {
        context.description = Args.notNull(description, "description");
        context.descriptionArgs = args == null ? new Object[0] : args;
        return self();
    }

    /**
     * Replaces the facts of every later failure of this chain with {@code message}. The description line, the
     * expected and actual values for IDE diffs, and the cause are kept.
     *
     * @param message the message, with {@code {}} placeholders
     * @param args the values of the placeholders
     * @return this assert
     * @throws IllegalArgumentException if {@code message} is null
     */
    public SELF withFailMessage(String message, Object... args) {
        context.failMessage = Args.notNull(message, "message");
        context.failMessageArgs = args == null ? new Object[0] : args;
        return self();
    }

    /**
     * Renders the values of this chain's failures with {@code representation}.
     *
     * @param representation the representation
     * @return this assert
     * @throws IllegalArgumentException if {@code representation} is null
     */
    public SELF withRepresentation(Representation representation) {
        context.representation = Args.notNull(representation, "representation");
        return self();
    }

    /**
     * Lays out this chain's failure messages with {@code formatter}.
     *
     * @param formatter the formatter
     * @return this assert
     * @throws IllegalArgumentException if {@code formatter} is null
     */
    public SELF withMessageFormatter(MessageFormatter formatter) {
        context.formatter = Args.notNull(formatter, "formatter");
        return self();
    }

    // ---- identity and equality ----

    /**
     * Verifies that the actual value is null.
     *
     * @return this assert
     * @throws AssertionError if the actual value is not null
     */
    public SELF isNull() {
        if (skipped() || actual == null) {
            return self();
        }
        return fail(Fact.of("expected", null));
    }

    /**
     * Verifies that the actual value is not null.
     *
     * @return this assert
     * @throws AssertionError if the actual value is null
     */
    public SELF isNotNull() {
        return expect(a -> true, Fact.statement("expected not to be null"));
    }

    /**
     * Verifies that the actual value equals {@code expected} by {@link java.util.Objects#deepEquals}: null equals
     * null, and arrays are equal by content.
     *
     * @param expected the expected value; may be null
     * @return this assert
     * @throws AssertionError if the values are not equal
     */
    public SELF isEqualTo(@Nullable Object expected) {
        if (skipped() || areEqual(actual, expected)) {
            return self();
        }
        A a = actual;
        Representation r = representation();
        if (r.toStringOf(expected).equals(r.toStringOf(a))) {
            return failComparingWithoutActual(expected, a,
                    Fact.rendered("expected", rep -> identity(rep, expected)),
                    Fact.rendered("but was", rep -> identity(rep, a)));
        }
        return failComparing(expected, a, Fact.of("expected", expected));
    }

    /**
     * Verifies that the actual value does not equal {@code other}.
     *
     * @param other the value the actual value must differ from; may be null
     * @return this assert
     * @throws AssertionError if the values are equal
     */
    public SELF isNotEqualTo(@Nullable Object other) {
        if (skipped() || !areEqual(actual, other)) {
            return self();
        }
        return fail(Fact.of("expected not to be equal to", other));
    }

    /**
     * Verifies that the actual value is the same instance as {@code expected}.
     *
     * @param expected the expected instance; may be null
     * @return this assert
     * @throws AssertionError if the actual value is another instance
     */
    public SELF isSameAs(@Nullable Object expected) {
        if (skipped() || actual == expected) {
            return self();
        }
        A a = actual;
        return failWithoutActual(Fact.rendered("expected to be the same instance as", r -> identity(r, expected)),
                Fact.rendered("but was", r -> identity(r, a)));
    }

    /**
     * Verifies that the actual value is not the same instance as {@code other}.
     *
     * @param other the instance the actual value must not be; may be null
     * @return this assert
     * @throws AssertionError if the actual value is that instance
     */
    public SELF isNotSameAs(@Nullable Object other) {
        if (skipped() || actual != other) {
            return self();
        }
        return fail(Fact.of("expected not to be the same instance as", other));
    }

    /**
     * Verifies that the actual value equals one of {@code values}.
     *
     * @param values the candidates; may contain null
     * @return this assert
     * @throws AssertionError if no value equals the actual value
     * @throws IllegalArgumentException if {@code values} is null or empty
     */
    public SELF isIn(@Nullable Object... values) {
        Args.notEmpty(values, "values");
        return checkIn(Arrays.asList(values), true);
    }

    /**
     * Verifies that the actual value equals one of {@code values}.
     *
     * @param values the candidates; an empty iterable always fails
     * @return this assert
     * @throws AssertionError if no value equals the actual value
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF isIn(Iterable<?> values) {
        Args.notNull(values, "values");
        return checkIn(listOf(values), true);
    }

    /**
     * Verifies that the actual value equals none of {@code values}.
     *
     * @param values the values to avoid; may contain null
     * @return this assert
     * @throws AssertionError if a value equals the actual value
     * @throws IllegalArgumentException if {@code values} is null or empty
     */
    public SELF isNotIn(@Nullable Object... values) {
        Args.notEmpty(values, "values");
        return checkIn(Arrays.asList(values), false);
    }

    /**
     * Verifies that the actual value equals none of {@code values}.
     *
     * @param values the values to avoid
     * @return this assert
     * @throws AssertionError if a value equals the actual value
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF isNotIn(Iterable<?> values) {
        Args.notNull(values, "values");
        return checkIn(listOf(values), false);
    }

    private SELF checkIn(List<?> values, boolean in) {
        if (skipped()) {
            return self();
        }
        boolean found = false;
        for (Object value : values) {
            found |= areEqual(actual, value);
        }
        if (found == in) {
            return self();
        }
        return fail(Fact.of(in ? "expected to be one of" : "expected not to be one of", values));
    }

    // ---- type ----

    /**
     * Verifies that the actual value is an instance of {@code type}.
     *
     * @param type the type
     * @return this assert
     * @throws AssertionError if the actual value is null or not an instance of {@code type}
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF isInstanceOf(Class<?> type) {
        Args.notNull(type, "type");
        return expect(type::isInstance, List.of(Fact.of("expected to be an instance of", type)), AbstractAssert::actualType);
    }

    /**
     * Verifies that the actual value is not an instance of {@code type}.
     *
     * @param type the type
     * @return this assert
     * @throws AssertionError if the actual value is null or an instance of {@code type}
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF isNotInstanceOf(Class<?> type) {
        Args.notNull(type, "type");
        return expect(a -> !type.isInstance(a), List.of(Fact.of("expected not to be an instance of", type)),
                AbstractAssert::actualType);
    }

    /**
     * Verifies that the actual value is an instance of at least one of {@code types}.
     *
     * @param types the types
     * @return this assert
     * @throws AssertionError if the actual value is null or an instance of none of the types
     * @throws IllegalArgumentException if {@code types} is null, empty or contains null
     */
    public SELF isInstanceOfAny(Class<?>... types) {
        Args.notEmpty(types, "types");
        Args.noNullElements(types, "types");
        return expect(a -> instanceOfAny(a, types), List.of(Fact.of("expected to be an instance of any of", Arrays.asList(types))),
                AbstractAssert::actualType);
    }

    /**
     * Verifies that the actual value is an instance of none of {@code types}.
     *
     * @param types the types
     * @return this assert
     * @throws AssertionError if the actual value is null or an instance of one of the types
     * @throws IllegalArgumentException if {@code types} is null, empty or contains null
     */
    public SELF isNotInstanceOfAny(Class<?>... types) {
        Args.notEmpty(types, "types");
        Args.noNullElements(types, "types");
        return expect(a -> !instanceOfAny(a, types),
                List.of(Fact.of("expected not to be an instance of any of", Arrays.asList(types))), AbstractAssert::actualType);
    }

    /**
     * Verifies that the class of the actual value is exactly {@code type}.
     *
     * @param type the type
     * @return this assert
     * @throws AssertionError if the actual value is null or its class is another class
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF isExactlyInstanceOf(Class<?> type) {
        Args.notNull(type, "type");
        return expect(a -> a.getClass() == type, List.of(Fact.of("expected to be exactly an instance of", type)),
                AbstractAssert::actualType);
    }

    /**
     * Verifies that the class of the actual value is not exactly {@code type}.
     *
     * @param type the type
     * @return this assert
     * @throws AssertionError if the actual value is null or its class is {@code type}
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF isNotExactlyInstanceOf(Class<?> type) {
        Args.notNull(type, "type");
        return expect(a -> a.getClass() != type, List.of(Fact.of("expected not to be exactly an instance of", type)),
                AbstractAssert::actualType);
    }

    /**
     * Verifies that the actual value has the same class as {@code other}.
     *
     * @param other the object whose class is expected
     * @return this assert
     * @throws AssertionError if the actual value is null or of another class
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF hasSameClassAs(Object other) {
        Args.notNull(other, "other");
        return expectValue("type", other.getClass(), Object::getClass);
    }

    /**
     * Verifies that the actual value does not have the same class as {@code other}.
     *
     * @param other the object whose class the actual value must not have
     * @return this assert
     * @throws AssertionError if the actual value is null or of the same class
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF doesNotHaveSameClassAs(Object other) {
        Args.notNull(other, "other");
        return expect(a -> a.getClass() != other.getClass(), List.of(Fact.of("expected not to have the same type as", other)),
                AbstractAssert::actualType);
    }

    // ---- toString / hashCode ----

    /**
     * Verifies that {@code toString()} of the actual value equals {@code expected}.
     *
     * @param expected the expected text
     * @return this assert
     * @throws AssertionError if the actual value is null or its text differs
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public SELF hasToString(String expected) {
        Args.notNull(expected, "expected");
        return expectValue("toString()", expected, Object::toString);
    }

    /**
     * Verifies that {@code toString()} of the actual value differs from {@code other}.
     *
     * @param other the text the actual value must not have
     * @return this assert
     * @throws AssertionError if the actual value is null or its text equals {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF doesNotHaveToString(String other) {
        Args.notNull(other, "other");
        return expect(a -> !other.equals(a.toString()), Fact.of("expected toString() not to be", other));
    }

    /**
     * Verifies that the actual value has the same hash code as {@code other}.
     *
     * @param other the object whose hash code is expected
     * @return this assert
     * @throws AssertionError if the actual value is null or its hash code differs
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF hasSameHashCodeAs(Object other) {
        Args.notNull(other, "other");
        return expectValue("hashCode", other.hashCode(), Object::hashCode);
    }

    // ---- conditions ----

    /**
     * Verifies that the actual value satisfies {@code condition}.
     *
     * @param condition the condition
     * @return this assert
     * @throws AssertionError if the actual value is null or does not satisfy the condition
     * @throws IllegalArgumentException if {@code condition} is null
     */
    public SELF matches(Predicate<? super A> condition) {
        Args.notNull(condition, "condition");
        return expect(condition, Fact.statement("expected to match the given condition"));
    }

    /**
     * Verifies that the actual value satisfies {@code condition}, described in the failure message by
     * {@code description}.
     *
     * @param description what the condition means
     * @param condition the condition
     * @return this assert
     * @throws AssertionError if the actual value is null or does not satisfy the condition
     * @throws IllegalArgumentException if an argument is null
     */
    public SELF matches(String description, Predicate<? super A> condition) {
        Args.notNull(description, "description");
        Args.notNull(condition, "condition");
        return expect(condition, Fact.text("expected to match", description));
    }

    /**
     * Verifies that the actual value does not satisfy {@code condition}.
     *
     * @param condition the condition
     * @return this assert
     * @throws AssertionError if the actual value is null or satisfies the condition
     * @throws IllegalArgumentException if {@code condition} is null
     */
    public SELF doesNotMatch(Predicate<? super A> condition) {
        Args.notNull(condition, "condition");
        return expect(a -> !condition.test(a), Fact.statement("expected not to match the given condition"));
    }

    /**
     * Verifies that the actual value does not satisfy {@code condition}, described in the failure message by
     * {@code description}.
     *
     * @param description what the condition means
     * @param condition the condition
     * @return this assert
     * @throws AssertionError if the actual value is null or satisfies the condition
     * @throws IllegalArgumentException if an argument is null
     */
    public SELF doesNotMatch(String description, Predicate<? super A> condition) {
        Args.notNull(description, "description");
        Args.notNull(condition, "condition");
        return expect(a -> !condition.test(a), Fact.text("expected not to match", description));
    }

    /**
     * Verifies that the actual value meets all {@code requirements}, written as nested assertions. They run in order
     * and stop at the first failure, which is reported through this chain.
     *
     * @param requirements the requirements
     * @return this assert
     * @throws AssertionError if the actual value is null or a requirement fails
     * @throws IllegalArgumentException if {@code requirements} is null, empty or contains null
     */
    @SafeVarargs
    public final SELF satisfies(ThrowingConsumer<? super A>... requirements) {
        Args.notEmpty(requirements, "requirements");
        Args.noNullElements(requirements, "requirements");
        if (skipped()) {
            return self();
        }
        A a = actual;
        if (a == null) {
            return fail(Fact.statement("expected not to be null"));
        }
        for (ThrowingConsumer<? super A> requirement : requirements) {
            AssertionError error = check(requirement, a);
            if (error != null) {
                reportNested(error);
                return self();
            }
        }
        return self();
    }

    /**
     * Verifies that the actual value meets at least one of {@code requirements}.
     *
     * @param requirements the requirements
     * @return this assert
     * @throws AssertionError if the actual value is null or every requirement fails
     * @throws IllegalArgumentException if {@code requirements} is null, empty or contains null
     */
    @SafeVarargs
    public final SELF satisfiesAnyOf(ThrowingConsumer<? super A>... requirements) {
        Args.notEmpty(requirements, "requirements");
        Args.noNullElements(requirements, "requirements");
        if (skipped()) {
            return self();
        }
        Fact expectation = Fact.statement("expected to satisfy at least one of the given requirements");
        A a = actual;
        if (a == null) {
            return fail(expectation);
        }
        List<Fact> facts = new ArrayList<>();
        facts.add(expectation);
        for (int i = 0; i < requirements.length; i++) {
            AssertionError error = check(requirements[i], a);
            if (error == null) {
                return self();
            }
            facts.add(Fact.text("requirement [" + i + "]", "\n" + indent(String.valueOf(error.getMessage()))));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * Verifies that {@code extractor} applied to the actual value returns {@code expected}.
     *
     * @param expected the expected result; may be null
     * @param extractor computes the value to compare
     * @param <R> the type of the result
     * @return this assert
     * @throws AssertionError if the actual value is null or the result differs
     * @throws IllegalArgumentException if {@code extractor} is null
     */
    public <R> SELF returns(@Nullable R expected, Function<? super A, ? extends R> extractor) {
        Args.notNull(extractor, "extractor");
        return expectValue("extracted value", expected, extractor);
    }

    // ---- navigation ----

    /**
     * Verifies that the actual value is an instance of {@code type} and returns an {@link ObjectAssert} on it.
     *
     * @param type the type
     * @param <T> the type
     * @return an assert on the same value, typed as {@code T}
     * @throws AssertionError if the actual value is null or not an instance of {@code type}
     * @throws IllegalArgumentException if {@code type} is null
     */
    public <T> ObjectAssert<T> asInstanceOf(Class<T> type) {
        return asInstanceOf(type, ObjectAssert::new);
    }

    /**
     * Verifies that the actual value is an instance of {@code type} and returns the assert {@code factory} creates
     * for it, for example {@code asInstanceOf(String.class, Asserts::that)}.
     *
     * @param type the type
     * @param factory creates the assert for the value
     * @param <T> the type
     * @param <S> the type of the returned assert
     * @return the new assert, which keeps this chain's description, representation and formatter
     * @throws AssertionError if the actual value is null or not an instance of {@code type}
     * @throws IllegalArgumentException if an argument is null
     */
    public <T, S extends AbstractAssert<?, ?>> S asInstanceOf(Class<T> type, AssertFactory<T, S> factory) {
        Args.notNull(type, "type");
        Args.notNull(factory, "factory");
        return navigate(type::isInstance, type::cast, factory, Fact.of("expected to be an instance of", type));
    }

    /**
     * Returns a {@link StringAssert} on {@code toString()} of the actual value.
     *
     * @return the new assert
     * @throws AssertionError if the actual value is null
     */
    public StringAssert asString() {
        return navigate(a -> true, Object::toString, StringAssert::new, Fact.statement("expected not to be null"));
    }

    /**
     * Not an assertion. Always throws: use {@link #isEqualTo(Object)}.
     *
     * @param other ignored
     * @return never returns
     * @throws UnsupportedOperationException always
     * @deprecated {@code equals} compares assert objects, not values; use {@link #isEqualTo(Object)}
     */
    @Deprecated
    @Override
    public final boolean equals(@Nullable Object other) {
        throw new UnsupportedOperationException("equals() is not an assertion; use isEqualTo()");
    }

    /**
     * Returns a constant; assert objects are not meant to be stored in hash-based collections.
     *
     * @return 1
     */
    @Override
    public final int hashCode() {
        return 1;
    }

    // ---- extension API ----

    /**
     * Returns this object as {@code SELF}.
     *
     * @return this assert
     */
    @SuppressWarnings("unchecked")
    protected final SELF self() {
        return (SELF) this;
    }

    /**
     * Fails with {@code facts} followed by {@code but was: <actual>} unless the actual value is non-null and satisfies
     * {@code condition}. The condition is never called with null.
     *
     * @param condition the condition on a non-null actual value
     * @param facts the facts that state the expectation
     * @return this assert
     * @throws AssertionError if the actual value is null or does not satisfy the condition
     */
    protected final SELF expect(Predicate<? super A> condition, Fact... facts) {
        return expect(condition, Arrays.asList(facts), a -> List.of());
    }

    /**
     * As {@link #expect(Predicate, Fact...)}; {@code diagnostics} is called only on failure with a non-null actual
     * value, and its facts are inserted before {@code but was}.
     *
     * @param condition the condition on a non-null actual value
     * @param expectation the facts that state the expectation
     * @param diagnostics computes further facts from the failing actual value
     * @return this assert
     * @throws AssertionError if the actual value is null or does not satisfy the condition
     */
    protected final SELF expect(Predicate<? super A> condition, List<Fact> expectation,
                                Function<? super A, List<Fact>> diagnostics) {
        if (context.skipped) {
            return self();
        }
        A a = actual;
        if (a != null && condition.test(a)) {
            return self();
        }
        List<Fact> all = new ArrayList<>(expectation);
        if (a != null) {
            all.addAll(diagnostics.apply(a));
        }
        return fail(all.toArray(new Fact[0]));
    }

    /**
     * Fails unless {@code extractor} applied to the actual value equals {@code expected}. The facts are
     * {@code expected <what>}, {@code actual <what>} and {@code but was}; the error carries both values for IDE diffs.
     *
     * @param what the name of the extracted property, for example {@code "currency"}
     * @param expected the expected property value; may be null
     * @param extractor reads the property from a non-null actual value
     * @param <V> the type of the property
     * @return this assert
     * @throws AssertionError if the actual value is null or the property differs
     */
    protected final <V> SELF expectValue(String what, @Nullable V expected, Function<? super A, ? extends V> extractor) {
        if (context.skipped) {
            return self();
        }
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected " + what, expected));
        }
        V value = extractor.apply(a);
        if (areEqual(value, expected)) {
            return self();
        }
        return failComparing(expected, value, Fact.of("expected " + what, expected), Fact.of("actual " + what, value));
    }

    /**
     * Reports a failure made of {@code facts} followed by {@code but was: <actual>}. The failure handler may return
     * normally, so always write {@code return fail(...)}.
     *
     * @param facts the facts of the failure
     * @return this assert, when the failure handler does not throw
     * @throws AssertionError the failure, with the default failure handler
     */
    protected final SELF fail(Fact... facts) {
        return report(facts, true, false, null, null, failureCause());
    }

    /**
     * As {@link #fail(Fact...)}, and the error carries {@code expected} and {@code actualValue} so that IDEs can show
     * a diff.
     *
     * @param expected the expected value
     * @param actualValue the actual value to compare with
     * @param facts the facts of the failure
     * @return this assert, when the failure handler does not throw
     * @throws AssertionError the failure, with the default failure handler
     */
    protected final SELF failComparing(@Nullable Object expected, @Nullable Object actualValue, Fact... facts) {
        return report(facts, true, true, expected, actualValue, failureCause());
    }

    /**
     * The equality used by this chain: {@link Objects#deepEquals} in 2.0.
     *
     * @param a a value
     * @param b another value
     * @return whether the values are equal
     */
    protected final boolean areEqual(@Nullable Object a, @Nullable Object b) {
        return Objects.deepEquals(a, b);
    }

    /**
     * Creates an assert on {@code value} that inherits this chain's description, message override, representation,
     * formatter and failure handling.
     *
     * @param value the value of the new assert
     * @param factory creates the new assert
     * @param <T> the type of the value
     * @param <S> the type of the new assert
     * @return the new assert
     * @throws IllegalArgumentException if {@code factory} is null
     * @throws IllegalStateException if {@code factory} returns null
     */
    protected final <T, S extends AbstractAssert<?, ?>> S derive(@Nullable T value, AssertFactory<T, S> factory) {
        Args.notNull(factory, "factory");
        S derived = factory.create(value);
        if (derived == null) {
            throw new IllegalStateException("the factory returned null");
        }
        ((AbstractAssert<?, ?>) derived).context = context.copy();
        return derived;
    }

    /**
     * Navigates to a value derived from the actual value. Fails with {@code facts} followed by {@code but was} when
     * the actual value is null or {@code precondition} is false; otherwise derives an assert on
     * {@code step.apply(actual)}.
     *
     * @param precondition must hold for the step to be taken
     * @param step computes the new value from a non-null actual value
     * @param factory creates the new assert
     * @param facts the facts reported when the precondition does not hold
     * @param <T> the type of the new value
     * @param <S> the type of the new assert
     * @return the new assert
     * @throws AssertionError if the actual value is null or the precondition does not hold
     */
    protected final <T, S extends AbstractAssert<?, ?>> S navigate(Predicate<? super A> precondition,
                                                                  Function<? super A, ? extends T> step,
                                                                  AssertFactory<T, S> factory, Fact... facts) {
        A a = actual;
        if (!context.skipped && a != null && precondition.test(a)) {
            return derive(step.apply(a), factory);
        }
        if (!context.skipped) {
            fail(facts);
        }
        // reached only when the failure handler did not throw: later assertions on it do nothing
        S dead = derive(null, factory);
        ((AbstractAssert<?, ?>) dead).context.skipped = true;
        return dead;
    }

    // ---- package-private ----

    final SELF failWithoutActual(Fact... facts) {
        return report(facts, false, false, null, null, failureCause());
    }

    final SELF failWithCause(@Nullable Throwable cause, Fact... facts) {
        return report(facts, false, false, null, null, cause);
    }

    final SELF failComparingWithoutActual(@Nullable Object expected, @Nullable Object actualValue, Fact... facts) {
        return report(facts, false, true, expected, actualValue, failureCause());
    }

    final SELF bind(FailureHandler handler) {
        context.handler = handler;
        return self();
    }

    final Context context() {
        return context;
    }

    final boolean skipped() {
        return context.skipped;
    }

    final Representation representation() {
        Representation r = context.representation;
        return r != null ? r : Defaults.representation();
    }

    @Nullable Object actualForMessage() {
        return actual;
    }

    @Nullable Throwable failureCause() {
        return null;
    }

    /** Reports the failure of a nested assertion through this chain. */
    final void reportNested(AssertionError nested) {
        if (context.skipped) {
            return;
        }
        if (context.description == null && context.failMessage == null) {
            context.handler.handle(nested);
            return;
        }
        String text = context.failMessage != null
                ? Templates.format(context.failMessage, context.failMessageArgs)
                : String.valueOf(nested.getMessage());
        String message = formatter().format(description(), List.of(Fact.statement(text)), representation());
        AssertionFailedError error;
        if (nested instanceof AssertionFailedError afe && afe.isExpectedDefined() && afe.isActualDefined()) {
            error = new AssertionFailedError(message, afe.getExpected(), afe.getActual(), nested);
        } else {
            error = new AssertionFailedError(message, nested);
        }
        context.handler.handle(error);
    }

    /** Runs a requirement; returns its assertion failure or null. Other throwables propagate, checked ones wrapped. */
    static <T> @Nullable AssertionError check(ThrowingConsumer<? super T> requirement, T value) {
        try {
            requirement.accept(value);
            return null;
        } catch (AssertionError e) {
            return e;
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /** The facts listing nested failures: at most ten, then a count of the rest. */
    static List<Fact> nestedFacts(List<NestedFailure> failures) {
        List<Fact> facts = new ArrayList<>();
        for (int i = 0; i < Math.min(failures.size(), MAX_NESTED); i++) {
            NestedFailure failure = failures.get(i);
            facts.add(Fact.rendered(failure.label(), r -> r.toStringOf(failure.subject()) + "\n"
                    + indent(String.valueOf(failure.error().getMessage()))));
        }
        if (failures.size() > MAX_NESTED) {
            facts.add(Fact.statement("... (" + (failures.size() - MAX_NESTED) + " more)"));
        }
        return facts;
    }

    static String indent(String text) {
        return "  " + text.replace("\n", "\n  ");
    }

    static List<@Nullable Object> listOf(Iterable<?> values) {
        List<@Nullable Object> list = new ArrayList<>();
        for (Object value : values) {
            list.add(value);
        }
        return list;
    }

    private @Nullable String description() {
        String d = context.description;
        return d == null ? null : Templates.format(d, context.descriptionArgs);
    }

    private MessageFormatter formatter() {
        MessageFormatter f = context.formatter;
        return f != null ? f : Defaults.formatter();
    }

    private static boolean instanceOfAny(Object value, Class<?>[] types) {
        for (Class<?> type : types) {
            if (type.isInstance(value)) {
                return true;
            }
        }
        return false;
    }

    private static List<Fact> actualType(Object value) {
        return List.of(Fact.of("actual type", value.getClass()));
    }

    private static String identity(Representation r, @Nullable Object value) {
        if (value == null) {
            return "null";
        }
        return r.toStringOf(value) + " (" + value.getClass().getName() + "@"
                + Integer.toHexString(System.identityHashCode(value)) + ")";
    }

    private AssertionFailedError build(Fact[] facts, boolean withActual, boolean comparing, @Nullable Object expected,
                                       @Nullable Object actualValue, @Nullable Throwable cause) {
        Representation r = representation();
        List<Fact> all = new ArrayList<>();
        if (context.failMessage != null) {
            all.add(Fact.statement(Templates.format(context.failMessage, context.failMessageArgs)));
        } else {
            all.addAll(Arrays.asList(facts));
            if (withActual) {
                all.add(Fact.of("but was", actualForMessage()));
            }
        }
        String message = formatter().format(description(), List.copyOf(all), r);
        return comparing
                ? new AssertionFailedError(message, ValueWrapper.create(expected, r.toStringOf(expected)),
                ValueWrapper.create(actualValue, r.toStringOf(actualValue)), cause)
                : new AssertionFailedError(message, cause);
    }

    private SELF report(Fact[] facts, boolean withActual, boolean comparing, @Nullable Object expected,
                        @Nullable Object actualValue, @Nullable Throwable cause) {
        // nothing is built or rendered on a skipped chain
        if (!context.skipped) {
            context.handler.handle(build(facts, withActual, comparing, expected, actualValue, cause));
        }
        return self();
    }
}
