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
package io.github.ones1kk.assertion.collection;

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.core.AssertFactory;
import io.github.ones1kk.assertion.core.ThrowingConsumer;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Elements;
import io.github.ones1kk.assertion.internal.Nested;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.object.ObjectAssert;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * Everything about an ordered group of elements. Iterables, object arrays and primitive arrays differ only in
 * {@link #elements(Object)}; a custom container gets every assertion of this class by implementing that one method.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 * @param <E> the type of the elements
 */
public abstract class AbstractElementsAssert<SELF extends AbstractElementsAssert<SELF, A, E>, A, E extends @Nullable Object>
        extends AbstractAssert<SELF, A> {

    private @Nullable List<E> snapshot;

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractElementsAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Returns the elements of a non-null actual value, in iteration order. Called at most once per assert object;
     * the result is kept and only read, never modified. Return a view where the container allows it (a {@code List}
     * as it is, an array through {@code Arrays.asList}); copy only what can be read once.
     *
     * @param actual the non-null value under test
     * @return its elements
     */
    protected abstract List<E> elements(A actual);

    final List<E> snapshot() {
        List<E> s = snapshot;
        if (s == null) {
            A a = Args.notNull(actual, "actual");
            s = elements(a);
            snapshot = s;
        }
        return s;
    }

    /**
     * The elements as they were read, so that a one-shot iterable is shown as it was read. A collection or an array
     * is shown as it is, without reading its elements first.
     *
     * @return the elements, or null when the actual value is null
     */
    @Override
    protected @Nullable Object shownActual() {
        A a = actual;
        if (a == null) {
            return null;
        }
        List<E> s = snapshot;
        if (s != null) {
            return s;
        }
        return a instanceof Collection<?> || a.getClass().isArray() ? a : snapshot();
    }

    // size and emptiness of a collection or an array come from the container itself: no element is read or boxed
    private int count(A a) {
        if (a instanceof Collection<?> c) {
            return c.size();
        }
        return a.getClass().isArray() ? Array.getLength(a) : snapshot().size();
    }

    private SELF failSize(@Nullable A a, Fact expectation) {
        if (a == null) {
            return fail(expectation);
        }
        return fail(expectation, Fact.of("actual size", count(a)));
    }

    // the equality of areEqual, as a constant: a method reference to this would be a new object on every check
    private static final BiPredicate<@Nullable Object, @Nullable Object> EQUAL = Objects::deepEquals;

    private BiPredicate<@Nullable Object, @Nullable Object> eq() {
        return EQUAL;
    }

    // ---- size ----

    /**
     * Verifies that the group is empty.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has elements
     */
    public SELF isEmpty() {
        A a = actual;
        if (a != null && count(a) == 0) {
            return self();
        }
        return fail(Fact.statement("expected to be empty"));
    }

    /**
     * Verifies that the group has at least one element.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or empty
     */
    public SELF isNotEmpty() {
        A a = actual;
        if (a != null && count(a) != 0) {
            return self();
        }
        return fail(Fact.statement("expected not to be empty"));
    }

    /**
     * Verifies that the actual value is null or empty.
     *
     * @return this assert
     * @throws AssertException if the group has elements
     */
    public SELF isNullOrEmpty() {
        A a = actual;
        if (a == null || count(a) == 0) {
            return self();
        }
        return fail(Fact.statement("expected to be null or empty"));
    }

    /**
     * Verifies that the group has {@code expected} elements.
     *
     * @param expected the expected size
     * @return this assert
     * @throws AssertException if the actual value is null or has another size
     * @throws IllegalArgumentException if {@code expected} is negative
     */
    public SELF hasSize(int expected) {
        Args.notNegative(expected, "expected");
        A a = actual;
        if (a != null && count(a) == expected) {
            return self();
        }
        return failSize(a, Fact.of("expected size", expected));
    }

    /**
     * Verifies that the group has more than {@code size} elements.
     *
     * @param size the bound
     * @return this assert
     * @throws AssertException if the actual value is null or not larger
     * @throws IllegalArgumentException if {@code size} is negative
     */
    public SELF hasSizeGreaterThan(int size) {
        Args.notNegative(size, "size");
        A a = actual;
        if (a != null && count(a) > size) {
            return self();
        }
        return failSize(a, Fact.of("expected size to be greater than", size));
    }

    /**
     * Verifies that the group has at least {@code size} elements.
     *
     * @param size the bound
     * @return this assert
     * @throws AssertException if the actual value is null or smaller
     * @throws IllegalArgumentException if {@code size} is negative
     */
    public SELF hasSizeGreaterThanOrEqualTo(int size) {
        Args.notNegative(size, "size");
        A a = actual;
        if (a != null && count(a) >= size) {
            return self();
        }
        return failSize(a, Fact.of("expected size to be greater than or equal to", size));
    }

    /**
     * Verifies that the group has fewer than {@code size} elements.
     *
     * @param size the bound
     * @return this assert
     * @throws AssertException if the actual value is null or not smaller
     * @throws IllegalArgumentException if {@code size} is negative
     */
    public SELF hasSizeLessThan(int size) {
        Args.notNegative(size, "size");
        A a = actual;
        if (a != null && count(a) < size) {
            return self();
        }
        return failSize(a, Fact.of("expected size to be less than", size));
    }

    /**
     * Verifies that the group has at most {@code size} elements.
     *
     * @param size the bound
     * @return this assert
     * @throws AssertException if the actual value is null or larger
     * @throws IllegalArgumentException if {@code size} is negative
     */
    public SELF hasSizeLessThanOrEqualTo(int size) {
        Args.notNegative(size, "size");
        A a = actual;
        if (a != null && count(a) <= size) {
            return self();
        }
        return failSize(a, Fact.of("expected size to be less than or equal to", size));
    }

    /**
     * Verifies that the size of the group is between {@code min} and {@code max}, both included.
     *
     * @param min the minimum size
     * @param max the maximum size
     * @return this assert
     * @throws AssertException if the actual value is null or its size is outside the range
     * @throws IllegalArgumentException if a bound is negative or {@code min} is greater than {@code max}
     */
    public SELF hasSizeBetween(int min, int max) {
        Args.notNegative(min, "min");
        Args.notNegative(max, "max");
        Args.check(min <= max, "min must not be greater than max");
        A a = actual;
        if (a != null && count(a) >= min && count(a) <= max) {
            return self();
        }
        return failSize(a, Fact.text("expected size to be between", min + " and " + max + " (inclusive)"));
    }

    /**
     * Verifies that the group has as many elements as {@code other}.
     *
     * @param other the iterable whose size is expected
     * @return this assert
     * @throws AssertException if the actual value is null or has another size
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF hasSameSizeAs(Iterable<?> other) {
        Args.notNull(other, "other");
        int expected;
        if (other instanceof Collection<?> collection) {
            expected = collection.size();
        } else {
            expected = 0;
            for (Object ignored : other) {
                expected++;
            }
        }
        int size = expected;
        A a = actual;
        if (a != null && count(a) == size) {
            return self();
        }
        return failSize(a, Fact.of("expected size", size));
    }

    /**
     * Verifies that the group has as many elements as the array {@code other}.
     *
     * @param other the array whose length is expected
     * @return this assert
     * @throws AssertException if the actual value is null or has another size
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF hasSameSizeAs(Object[] other) {
        Args.notNull(other, "other");
        A a = actual;
        if (a != null && count(a) == other.length) {
            return self();
        }
        return failSize(a, Fact.of("expected size", other.length));
    }


    // ---- content: varargs ----

    /**
     * Verifies that the group contains every one of {@code values}, in any order.
     *
     * @param values the expected elements; a null element is a value
     * @return this assert
     * @throws AssertException if the actual value is null or a value is missing
     * @throws IllegalArgumentException if {@code values} is null or empty
     */
    @SafeVarargs
    public final SELF contains(E... values) {
        return containsAll(nonEmpty(values), "expected to contain");
    }

    /**
     * Verifies that the group contains the values and nothing else; duplicates and order are ignored.
     *
     * @param values the allowed elements; may be empty
     * @return this assert
     * @throws AssertException if the actual value is null, a value is missing or an element is unexpected
     * @throws IllegalArgumentException if {@code values} is null
     */
    @SafeVarargs
    public final SELF containsOnly(E... values) {
        return checkOnly(present(values), "expected to contain only");
    }

    /**
     * Verifies that each of {@code values} occurs exactly once in the group.
     *
     * @param values the expected elements
     * @return this assert
     * @throws AssertException if the actual value is null or a value occurs zero times or more than once
     * @throws IllegalArgumentException if {@code values} is null or empty
     */
    @SafeVarargs
    public final SELF containsOnlyOnce(E... values) {
        List<?> list = nonEmpty(values);
        A a = actual;
        if (a != null && countsWhere(list, c -> c != 1).isEmpty()) {
            return self();
        }
        if (a == null) {
            return fail(Fact.of("expected to contain only once", list));
        }
        List<Fact> facts = new ArrayList<>();
        facts.add(Fact.of("expected to contain only once", list));
        List<@Nullable Object> missing = countsWhere(list, c -> c == 0);
        List<@Nullable Object> repeated = countsWhere(list, c -> c > 1);
        if (!missing.isEmpty()) {
            facts.add(Fact.of("missing", missing));
        }
        if (!repeated.isEmpty()) {
            facts.add(Fact.of("more than once", repeated));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * Verifies that the group contains exactly the values, in the same order.
     *
     * @param values the expected elements; may be empty
     * @return this assert
     * @throws AssertException if the actual value is null or the elements differ
     * @throws IllegalArgumentException if {@code values} is null
     */
    @SafeVarargs
    public final SELF containsExactly(E... values) {
        return checkExactly(present(values));
    }

    /**
     * Verifies that the group contains exactly the values with the same counts, in any order.
     *
     * @param values the expected elements; may be empty
     * @return this assert
     * @throws AssertException if the actual value is null or the elements differ
     * @throws IllegalArgumentException if {@code values} is null
     */
    @SafeVarargs
    public final SELF containsExactlyInAnyOrder(E... values) {
        return checkExactlyInAnyOrder(present(values));
    }

    /**
     * Verifies that the group contains at least one of {@code values}.
     *
     * @param values the candidates
     * @return this assert
     * @throws AssertException if the actual value is null or contains none of the values
     * @throws IllegalArgumentException if {@code values} is null or empty
     */
    @SafeVarargs
    public final SELF containsAnyOf(E... values) {
        return checkAny(nonEmpty(values));
    }

    /**
     * Verifies that the group contains none of {@code values}.
     *
     * @param values the forbidden elements
     * @return this assert
     * @throws AssertException if the actual value is null or contains one of the values
     * @throws IllegalArgumentException if {@code values} is null or empty
     */
    @SafeVarargs
    public final SELF doesNotContain(E... values) {
        return checkNone(nonEmpty(values));
    }

    /**
     * Verifies that the group contains {@code sequence} contiguously and in order.
     *
     * @param sequence the expected run of elements
     * @return this assert
     * @throws AssertException if the actual value is null or the sequence is absent
     * @throws IllegalArgumentException if {@code sequence} is null or empty
     */
    @SafeVarargs
    public final SELF containsSequence(E... sequence) {
        List<?> list = nonEmpty(sequence);
        A a = actual;
        if (a != null && Elements.indexOfSequence(snapshot(), list, eq()) >= 0) {
            return self();
        }
        return fail(Fact.of("expected to contain the sequence", list));
    }

    /**
     * Verifies that the group contains {@code subsequence} in order, with gaps allowed.
     *
     * @param subsequence the expected elements
     * @return this assert
     * @throws AssertException if the actual value is null or the subsequence is absent
     * @throws IllegalArgumentException if {@code subsequence} is null or empty
     */
    @SafeVarargs
    public final SELF containsSubsequence(E... subsequence) {
        List<?> list = nonEmpty(subsequence);
        A a = actual;
        if (a != null && Elements.isSubsequence(snapshot(), list, eq())) {
            return self();
        }
        return fail(Fact.of("expected to contain the subsequence", list));
    }

    /**
     * Verifies that the first elements of the group are {@code values}, in order.
     *
     * @param values the expected first elements
     * @return this assert
     * @throws AssertException if the actual value is null or starts otherwise
     * @throws IllegalArgumentException if {@code values} is null or empty
     */
    @SafeVarargs
    public final SELF startsWith(E... values) {
        List<?> list = nonEmpty(values);
        A a = actual;
        if (a != null && snapshot().size() >= list.size() && Elements.firstDifference(snapshot().subList(0, list.size()), list, eq()) < 0) {
            return self();
        }
        return fail(Fact.of("expected to start with", list));
    }

    /**
     * Verifies that the last elements of the group are {@code values}, in order.
     *
     * @param values the expected last elements
     * @return this assert
     * @throws AssertException if the actual value is null or ends otherwise
     * @throws IllegalArgumentException if {@code values} is null or empty
     */
    @SafeVarargs
    public final SELF endsWith(E... values) {
        List<?> list = nonEmpty(values);
        A a = actual;
        if (a != null) {
            List<E> s = snapshot();
            if (s.size() >= list.size() && Elements.firstDifference(s.subList(s.size() - list.size(), s.size()), list, eq()) < 0) {
                return self();
            }
        }
        return fail(Fact.of("expected to end with", list));
    }

    // ---- content: iterable arguments ----

    /**
     * Verifies that the group contains every element of {@code values}, in any order.
     *
     * @param values the expected elements; may be empty
     * @return this assert
     * @throws AssertException if the actual value is null or a value is missing
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF containsAll(Iterable<? extends E> values) {
        return containsAll(present(values), "expected to contain");
    }

    /**
     * Verifies that the group contains exactly the elements of {@code values}, in the same order.
     *
     * @param values the expected elements
     * @return this assert
     * @throws AssertException if the actual value is null or the elements differ
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF containsExactlyElementsOf(Iterable<? extends E> values) {
        return checkExactly(present(values));
    }

    /**
     * Verifies that the group contains exactly the elements of {@code values} with the same counts, in any order.
     *
     * @param values the expected elements
     * @return this assert
     * @throws AssertException if the actual value is null or the elements differ
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF containsExactlyInAnyOrderElementsOf(Iterable<? extends E> values) {
        return checkExactlyInAnyOrder(present(values));
    }

    /**
     * Verifies that the group contains at least one element of {@code values}.
     *
     * @param values the candidates; an empty iterable always fails
     * @return this assert
     * @throws AssertException if the actual value is null or contains none of the values
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF containsAnyElementsOf(Iterable<? extends E> values) {
        return checkAny(present(values));
    }

    /**
     * Verifies that the group contains no element of {@code values}.
     *
     * @param values the forbidden elements
     * @return this assert
     * @throws AssertException if the actual value is null or contains one of the values
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF doesNotContainAnyElementsOf(Iterable<? extends E> values) {
        return checkNone(present(values));
    }

    /**
     * Verifies that the group contains the elements of {@code values} and nothing else; duplicates and order are
     * ignored.
     *
     * @param values the allowed elements
     * @return this assert
     * @throws AssertException if the actual value is null, a value is missing or an element is unexpected
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF hasSameElementsAs(Iterable<? extends E> values) {
        return checkOnly(present(values), "expected to contain only");
    }

    /**
     * Verifies that every element of the group is among {@code values}.
     *
     * @param values the superset
     * @return this assert
     * @throws AssertException if the actual value is null or an element is not among the values
     * @throws IllegalArgumentException if {@code values} is null
     */
    public SELF isSubsetOf(Iterable<? extends E> values) {
        List<?> list = present(values);
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected to be a subset of", list));
        }
        if (Elements.notAmong(snapshot(), list, eq()).isEmpty()) {
            return self();
        }
        return fail(Fact.of("expected to be a subset of", list), Fact.of("not in the superset", Elements.notAmong(snapshot(), list, eq())));
    }

    // ---- nulls, duplicates, order ----

    /**
     * Verifies that the group contains a null element.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has no null element
     */
    public SELF containsNull() {
        A a = actual;
        if (a != null && indexOfNull() >= 0) {
            return self();
        }
        return fail(Fact.statement("expected to contain null"));
    }

    /**
     * Verifies that the group contains no null element.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has a null element
     */
    public SELF doesNotContainNull() {
        A a = actual;
        if (a == null) {
            return fail(Fact.statement("expected not to contain null"));
        }
        if (indexOfNull() < 0) {
            return self();
        }
        return fail(Fact.statement("expected not to contain null"), Fact.of("first null at index", indexOfNull()));
    }

    /**
     * Verifies that no two elements of the group are equal.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has duplicates
     */
    public SELF doesNotHaveDuplicates() {
        A a = actual;
        if (a == null) {
            return fail(Fact.statement("expected not to have duplicates"));
        }
        if (Elements.duplicates(snapshot(), eq()).isEmpty()) {
            return self();
        }
        return fail(Fact.statement("expected not to have duplicates"), Fact.of("duplicates", Elements.duplicates(snapshot(), eq())));
    }

    /**
     * Verifies that the elements are in natural order. A null or non-{@code Comparable} element fails.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not sorted
     */
    public SELF isSorted() {
        A a = actual;
        if (a == null) {
            return fail(Fact.statement("expected to be sorted in natural order"));
        }
        int index = naturalOrderViolation();
        if (index == -1) {
            return self();
        }
        return fail(Fact.statement("expected to be sorted in natural order"), index == -2
                ? Fact.statement("elements are not mutually comparable")
                : Fact.of("first element out of order at index", index));
    }

    /**
     * Verifies that the elements are in the order of {@code comparator}. Exceptions of the comparator propagate.
     *
     * @param comparator the order
     * @return this assert
     * @throws AssertException if the actual value is null or not sorted
     * @throws IllegalArgumentException if {@code comparator} is null
     */
    public SELF isSortedAccordingTo(Comparator<? super E> comparator) {
        Args.notNull(comparator, "comparator");
        A a = actual;
        if (a == null) {
            return fail(Fact.statement("expected to be sorted according to the given comparator"));
        }
        if (orderViolation(comparator) < 0) {
            return self();
        }
        return fail(Fact.statement("expected to be sorted according to the given comparator"), Fact.of("first element out of order at index", orderViolation(comparator)));
    }

    // ---- predicates and nested assertions ----

    /**
     * Verifies that every element satisfies {@code predicate}.
     *
     * @param predicate the condition
     * @return this assert
     * @throws AssertException if the actual value is null or an element does not match
     * @throws IllegalArgumentException if {@code predicate} is null
     */
    public SELF allMatch(Predicate<? super E> predicate) {
        Args.notNull(predicate, "predicate");
        A a = actual;
        if (a == null) {
            return fail(Fact.statement("expected all elements to match the given predicate"));
        }
        if (filter(predicate.negate()).isEmpty()) {
            return self();
        }
        return fail(Fact.statement("expected all elements to match the given predicate"), Fact.of("not matching", filter(predicate.negate())));
    }

    /**
     * Verifies that at least one element satisfies {@code predicate}.
     *
     * @param predicate the condition
     * @return this assert
     * @throws AssertException if the actual value is null or no element matches
     * @throws IllegalArgumentException if {@code predicate} is null
     */
    public SELF anyMatch(Predicate<? super E> predicate) {
        Args.notNull(predicate, "predicate");
        A a = actual;
        if (a != null && !filter(predicate).isEmpty()) {
            return self();
        }
        return fail(Fact.statement("expected any element to match the given predicate"));
    }

    /**
     * Verifies that no element satisfies {@code predicate}.
     *
     * @param predicate the condition
     * @return this assert
     * @throws AssertException if the actual value is null or an element matches
     * @throws IllegalArgumentException if {@code predicate} is null
     */
    public SELF noneMatch(Predicate<? super E> predicate) {
        Args.notNull(predicate, "predicate");
        A a = actual;
        if (a == null) {
            return fail(Fact.statement("expected no element to match the given predicate"));
        }
        if (filter(predicate).isEmpty()) {
            return self();
        }
        return fail(Fact.statement("expected no element to match the given predicate"), Fact.of("matching", filter(predicate)));
    }

    /**
     * Verifies that every element meets {@code requirements}, written as nested assertions. Every element is checked
     * and all failures are reported.
     *
     * @param requirements the requirements
     * @return this assert
     * @throws AssertException if the actual value is null or an element fails
     * @throws IllegalArgumentException if {@code requirements} is null
     */
    public SELF allSatisfy(ThrowingConsumer<? super E> requirements) {
        Args.notNull(requirements, "requirements");
        Fact expectation = Fact.statement("expected all elements to satisfy the given requirements");
        if (actual == null) {
            return fail(expectation);
        }
        List<Nested.NestedFailure> failures = new ArrayList<>();
        List<E> elements = snapshot();
        for (int i = 0; i < elements.size(); i++) {
            E element = elements.get(i);
            RuntimeException error = Nested.check(() -> requirements.accept(element));
            if (error != null) {
                failures.add(new Nested.NestedFailure("element [" + i + "]", element, error));
            }
        }
        return failNested(expectation, failures);
    }

    /**
     * Verifies that at least one element meets {@code requirements}. An empty group fails.
     *
     * @param requirements the requirements
     * @return this assert
     * @throws AssertException if the actual value is null or every element fails
     * @throws IllegalArgumentException if {@code requirements} is null
     */
    public SELF anySatisfy(ThrowingConsumer<? super E> requirements) {
        Args.notNull(requirements, "requirements");
        if (actual != null) {
            for (E element : snapshot()) {
                if (Nested.check(() -> requirements.accept(element)) == null) {
                    return self();
                }
            }
        }
        return fail(Fact.statement("expected any element to satisfy the given requirements"));
    }

    /**
     * Verifies that no element meets {@code restrictions}: each element must make them fail.
     *
     * @param restrictions the restrictions
     * @return this assert
     * @throws AssertException if the actual value is null or an element meets the restrictions
     * @throws IllegalArgumentException if {@code restrictions} is null
     */
    public SELF noneSatisfy(ThrowingConsumer<? super E> restrictions) {
        Args.notNull(restrictions, "restrictions");
        Fact expectation = Fact.statement("expected no element to satisfy the given restrictions");
        if (actual == null) {
            return fail(expectation);
        }
        List<@Nullable Object> satisfying = new ArrayList<>();
        for (E element : snapshot()) {
            if (Nested.check(() -> restrictions.accept(element)) == null) {
                satisfying.add(element);
            }
        }
        return satisfying.isEmpty() ? self() : fail(expectation, Fact.of("satisfying", satisfying));
    }

    /**
     * Verifies that the element at each index meets the requirement at the same index. The sizes must match.
     *
     * @param requirements one requirement per element
     * @return this assert
     * @throws AssertException if the actual value is null, the sizes differ or an element fails
     * @throws IllegalArgumentException if {@code requirements} is null or contains null
     */
    @SafeVarargs
    public final SELF satisfiesExactly(ThrowingConsumer<? super E>... requirements) {
        Args.notNull(requirements, "requirements");
        Args.noNullElements(requirements, "requirements");
        Fact expectation = Fact.statement("expected each element to satisfy the requirements at its index");
        if (actual == null) {
            return fail(expectation);
        }
        List<E> elements = snapshot();
        if (elements.size() != requirements.length) {
            return fail(Fact.of("expected size", requirements.length), Fact.of("actual size", elements.size()));
        }
        List<Nested.NestedFailure> failures = new ArrayList<>();
        for (int i = 0; i < elements.size(); i++) {
            E element = elements.get(i);
            ThrowingConsumer<? super E> requirement = requirements[i];
            RuntimeException error = Nested.check(() -> requirement.accept(element));
            if (error != null) {
                failures.add(new Nested.NestedFailure("element [" + i + "]", element, error));
            }
        }
        return failNested(expectation, failures);
    }

    // ---- navigation ----

    /**
     * Returns an assert on the first element.
     *
     * @return the new assert
     * @throws AssertException if the actual value is null or empty
     */
    public ObjectAssert<E> first() {
        return first(ObjectAssert::new);
    }

    /**
     * Returns the assert {@code factory} creates for the first element.
     *
     * @param factory creates the new assert
     * @param <S> the type of the new assert
     * @return the new assert
     * @throws AssertException if the actual value is null or empty
     * @throws IllegalArgumentException if {@code factory} is null
     */
    public <S extends AbstractAssert<?, ?>> S first(AssertFactory<E, S> factory) {
        Args.notNull(factory, "factory");
        return navigate(a -> !snapshot().isEmpty(), a -> snapshot().get(0), factory,
                Fact.statement("expected not to be empty"));
    }

    /**
     * Returns an assert on the last element.
     *
     * @return the new assert
     * @throws AssertException if the actual value is null or empty
     */
    public ObjectAssert<E> last() {
        return last(ObjectAssert::new);
    }

    /**
     * Returns the assert {@code factory} creates for the last element.
     *
     * @param factory creates the new assert
     * @param <S> the type of the new assert
     * @return the new assert
     * @throws AssertException if the actual value is null or empty
     * @throws IllegalArgumentException if {@code factory} is null
     */
    public <S extends AbstractAssert<?, ?>> S last(AssertFactory<E, S> factory) {
        Args.notNull(factory, "factory");
        return navigate(a -> !snapshot().isEmpty(), a -> snapshot().get(snapshot().size() - 1), factory,
                Fact.statement("expected not to be empty"));
    }

    /**
     * Returns an assert on the element at {@code index}.
     *
     * @param index the index
     * @return the new assert
     * @throws AssertException if the actual value is null or has no element at {@code index}
     * @throws IllegalArgumentException if {@code index} is negative
     */
    public ObjectAssert<E> element(int index) {
        return element(index, ObjectAssert::new);
    }

    /**
     * Returns the assert {@code factory} creates for the element at {@code index}.
     *
     * @param index the index
     * @param factory creates the new assert
     * @param <S> the type of the new assert
     * @return the new assert
     * @throws AssertException if the actual value is null or has no element at {@code index}
     * @throws IllegalArgumentException if {@code index} is negative or {@code factory} is null
     */
    public <S extends AbstractAssert<?, ?>> S element(int index, AssertFactory<E, S> factory) {
        Args.notNegative(index, "index");
        Args.notNull(factory, "factory");
        return navigate(a -> index < snapshot().size(), a -> snapshot().get(index), factory,
                Fact.of("expected to have an element at index", index));
    }

    /**
     * Returns an assert on the only element.
     *
     * @return the new assert
     * @throws AssertException if the actual value is null or does not have exactly one element
     */
    public ObjectAssert<E> singleElement() {
        return singleElement(ObjectAssert::new);
    }

    /**
     * Returns the assert {@code factory} creates for the only element.
     *
     * @param factory creates the new assert
     * @param <S> the type of the new assert
     * @return the new assert
     * @throws AssertException if the actual value is null or does not have exactly one element
     * @throws IllegalArgumentException if {@code factory} is null
     */
    public <S extends AbstractAssert<?, ?>> S singleElement(AssertFactory<E, S> factory) {
        Args.notNull(factory, "factory");
        return navigate(a -> snapshot().size() == 1, a -> snapshot().get(0), factory,
                Fact.statement("expected to have exactly one element"));
    }

    // ---- transformation ----

    /**
     * Returns an assert on the elements that satisfy {@code predicate}.
     *
     * @param predicate the filter
     * @return the new assert
     * @throws AssertException if the actual value is null
     * @throws IllegalArgumentException if {@code predicate} is null
     */
    public ListAssert<E> filteredOn(Predicate<? super E> predicate) {
        Args.notNull(predicate, "predicate");
        return navigate(a -> true, a -> filter(predicate), ListAssert<E>::new, Fact.statement("expected not to be null"));
    }

    /**
     * Returns an assert on the list of {@code extractor} applied to each element.
     *
     * @param extractor computes a value from an element
     * @param <R> the type of the extracted values
     * @return the new assert
     * @throws AssertException if the actual value is null
     * @throws IllegalArgumentException if {@code extractor} is null
     */
    public <R extends @Nullable Object> ListAssert<R> extracting(Function<? super E, ? extends R> extractor) {
        Args.notNull(extractor, "extractor");
        return navigate(a -> true, a -> {
            List<R> values = new ArrayList<>();
            for (E element : snapshot()) {
                values.add(extractor.apply(element));
            }
            return values;
        }, ListAssert<R>::new, Fact.statement("expected not to be null"));
    }

    /**
     * Returns an assert on one {@link Tuple} per element, holding the values of {@code extractors} in order.
     *
     * @param extractors compute the values of each tuple
     * @return the new assert
     * @throws AssertException if the actual value is null
     * @throws IllegalArgumentException if {@code extractors} is null, empty or contains null
     */
    @SafeVarargs
    public final ListAssert<Tuple> extracting(Function<? super E, ?>... extractors) {
        Args.notEmpty(extractors, "extractors");
        Args.noNullElements(extractors, "extractors");
        return navigate(a -> true, a -> {
            List<Tuple> tuples = new ArrayList<>();
            for (E element : snapshot()) {
                @Nullable Object[] values = new Object[extractors.length];
                for (int i = 0; i < extractors.length; i++) {
                    values[i] = extractors[i].apply(element);
                }
                tuples.add(Tuple.of(values));
            }
            return tuples;
        }, ListAssert<Tuple>::new, Fact.statement("expected not to be null"));
    }

    /**
     * Returns an assert on the concatenation of the iterables {@code extractor} returns for the elements.
     *
     * @param extractor computes an iterable from an element; must not return null
     * @param <R> the type of the extracted values
     * @return the new assert
     * @throws AssertException if the actual value is null
     * @throws IllegalArgumentException if {@code extractor} is null
     * @throws NullPointerException if {@code extractor} returns null
     */
    public <R extends @Nullable Object> ListAssert<R> flatExtracting(Function<? super E, ? extends Iterable<? extends R>> extractor) {
        Args.notNull(extractor, "extractor");
        return navigate(a -> true, a -> {
            List<R> values = new ArrayList<>();
            List<E> elements = snapshot();
            for (int i = 0; i < elements.size(); i++) {
                Iterable<? extends R> part = extractor.apply(elements.get(i));
                if (part == null) {
                    throw new NullPointerException("the extractor returned null for element at index " + i);
                }
                for (R value : part) {
                    values.add(value);
                }
            }
            return values;
        }, ListAssert<R>::new, Fact.statement("expected not to be null"));
    }

    // ---- helpers ----

    private static List<?> present(@Nullable Object @Nullable [] values) {
        Args.check(values != null, Args.NULL_VALUES);
        return Arrays.asList(values);
    }

    private static List<?> nonEmpty(@Nullable Object @Nullable [] values) {
        List<?> list = present(values);
        Args.check(!list.isEmpty(), "values must not be empty");
        return list;
    }

    private static List<?> present(@Nullable Iterable<?> values) {
        Args.notNull(values, "values");
        return Elements.listOf(values);
    }

    private SELF containsAll(List<?> values, String label) {
        A a = actual;
        if (a == null) {
            return fail(Fact.of(label, values));
        }
        if (Elements.containsAll(snapshot(), values, eq())) {
            return self();
        }
        return fail(Fact.of(label, values), Fact.of("missing", Elements.missing(snapshot(), values, eq())));
    }

    private SELF checkOnly(List<?> values, String label) {
        A a = actual;
        if (a != null && Elements.missing(snapshot(), values, eq()).isEmpty() && Elements.notAmong(snapshot(), values, eq()).isEmpty()) {
            return self();
        }
        List<Fact> facts = new ArrayList<>(List.of(Fact.of(label, values)));
        if (a != null) {
            facts.addAll(notEmptyFacts("missing", Elements.missing(snapshot(), values, eq()), "unexpected", Elements.notAmong(snapshot(), values, eq())));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    private SELF checkExactly(List<?> values) {
        Fact expectation = Fact.of("expected to contain exactly (in order)", values);
        if (actual == null) {
            return fail(expectation);
        }
        int difference = Elements.firstDifference(snapshot(), values, eq());
        if (difference < 0) {
            return self();
        }
        return failComparing(values, snapshot(), expectation, Fact.of("first difference at index", difference));
    }

    private SELF checkExactlyInAnyOrder(List<?> values) {
        A a = actual;
        if (a != null && Elements.unmatchedValues(snapshot(), values, eq()).isEmpty() && Elements.unmatchedElements(snapshot(), values, eq()).isEmpty()) {
            return self();
        }
        List<Fact> facts = new ArrayList<>(List.of(Fact.of("expected to contain exactly (in any order)", values)));
        if (a != null) {
            facts.addAll(notEmptyFacts("missing", Elements.unmatchedValues(snapshot(), values, eq()), "unexpected", Elements.unmatchedElements(snapshot(), values, eq())));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    private SELF checkAny(List<?> values) {
        A a = actual;
        if (a != null && !Elements.found(snapshot(), values, eq()).isEmpty()) {
            return self();
        }
        return fail(Fact.of("expected to contain any of", values));
    }

    private SELF checkNone(List<?> values) {
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected not to contain", values));
        }
        if (Elements.found(snapshot(), values, eq()).isEmpty()) {
            return self();
        }
        return fail(Fact.of("expected not to contain", values), Fact.of("unexpected", Elements.found(snapshot(), values, eq())));
    }

    private static List<Fact> notEmptyFacts(String label1, List<?> list1, String label2, List<?> list2) {
        List<Fact> facts = new ArrayList<>();
        if (!list1.isEmpty()) {
            facts.add(Fact.of(label1, list1));
        }
        if (!list2.isEmpty()) {
            facts.add(Fact.of(label2, list2));
        }
        return facts;
    }

    private List<@Nullable Object> countsWhere(List<?> values, IntPredicate condition) {
        List<@Nullable Object> result = new ArrayList<>();
        for (Object value : values) {
            if (condition.test(Elements.count(snapshot(), value, eq()))) {
                result.add(value);
            }
        }
        return result;
    }

    // a loop, not indexOf(null): the elements may be an immutable list that rejects null queries
    private int indexOfNull() {
        List<E> s = snapshot();
        for (int i = 0; i < s.size(); i++) {
            if (s.get(i) == null) {
                return i;
            }
        }
        return -1;
    }

    private List<E> filter(Predicate<? super E> predicate) {
        List<E> result = new ArrayList<>();
        for (E element : snapshot()) {
            if (predicate.test(element)) {
                result.add(element);
            }
        }
        return result;
    }

    /** -1 when sorted, -2 when an element is null or the elements are not mutually comparable, else the index. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private int naturalOrderViolation() {
        List<E> elements = snapshot();
        for (E element : elements) {
            if (!(element instanceof Comparable)) {
                return -2;
            }
        }
        try {
            for (int i = 1; i < elements.size(); i++) {
                if (((Comparable) elements.get(i - 1)).compareTo(elements.get(i)) > 0) {
                    return i;
                }
            }
        } catch (ClassCastException e) {
            return -2;
        }
        return -1;
    }

    private int orderViolation(Comparator<? super E> comparator) {
        List<E> elements = snapshot();
        for (int i = 1; i < elements.size(); i++) {
            if (comparator.compare(elements.get(i - 1), elements.get(i)) > 0) {
                return i;
            }
        }
        return -1;
    }

    private SELF failNested(Fact expectation, List<Nested.NestedFailure> failures) {
        if (failures.isEmpty()) {
            return self();
        }
        List<Fact> facts = new ArrayList<>();
        facts.add(expectation);
        facts.addAll(Nested.facts(failures));
        return fail(facts.toArray(new Fact[0]));
    }
}
