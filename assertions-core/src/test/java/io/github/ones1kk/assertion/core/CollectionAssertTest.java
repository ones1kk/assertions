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

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

class CollectionAssertTest {

    @Test
    void immutableSetsAndNullQueries() {
        Set<String> set = Set.of("a");
        that(set).contains("a").doesNotContainNull().hasSize(1).containsExactlyInAnyOrder("a");
        assertFails("""
                expected to contain null
                but was: ["a"]""", h -> that(Set.of("a")).bind(h).containsNull());
        assertFails("""
                expected to contain: [null]
                missing            : [null]
                but was            : ["a"]""", h -> that(Set.of("a")).bind(h).contains((String) null));
    }

    @Test
    void treeSetNeverSeesNullQueries() {
        TreeSet<String> tree = new TreeSet<>(List.of("b", "a"));
        that(tree).containsExactly("a", "b").isSorted().doesNotContainNull().doesNotContain((String) null);
        assertFails("""
                expected to contain null
                but was: ["a", "b"]""", h -> that(new TreeSet<>(List.of("b", "a"))).bind(h).containsNull());
        assertFails("""
                expected to contain: [null]
                missing            : [null]
                but was            : ["a", "b"]""", h -> that(new TreeSet<>(List.of("b", "a"))).bind(h).contains((String) null));
    }

    @Test
    void dequeAndCollectionType() {
        ArrayDeque<Integer> deque = new ArrayDeque<>(List.of(1, 2));
        that(deque).startsWith(1).endsWith(2);
        Collection<Integer> collection = List.of(1, 2);
        CollectionAssert<Integer> typed = that(collection);
        typed.hasSize(2).containsOnly(2, 1);
        assertFails("""
                expected to start with: [2]
                but was               : [1, 2]""", h -> that(new ArrayDeque<>(List.of(1, 2))).bind(h).startsWith(2));
        assertFails("""
                expected to be empty
                but was: null""", h -> that((Collection<Integer>) null).bind(h).isEmpty());
        assertUsageError(Args.NULL_VALUES, () -> that((Collection<Integer>) null).containsOnly((Integer[]) null));
    }
}
