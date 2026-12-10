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
import static io.github.ones1kk.assertion.core.TestSupport.assertUsageError;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.Year;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;

class TemporalAssertTest {

    private static final Instant T0 = Instant.parse("2024-01-01T00:00:00Z");

    private static final Instant T1 = Instant.parse("2024-01-01T00:00:10Z");

    @Test
    void ordering() {
        that(T0).isBefore(T1).isBeforeOrEqualTo(T0).isBetween(T0, T1).isStrictlyBetween(T0.minusSeconds(1), T1);
        that(T1).isAfter(T0).isAfterOrEqualTo(T1);
        assertFails("""
                expected to be before: 2024-01-01T00:00:00Z
                but was              : 2024-01-01T00:00:10Z""", h -> that(T1).bind(h).isBefore(T0));
        assertFails("""
                expected to be before or equal to: 2024-01-01T00:00:00Z
                but was                          : 2024-01-01T00:00:10Z""", h -> that(T1).bind(h).isBeforeOrEqualTo(T0));
        assertFails("""
                expected to be after: 2024-01-01T00:00:10Z
                but was             : 2024-01-01T00:00:00Z""", h -> that(T0).bind(h).isAfter(T1));
        assertFails("""
                expected to be after or equal to: 2024-01-01T00:00:10Z
                but was                         : 2024-01-01T00:00:00Z""", h -> that(T0).bind(h).isAfterOrEqualTo(T1));
        assertFails("""
                expected to be between: 2024-01-01T00:00:10Z and 2024-01-01T00:00:20Z (inclusive)
                but was               : 2024-01-01T00:00:00Z""", h -> that(T0).bind(h).isBetween(T1, T1.plusSeconds(10)));
        assertFails("""
                expected to be strictly between: 2024-01-01T00:00:00Z and 2024-01-01T00:00:10Z (exclusive)
                but was                        : 2024-01-01T00:00:00Z""", h -> that(T0).bind(h).isStrictlyBetween(T0, T1));
        assertFails("""
                expected to be before: 2024-01-01T00:00:00Z
                but was              : null""", h -> that((Instant) null).bind(h).isBefore(T0));
        assertUsageError("start must not be after end", () -> that((Instant) null).isBetween(T1, T0));
        assertUsageError("start must be before end", () -> that(T0).isStrictlyBetween(T0, T0));
        assertUsageError("other must not be null", () -> that(T0).isBefore(null));
        assertUsageError("other must not be null", () -> that(T0).isBeforeOrEqualTo(null));
        assertUsageError("other must not be null", () -> that(T0).isAfter(null));
        assertUsageError("other must not be null", () -> that(T0).isAfterOrEqualTo(null));
        assertUsageError("start must not be null", () -> that(T0).isBetween(null, T1));
        assertUsageError("end must not be null", () -> that(T0).isStrictlyBetween(T0, null));
    }

    @Test
    void sameInstantInDifferentZones() {
        ZonedDateTime utc = ZonedDateTime.of(2024, 1, 1, 9, 0, 0, 0, ZoneOffset.UTC);
        ZonedDateTime seoul = utc.withZoneSameInstant(ZoneId.of("Asia/Seoul"));
        that(utc).isBeforeOrEqualTo(seoul).isAfterOrEqualTo(seoul).isCloseTo(seoul, Duration.ZERO);
        assertFails("""
                expected to be before: 2024-01-01T18:00+09:00[Asia/Seoul]
                but was              : 2024-01-01T09:00Z""", h -> that(utc).bind(h).isBefore(seoul));
        assertFails("""
                expected: 2024-01-01T18:00+09:00[Asia/Seoul]
                but was : 2024-01-01T09:00Z""", h -> that(utc).bind(h).isEqualTo(seoul));
        OffsetDateTime offsetUtc = utc.toOffsetDateTime();
        OffsetDateTime offsetSeoul = seoul.toOffsetDateTime();
        that(offsetUtc).isBeforeOrEqualTo(offsetSeoul).isAfterOrEqualTo(offsetSeoul);
        assertFails("""
                expected to be before: 2024-01-01T18:00+09:00
                but was              : 2024-01-01T09:00Z""", h -> that(offsetUtc).bind(h).isBefore(offsetSeoul));
        assertFails("""
                expected: 2024-01-01T18:00+09:00
                but was : 2024-01-01T09:00Z""", h -> that(offsetUtc).bind(h).isEqualTo(offsetSeoul));
    }

