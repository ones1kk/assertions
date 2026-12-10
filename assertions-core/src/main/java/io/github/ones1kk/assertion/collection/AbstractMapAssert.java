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
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.IntPredicate;
import org.jspecify.annotations.Nullable;

/**
 * Base class for assertions on {@link Map}s. A non-null key is looked up by the map itself, so a map with its own key
 * equality answers the way the map does; null keys and values are found by iteration, so immutable and sorted maps
 * never throw.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 * @param <K> the type of the keys
 * @param <V> the type of the values
 */
public abstract class AbstractMapAssert<SELF extends AbstractMapAssert<SELF, A, K, V>, A extends Map<? extends K, ? extends V>, K extends @Nullable Object, V extends @Nullable Object>
        extends AbstractAssert<SELF, A> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractMapAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Verifies that the map is empty.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has entries
     */
    public SELF isEmpty() {
        A a = actual;
        if (a != null && a.isEmpty()) {
            return self();
        }
        return fail(Fact.statement("expected to be empty"));
    }

    /**
     * Verifies that the map has at least one entry.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or empty
     */
    public SELF isNotEmpty() {
        A a = actual;
        if (a != null && !a.isEmpty()) {
            return self();
        }
        return fail(Fact.statement("expected not to be empty"));
    }

    /**
     * Verifies that the actual value is null or empty.
     *
     * @return this assert
     * @throws AssertException if the map has entries
     */
    public SELF isNullOrEmpty() {
        A a = actual;
        if (a == null || a.isEmpty()) {
            return self();
        }
        return fail(Fact.statement("expected to be null or empty"));
    }

    /**
     * Verifies that the map has {@code expected} entries.
     *
     * @param expected the expected size
     * @return this assert
     * @throws AssertException if the actual value is null or has another size
     * @throws IllegalArgumentException if {@code expected} is negative
     */
    public SELF hasSize(int expected) {
        Args.notNegative(expected, "expected");
        return size(n -> n == expected, Fact.of("expected size", expected));
    }

    /**
     * Verifies that the map has more than {@code size} entries.
     *
     * @param size the bound
     * @return this assert
     * @throws AssertException if the actual value is null or not larger
     * @throws IllegalArgumentException if {@code size} is negative
     */
    public SELF hasSizeGreaterThan(int size) {
        Args.notNegative(size, "size");
        return size(n -> n > size, Fact.of("expected size to be greater than", size));
    }

    /**
     * Verifies that the map has at least {@code size} entries.
     *
     * @param size the bound
     * @return this assert
     * @throws AssertException if the actual value is null or smaller
     * @throws IllegalArgumentException if {@code size} is negative
     */
    public SELF hasSizeGreaterThanOrEqualTo(int size) {
        Args.notNegative(size, "size");
        return size(n -> n >= size, Fact.of("expected size to be greater than or equal to", size));
    }

    /**
     * Verifies that the map has fewer than {@code size} entries.
     *
     * @param size the bound
     * @return this assert
     * @throws AssertException if the actual value is null or not smaller
     * @throws IllegalArgumentException if {@code size} is negative
     */
    public SELF hasSizeLessThan(int size) {
        Args.notNegative(size, "size");
        return size(n -> n < size, Fact.of("expected size to be less than", size));
    }

    /**
     * Verifies that the map has at most {@code size} entries.
     *
     * @param size the bound
     * @return this assert
     * @throws AssertException if the actual value is null or larger
     * @throws IllegalArgumentException if {@code size} is negative
     */
    public SELF hasSizeLessThanOrEqualTo(int size) {
        Args.notNegative(size, "size");
        return size(n -> n <= size, Fact.of("expected size to be less than or equal to", size));
    }

    /**
     * Verifies that the size of the map is between {@code min} and {@code max}, both included.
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
        return size(n -> n >= min && n <= max,
                Fact.text("expected size to be between", min + " and " + max + " (inclusive)"));
    }

    /**
     * Verifies that the map has as many entries as {@code other}.
     *
     * @param other the map whose size is expected
     * @return this assert
     * @throws AssertException if the actual value is null or has another size
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF hasSameSizeAs(Map<?, ?> other) {
        Args.notNull(other, "other");
        int expected = other.size();
        return size(n -> n == expected, Fact.of("expected size", expected));
    }

    /**
     * Verifies that the map contains {@code key}. A null key is a value.
     *
     * @param key the key
     * @return this assert
     * @throws AssertException if the actual value is null or lacks the key
     */
    public SELF containsKey(K key) {
        A a = actual;
        if (a != null && hasKey(a, key)) {
            return self();
        }
        return fail(Fact.of("expected to contain key", key));
    }

    /**
     * Verifies that the map contains every one of {@code keys}.
     *
     * @param keys the keys
     * @return this assert
     * @throws AssertException if the actual value is null or a key is missing
     * @throws IllegalArgumentException if {@code keys} is null or empty
     */
    @SafeVarargs
    public final SELF containsKeys(K... keys) {
        List<K> list = nonEmpty(keys, "keys");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected to contain keys", list));
        }
        if (missingKeys(a, list).isEmpty()) {
            return self();
        }
        return fail(Fact.of("expected to contain keys", list), Fact.of("missing keys", missingKeys(a, list)));
    }

    /**
     * Verifies that the map does not contain {@code key}.
     *
     * @param key the key
     * @return this assert
     * @throws AssertException if the actual value is null or contains the key
     */
    public SELF doesNotContainKey(K key) {
        A a = actual;
        if (a != null && !hasKey(a, key)) {
            return self();
        }
        return fail(Fact.of("expected not to contain key", key));
    }

    /**
     * Verifies that the map contains none of {@code keys}.
     *
     * @param keys the keys
     * @return this assert
     * @throws AssertException if the actual value is null or contains one of the keys
     * @throws IllegalArgumentException if {@code keys} is null or empty
     */
    @SafeVarargs
    public final SELF doesNotContainKeys(K... keys) {
        List<K> list = nonEmpty(keys, "keys");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected not to contain keys", list));
        }
        if (presentKeys(a, list).isEmpty()) {
            return self();
        }
        return fail(Fact.of("expected not to contain keys", list), Fact.of("unexpected keys", presentKeys(a, list)));
    }

    /**
     * Verifies that the keys of the map are exactly {@code keys}, in any order.
     *
     * @param keys the keys; may be empty
     * @return this assert
     * @throws AssertException if the actual value is null, a key is missing or a key is unexpected
     * @throws IllegalArgumentException if {@code keys} is null
     */
    @SafeVarargs
    public final SELF containsOnlyKeys(K... keys) {
        List<K> list = present(keys);
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected to contain only keys", list));
        }
        List<@Nullable Object> missing = missingKeys(a, list);
        List<@Nullable Object> unexpected = unexpectedKeys(a, list);
        if (missing.isEmpty() && unexpected.isEmpty()) {
            return self();
        }
        List<Fact> facts = new ArrayList<>();
        facts.add(Fact.of("expected to contain only keys", list));
        if (!missing.isEmpty()) {
            facts.add(Fact.of("missing keys", missing));
        }
        if (!unexpected.isEmpty()) {
            facts.add(Fact.of("unexpected keys", unexpected));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * Verifies that the map contains {@code value}.
     *
     * @param value the value; may be null
     * @return this assert
     * @throws AssertException if the actual value is null or lacks the value
     */
    public SELF containsValue(V value) {
        A a = actual;
        if (a != null && hasValue(a, value)) {
            return self();
        }
        return fail(Fact.of("expected to contain value", value));
    }

    /**
     * Verifies that the map contains every one of {@code values}.
     *
     * @param values the values
     * @return this assert
     * @throws AssertException if the actual value is null or a value is missing
     * @throws IllegalArgumentException if {@code values} is null or empty
     */
    @SafeVarargs
    public final SELF containsValues(V... values) {
        List<V> list = nonEmpty(values, "values");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected to contain values", list));
        }
        if (missingValues(a, list).isEmpty()) {
            return self();
        }
        return fail(Fact.of("expected to contain values", list), Fact.of("missing values", missingValues(a, list)));
    }

    /**
     * Verifies that the map does not contain {@code value}.
     *
     * @param value the value; may be null
     * @return this assert
     * @throws AssertException if the actual value is null or contains the value
     */
    public SELF doesNotContainValue(V value) {
        A a = actual;
        if (a != null && !hasValue(a, value)) {
            return self();
        }
        return fail(Fact.of("expected not to contain value", value));
    }

    /**
     * Verifies that the map maps {@code key} to {@code value}.
     *
     * @param key the key
     * @param value the value
     * @return this assert
     * @throws AssertException if the actual value is null, lacks the key or maps it to another value
     */
    public SELF containsEntry(K key, V value) {
        A a = actual;
        if (a == null) {
            return fail(Fact.rendered("expected to contain entry", r -> r.toStringOf(key) + "=" + r.toStringOf(value)));
        }
        if (hasEntry(a, key, value)) {
            return self();
        }
        return fail(Fact.rendered("expected to contain entry", r -> r.toStringOf(key) + "=" + r.toStringOf(value)), hasKey(a, key) ? Fact.of("actual value for key", valueOf(a, key)) : Fact.statement("key not found"));
    }

    /**
     * Verifies that the map does not map {@code key} to {@code value}.
     *
     * @param key the key
     * @param value the value
     * @return this assert
     * @throws AssertException if the actual value is null or contains the entry
     */
    public SELF doesNotContainEntry(K key, V value) {
        A a = actual;
        if (a != null && !hasEntry(a, key, value)) {
            return self();
        }
        return fail(Fact.rendered("expected not to contain entry", r -> r.toStringOf(key) + "=" + r.toStringOf(value)));
    }

    /**
     * Verifies that the map contains every one of {@code entries}.
     *
     * @param entries the entries, for example {@code entry("k", 1)}
     * @return this assert
     * @throws AssertException if the actual value is null or an entry is missing
     * @throws IllegalArgumentException if {@code entries} is null, empty or contains null
     */
    @SafeVarargs
    public final SELF contains(Map.Entry<? extends K, ? extends V>... entries) {
        List<Map.Entry<? extends K, ? extends V>> list = nonEmpty(entries, "entries");
        Args.noNullElements(entries, "entries");
        return checkEntries(list);
    }

    /**
     * Verifies that the entries of the map are exactly {@code entries}, in any order.
     *
     * @param entries the entries; may be empty
     * @return this assert
     * @throws AssertException if the actual value is null, an entry is missing or an entry is unexpected
     * @throws IllegalArgumentException if {@code entries} is null or contains null
     */
    @SafeVarargs
    public final SELF containsOnly(Map.Entry<? extends K, ? extends V>... entries) {
        List<Map.Entry<? extends K, ? extends V>> list = present(entries);
        Args.noNullElements(entries, "entries");
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected to contain only entries", list));
        }
        List<Map.Entry<?, ?>> missing = missingEntries(a, list);
        List<Map.Entry<?, ?>> unexpected = unexpectedEntries(a, list);
        if (missing.isEmpty() && unexpected.isEmpty()) {
            return self();
        }
        List<Fact> facts = new ArrayList<>();
        facts.add(Fact.of("expected to contain only entries", list));
        if (!missing.isEmpty()) {
            facts.add(Fact.of("missing entries", missing));
        }
        if (!unexpected.isEmpty()) {
            facts.add(Fact.of("unexpected entries", unexpected));
        }
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * Verifies that the map contains every entry of {@code other}.
     *
     * @param other the expected entries
     * @return this assert
     * @throws AssertException if the actual value is null or an entry is missing
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SELF containsAllEntriesOf(Map<? extends K, ? extends V> other) {
        Args.notNull(other, "other");
        return checkEntries(new ArrayList<>(other.entrySet()));
    }

    /**
     * Verifies that the map contains {@code key} and that its value meets {@code requirements}.
     *
     * @param key the key
     * @param requirements the requirements on the value, written as nested assertions
     * @return this assert
     * @throws AssertException if the actual value is null, lacks the key or the value fails
     * @throws IllegalArgumentException if {@code requirements} is null
     */
    public SELF hasEntrySatisfying(K key, ThrowingConsumer<? super V> requirements) {
        Args.notNull(requirements, "requirements");
        A a = actual;
        if (a == null || !hasKey(a, key)) {
            return fail(Fact.of("expected to contain key", key));
        }
        V value = valueOf(a, key);
        RuntimeException error = Nested.check(() -> requirements.accept(value));
        if (error == null) {
            return self();
        }
        List<Fact> facts = new ArrayList<>();
        facts.add(Fact.of("expected the value to satisfy the given requirements for key", key));
        facts.addAll(Nested.facts(List.of(new Nested.NestedFailure("value", value, error))));
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * Verifies that every entry meets {@code requirements}. Every entry is checked and all failures are reported.
     *
     * @param requirements the requirements on a key and its value, written as nested assertions
     * @return this assert
     * @throws AssertException if the actual value is null or an entry fails
     * @throws IllegalArgumentException if {@code requirements} is null
     */
    public SELF allSatisfy(BiConsumer<? super K, ? super V> requirements) {
        Args.notNull(requirements, "requirements");
        Fact expectation = Fact.statement("expected all entries to satisfy the given requirements");
        A a = actual;
        if (a == null) {
            return fail(expectation);
        }
        List<Nested.NestedFailure> failures = new ArrayList<>();
        int index = 0;
        for (Map.Entry<? extends K, ? extends V> entry : a.entrySet()) {
            RuntimeException error = Nested.check(() -> requirements.accept(entry.getKey(), entry.getValue()));
            if (error != null) {
                failures.add(new Nested.NestedFailure("entry [" + index + "]",
                        new AbstractMap.SimpleImmutableEntry<>(entry.getKey(), entry.getValue()), error));
            }
            index++;
        }
        if (failures.isEmpty()) {
            return self();
        }
        List<Fact> facts = new ArrayList<>();
        facts.add(expectation);
        facts.addAll(Nested.facts(failures));
        return fail(facts.toArray(new Fact[0]));
    }

    /**
     * Returns an assert on the value of {@code key}.
     *
     * @param key the key
     * @return the new assert
     * @throws AssertException if the actual value is null or lacks the key
     */
    public ObjectAssert<V> extractingByKey(K key) {
        return extractingByKey(key, ObjectAssert::new);
    }

    /**
     * Returns the assert {@code factory} creates for the value of {@code key}.
     *
     * @param key the key
     * @param factory creates the new assert
     * @param <S> the type of the new assert
     * @return the new assert
     * @throws AssertException if the actual value is null or lacks the key
     * @throws IllegalArgumentException if {@code factory} is null
     */
    public <S extends AbstractAssert<?, ?>> S extractingByKey(K key, AssertFactory<V, S> factory) {
        Args.notNull(factory, "factory");
        return navigate(a -> hasKey(a, key), a -> valueOf(a, key), factory, Fact.of("expected to contain key", key));
    }

    // ---- lookup ----

    private SELF size(IntPredicate condition, Fact expectation) {
        A a = actual;
        if (a == null) {
            return fail(expectation);
        }
        if (condition.test(a.size())) {
            return self();
        }
        return fail(expectation, Fact.of("actual size", a.size()));
    }

    private static boolean hasKey(Map<?, ?> map, @Nullable Object key) {
        if (key == null) {
            for (Object k : map.keySet()) {
                if (k == null) {
                    return true;
                }
            }
            return false;
        }
        return map.containsKey(key);
    }

    private boolean hasValue(Map<?, ?> map, @Nullable Object value) {
        for (Object v : map.values()) {
            if (areEqual(v, value)) {
                return true;
            }
        }
        return false;
    }

    private static <T extends @Nullable Object> T valueOf(Map<?, ? extends T> map, @Nullable Object key) {
        if (key != null) {
            return map.get(key);
        }
        T found = null;
        for (Map.Entry<?, ? extends T> entry : map.entrySet()) {
            if (entry.getKey() == null) {
                found = entry.getValue();
            }
        }
        return found;
    }

    private boolean hasEntry(Map<?, ?> map, @Nullable Object key, @Nullable Object value) {
        return hasKey(map, key) && areEqual(valueOf(map, key), value);
    }

    private SELF checkEntries(List<? extends Map.Entry<?, ?>> entries) {
        A a = actual;
        if (a == null) {
            return fail(Fact.of("expected to contain entries", entries));
        }
        if (missingEntries(a, entries).isEmpty()) {
            return self();
        }
        return fail(Fact.of("expected to contain entries", entries), Fact.of("missing entries", missingEntries(a, entries)));
    }

    private List<@Nullable Object> missingKeys(Map<?, ?> map, List<?> keys) {
        List<@Nullable Object> result = new ArrayList<>();
        for (Object key : keys) {
            if (!hasKey(map, key)) {
                result.add(key);
            }
        }
        return result;
    }

    private List<@Nullable Object> presentKeys(Map<?, ?> map, List<?> keys) {
        List<@Nullable Object> result = new ArrayList<>();
        for (Object key : keys) {
            if (hasKey(map, key)) {
                result.add(key);
            }
        }
        return result;
    }

    private List<@Nullable Object> unexpectedKeys(Map<?, ?> map, List<?> keys) {
        return Elements.notAmong(new ArrayList<>(map.keySet()), keys, this::areEqual);
    }

    private List<@Nullable Object> missingValues(Map<?, ?> map, List<?> values) {
        List<@Nullable Object> result = new ArrayList<>();
        for (Object value : values) {
            if (!hasValue(map, value)) {
                result.add(value);
            }
        }
        return result;
    }

    private List<Map.Entry<?, ?>> missingEntries(Map<?, ?> map, List<? extends Map.Entry<?, ?>> entries) {
        List<Map.Entry<?, ?>> result = new ArrayList<>();
        for (Map.Entry<?, ?> entry : entries) {
            if (!hasEntry(map, entry.getKey(), entry.getValue())) {
                result.add(entry);
            }
        }
        return result;
    }

    private List<Map.Entry<?, ?>> unexpectedEntries(Map<?, ?> map, List<? extends Map.Entry<?, ?>> entries) {
        List<Map.Entry<?, ?>> result = new ArrayList<>();
        for (Map.Entry<?, ?> actualEntry : map.entrySet()) {
            boolean expected = false;
            for (Map.Entry<?, ?> entry : entries) {
                expected |= areEqual(actualEntry.getKey(), entry.getKey()) && areEqual(actualEntry.getValue(), entry.getValue());
            }
            if (!expected) {
                result.add(new AbstractMap.SimpleImmutableEntry<>(actualEntry.getKey(), actualEntry.getValue()));
            }
        }
        return result;
    }

    private static <T> List<T> present(T @Nullable [] values) {
        Args.check(values != null, Args.NULL_VALUES);
        return Arrays.asList(values);
    }

    private static <T> List<T> nonEmpty(T @Nullable [] values, String name) {
        List<T> list = present(values);
        Args.check(!list.isEmpty(), name + " must not be empty");
        return list;
    }
}
