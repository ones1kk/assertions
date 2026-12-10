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

import static io.github.ones1kk.assertion.Asserts.tuple;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class TupleTest {

    @Test
    void equalityIsDeep() {
        assertEquals(tuple("a", new int[] {1}), tuple("a", new int[] {1}));
        assertEquals(tuple("a", new int[] {1}).hashCode(), tuple("a", new int[] {1}).hashCode());
        assertNotEquals(tuple("a", 1), tuple("a", 2));
        assertNotEquals(tuple("a"), "a");
        Object same = tuple(1);
        assertEquals(same, same);
    }

    @Test
    void textAndValues() {
        assertEquals("(\"a\", 1, null)", tuple("a", 1, null).toString());
        assertEquals("()", tuple().toString());
        assertEquals(Arrays.asList("a", null), tuple("a", null).values());
        assertEquals("(null)", tuple((Object[]) null).toString());
        assertEquals(1, tuple((Object[]) null).values().size());
    }

    @Test
    void valuesAreCopied() {
        Object[] values = {"a"};
        var t = tuple(values);
        values[0] = "b";
        assertEquals("(\"a\")", t.toString());
    }
}
