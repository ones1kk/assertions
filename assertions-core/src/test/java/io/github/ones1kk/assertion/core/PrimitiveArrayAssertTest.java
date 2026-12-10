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

import org.junit.jupiter.api.Test;

class PrimitiveArrayAssertTest {

    @Test
    void booleans() {
        that(new boolean[] {false, true}).contains(true).containsExactly(false, true).hasSize(2).isSorted()
                .isEqualTo(new boolean[] {false, true});
        assertFails("""
                expected to contain exactly (in order): [true, false]
                first difference at index             : 0
                but was                               : [false, true]""", h -> that(new boolean[] {false, true}).bind(h).containsExactly(true, false));
        assertFails("""
                expected to contain: [true]
                but was            : null""", h -> that((boolean[]) null).bind(h).contains(true));
    }

    @Test
    void bytes() {
        that(new byte[] {1, 2}).contains((byte) 1).containsExactly((byte) 1, (byte) 2).hasSize(2).isSorted().isEqualTo(new byte[] {1, 2});
        assertFails("""
                expected to be sorted in natural order
                first element out of order at index: 1
                but was                            : [2, 1]""", h -> that(new byte[] {2, 1}).bind(h).isSorted());
        assertFails("""
                expected size: 1
                but was      : null""", h -> that((byte[]) null).bind(h).hasSize(1));
    }

    @Test
    void chars() {
        that(new char[] {'a', 'b'}).contains('a').containsExactly('a', 'b').hasSize(2).isSorted().isEqualTo(new char[] {'a', 'b'});
        assertFails("""
                expected to contain: ['x']
                missing            : ['x']
                but was            : ['a', 'b']""", h -> that(new char[] {'a', 'b'}).bind(h).contains('x'));
        assertFails("""
                expected to contain: ['x']
                but was            : null""", h -> that((char[]) null).bind(h).contains('x'));
    }

    @Test
    void shorts() {
        that(new short[] {1, 2}).contains((short) 2).containsExactly((short) 1, (short) 2).hasSize(2).isSorted()
                .isEqualTo(new short[] {1, 2});
        assertFails("""
                expected size: 3
                actual size  : 2
                but was      : [1, 2]""", h -> that(new short[] {1, 2}).bind(h).hasSize(3));
        assertFails("""
                expected not to be empty
                but was: null""", h -> that((short[]) null).bind(h).isNotEmpty());
    }

    @Test
    void ints() {
        that(new int[] {1, 2}).contains(1).containsExactly(1, 2).hasSize(2).isSorted().isEqualTo(new int[] {1, 2});
        assertFails("""
                expected: [1, 3]
                but was : [1, 2]""", h -> that(new int[] {1, 2}).bind(h).isEqualTo(new int[] {1, 3}));
        assertFails("""
                expected to contain: [3]
                but was            : null""", h -> that((int[]) null).bind(h).contains(3));
    }

    @Test
    void longs() {
        that(new long[] {1, 2}).contains(1L).containsExactly(1L, 2L).hasSize(2).isSorted().isEqualTo(new long[] {1, 2});
        assertFails("""
                expected to contain: [3L]
                missing            : [3L]
                but was            : [1L, 2L]""", h -> that(new long[] {1, 2}).bind(h).contains(3L));
        assertFails("""
                expected to contain: [3L]
                but was            : null""", h -> that((long[]) null).bind(h).contains(3L));
    }

    @Test
    void floats() {
        that(new float[] {1, 2}).contains(1f).containsExactly(1f, 2f).hasSize(2).isSorted().isEqualTo(new float[] {1, 2});
        assertFails("""
                expected to contain: [3.0f]
                missing            : [3.0f]
                but was            : [1.0f, 2.0f]""", h -> that(new float[] {1, 2}).bind(h).contains(3f));
        assertFails("""
                expected to contain: [3.0f]
                but was            : null""", h -> that((float[]) null).bind(h).contains(3f));
    }

    @Test
    void doubles() {
        that(new double[] {1, 2}).contains(1.0).containsExactly(1.0, 2.0).hasSize(2).isSorted().isEqualTo(new double[] {1, 2});
        assertFails("""
                expected to contain: [3.0]
                missing            : [3.0]
                but was            : [1.0, 2.0]""", h -> that(new double[] {1, 2}).bind(h).contains(3.0));
        assertFails("""
                expected to contain: [3.0]
                but was            : null""", h -> that((double[]) null).bind(h).contains(3.0));
    }
}
