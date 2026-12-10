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

class ByteAssertTest {

    @Test
    void boundaries() {
        that(Byte.MAX_VALUE).isPositive().isOdd().isEqualTo(127);
        that(Byte.MIN_VALUE).isNegative().isEven().isEqualTo(-128);
        that((byte) 0).isZero();
        that((byte) -1).isNegative().isOdd();
        that((byte) 5).isLessThan(1000).isCloseTo(6, within(1));
        that(Byte.valueOf((byte) 5)).isLessThan((byte) 6);
    }

    @Test
    void messagesShowArgumentsAsBytesWhenTheyFit() {
        assertFails("""
                expected to be greater than: 10
                but was                    : 5""", h -> that((byte) 5).bind(h).isGreaterThan(10));
        assertFails("""
                expected to be greater than: 1000L
                but was                    : 5""", h -> that((byte) 5).bind(h).isGreaterThan(1000));
        assertFails("""
                expected: 6
                but was : 5""", h -> that((byte) 5).bind(h).isEqualTo(6));
    }
}
