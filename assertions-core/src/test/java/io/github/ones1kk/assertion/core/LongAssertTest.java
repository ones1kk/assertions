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
import static io.github.ones1kk.assertion.core.Asserts.within;
import static io.github.ones1kk.assertion.core.TestSupport.assertFails;

import org.junit.jupiter.api.Test;

class LongAssertTest {

    private static final long TWO_53 = 1L << 53;

    @Test
    void boundaries() {
        that(Long.MAX_VALUE).isPositive().isOdd().isGreaterThan(Long.MAX_VALUE - 1);
        that(Long.MIN_VALUE).isNegative().isEven().isLessThan(Long.MIN_VALUE + 1);
        that(0L).isZero();
        that(-1L).isNegative().isOdd();
        that(TWO_53 + 1).isOdd();
        that(-7L).isOdd();
        that(5L).isGreaterThan(3).isEqualTo(5).isEqualTo(5L);
    }

    @Test
    void parityFailures() {
        assertFails("""
                expected to be even
                but was: 9223372036854775807L""", h -> that(Long.MAX_VALUE).bind(h).isEven());
        assertFails("""
                expected to be even
                but was: 9007199254740993L""", h -> that(TWO_53 + 1).bind(h).isEven());
    }

    @Test
    void exactCloseness() {
        long ts = 1_700_000_000_000_000_000L;
        assertFails("""
                expected to be close to: 1700000000000000100L
                tolerance              : 10
                difference             : 100
                but was                : 1700000000000000000L""", h -> that(ts).bind(h).isCloseTo(ts + 100, within(10)));
        that(ts).isNotCloseTo(ts + 100, within(10));
        assertFails("""
                expected to be close to: 9007199254740993L
                tolerance              : 0
                difference             : 1
                but was                : 9007199254740992L""", h -> that(TWO_53).bind(h).isCloseTo(TWO_53 + 1, within(0)));
        assertFails("""
                expected to be close to: 9223372036854775807L
                tolerance              : 1
                difference             : 100
                but was                : 9223372036854775707L""", h -> that(Long.MAX_VALUE - 100).bind(h).isCloseTo(Long.MAX_VALUE, within(1)));
        assertFails("""
                expected to be close to: 9223372036854775807L
                tolerance              : 1
                difference             : 18446744073709551615
                but was                : -9223372036854775808L""", h -> that(Long.MIN_VALUE).bind(h).isCloseTo(Long.MAX_VALUE, within(1)));
        that(-5L).isCloseTo(-5L, within(1));
        that(0L).isCloseTo(0L, within(0));
        that(5L).isCloseTo(6, within(1)).isNotCloseTo(7, within(1));
    }
}