    @Test
    void closeness() {
        that(T0).isCloseTo(T1, Duration.ofSeconds(10)).isNotCloseTo(T1, Duration.ofSeconds(9));
        that(LocalDateTime.of(2024, 1, 1, 0, 0)).isCloseTo(LocalDateTime.of(2024, 1, 1, 0, 1), Duration.ofMinutes(1));
        that(LocalTime.NOON).isCloseTo(LocalTime.of(11, 59), Duration.ofMinutes(1));
        assertFails("""
                expected to be close to: 2024-01-01T00:00:10Z
                tolerance              : PT9S
                difference             : PT10S
                but was                : 2024-01-01T00:00:00Z""", h -> that(T0).bind(h).isCloseTo(T1, Duration.ofSeconds(9)));
        assertFails("""
                expected not to be close to: 2024-01-01T00:00:10Z
                tolerance                  : PT10S
                difference                 : PT10S
                but was                    : 2024-01-01T00:00:00Z""", h -> that(T0).bind(h).isNotCloseTo(T1, Duration.ofSeconds(10)));
        assertFails("""
                expected to be close to: 2024-01-01T00:00:10Z
                tolerance              : PT9S
                but was                : null""", h -> that((Instant) null).bind(h).isCloseTo(T1, Duration.ofSeconds(9)));
        assertUsageError("tolerance must not be negative", () -> that((Instant) null).isCloseTo(T1, Duration.ofSeconds(-1)));
        assertUsageError("tolerance must not be null", () -> that(T0).isCloseTo(T1, null));
        assertUsageError("tolerance must not be null", () -> that(T0).isNotCloseTo(T1, null));
        assertUsageError("tolerance must not be negative", () -> that(T0).isNotCloseTo(T1, Duration.ofSeconds(-1)));
        assertUsageError("expected must not be null", () -> that(T0).isCloseTo(null, Duration.ZERO));
        assertUsageError("expected must not be null", () -> that(T0).isNotCloseTo(null, Duration.ZERO));
    }

    @Test
    void leapYears() {
        that(LocalDate.of(2024, 2, 29)).isLeapYear();
        that(LocalDate.of(1900, 1, 1)).isNotLeapYear();
        that(LocalDateTime.of(2000, 1, 1, 0, 0)).isLeapYear();
        that(LocalDateTime.of(2023, 1, 1, 0, 0)).isNotLeapYear();
        that(Year.of(2400)).isLeapYear();
        that(Year.of(2100)).isNotLeapYear();
        assertFails("""
                expected to be in a leap year
                but was: 2023-01-01""", h -> that(LocalDate.of(2023, 1, 1)).bind(h).isLeapYear());
        assertFails("""
                expected not to be in a leap year
                but was: 2024-01-01""", h -> that(LocalDate.of(2024, 1, 1)).bind(h).isNotLeapYear());
        assertFails("""
                expected to be in a leap year
                but was: 2023-01-01T00:00""", h -> that(LocalDateTime.of(2023, 1, 1, 0, 0)).bind(h).isLeapYear());
        assertFails("""
                expected not to be in a leap year
                but was: 2024-01-01T00:00""", h -> that(LocalDateTime.of(2024, 1, 1, 0, 0)).bind(h).isNotLeapYear());
        assertFails("""
                expected to be in a leap year
                but was: 1900""", h -> that(Year.of(1900)).bind(h).isLeapYear());
        assertFails("""
                expected not to be in a leap year
                but was: 2000""", h -> that(Year.of(2000)).bind(h).isNotLeapYear());
        assertFails("""
                expected to be in a leap year
                but was: null""", h -> that((Year) null).bind(h).isLeapYear());
    }

    @Test
    void localTime() {
        that(LocalTime.MIDNIGHT).isMidnight().isBeforeNoon();
        that(LocalTime.NOON).isNoon();
        that(LocalTime.of(11, 59, 59, 999_999_999)).isBeforeNoon();
        that(LocalTime.of(12, 0, 0, 1)).isAfterNoon();
        assertFails("""
                expected to be midnight
                but was: 00:00:00.000000001""", h -> that(LocalTime.of(0, 0, 0, 1)).bind(h).isMidnight());
        assertFails("""
                expected to be noon
                but was: 12:00:01""", h -> that(LocalTime.of(12, 0, 1)).bind(h).isNoon());
        assertFails("""
                expected to be before noon
                but was: 12:00""", h -> that(LocalTime.NOON).bind(h).isBeforeNoon());
        assertFails("""
                expected to be after noon
                but was: 12:00""", h -> that(LocalTime.NOON).bind(h).isAfterNoon());
    }

    @Test
    void otherTypes() {
        that(LocalDate.of(2024, 1, 1)).isBefore(LocalDate.of(2024, 1, 2)).isBetween(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 1));
        that(Month.MARCH).isAfter(Month.FEBRUARY).isStrictlyBetween(Month.JANUARY, Month.APRIL);
        that(MonthDay.of(2, 29)).isAfter(MonthDay.of(2, 28)).isBeforeOrEqualTo(MonthDay.of(3, 1));
        that(OffsetDateTime.of(2024, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC)).isCloseTo(OffsetDateTime.of(2024, 1, 1, 1, 0, 0, 0,
                ZoneOffset.ofHours(1)), Duration.ZERO);
        assertFails("""
                expected to be after: APRIL
                but was             : MARCH""", h -> that(Month.MARCH).bind(h).isAfter(Month.APRIL));
        assertFails("""
                expected to be before: --02-28
                but was              : --02-29""", h -> that(MonthDay.of(2, 29)).bind(h).isBefore(MonthDay.of(2, 28)));
        assertFails("""
                expected to be after: 2024-01-02
                but was             : 2024-01-01""", h -> that(LocalDate.of(2024, 1, 1)).bind(h).isAfter(LocalDate.of(2024, 1, 2)));
        assertFails("""
                expected to be close to: 2024-01-01T00:00:10
                tolerance              : PT1S
                difference             : PT10S
                but was                : 2024-01-01T00:00""", h -> that(LocalDateTime.of(2024, 1, 1, 0, 0)).bind(h).isCloseTo(LocalDateTime.of(2024, 1, 1, 0, 0, 10), Duration.ofSeconds(1)));
    }
}
