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
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;

import io.github.ones1kk.assertion.internal.Args;
import org.junit.jupiter.api.Test;

class ObjectArrayAssertTest {

    @Test
    void strings() {
        String[] array = {"a", null, "b"};
        that(array).hasSize(3).contains("b").containsNull().containsExactly("a", null, "b").isEqualTo(new String[] {"a", null, "b"});
        assertFails("""
                expected to contain exactly (in order): ["a", "b"]
                first difference at index             : 1
                but was                               : ["a", null, "b"]""", h -> h.on(that(new String[] {"a", null, "b"})).containsExactly("a", "b"));
        assertFails("""
                expected: ["a"]
                but was : ["a", null, "b"]""", h -> h.on(that(new String[] {"a", null, "b"})).isEqualTo(new String[] {"a"}));
    }

    @Test
    void integersAndNestedArrays() {
        that(new Integer[] {3, 1, 2}).containsOnly(1, 2, 3).doesNotContain(4).isSubsetOf(java.util.List.of(1, 2, 3, 4));
        int[][] nested = {{1}, {2, 3}};
        that(nested).contains(new int[] {2, 3}).hasSize(2).isEqualTo(new int[][] {{1}, {2, 3}});
        assertFails("""
                expected to contain: [[4]]
                missing            : [[4]]
                but was            : [[1], [2, 3]]""", h -> h.on(that(new int[][] {{1}, {2, 3}})).contains(new int[] {4}));
    }

    @Test
    void nullArray() {
        assertFails("""
                expected to contain: ["a"]
                but was            : null""", h -> h.on(that((String[]) null)).contains("a"));
        that((String[]) null).isNull().isNullOrEmpty();
        assertUsageError(Args.NULL_VALUES, () -> that((String[]) null).containsAnyOf((String[]) null));
    }
}
