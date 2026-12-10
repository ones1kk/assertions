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

class ShortAssertTest {

    @Test
    void boundaries() {
        that(Short.MAX_VALUE).isPositive().isOdd().isEqualTo(32767);
        that(Short.MIN_VALUE).isNegative().isEven();
        that((short) 0).isZero();
        that((short) -1).isNegative().isOdd();
        that((short) 5).isLessThan(10).isLessThan(Integer.valueOf(10)).isCloseTo(4, within(1));
    }

    @Test
    void messagesShowArgumentsAsShortsWhenTheyFit() {
        assertFails("""
                expected to be less than: 3
                but was                 : 5""", h -> that((short) 5).bind(h).isLessThan(3));
        assertFails("""
                expected to be less than: -100000L
                but was                 : 5""", h -> that((short) 5).bind(h).isLessThan(-100_000));
    }
}
