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

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.core.AssertFactory;
import io.github.ones1kk.assertion.core.ThrowingConsumer;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Nested;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.object.ObjectAssert;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * Assertions on {@link Optional}s.
 *
 * @param <T> the type of the contained value
 */
public final class OptionalAssert<T> extends AbstractAssert<OptionalAssert<T>, Optional<? extends T>> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code OptionalAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public OptionalAssert(@Nullable Optional<? extends T> actual) {
        super(actual);
    }

    /**
     * Verifies that a value is present.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or empty
     */
    public OptionalAssert<T> isPresent() {
        Optional<? extends T> a = actual;
        if (a != null && a.isPresent()) {
            return self();
        }
        return fail(Fact.statement("expected to be present"));
    }

    /**
     * Verifies that no value is present.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or present
     */
    public OptionalAssert<T> isEmpty() {
        Optional<? extends T> o = actual;
        if (o != null && o.isEmpty()) {
            return self();
        }
        return fail(Fact.statement("expected to be empty"));
    }

    /**
     * Verifies that a value equal to {@code expected} is present.
     *
     * @param expected the expected value
     * @return this assert
     * @throws AssertException if the actual value is null, empty or holds another value
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public OptionalAssert<T> hasValue(T expected) {
        Args.notNull(expected, "expected");
        Optional<? extends T> a = actual;
        Fact expectation = Fact.of("expected to have value", expected);
        if (a == null || a.isEmpty()) {
            return fail(expectation);
        }
        T value = a.get();
        return areEqual(value, expected) ? self() : failComparing(expected, value, expectation);
    }

    /**
     * Verifies that a value is present and satisfies {@code condition}.
     *
     * @param condition the condition
     * @return this assert
     * @throws AssertException if the actual value is null, empty or holds a value that does not match
     * @throws IllegalArgumentException if {@code condition} is null
     */
    public OptionalAssert<T> hasValueMatching(Predicate<? super T> condition) {
        Args.notNull(condition, "condition");
        Optional<? extends T> o = actual;
        if (o != null && o.isPresent() && condition.test(o.get())) {
            return self();
        }
        return fail(Fact.statement("expected value to match the given condition"));
    }

    /**
     * Verifies that a value is present and meets {@code requirements}, written as nested assertions.
     *
     * @param requirements the requirements
     * @return this assert
     * @throws AssertException if the actual value is null, empty or holds a value that fails
     * @throws IllegalArgumentException if {@code requirements} is null
     */
    public OptionalAssert<T> hasValueSatisfying(ThrowingConsumer<? super T> requirements) {
        Args.notNull(requirements, "requirements");
        Optional<? extends T> a = actual;
        if (a == null || a.isEmpty()) {
            return fail(Fact.statement("expected to be present"));
        }
        T value = a.get();
        RuntimeException error = Nested.check(() -> requirements.accept(value));
        if (error == null) {
            return self();
        }
        List<Fact> facts = new ArrayList<>();
        facts.add(Fact.statement("expected value to satisfy the given requirements"));
        facts.addAll(Nested.facts(List.of(new Nested.NestedFailure("value", value, error))));
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * Returns an assert on the contained value.
     *
     * @return the new assert
     * @throws AssertException if the actual value is null or empty
     */
    public ObjectAssert<T> value() {
        return value(ObjectAssert::new);
    }

    /**
     * Returns the assert {@code factory} creates for the contained value.
     *
     * @param factory creates the new assert
     * @param <S> the type of the new assert
     * @return the new assert
     * @throws AssertException if the actual value is null or empty
     * @throws IllegalArgumentException if {@code factory} is null
     */
    public <S extends AbstractAssert<?, ?>> S value(AssertFactory<T, S> factory) {
        Args.notNull(factory, "factory");
        return navigate(Optional::isPresent, o -> o.get(), factory, Fact.statement("expected to be present"));
    }
}
