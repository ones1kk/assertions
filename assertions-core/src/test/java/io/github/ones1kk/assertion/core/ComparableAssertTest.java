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
import static io.github.ones1kk.assertion.core.Asserts.thatComparable;
import static io.github.ones1kk.assertion.core.TestSupport.assertFails;
import static io.github.ones1kk.assertion.core.TestSupport.assertUsageError;

import java.time.Duration;
import java.time.YearMonth;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class ComparableAssertTest {

    @Test
    void enums() {
        that(TimeUnit.SECONDS).isLessThan(TimeUnit.DAYS).isLessThanOrEqualTo(TimeUnit.SECONDS).isGreaterThan(TimeUnit.NANOSECONDS)
                .isGreaterThanOrEqualTo(TimeUnit.SECONDS).isEqualByComparingTo(TimeUnit.SECONDS).isNotEqualByComparingTo(TimeUnit.DAYS);
        assertFails("""
                expected to be less than: SECONDS
                but was                 : DAYS""", h -> that(TimeUnit.DAYS).bind(h).isLessThan(TimeUnit.SECONDS));
    }

    @Test
    void durationsYearMonthsAndUuids() {
        that(Duration.ofSeconds(1)).isLessThan(Duration.ofSeconds(2));
        that(YearMonth.of(2024, 1)).isBetween(YearMonth.of(2024, 1), YearMonth.of(2024, 2));
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        that(id).isEqualByComparingTo(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        assertFails("""
                expected to be greater than or equal to: PT2S
                but was                                : PT1S""", h -> that(Duration.ofSeconds(1)).bind(h).isGreaterThanOrEqualTo(Duration.ofSeconds(2)));
        assertFails("""
                expected to be equal by comparison to: 2024-02
                but was                              : 2024-01""", h -> that(YearMonth.of(2024, 1)).bind(h).isEqualByComparingTo(YearMonth.of(2024, 2)));
        assertFails("""
                expected not to be equal by comparison to: 2024-01
                but was                                  : 2024-01""", h -> that(YearMonth.of(2024, 1)).bind(h).isNotEqualByComparingTo(YearMonth.of(2024, 1)));
    }

    @Test
    void stringsThroughThatComparable() {
        thatComparable("b").isGreaterThan("a").isLessThan("c");
        assertFails("""
                expected to be less than or equal to: "a"
                but was                             : "b\"""", h -> thatComparable("b").bind(h).isLessThanOrEqualTo("a"));
        assertFails("""
                expected to be greater than: "c"
                but was                    : "b\"""", h -> thatComparable("b").bind(h).isGreaterThan("c"));
    }

    @Test
    void betweenBounds() {
        thatComparable("a").isBetween("a", "c");
        thatComparable("c").isBetween("a", "c");
        thatComparable("b").isStrictlyBetween("a", "c");
        assertFails("""
                expected to be between: "b" and "c" (inclusive)
                but was               : "a\"""", h -> thatComparable("a").bind(h).isBetween("b", "c"));
        assertFails("""
                expected to be between: "a" and "b" (inclusive)
                but was               : "c\"""", h -> thatComparable("c").bind(h).isBetween("a", "b"));
        assertFails("""
                expected to be strictly between: "a" and "c" (exclusive)
                but was                        : "a\"""", h -> thatComparable("a").bind(h).isStrictlyBetween("a", "c"));
        assertFails("""
                expected to be strictly between: "a" and "c" (exclusive)
                but was                        : "c\"""", h -> thatComparable("c").bind(h).isStrictlyBetween("a", "c"));
        assertUsageError("start must not be greater than end", () -> that(10).isBetween((Integer) 10, (Integer) 1));
        assertUsageError("start must not be greater than end", () -> thatComparable("b").isBetween("c", "a"));
        assertUsageError("start must be less than end", () -> thatComparable("b").isStrictlyBetween("a", "a"));
    }

    @Test
    void nullActualAndNullArguments() {
        assertFails("""
                expected to be less than: "a"
                but was                 : null""", h -> thatComparable((String) null).bind(h).isLessThan("a"));
        assertUsageError("other must not be null", () -> thatComparable((String) null).isLessThan(null));
        assertUsageError("other must not be null", () -> thatComparable("a").isLessThanOrEqualTo(null));
        assertUsageError("other must not be null", () -> thatComparable("a").isGreaterThan(null));
        assertUsageError("other must not be null", () -> thatComparable("a").isGreaterThanOrEqualTo(null));
        assertUsageError("start must not be null", () -> thatComparable("a").isBetween(null, "b"));
        assertUsageError("end must not be null", () -> thatComparable("a").isBetween("a", null));
        assertUsageError("start must not be null", () -> thatComparable("a").isStrictlyBetween(null, "b"));
        assertUsageError("end must not be null", () -> thatComparable("a").isStrictlyBetween("a", null));
        assertUsageError("expected must not be null", () -> thatComparable("a").isEqualByComparingTo(null));
        assertUsageError("other must not be null", () -> thatComparable("a").isNotEqualByComparingTo(null));
    }
}
