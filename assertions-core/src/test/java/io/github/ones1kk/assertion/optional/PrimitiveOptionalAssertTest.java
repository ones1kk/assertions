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
package io.github.ones1kk.assertion.optional;

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.Asserts.within;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import org.junit.jupiter.api.Test;

class PrimitiveOptionalAssertTest {

    @Test
    void optionalInt() {
        that(OptionalInt.of(1)).isPresent().hasValue(1);
        that(OptionalInt.empty()).isEmpty();
        AssertException e = assertFails("""
                expected to have value: 2
                but was               : OptionalInt[1]""", h -> h.on(that(OptionalInt.of(1))).hasValue(2));
        assertEquals(new Failure.Detail("expected to have value", "2"), e.failure().details().get(0));
        assertFails("""
                expected to be present
                but was: OptionalInt.empty""", h -> h.on(that(OptionalInt.empty())).isPresent());
        assertFails("""
                expected to be empty
                but was: OptionalInt[1]""", h -> h.on(that(OptionalInt.of(1))).isEmpty());
        assertFails("""
                expected to have value: 1
                but was               : null""", h -> h.on(that((OptionalInt) null)).hasValue(1));
        assertFails("""
                expected to have value: 1
                but was               : OptionalInt.empty""", h -> h.on(that(OptionalInt.empty())).hasValue(1));
    }

    @Test
    void optionalLong() {
        that(OptionalLong.of(1)).isPresent().hasValue(1);
        that(OptionalLong.empty()).isEmpty();
        assertFails("""
                expected to have value: 2L
                but was               : OptionalLong[1L]""", h -> h.on(that(OptionalLong.of(1))).hasValue(2));
        assertFails("""
                expected to be present
                but was: OptionalLong.empty""", h -> h.on(that(OptionalLong.empty())).isPresent());
        assertFails("""
                expected to be empty
                but was: null""", h -> h.on(that((OptionalLong) null)).isEmpty());
        assertFails("""
                expected to be empty
                but was: OptionalLong[1L]""", h -> h.on(that(OptionalLong.of(1))).isEmpty());
    }

    @Test
    void optionalDouble() {
        that(OptionalDouble.of(Double.NaN)).hasValue(Double.NaN).isPresent();
        that(OptionalDouble.of(1.0)).hasValueCloseTo(1.05, within(0.1));
        that(OptionalDouble.empty()).isEmpty();
        assertFails("""
                expected to have value: 0.0
                but was               : OptionalDouble[-0.0]""", h -> h.on(that(OptionalDouble.of(-0.0))).hasValue(0.0));
        assertFails("""
                expected value to be close to: 2.0
                tolerance                    : 0.5
                difference                   : 1
                but was                      : OptionalDouble[1.0]""", h -> h.on(that(OptionalDouble.of(1.0))).hasValueCloseTo(2.0, within(0.5)));
        assertFails("""
                expected value to be close to: 2.0
                tolerance                    : 0.5
                but was                      : OptionalDouble.empty""", h -> h.on(that(OptionalDouble.empty())).hasValueCloseTo(2.0, within(0.5)));
        assertFails("""
                expected value to be close to: 2.0
                tolerance                    : 0.5
                but was                      : OptionalDouble[NaN]""", h -> h.on(that(OptionalDouble.of(Double.NaN))).hasValueCloseTo(2.0, within(0.5)));
        assertFails("""
                expected to be present
                but was: OptionalDouble.empty""", h -> h.on(that(OptionalDouble.empty())).isPresent());
        assertFails("""
                expected to be empty
                but was: OptionalDouble[1.0]""", h -> h.on(that(OptionalDouble.of(1.0))).isEmpty());
        assertUsageError("expected must not be NaN", () -> that((OptionalDouble) null).hasValueCloseTo(Double.NaN, within(1)));
        assertUsageError("tolerance must not be null", () -> that(OptionalDouble.of(1)).hasValueCloseTo(1, null));
    }
}
