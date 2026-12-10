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
package io.github.ones1kk.assertion.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.RandomAccess;
import java.util.function.BiPredicate;
import org.jspecify.annotations.Nullable;

/** Content checks on element lists. Every comparison goes through {@code eq}; algorithms are quadratic. */
public final class Elements {

    private Elements() {
    }

    /** The elements of {@code values}, in iteration order. */
    public static List<@Nullable Object> listOf(Iterable<?> values) {
        List<@Nullable Object> list = new ArrayList<>();
        for (Object value : values) {
            list.add(value);
        }
        return list;
    }

    public static boolean contains(List<?> elements, @Nullable Object value, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        // indexing a random-access list creates no iterator, which matters on the passing path
        if (elements instanceof RandomAccess) {
            for (int i = 0; i < elements.size(); i++) {
                if (eq.test(elements.get(i), value)) {
                    return true;
                }
            }
            return false;
        }
        for (Object element : elements) {
            if (eq.test(element, value)) {
                return true;
            }
        }
        return false;
    }

    /** Whether every value has an equal element. */
    public static boolean containsAll(List<?> elements, List<?> values, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        for (int i = 0; i < values.size(); i++) {
            if (!contains(elements, values.get(i), eq)) {
                return false;
            }
        }
        return true;
    }

    /** Values with no equal element, in the order given. */
    public static List<@Nullable Object> missing(List<?> elements, List<?> values, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        List<@Nullable Object> result = new ArrayList<>();
        for (Object value : values) {
            if (!contains(elements, value, eq)) {
                result.add(value);
            }
        }
        return result;
    }

    /** Values with an equal element. */
    public static List<@Nullable Object> found(List<?> elements, List<?> values, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        List<@Nullable Object> result = new ArrayList<>();
        for (Object value : values) {
            if (contains(elements, value, eq)) {
                result.add(value);
            }
        }
        return result;
    }

    /** Elements equal to none of the values. */
    public static List<@Nullable Object> notAmong(List<?> elements, List<?> values, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        List<@Nullable Object> result = new ArrayList<>();
        for (Object element : elements) {
            if (!contains(values, element, eq)) {
                result.add(element);
            }
        }
        return result;
    }

    /** Values left after pairing each value with one distinct equal element. */
    public static List<@Nullable Object> unmatchedValues(List<?> elements, List<?> values, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        return pair(elements, values, eq, true);
    }

    /** Elements left after pairing each value with one distinct equal element. */
    public static List<@Nullable Object> unmatchedElements(List<?> elements, List<?> values, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        return pair(elements, values, eq, false);
    }

    private static List<@Nullable Object> pair(List<?> elements, List<?> values, BiPredicate<@Nullable Object, @Nullable Object> eq,
                                               boolean leftValues) {
        boolean[] used = new boolean[elements.size()];
        List<@Nullable Object> unmatched = new ArrayList<>();
        for (Object value : values) {
            boolean matched = false;
            for (int i = 0; i < elements.size(); i++) {
                if (!used[i] && eq.test(elements.get(i), value)) {
                    used[i] = true;
                    matched = true;
                    break;
                }
            }
            if (!matched && leftValues) {
                unmatched.add(value);
            }
        }
        if (!leftValues) {
            for (int i = 0; i < elements.size(); i++) {
                if (!used[i]) {
                    unmatched.add(elements.get(i));
                }
            }
        }
        return unmatched;
    }

    /** The first index where the lists differ (including the shorter length), or -1 when they are equal. */
    public static int firstDifference(List<?> elements, List<?> values, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        int common = Math.min(elements.size(), values.size());
        for (int i = 0; i < common; i++) {
            if (!eq.test(elements.get(i), values.get(i))) {
                return i;
            }
        }
        return elements.size() == values.size() ? -1 : common;
    }

    public static int indexOfSequence(List<?> elements, List<?> sequence, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        for (int start = 0; start + sequence.size() <= elements.size(); start++) {
            boolean match = true;
            for (int i = 0; i < sequence.size() && match; i++) {
                match = eq.test(elements.get(start + i), sequence.get(i));
            }
            if (match) {
                return start;
            }
        }
        return -1;
    }

    public static boolean isSubsequence(List<?> elements, List<?> subsequence, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        int next = 0;
        for (int i = 0; i < elements.size() && next < subsequence.size(); i++) {
            if (eq.test(elements.get(i), subsequence.get(next))) {
                next++;
            }
        }
        return next == subsequence.size();
    }

    /** Each duplicated value once, in order of first repetition. */
    public static List<@Nullable Object> duplicates(List<?> elements, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        List<@Nullable Object> result = new ArrayList<>();
        for (int i = 0; i < elements.size(); i++) {
            Object element = elements.get(i);
            if (contains(elements.subList(0, i), element, eq) && !contains(result, element, eq)) {
                result.add(element);
            }
        }
        return result;
    }

    public static int count(List<?> elements, @Nullable Object value, BiPredicate<@Nullable Object, @Nullable Object> eq) {
        int count = 0;
        for (Object element : elements) {
            if (eq.test(element, value)) {
                count++;
            }
        }
        return count;
    }
}
