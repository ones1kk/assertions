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

import static io.github.ones1kk.assertion.Asserts.entry;
import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.internal.Args;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class MapAssertTest {

    private static Map<String, Integer> ab() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        return map;
    }

    private static Map<String, Integer> withNulls() {
        Map<String, Integer> map = new HashMap<>();
        map.put(null, null);
        map.put("a", 1);
        return map;
    }

    private static final Map<String, Integer> NULL = null;

    @Test
    void size() {
        that(ab()).isNotEmpty().hasSize(2).hasSizeGreaterThan(1).hasSizeGreaterThanOrEqualTo(2).hasSizeLessThan(3)
                .hasSizeLessThanOrEqualTo(2).hasSizeBetween(1, 2).hasSameSizeAs(Map.of(1, 1, 2, 2));
        that(Map.of()).isEmpty().isNullOrEmpty();
        that(NULL).isNullOrEmpty();
        assertFails("""
                expected to be empty
                but was: {"a"=1, "b"=2}""", h -> h.on(that(ab())).isEmpty());
        assertFails("""
                expected not to be empty
                but was: {}""", h -> h.on(that(Map.of())).isNotEmpty());
        assertFails("""
                expected to be null or empty
                but was: {"a"=1, "b"=2}""", h -> h.on(that(ab())).isNullOrEmpty());
        assertFails("""
                expected size: 3
                actual size  : 2
                but was      : {"a"=1, "b"=2}""", h -> h.on(that(ab())).hasSize(3));
        assertFails("""
                expected size to be greater than: 2
                actual size                     : 2
                but was                         : {"a"=1, "b"=2}""", h -> h.on(that(ab())).hasSizeGreaterThan(2));
        assertFails("""
                expected size to be greater than or equal to: 3
                actual size                                 : 2
                but was                                     : {"a"=1, "b"=2}""", h -> h.on(that(ab())).hasSizeGreaterThanOrEqualTo(3));
        assertFails("""
                expected size to be less than: 2
                actual size                  : 2
                but was                      : {"a"=1, "b"=2}""", h -> h.on(that(ab())).hasSizeLessThan(2));
        assertFails("""
                expected size to be less than or equal to: 1
                actual size                              : 2
                but was                                  : {"a"=1, "b"=2}""", h -> h.on(that(ab())).hasSizeLessThanOrEqualTo(1));
        assertFails("""
                expected size to be between: 3 and 4 (inclusive)
                actual size                : 2
                but was                    : {"a"=1, "b"=2}""", h -> h.on(that(ab())).hasSizeBetween(3, 4));
        assertFails("""
                expected size: 0
                actual size  : 2
                but was      : {"a"=1, "b"=2}""", h -> h.on(that(ab())).hasSameSizeAs(Map.of()));
        assertFails("""
                expected size: 1
                but was      : null""", h -> h.on(that(NULL)).hasSize(1));
        assertUsageError("expected must not be negative", () -> that(NULL).hasSize(-1));
        assertUsageError("size must not be negative", () -> that(ab()).hasSizeGreaterThan(-1));
        assertUsageError("size must not be negative", () -> that(ab()).hasSizeGreaterThanOrEqualTo(-1));
        assertUsageError("size must not be negative", () -> that(ab()).hasSizeLessThan(-1));
        assertUsageError("size must not be negative", () -> that(ab()).hasSizeLessThanOrEqualTo(-1));
        assertUsageError("min must not be negative", () -> that(ab()).hasSizeBetween(-1, 1));
        assertUsageError("max must not be negative", () -> that(ab()).hasSizeBetween(1, -1));
        assertUsageError("min must not be greater than max", () -> that(ab()).hasSizeBetween(2, 1));
        assertUsageError("other must not be null", () -> that(ab()).hasSameSizeAs(null));
    }

    @Test
    void keys() {
        that(ab()).containsKey("a").containsKeys("b", "a").doesNotContainKey("x").doesNotContainKeys("x", "y").containsOnlyKeys("b", "a");
        that(withNulls()).containsKey(null).containsOnlyKeys(null, "a");
        that(Map.of("a", 1)).doesNotContainKey(null);
        that(new TreeMap<>(Map.of("a", 1))).doesNotContainKey(null).containsKey("a");
        TreeMap<String, Integer> caseInsensitive = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        caseInsensitive.put("A", 1);
        that(caseInsensitive).containsKey("a").containsEntry("a", 1);
        assertFails("""
                expected to contain key: null
                but was                : {"a"=1}""", h -> h.on(that(Map.of("a", 1))).containsKey(null));
        assertFails("""
                expected to contain keys: ["a", "x"]
                missing keys            : ["x"]
                but was                 : {"a"=1, "b"=2}""", h -> h.on(that(ab())).containsKeys("a", "x"));
        assertFails("""
                expected not to contain key: "a"
                but was                    : {"a"=1, "b"=2}""", h -> h.on(that(ab())).doesNotContainKey("a"));
        assertFails("""
                expected not to contain keys: ["x", "b"]
                unexpected keys             : ["b"]
                but was                     : {"a"=1, "b"=2}""", h -> h.on(that(ab())).doesNotContainKeys("x", "b"));
        assertFails("""
                expected to contain only keys: ["a", "x"]
                missing keys                 : ["x"]
                unexpected keys              : ["b"]
                but was                      : {"a"=1, "b"=2}""", h -> h.on(that(ab())).containsOnlyKeys("a", "x"));
        assertFails("""
                expected to contain only keys: ["a", "b", "x"]
                missing keys                 : ["x"]
                but was                      : {"a"=1, "b"=2}""", h -> h.on(that(ab())).containsOnlyKeys("a", "b", "x"));
        assertFails("""
                expected to contain key: "a"
                but was                : null""", h -> h.on(that(NULL)).containsKey("a"));
        assertUsageError(Args.NULL_VALUES, () -> that(NULL).containsKeys((String[]) null));
        assertUsageError("keys must not be empty", () -> that(ab()).containsKeys());
        assertUsageError("keys must not be empty", () -> that(ab()).doesNotContainKeys());
        assertUsageError(Args.NULL_VALUES, () -> that(ab()).containsOnlyKeys((String[]) null));
    }

    @Test
    void values() {
        that(ab()).containsValue(1).containsValues(2, 1).doesNotContainValue(3);
        that(withNulls()).containsValue(null);
        that(Map.of("a", new int[] {1})).containsValue(new int[] {1});
        assertFails("""
                expected to contain value: 3
                but was                  : {"a"=1, "b"=2}""", h -> h.on(that(ab())).containsValue(3));
        assertFails("""
                expected to contain values: [1, 3]
                missing values            : [3]
                but was                   : {"a"=1, "b"=2}""", h -> h.on(that(ab())).containsValues(1, 3));
        assertFails("""
                expected not to contain value: 2
                but was                      : {"a"=1, "b"=2}""", h -> h.on(that(ab())).doesNotContainValue(2));
        assertUsageError("values must not be empty", () -> that(ab()).containsValues());
    }

    @Test
    void entries() {
        that(ab()).containsEntry("a", 1).doesNotContainEntry("a", 2).doesNotContainEntry("x", 1).contains(entry("b", 2))
                .containsOnly(entry("b", 2), entry("a", 1)).containsAllEntriesOf(Map.of("a", 1));
        that(withNulls()).containsEntry(null, null).contains(entry(null, null));
        assertFails("""
                expected to contain entry: "a"=2
                actual value for key     : 1
                but was                  : {"a"=1, "b"=2}""", h -> h.on(that(ab())).containsEntry("a", 2));
        assertFails("""
                expected to contain entry: "x"=1
                key not found
                but was                  : {"a"=1, "b"=2}""", h -> h.on(that(ab())).containsEntry("x", 1));
        assertFails("""
                expected not to contain entry: "a"=1
                but was                      : {"a"=1, "b"=2}""", h -> h.on(that(ab())).doesNotContainEntry("a", 1));
        assertFails("""
                expected to contain entries: ["a"=1, "b"=3]
                missing entries            : ["b"=3]
                but was                    : {"a"=1, "b"=2}""", h -> h.on(that(ab())).contains(entry("a", 1), entry("b", 3)));
        assertFails("""
                expected to contain entries: ["c"=3]
                missing entries            : ["c"=3]
                but was                    : {"a"=1, "b"=2}""", h -> h.on(that(ab())).containsAllEntriesOf(Map.of("c", 3)));
        assertFails("""
                expected to contain only entries: ["a"=1, "c"=3]
                missing entries                 : ["c"=3]
                unexpected entries              : ["b"=2]
                but was                         : {"a"=1, "b"=2}""", h -> h.on(that(ab())).containsOnly(entry("a", 1), entry("c", 3)));
        assertFails("""
                expected to contain only entries: []
                unexpected entries              : ["a"=1, "b"=2]
                but was                         : {"a"=1, "b"=2}""", h -> h.on(that(ab())).containsOnly());
        assertUsageError("entries must not be empty", () -> that(ab()).contains());
        assertUsageError("entries must not contain null", () -> that(ab()).contains(entry("a", 1), null));
        assertUsageError("entries must not contain null", () -> that(ab()).containsOnly((Map.Entry<String, Integer>) null));
        assertUsageError(Args.NULL_VALUES, () -> that(ab()).contains((Map.Entry<String, Integer>[]) null));
        assertUsageError("other must not be null", () -> that(ab()).containsAllEntriesOf(null));
        assertEquals(entry(null, null), entry(null, null));
    }

    @Test
    void entrySatisfying() {
        that(ab()).hasEntrySatisfying("a", v -> that(v).isOne());
        assertFails("""
                expected to contain key: "x"
                but was                : {"a"=1, "b"=2}""", h -> h.on(that(ab())).hasEntrySatisfying("x", v -> that(v).isOne()));
        assertFails("""
                expected the value to satisfy the given requirements for key: "b"
                value                                                       : 2
                  expected to be one
                  but was: 2
                but was                                                     : {"a"=1, "b"=2}""", h -> h.on(that(ab())).hasEntrySatisfying("b", v -> that(v).isOne()));
        assertUsageError("requirements must not be null", () -> that(NULL).hasEntrySatisfying("a", null));
    }

    @Test
    void allSatisfy() {
        that(ab()).allSatisfy((k, v) -> that(v).isPositive());
        assertFails("""
                expected all entries to satisfy the given requirements
                entry [1]: "b"=2
                  expected to be one
                  but was: 2
                but was  : {"a"=1, "b"=2}""", h -> h.on(that(ab())).allSatisfy((k, v) -> that(v).isOne()));
        assertUsageError("requirements must not be null", () -> that(ab()).allSatisfy(null));
    }

    @Test
    void extractingByKey() {
        that(ab()).extractingByKey("a").isEqualTo(1);
        that(ab()).extractingByKey("b", Asserts::that).isGreaterThan(1);
        that(withNulls()).extractingByKey(null).isNull();
        assertFails("""
                expected to contain key: "x"
                but was                : {"a"=1, "b"=2}""", h -> h.on(that(ab())).extractingByKey("x").isEqualTo(1));
        assertFails("""
                expected: 2
                but was : 1""", h -> h.on(that(ab())).extractingByKey("a").isEqualTo(2));
        assertFails("""
                expected to contain key: "a"
                but was                : null""", h -> h.on(that(NULL)).extractingByKey("a", Asserts::that).isOne());
        assertUsageError("factory must not be null", () -> that(ab()).extractingByKey("a", null));
    }
}
