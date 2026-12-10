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

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.Asserts.tuple;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.internal.Args;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ListAssertTest {

    private static final List<String> ABC = List.of("a", "b", "c");

    private static final List<String> NULL = null;

    record Item(String name, int qty, List<String> tags) {
    }

    @Test
    void size() {
        that(ABC).isNotEmpty().hasSize(3).hasSizeGreaterThan(2).hasSizeGreaterThanOrEqualTo(3).hasSizeLessThan(4)
                .hasSizeLessThanOrEqualTo(3).hasSizeBetween(3, 3).hasSameSizeAs(List.of(1, 2, 3)).hasSameSizeAs(new Object[3]);
        that(List.of()).isEmpty().isNullOrEmpty();
        that(NULL).isNullOrEmpty();
        assertFails("""
                expected to be empty
                but was: ["a", "b", "c"]""", h -> h.on(that(ABC)).isEmpty());
        assertFails("""
                expected not to be empty
                but was: []""", h -> h.on(that(List.of())).isNotEmpty());
        assertFails("""
                expected to be null or empty
                but was: ["a", "b", "c"]""", h -> h.on(that(ABC)).isNullOrEmpty());
        assertFails("""
                expected size: 2
                actual size  : 3
                but was      : ["a", "b", "c"]""", h -> h.on(that(ABC)).hasSize(2));
        assertFails("""
                expected size to be greater than: 3
                actual size                     : 3
                but was                         : ["a", "b", "c"]""", h -> h.on(that(ABC)).hasSizeGreaterThan(3));
        assertFails("""
                expected size to be greater than or equal to: 4
                actual size                                 : 3
                but was                                     : ["a", "b", "c"]""", h -> h.on(that(ABC)).hasSizeGreaterThanOrEqualTo(4));
        assertFails("""
                expected size to be less than: 3
                actual size                  : 3
                but was                      : ["a", "b", "c"]""", h -> h.on(that(ABC)).hasSizeLessThan(3));
        assertFails("""
                expected size to be less than or equal to: 2
                actual size                              : 3
                but was                                  : ["a", "b", "c"]""", h -> h.on(that(ABC)).hasSizeLessThanOrEqualTo(2));
        assertFails("""
                expected size to be between: 4 and 5 (inclusive)
                actual size                : 3
                but was                    : ["a", "b", "c"]""", h -> h.on(that(ABC)).hasSizeBetween(4, 5));
        assertFails("""
                expected size: 1
                actual size  : 3
                but was      : ["a", "b", "c"]""", h -> h.on(that(ABC)).hasSameSizeAs(List.of(1)));
        assertFails("""
                expected size: 0
                actual size  : 3
                but was      : ["a", "b", "c"]""", h -> h.on(that(ABC)).hasSameSizeAs(new Object[0]));
        assertFails("""
                expected size: 1
                but was      : null""", h -> h.on(that(NULL)).hasSize(1));
        assertUsageError("expected must not be negative", () -> that(NULL).hasSize(-1));
        assertUsageError("size must not be negative", () -> that(ABC).hasSizeGreaterThan(-1));
        assertUsageError("size must not be negative", () -> that(ABC).hasSizeLessThan(-1));
        assertUsageError("min must not be negative", () -> that(ABC).hasSizeBetween(-1, 1));
        assertUsageError("max must not be negative", () -> that(ABC).hasSizeBetween(0, -1));
        assertUsageError("min must not be greater than max", () -> that(ABC).hasSizeBetween(2, 1));
        assertUsageError("other must not be null", () -> that(ABC).hasSameSizeAs((Iterable<?>) null));
        assertUsageError("other must not be null", () -> that(ABC).hasSameSizeAs((Object[]) null));
    }

    @Test
    void contains() {
        that(ABC).contains("a").contains("c", "a").containsAll(List.of("b")).containsAll(List.of()).containsAnyOf("x", "b")
                .containsAnyElementsOf(List.of("c")).doesNotContain("x").doesNotContainAnyElementsOf(List.of("y"));
        assertFails("""
                expected to contain: ["a", "x"]
                missing            : ["x"]
                but was            : ["a", "b", "c"]""", h -> h.on(that(ABC)).contains("a", "x"));
        assertFails("""
                expected to contain: ["x"]
                missing            : ["x"]
                but was            : ["a", "b", "c"]""", h -> h.on(that(ABC)).containsAll(List.of("x")));
        assertFails("""
                expected to contain any of: ["x", "y"]
                but was                   : ["a", "b", "c"]""", h -> h.on(that(ABC)).containsAnyOf("x", "y"));
        assertFails("""
                expected to contain any of: []
                but was                   : ["a", "b", "c"]""", h -> h.on(that(ABC)).containsAnyElementsOf(List.of()));
        assertFails("""
                expected not to contain: ["x", "b"]
                unexpected             : ["b"]
                but was                : ["a", "b", "c"]""", h -> h.on(that(ABC)).doesNotContain("x", "b"));
        assertFails("""
                expected not to contain: ["c"]
                unexpected             : ["c"]
                but was                : ["a", "b", "c"]""", h -> h.on(that(ABC)).doesNotContainAnyElementsOf(List.of("c")));
        assertFails("""
                expected to contain: ["a"]
                but was            : null""", h -> h.on(that(NULL)).contains("a"));
        assertUsageError(Args.NULL_VALUES, () -> that(NULL).contains((String[]) null));
        assertUsageError("values must not be empty", () -> that(ABC).contains());
        assertUsageError("values must not be empty", () -> that(ABC).containsAnyOf());
        assertUsageError("values must not be empty", () -> that(ABC).doesNotContain());
        assertUsageError("values must not be null", () -> that(ABC).containsAll(null));
        assertUsageError("values must not be null", () -> that(ABC).containsAnyElementsOf(null));
        assertUsageError("values must not be null", () -> that(ABC).doesNotContainAnyElementsOf(null));
    }

    @Test
    void containsOnlyAndExactly() {
        List<String> dup = List.of("a", "b", "a");
        that(dup).containsOnly("b", "a").containsOnly("a", "b", "b").hasSameElementsAs(List.of("a", "b"))
                .containsExactlyInAnyOrder("a", "a", "b").containsExactly("a", "b", "a").containsExactlyElementsOf(dup)
                .containsExactlyInAnyOrderElementsOf(List.of("b", "a", "a"));
        that(List.of()).containsOnly().containsExactly().containsExactlyInAnyOrder();
        that(ABC).containsOnlyOnce("a", "c");
        assertFails("""
                expected to contain exactly (in any order): ["a", "b"]
                unexpected                                : ["a"]
                but was                                   : ["a", "b", "a"]""", h -> h.on(that(dup)).containsExactlyInAnyOrder("a", "b"));
        assertFails("""
                expected to contain exactly (in any order): ["a", "b", "b", "x"]
                missing                                   : ["b", "x"]
                unexpected                                : ["a"]
                but was                                   : ["a", "b", "a"]""", h -> h.on(that(dup)).containsExactlyInAnyOrderElementsOf(List.of("a", "b", "b", "x")));
        assertFails("""
                expected to contain only once: ["a", "b", "x"]
                missing                      : ["x"]
                more than once               : ["a"]
                but was                      : ["a", "b", "a"]""", h -> h.on(that(dup)).containsOnlyOnce("a", "b", "x"));
        assertFails("""
                expected to contain only once: ["a"]
                more than once               : ["a"]
                but was                      : ["a", "b", "a"]""", h -> h.on(that(dup)).containsOnlyOnce("a"));
        assertFails("""
                expected to contain only: ["a", "x"]
                missing                 : ["x"]
                unexpected              : ["b"]
                but was                 : ["a", "b", "a"]""", h -> h.on(that(dup)).containsOnly("a", "x"));
        assertFails("""
                expected to contain only: ["a"]
                unexpected              : ["b"]
                but was                 : ["a", "b", "a"]""", h -> h.on(that(dup)).hasSameElementsAs(List.of("a")));
        AssertException e = assertFails("""
                expected to contain exactly (in order): ["a", "c", "b"]
                first difference at index             : 1
                but was                               : ["a", "b", "c"]""", h -> h.on(that(ABC)).containsExactly("a", "c", "b"));
        assertEquals(new Failure.Detail("expected to contain exactly (in order)", "[\"a\", \"c\", \"b\"]"), e.failure().details().get(0));
        assertEquals(new Failure.Detail("but was", "[\"a\", \"b\", \"c\"]"), e.failure().details().get(2));
        assertFails("""
                expected to contain exactly (in order): ["a", "b"]
                first difference at index             : 2
                but was                               : ["a", "b", "c"]""", h -> h.on(that(ABC)).containsExactlyElementsOf(List.of("a", "b")));
        assertUsageError("values must not be empty", () -> that(ABC).containsOnlyOnce());
        assertUsageError(Args.NULL_VALUES, () -> that(ABC).containsExactly((String[]) null));
        assertUsageError("values must not be null", () -> that(ABC).hasSameElementsAs(null));
        assertUsageError("values must not be null", () -> that(ABC).containsExactlyElementsOf(null));
        assertUsageError("values must not be null", () -> that(ABC).containsExactlyInAnyOrderElementsOf(null));
    }

    @Test
    void sequences() {
        List<Integer> list = List.of(1, 2, 3, 4);
        that(list).containsSequence(2, 3).containsSubsequence(1, 3).startsWith(1, 2).endsWith(3, 4).isSubsetOf(List.of(4, 3, 2, 1, 0));
        assertFails("""
                expected to contain the sequence: [1, 3]
                but was                         : [1, 2, 3, 4]""", h -> h.on(that(list)).containsSequence(1, 3));
        assertFails("""
                expected to contain the subsequence: [3, 1]
                but was                            : [1, 2, 3, 4]""", h -> h.on(that(list)).containsSubsequence(3, 1));
        assertFails("""
                expected to start with: [2]
                but was               : [1, 2, 3, 4]""", h -> h.on(that(list)).startsWith(2));
        assertFails("""
                expected to end with: [1, 2, 3, 4, 5]
                but was             : [1, 2, 3, 4]""", h -> h.on(that(list)).endsWith(1, 2, 3, 4, 5));
        assertFails("""
                expected to be a subset of: [1, 2]
                not in the superset       : [3, 4]
                but was                   : [1, 2, 3, 4]""", h -> h.on(that(list)).isSubsetOf(List.of(1, 2)));
        assertUsageError("values must not be empty", () -> that(list).containsSequence());
        assertUsageError("values must not be empty", () -> that(list).containsSubsequence());
        assertUsageError("values must not be empty", () -> that(list).startsWith());
        assertUsageError("values must not be empty", () -> that(list).endsWith());
        assertUsageError("values must not be null", () -> that(list).isSubsetOf(null));
    }

    @Test
    void nullsAndDuplicates() {
        List<String> withNull = Arrays.asList("a", null, "b");
        that(withNull).containsNull().contains((String) null).hasSize(3).containsExactly("a", null, "b");
        that(ABC).doesNotContainNull().doesNotHaveDuplicates().doesNotContain((String) null);
        assertFails("""
                expected to contain null
                but was: ["a", "b", "c"]""", h -> h.on(that(ABC)).containsNull());
        assertFails("""
                expected not to contain null
                first null at index: 1
                but was            : ["a", null, "b"]""", h -> h.on(that(withNull)).doesNotContainNull());
        assertFails("""
                expected not to have duplicates
                duplicates: ["a", null]
                but was   : ["a", null, "a", null, "a"]""", h -> h.on(that(Arrays.asList("a", null, "a", null, "a"))).doesNotHaveDuplicates());
    }

    @Test
    void sorting() {
        that(List.of(1, 2, 2, 3)).isSorted().isSortedAccordingTo(Comparator.naturalOrder());
        that(List.of(3, 1)).isSortedAccordingTo(Comparator.reverseOrder());
        that(List.of()).isSorted();
        assertFails("""
                expected to be sorted in natural order
                first element out of order at index: 2
                but was                            : [1, 3, 2]""", h -> h.on(that(List.of(1, 3, 2))).isSorted());
        assertFails("""
                expected to be sorted in natural order
                elements are not mutually comparable
                but was: [1, null]""", h -> h.on(that(Arrays.asList(1, null))).isSorted());
        assertFails("""
                expected to be sorted in natural order
                elements are not mutually comparable
                but was: [1, "a"]""", h -> h.on(that(List.<Object>of(1, "a"))).isSorted());
        assertFails("""
                expected to be sorted in natural order
                elements are not mutually comparable
                but was: [[1], [2]]""", h -> h.on(that(List.of(List.of(1), List.of(2)))).isSorted());
        assertFails("""
                expected to be sorted according to the given comparator
                first element out of order at index: 1
                but was                            : [1, 3]""", h -> h.on(that(List.of(1, 3))).isSortedAccordingTo(Comparator.reverseOrder()));
        assertUsageError("comparator must not be null", () -> that(NULL).isSortedAccordingTo(null));
        assertThrows(ClassCastException.class, () -> that(List.<Object>of(1, "a")).isSortedAccordingTo((a, b) -> ((String) a).compareTo((String) b)));
    }

    @Test
    void predicates() {
        that(ABC).allMatch(s -> s.length() == 1).anyMatch("b"::equals).noneMatch(String::isEmpty);
        assertFails("""
                expected all elements to match the given predicate
                not matching: ["b", "c"]
                but was     : ["a", "b", "c"]""", h -> h.on(that(ABC)).allMatch("a"::equals));
        assertFails("""
                expected any element to match the given predicate
                but was: ["a", "b", "c"]""", h -> h.on(that(ABC)).anyMatch(String::isEmpty));
        assertFails("""
                expected no element to match the given predicate
                matching: ["c"]
                but was : ["a", "b", "c"]""", h -> h.on(that(ABC)).noneMatch("c"::equals));
        assertUsageError("predicate must not be null", () -> that(NULL).allMatch(null));
        assertUsageError("predicate must not be null", () -> that(ABC).anyMatch(null));
        assertUsageError("predicate must not be null", () -> that(ABC).noneMatch(null));
    }

    @Test
    void allSatisfy() {
        that(ABC).allSatisfy(s -> that(s).hasLength(1));
        assertFails("""
                expected all elements to satisfy the given requirements
                element [1]: "b"
                  expected to be blank
                  but was: "b"
                element [2]: "c"
                  expected to be blank
                  but was: "c"
                but was    : ["", "b", "c"]""", h -> h.on(that(List.of("", "b", "c"))).allSatisfy(s -> that(s).isBlank()));
        List<Integer> twelve = IntStream.range(0, 12).boxed().collect(Collectors.toList());
        AssertException e = assertFails("""
                expected all elements to satisfy the given requirements
                element [1] : 1
                  expected to be zero
                  but was: 1
                element [2] : 2
                  expected to be zero
                  but was: 2
                element [3] : 3
                  expected to be zero
                  but was: 3
                element [4] : 4
                  expected to be zero
                  but was: 4
                element [5] : 5
                  expected to be zero
                  but was: 5
                element [6] : 6
                  expected to be zero
                  but was: 6
                element [7] : 7
                  expected to be zero
                  but was: 7
                element [8] : 8
                  expected to be zero
                  but was: 8
                element [9] : 9
                  expected to be zero
                  but was: 9
                element [10]: 10
                  expected to be zero
                  but was: 10
                ... (1 more)
                but was     : [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11]""", h -> h.on(that(twelve)).allSatisfy(i -> that(i).isZero()));
        assertEquals(true, e.getMessage().contains("(1 more)"));
        assertUsageError("requirements must not be null", () -> that(NULL).allSatisfy(null));
    }

    @Test
    void anyAndNoneSatisfy() {
        that(ABC).anySatisfy(s -> that(s).isEqualTo("c")).noneSatisfy(s -> that(s).isEmpty());
        assertFails("""
                expected any element to satisfy the given requirements
                but was: ["a", "b", "c"]""", h -> h.on(that(ABC)).anySatisfy(s -> that(s).isEmpty()));
        assertFails("""
                expected any element to satisfy the given requirements
                but was: []""", h -> h.on(that(List.<String>of())).anySatisfy(s -> that(s).isEmpty()));
        assertFails("""
                expected no element to satisfy the given restrictions
                satisfying: ["b"]
                but was   : ["a", "b", "c"]""", h -> h.on(that(ABC)).noneSatisfy(s -> that(s).isEqualTo("b")));
        assertUsageError("requirements must not be null", () -> that(ABC).anySatisfy(null));
        assertUsageError("restrictions must not be null", () -> that(ABC).noneSatisfy(null));
    }

    @Test
    void satisfiesExactly() {
        that(List.of("a", "bb")).satisfiesExactly(s -> that(s).hasLength(1), s -> that(s).hasLength(2));
        assertFails("""
                expected size: 1
                actual size  : 2
                but was      : ["a", "bb"]""", h -> h.on(that(List.of("a", "bb"))).satisfiesExactly(s -> that(s).hasLength(1)));
        assertFails("""
                expected each element to satisfy the requirements at its index
                element [1]: "bb"
                  expected length: 3
                  actual length  : 2
                  but was        : "bb"
                but was    : ["a", "bb"]""", h -> h.on(that(List.of("a", "bb"))).satisfiesExactly(s -> that(s).hasLength(1), s -> that(s).hasLength(3)));
        assertUsageError("requirements must not contain null", () -> that(ABC).satisfiesExactly(s -> { }, null));
    }

    @Test
    void navigation() {
        that(ABC).first().isEqualTo("a");
        that(ABC).last().isEqualTo("c");
        that(ABC).element(1).isEqualTo("b");
        that(List.of("x")).singleElement().isEqualTo("x");
        that(ABC).first(Asserts::that).startsWith("a");
        that(ABC).last(Asserts::that).endsWith("c");
        that(ABC).element(2, Asserts::that).isEqualToIgnoringCase("C");
        that(List.of("x")).singleElement(Asserts::that).hasLength(1);
        assertFails("""
                expected not to be empty
                but was: []""", h -> h.on(that(List.<String>of())).first().isEqualTo("a"));
        assertFails("""
                expected not to be empty
                but was: []""", h -> h.on(that(List.<String>of())).last(Asserts::that).isEqualTo("a"));
        assertFails("""
                expected to have an element at index: 3
                but was                             : ["a", "b", "c"]""", h -> h.on(that(ABC)).element(3).isEqualTo("a"));
        assertFails("""
                expected to have exactly one element
                but was: ["a", "b", "c"]""", h -> h.on(that(ABC)).singleElement().isEqualTo("a"));
        assertFails("""
                expected: "x"
                but was : "a\"""", h -> h.on(that(ABC)).first().isEqualTo("x"));
        assertFails("""
                expected not to be empty
                but was: null""", h -> h.on(that(NULL)).first().isEqualTo("x"));
        assertUsageError("index must not be negative", () -> that(ABC).element(-1));
        assertUsageError("factory must not be null", () -> that(ABC).first(null));
    }

    @Test
    void transformations() {
        List<Item> items = List.of(new Item("a", 1, List.of("x")), new Item("b", 2, List.of("y", "z")));
        that(items).extracting(Item::name).containsExactly("a", "b");
        that(items).extracting(Item::name, Item::qty).containsExactly(tuple("a", 1), tuple("b", 2));
        that(items).flatExtracting(Item::tags).containsExactly("x", "y", "z");
        that(items).filteredOn(i -> i.qty() > 1).singleElement().returns("b", Item::name);
        assertFails("""
                expected to contain exactly (in order): [("a", 1), ("b", 3)]
                first difference at index             : 1
                but was                               : [("a", 1), ("b", 2)]""", h -> h.on(that(items)).extracting(Item::name, Item::qty).containsExactly(tuple("a", 1), tuple("b", 3)));
        assertFails("""
                expected size: 0
                actual size  : 1
                but was      : [Item[name=b, qty=2, tags=[y, z]]]""", h -> h.on(that(items)).filteredOn(i -> i.qty() > 1).hasSize(0));
        assertFails("""
                expected not to be null
                but was: null""", h -> h.on(that((List<Item>) null)).extracting(Item::name).isEmpty());
        assertFails("""
                expected not to be null
                but was: null""", h -> h.on(that((List<Item>) null)).filteredOn(i -> true).isEmpty());
        assertFails("""
                expected not to be null
                but was: null""", h -> h.on(that((List<Item>) null)).flatExtracting(Item::tags).isEmpty());
        assertFails("""
                expected not to be null
                but was: null""", h -> h.on(that((List<Item>) null)).extracting(Item::name, Item::qty).isEmpty());
        NullPointerException npe = assertThrows(NullPointerException.class, () -> that(items).flatExtracting(i -> null));
        assertEquals("the extractor returned null for element at index 0", npe.getMessage());
        assertUsageError("extractor must not be null", () -> that(items).extracting((java.util.function.Function<Item, String>) null));
        assertUsageError("extractors must not be empty", () -> that(items).extracting(new java.util.function.Function[0]));
        assertUsageError("extractors must not contain null", () -> that(items).extracting(Item::name, null));
        assertUsageError("predicate must not be null", () -> that(items).filteredOn(null));
        assertUsageError("extractor must not be null", () -> that(items).flatExtracting(null));
    }

    @Test
    void elementsThatAreArrays() {
        List<int[]> arrays = List.of(new int[] {1}, new int[] {2});
        that(arrays).contains(new int[] {2}).containsExactly(new int[] {1}, new int[] {2}).doesNotHaveDuplicates();
        assertFails("""
                expected to contain: [[3]]
                missing            : [[3]]
                but was            : [[1], [2]]""", h -> h.on(that(arrays)).contains(new int[] {3}));
    }

    @Test
    void equalityAndChaining() {
        that(ABC).isEqualTo(List.of("a", "b", "c")).isNotEqualTo(List.of("a")).contains("a").isInstanceOf(List.class);
    }
}
