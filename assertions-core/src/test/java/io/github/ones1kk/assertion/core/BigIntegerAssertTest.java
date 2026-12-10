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

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class BigIntegerAssertTest {

    private static final BigInteger TWO_70_PLUS_1 = BigInteger.TWO.pow(70).add(BigInteger.ONE);

    @Test
    void parity() {
        that(TWO_70_PLUS_1).isOdd();
        that(TWO_70_PLUS_1.negate()).isOdd();
        that(BigInteger.TEN).isEven();
        assertFails("""
                expected to be even
                but was: 1180591620717411303425""", h -> that(TWO_70_PLUS_1).bind(h).isEven());
    }

    @Test
    void comparisons() {
        that(BigInteger.TEN).isGreaterThan(BigInteger.ONE).isGreaterThan(3).isEqualTo(10).isCloseTo(9, within(1))
                .isCloseTo(BigInteger.valueOf(9), within(1)).isNotEqualTo(11).isPositive().isLessThan(TWO_70_PLUS_1);
        assertFails("""
                expected to be less than: 3
                but was                 : 10""", h -> that(BigInteger.TEN).bind(h).isLessThan(3));
        assertFails("""
                expected: 3
                but was : 10""", h -> that(BigInteger.TEN).bind(h).isEqualTo(3));
        assertFails("""
                expected to be close to: 0
                tolerance              : 1
                difference             : 1180591620717411303425
                but was                : 1180591620717411303425""", h -> that(TWO_70_PLUS_1).bind(h).isCloseTo(0, within(1)));
        that(BigInteger.ZERO).isZero();
        that(BigInteger.ONE).isOne();
        that(BigInteger.TEN.negate()).isNegative().isLessThan(-9);
    }
}
