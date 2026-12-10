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
import static io.github.ones1kk.assertion.core.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

class PrimitiveOptionalAssertTest {

    @Test
    void optionalInt() {
        that(OptionalInt.of(1)).isPresent().hasValue(1);
        that(OptionalInt.empty()).isEmpty();
        AssertionFailedError e = assertFails("""
                expected to have value: 2
                but was               : OptionalInt[1]""", h -> that(OptionalInt.of(1)).bind(h).hasValue(2));
        assertEquals("2", e.getExpected().getStringRepresentation());
        assertFails("""
                expected to be present
                but was: OptionalInt.empty""", h -> that(OptionalInt.empty()).bind(h).isPresent());
        assertFails("""
                expected to be empty
                but was: OptionalInt[1]""", h -> that(OptionalInt.of(1)).bind(h).isEmpty());
        assertFails("""
                expected to have value: 1
                but was               : null""", h -> that((OptionalInt) null).bind(h).hasValue(1));
        assertFails("""
                expected to have value: 1
                but was               : OptionalInt.empty""", h -> that(OptionalInt.empty()).bind(h).hasValue(1));
    }

    @Test
    void optionalLong() {
        that(OptionalLong.of(1)).isPresent().hasValue(1);
        that(OptionalLong.empty()).isEmpty();
        assertFails("""
                expected to have value: 2L
                but was               : OptionalLong[1L]""", h -> that(OptionalLong.of(1)).bind(h).hasValue(2));
        assertFails("""
                expected to be present
                but was: OptionalLong.empty""", h -> that(OptionalLong.empty()).bind(h).isPresent());
        assertFails("""
                expected to be empty
                but was: null""", h -> that((OptionalLong) null).bind(h).isEmpty());
        assertFails("""
                expected to be empty
                but was: OptionalLong[1L]""", h -> that(OptionalLong.of(1)).bind(h).isEmpty());
    }

    @Test
    void optionalDouble() {
        that(OptionalDouble.of(Double.NaN)).hasValue(Double.NaN).isPresent();
        that(OptionalDouble.of(1.0)).hasValueCloseTo(1.05, within(0.1));
        that(OptionalDouble.empty()).isEmpty();
        assertFails("""
                expected to have value: 0.0
                but was               : OptionalDouble[-0.0]""", h -> that(OptionalDouble.of(-0.0)).bind(h).hasValue(0.0));
        assertFails("""
                expected value to be close to: 2.0
                tolerance                    : 0.5
                difference                   : 1
                but was                      : OptionalDouble[1.0]""", h -> that(OptionalDouble.of(1.0)).bind(h).hasValueCloseTo(2.0, within(0.5)));
        assertFails("""
                expected value to be close to: 2.0
                tolerance                    : 0.5
                but was                      : OptionalDouble.empty""", h -> that(OptionalDouble.empty()).bind(h).hasValueCloseTo(2.0, within(0.5)));
        assertFails("""
                expected value to be close to: 2.0
                tolerance                    : 0.5
                but was                      : OptionalDouble[NaN]""", h -> that(OptionalDouble.of(Double.NaN)).bind(h).hasValueCloseTo(2.0, within(0.5)));
        assertFails("""
                expected to be present
                but was: OptionalDouble.empty""", h -> that(OptionalDouble.empty()).bind(h).isPresent());
        assertFails("""
                expected to be empty
                but was: OptionalDouble[1.0]""", h -> that(OptionalDouble.of(1.0)).bind(h).isEmpty());
        assertUsageError("expected must not be NaN", () -> that((OptionalDouble) null).hasValueCloseTo(Double.NaN, within(1)));
        assertUsageError("tolerance must not be null", () -> that(OptionalDouble.of(1)).hasValueCloseTo(1, null));
    }
}
