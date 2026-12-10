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
package io.github.ones1kk.assertion.core.message;

import static io.github.ones1kk.assertion.core.message.MessageFormatterTest.assertIae;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ones1kk.assertion.core.Asserts;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;

class StandardRepresentationTest {

    private final StandardRepresentation r = Representation.standard();

    record Money(long amount) {
    }

    static final class Bomb {
        @Override
        public String toString() {
            throw new IllegalStateException("boom");
        }
    }

    static final class NullText {
        @Override
        public String toString() {
            return null;
        }
    }

    static List<Arguments> rows() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("k", 1);
        map.put(null, null);
        return List.of(
                Arguments.of(null, "null"),
                Arguments.of("a", "\"a\""),
                Arguments.of(new StringBuilder("sb"), "\"sb\""),
                Arguments.of('c', "'c'"),
                Arguments.of(5L, "5L"),
                Arguments.of(1.5f, "1.5f"),
                Arguments.of(5, "5"),
                Arguments.of(1.5, "1.5"),
                Arguments.of((short) 3, "3"),
                Arguments.of(new BigDecimal("1.0"), "1.0"),
                Arguments.of(true, "true"),
                Arguments.of(String.class, "java.lang.String"),
                Arguments.of(int[].class, "int[]"),
                Arguments.of(Optional.of("a"), "Optional[\"a\"]"),
                Arguments.of(Optional.empty(), "Optional.empty"),
                Arguments.of(OptionalInt.of(1), "OptionalInt[1]"),
                Arguments.of(OptionalInt.empty(), "OptionalInt.empty"),
                Arguments.of(OptionalLong.of(1), "OptionalLong[1L]"),
                Arguments.of(OptionalLong.empty(), "OptionalLong.empty"),
                Arguments.of(OptionalDouble.of(1.5), "OptionalDouble[1.5]"),
                Arguments.of(OptionalDouble.empty(), "OptionalDouble.empty"),
                Arguments.of(new AbstractMap.SimpleImmutableEntry<>("k", 1L), "\"k\"=1L"),
                Arguments.of(map, "{\"k\"=1, null=null}"),
                Arguments.of(java.util.Arrays.asList("a", null), "[\"a\", null]"),
                Arguments.of(new int[] {1, 2}, "[1, 2]"),
                Arguments.of(new char[] {'a'}, "['a']"),
                Arguments.of(new String[][] {{"a"}, {"b", "c"}}, "[[\"a\"], [\"b\", \"c\"]]"),
                Arguments.of(List.of(new long[] {1L}), "[[1L]]"),
                Arguments.of(Path.of("a", "b"), Path.of("a", "b").toString()),
                Arguments.of(Asserts.tuple("a", 1), "(\"a\", 1)"),
                Arguments.of(new Money(5), "Money[amount=5]"),
                Arguments.of(new NullText(), "null"));
    }

    @ParameterizedTest
    @MethodSource("rows")
    void standardRules(Object value, String expected) {
        assertEquals(expected, r.toStringOf(value));
    }

    @Test
    void cycles() {
        List<Object> list = new ArrayList<>();
        list.add(1);
        list.add(list);
        assertEquals("[1, (cycle)]", r.toStringOf(list));
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("self", map);
        assertEquals("{\"self\"=(cycle)}", r.toStringOf(map));
        Object[] array = new Object[1];
        array[0] = array;
        assertEquals("[(cycle)]", r.toStringOf(array));
        List<Integer> shared = List.of(1);
        assertEquals("[[1], [1]]", r.toStringOf(List.of(shared, shared)));
    }

    @Test
    void elementLimit() {
        List<Integer> big = IntStream.range(0, 1001).boxed().collect(Collectors.toList());
        assertTrue(r.toStringOf(big).endsWith(", 999, ... (1 more)]"));
        StandardRepresentation two = r.withMaxElements(2);
        assertEquals("[1, 2, ... (1 more)]", two.toStringOf(List.of(1, 2, 3)));
        assertEquals("[1, 2, ... (2 more)]", two.toStringOf(new int[] {1, 2, 3, 4}));
        Map<Integer, Integer> map = new LinkedHashMap<>();
        map.put(1, 1);
        map.put(2, 2);
        map.put(3, 3);
        assertEquals("{1=1, 2=2, ... (1 more)}", two.toStringOf(map));
        assertEquals("[1, 2]", two.toStringOf(List.of(1, 2)));
        assertIae("maxElements must be at least 1 but was: 0", () -> r.withMaxElements(0));
    }

    @Test
    void throwingToString() {
        String text = r.toStringOf(new Bomb());
        assertTrue(text.matches(".*\\$Bomb@[0-9a-f]+ \\(toString\\(\\) threw java.lang.IllegalStateException\\)"), text);
        assertTrue(r.toStringOf(List.of(new Bomb())).contains("(toString() threw java.lang.IllegalStateException)"));
    }

    @Test
    void typeFormatters() {
        StandardRepresentation money = r.withType(Money.class, m -> m.amount() + " KRW");
        assertEquals("5 KRW", money.toStringOf(new Money(5)));
        assertEquals("[5 KRW]", money.toStringOf(List.of(new Money(5))));
        assertEquals("{\"k\"=5 KRW}", money.toStringOf(Map.of("k", new Money(5))));
        assertEquals("Optional[5 KRW]", money.toStringOf(Optional.of(new Money(5))));
        assertEquals("<5>", money.withType(Money.class, m -> "<" + m.amount() + ">").toStringOf(new Money(5)));
        assertEquals("Money[amount=5]", r.toStringOf(new Money(5)));
        assertEquals("\"a\"", r.withType(String.class, s -> null).toStringOf("a"));
        assertEquals("#1", r.withType(Integer.class, i -> "#" + i).toStringOf(1));
        String thrown = r.withType(Money.class, m -> {
            throw new IllegalArgumentException();
        }).toStringOf(new Money(5));
        assertTrue(thrown.matches(".*\\$Money@[0-9a-f]+ \\(formatter threw java.lang.IllegalArgumentException\\)"), thrown);
        assertIae("type must not be null", () -> r.withType(null, x -> ""));
        assertIae("formatter must not be null", () -> r.withType(Money.class, null));
    }

    @Test
    void standardIsShared() {
        assertSame(Representation.standard(), Representation.standard());
        assertEquals("[]", r.toStringOf(Collections.emptyList()));
    }
}
