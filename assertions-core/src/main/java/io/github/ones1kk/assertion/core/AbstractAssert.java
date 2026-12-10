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

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Chain;
import io.github.ones1kk.assertion.internal.Elements;
import io.github.ones1kk.assertion.internal.Nested;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import io.github.ones1kk.assertion.object.ObjectAssert;
import io.github.ones1kk.assertion.text.StringAssert;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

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

    /** The value under test; may be null. */
    protected final @Nullable A actual;

    static {
        Chain.install(a -> ((AbstractAssert<?, ?>) a).chain, a -> ((AbstractAssert<?, ?>) a).chain());
    }

    // created on first need: by a setting, a failure handler or a failure; a passing chain allocates none
    private @Nullable Chain chain;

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
     * Same as {@link #describedAs(String)}.
     *
     * @param description the description
     * @return this assert
     * @throws IllegalArgumentException if {@code description} is null
     */
    public SELF as(String description) {
        return describedAs(description);
    }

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
     * Prefixes every later failure of this chain with a {@code [description]} line. The description is printed as it
     * is, {@code {}} included. Unlike {@link #describedAs(String, Object...)}, the call creates no argument array.
     *
     * @param description the description
     * @return this assert
     * @throws IllegalArgumentException if {@code description} is null
     */
    public SELF describedAs(String description) {
        chain().describe(Args.notNull(description, "description"));
        return self();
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
        chain().describe(Args.notNull(description, "description"), args);
        return self();
    }

    /**
     * Replaces the facts of every later failure of this chain with {@code message}. The description line and the
     * cause are kept. The message is printed as it is, {@code {}} included. Unlike
     * {@link #withFailMessage(String, Object...)}, the call creates no argument array.
     *
     * @param message the message
     * @return this assert
     * @throws IllegalArgumentException if {@code message} is null
     */
    public SELF withFailMessage(String message) {
        chain().failMessage(Args.notNull(message, "message"));
        return self();
    }

    /**
     * Replaces the facts of every later failure of this chain with {@code message}. The description line and the
     * cause are kept.
     *
     * @param message the message, with {@code {}} placeholders
     * @param args the values of the placeholders
     * @return this assert
     * @throws IllegalArgumentException if {@code message} is null
     */
    public SELF withFailMessage(String message, Object... args) {
        chain().failMessage(Args.notNull(message, "message"), args);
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
        chain().representation(Args.notNull(representation, "representation"));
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
        chain().formatter(Args.notNull(formatter, "formatter"));
        return self();
    }

    /**
     * Creates the exceptions of this chain's failures with {@code factory}. Asserts derived from this chain inherit
     * it.
     *
     * @param factory the exception factory
     * @return this assert
     * @throws IllegalArgumentException if {@code factory} is null
     */
    public SELF withExceptionFactory(ExceptionFactory factory) {
        chain().exceptionFactory(Args.notNull(factory, "factory"));
        return self();
    }

    /**
     * Throws the exception {@code constructor} creates from the message on this chain's failures, for example
     * {@code withException(IllegalStateException::new)}. Asserts derived from this chain inherit it.
     *
     * @param constructor creates the exception from the failure message
     * @return this assert
     * @throws IllegalArgumentException if {@code constructor} is null
     */
    public SELF withException(Function<? super String, ? extends RuntimeException> constructor) {
        Args.notNull(constructor, "constructor");
        chain().exceptionFactory(ExceptionFactory.ofMessage(constructor));
        return self();
    }

    /**
     * Sets the error code of this chain's failures, for example {@code "order.amount.positive"}. It replaces the
     * default code of a check that has one ({@link #failWithCode(String, Fact...)}). Asserts derived from this chain
     * inherit it. The code is {@link io.github.ones1kk.assertion.failure.Failure#code()}; the library does not
     * interpret it.
     *
     * <pre>{@code
     * that(order.amount()).withCode("order.amount.positive").isPositive();
     * }</pre>
     *
     * @param code the error code
     * @return this assert
     * @throws IllegalArgumentException if {@code code} is null
     */
    public SELF withCode(String code) {
        chain().code(Args.notNull(code, "code"));
        return self();
    }

    // ---- identity and equality ----

    /**
     * Verifies that the actual value is null.
     *
     * @return this assert
     * @throws AssertException if the actual value is not null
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
     * @throws AssertException if the actual value is null
     */
    public SELF isNotNull() {
        A a = actual;
        if (a != null) {
            return self();
        }
        return fail(Fact.statement("expected not to be null"));
    }

    /**
     * Verifies that the actual value equals {@code expected} by {@link java.util.Objects#deepEquals}: null equals
     * null, and arrays are equal by content.
     *
     * @param expected the expected value; may be null
     * @return this assert
     * @throws AssertException if the values are not equal
     */
    public SELF isEqualTo(@Nullable Object expected) {
        if (skipped() || areEqual(actual, expected)) {
            return self();
        }
        A a = actual;
        Representation r = chain().effectiveRepresentation();
        if (r.toStringOf(expected).equals(r.toStringOf(a))) {
            chain().report(new Fact[] {Fact.rendered("expected", rep -> identity(rep, expected)),
                    Fact.rendered("but was", rep -> identity(rep, a))}, null, failureCause());
            return self();
        }
        return failComparing(expected, a, Fact.of("expected", expected));
    }

    /**
     * Verifies that the actual value does not equal {@code other}.
     *
     * @param other the value the actual value must differ from; may be null
     * @return this assert
     * @throws AssertException if the values are equal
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
     * @throws AssertException if the actual value is another instance
     */
    public SELF isSameAs(@Nullable Object expected) {
        if (skipped() || actual == expected) {
            return self();
        }
        A a = actual;
        chain().report(new Fact[] {Fact.rendered("expected to be the same instance as", r -> identity(r, expected)),
                Fact.rendered("but was", r -> identity(r, a))}, null, failureCause());
        return self();
    }

    /**
     * Verifies that the actual value is not the same instance as {@code other}.
     *
     * @param other the instance the actual value must not be; may be null
     * @return this assert
     * @throws AssertException if the actual value is that instance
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
     * @throws AssertException if no value equals the actual value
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
     * @throws AssertException if no value equals the actual value
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF isIn(Iterable<?> values) {
        Args.notNull(values, "values");
        return checkIn(Elements.listOf(values), true);
    }

    /**
     * Verifies that the actual value equals none of {@code values}.
     *
     * @param values the values to avoid; may contain null
     * @return this assert
     * @throws AssertException if a value equals the actual value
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
     * @throws AssertException if a value equals the actual value
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF isNotIn(Iterable<?> values) {
        Args.notNull(values, "values");
        return checkIn(Elements.listOf(values), false);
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
     * @throws AssertException if the actual value is null or not an instance of {@code type}
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF isInstanceOf(Class<?> type) {
        Args.notNull(type, "type");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected to be an instance of", type));
        }
        if (type.isInstance(a)) {
            return self();
        }
        return fail(Fact.of("expected to be an instance of", type), Fact.of("actual type", a.getClass()));
    }

    /**
     * Verifies that the actual value is not an instance of {@code type}.
     *
     * @param type the type
     * @return this assert
     * @throws AssertException if the actual value is null or an instance of {@code type}
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF isNotInstanceOf(Class<?> type) {
        Args.notNull(type, "type");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected not to be an instance of", type));
        }
        if (!type.isInstance(a)) {
            return self();
        }
        return fail(Fact.of("expected not to be an instance of", type), Fact.of("actual type", a.getClass()));
    }

    /**
     * Verifies that the actual value is an instance of at least one of {@code types}.
     *
     * @param types the types
     * @return this assert
     * @throws AssertException if the actual value is null or an instance of none of the types
     * @throws IllegalArgumentException if {@code types} is null, empty or contains null
     */
    public SELF isInstanceOfAny(Class<?>... types) {
        Args.notEmpty(types, "types");
        Args.noNullElements(types, "types");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected to be an instance of any of", Arrays.asList(types)));
        }
        if (instanceOfAny(a, types)) {
            return self();
        }
        return fail(Fact.of("expected to be an instance of any of", Arrays.asList(types)), Fact.of("actual type", a.getClass()));
    }

    /**
     * Verifies that the actual value is an instance of none of {@code types}.
     *
     * @param types the types
     * @return this assert
     * @throws AssertException if the actual value is null or an instance of one of the types
     * @throws IllegalArgumentException if {@code types} is null, empty or contains null
     */
    public SELF isNotInstanceOfAny(Class<?>... types) {
        Args.notEmpty(types, "types");
        Args.noNullElements(types, "types");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected not to be an instance of any of", Arrays.asList(types)));
        }
        if (!instanceOfAny(a, types)) {
            return self();
        }
        return fail(Fact.of("expected not to be an instance of any of", Arrays.asList(types)), Fact.of("actual type", a.getClass()));
    }

    /**
     * Verifies that the class of the actual value is exactly {@code type}.
     *
     * @param type the type
     * @return this assert
     * @throws AssertException if the actual value is null or its class is another class
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF isExactlyInstanceOf(Class<?> type) {
        Args.notNull(type, "type");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected to be exactly an instance of", type));
        }
        if (a.getClass() == type) {
            return self();
        }
        return fail(Fact.of("expected to be exactly an instance of", type), Fact.of("actual type", a.getClass()));
    }

    /**
     * Verifies that the class of the actual value is not exactly {@code type}.
     *
     * @param type the type
     * @return this assert
     * @throws AssertException if the actual value is null or its class is {@code type}
     * @throws IllegalArgumentException if {@code type} is null
     */
    public SELF isNotExactlyInstanceOf(Class<?> type) {
        Args.notNull(type, "type");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected not to be exactly an instance of", type));
        }
        if (a.getClass() != type) {
            return self();
        }
        return fail(Fact.of("expected not to be exactly an instance of", type), Fact.of("actual type", a.getClass()));
    }

    /**
     * Verifies that the actual value has the same class as {@code other}.
     *
     * @param other the object whose class is expected
     * @return this assert
     * @throws AssertException if the actual value is null or of another class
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
     * @throws AssertException if the actual value is null or of the same class
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF doesNotHaveSameClassAs(Object other) {
        Args.notNull(other, "other");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected not to have the same type as", other));
        }
        if (a.getClass() != other.getClass()) {
            return self();
        }
        return fail(Fact.of("expected not to have the same type as", other), Fact.of("actual type", a.getClass()));
    }

    // ---- toString / hashCode ----

    /**
     * Verifies that {@code toString()} of the actual value equals {@code expected}.
     *
     * @param expected the expected text
     * @return this assert
     * @throws AssertException if the actual value is null or its text differs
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
     * @throws AssertException if the actual value is null or its text equals {@code other}
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF doesNotHaveToString(String other) {
        Args.notNull(other, "other");
        A a = actual;
        if (a != null && !other.equals(a.toString())) {
            return self();
        }
        return fail(Fact.of("expected toString() not to be", other));
    }

    /**
     * Verifies that the actual value has the same hash code as {@code other}.
     *
     * @param other the object whose hash code is expected
     * @return this assert
     * @throws AssertException if the actual value is null or its hash code differs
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
     * @throws AssertException if the actual value is null or does not satisfy the condition
     * @throws IllegalArgumentException if {@code condition} is null
     */
    public SELF matches(Predicate<? super A> condition) {
        Args.notNull(condition, "condition");
        A a = actual;
        if (a != null && condition.test(a)) {
            return self();
        }
        return fail(Fact.statement("expected to match the given condition"));
    }

    /**
     * Verifies that the actual value satisfies {@code condition}, described in the failure message by
     * {@code description}.
     *
     * @param description what the condition means
     * @param condition the condition
     * @return this assert
     * @throws AssertException if the actual value is null or does not satisfy the condition
     * @throws IllegalArgumentException if an argument is null
     */
    public SELF matches(String description, Predicate<? super A> condition) {
        Args.notNull(description, "description");
        Args.notNull(condition, "condition");
        A a = actual;
        if (a != null && condition.test(a)) {
            return self();
        }
        return fail(Fact.text("expected to match", description));
    }

    /**
     * Verifies that the actual value does not satisfy {@code condition}.
     *
     * @param condition the condition
     * @return this assert
     * @throws AssertException if the actual value is null or satisfies the condition
     * @throws IllegalArgumentException if {@code condition} is null
     */
    public SELF doesNotMatch(Predicate<? super A> condition) {
        Args.notNull(condition, "condition");
        A a = actual;
        if (a != null && !condition.test(a)) {
            return self();
        }
        return fail(Fact.statement("expected not to match the given condition"));
    }

    /**
     * Verifies that the actual value does not satisfy {@code condition}, described in the failure message by
     * {@code description}.
     *
     * @param description what the condition means
     * @param condition the condition
     * @return this assert
     * @throws AssertException if the actual value is null or satisfies the condition
     * @throws IllegalArgumentException if an argument is null
     */
    public SELF doesNotMatch(String description, Predicate<? super A> condition) {
        Args.notNull(description, "description");
        Args.notNull(condition, "condition");
        A a = actual;
        if (a != null && !condition.test(a)) {
            return self();
        }
        return fail(Fact.text("expected not to match", description));
    }

    /**
     * Verifies that the actual value meets all {@code requirements}, written as nested assertions. They run in order
     * and stop at the first failure, which is reported through this chain.
     *
     * @param requirements the requirements
     * @return this assert
     * @throws AssertException if the actual value is null or a requirement fails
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
            RuntimeException error = Nested.check(() -> requirement.accept(a));
            if (error != null) {
                chain().reportNested(error);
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
     * @throws AssertException if the actual value is null or every requirement fails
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
            ThrowingConsumer<? super A> requirement = requirements[i];
            RuntimeException error = Nested.check(() -> requirement.accept(a));
            if (error == null) {
                return self();
            }
            facts.add(Fact.text("requirement [" + i + "]", "\n" + Nested.indent(String.valueOf(error.getMessage()))));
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
     * @throws AssertException if the actual value is null or the result differs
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
     * @throws AssertException if the actual value is null or not an instance of {@code type}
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
     * @throws AssertException if the actual value is null or not an instance of {@code type}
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
     * @throws AssertException if the actual value is null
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
     * @throws AssertException if the actual value is null or does not satisfy the condition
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
     * @throws AssertException if the actual value is null or does not satisfy the condition
     */
    protected final SELF expect(Predicate<? super A> condition, List<Fact> expectation,
                                Function<? super A, List<Fact>> diagnostics) {
        if (skipped()) {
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
     * {@code expected <what>}, {@code actual <what>} and {@code but was}.
     *
     * @param what the name of the extracted property, for example {@code "currency"}
     * @param expected the expected property value; may be null
     * @param extractor reads the property from a non-null actual value
     * @param <V> the type of the property
     * @return this assert
     * @throws AssertException if the actual value is null or the property differs
     */
    protected final <V> SELF expectValue(String what, @Nullable V expected, Function<? super A, ? extends V> extractor) {
        if (skipped()) {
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
     * @throws AssertException the failure, with the default failure handler
     */
    protected final SELF fail(Fact... facts) {
        chain().report(facts, Fact.of("but was", shownActual()), failureCause());
        return self();
    }

    /**
     * As {@link #fail(Fact...)}, with an error code for the failure when the chain has none of its own
     * ({@link #withCode(String)}). For assert classes whose checks have stable codes, such as the checks of a domain
     * module.
     *
     * @param defaultCode the error code of this check
     * @param facts the facts of the failure
     * @return this assert, when the failure handler does not throw
     * @throws AssertException the failure, with the default failure handler
     * @throws IllegalArgumentException if {@code defaultCode} is null
     */
    protected final SELF failWithCode(String defaultCode, Fact... facts) {
        chain().report(Args.notNull(defaultCode, "defaultCode"), facts, Fact.of("but was", shownActual()), failureCause());
        return self();
    }

    /**
     * Same as {@link #fail(Fact...)}. The compared values are part of the facts; the exception carries no separate
     * expected and actual values.
     *
     * @param expected the expected value
     * @param actualValue the actual value to compare with
     * @param facts the facts of the failure
     * @return this assert, when the failure handler does not throw
     * @throws AssertException the failure, with the default failure handler
     */
    protected final SELF failComparing(@Nullable Object expected, @Nullable Object actualValue, Fact... facts) {
        chain().report(facts, Fact.of("but was", shownActual()), failureCause());
        return self();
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
        Chain c = chain;
        ((AbstractAssert<?, ?>) derived).chain = c == null ? null : c.copy();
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
     * @throws AssertException if the actual value is null or the precondition does not hold
     */
    protected final <T, S extends AbstractAssert<?, ?>> S navigate(Predicate<? super A> precondition,
                                                                  Function<? super A, ? extends T> step,
                                                                  AssertFactory<T, S> factory, Fact... facts) {
        A a = actual;
        if (!skipped() && a != null && precondition.test(a)) {
            return derive(step.apply(a), factory);
        }
        if (!skipped()) {
            fail(facts);
        }
        // reached only when the failure handler did not throw: later assertions on it do nothing
        S dead = derive(null, factory);
        ((AbstractAssert<?, ?>) dead).chain().skip();
        return dead;
    }

    /**
     * The value shown in the {@code but was} fact of a failure. Returns the actual value; override to show a masked
     * or converted form, for example a value that identifies a person.
     *
     * @return the value to show; may be null
     */
    protected @Nullable Object shownActual() {
        return actual;
    }

    /**
     * The cause attached to the failures of this chain. Returns null; the throwable asserts return the throwable
     * under test.
     *
     * @return the cause, or null
     */
    protected @Nullable Throwable failureCause() {
        return null;
    }

    private Chain chain() {
        Chain c = chain;
        if (c == null) {
            c = new Chain();
            chain = c;
        }
        return c;
    }

    private boolean skipped() {
        Chain c = chain;
        return c != null && c.skipped();
    }

    private static boolean instanceOfAny(Object value, Class<?>[] types) {
        for (Class<?> type : types) {
            if (type.isInstance(value)) {
                return true;
            }
        }
        return false;
    }


    private static String identity(Representation r, @Nullable Object value) {
        if (value == null) {
            return "null";
        }
        return r.toStringOf(value) + " (" + value.getClass().getName() + "@"
                + Integer.toHexString(System.identityHashCode(value)) + ")";
    }
}
