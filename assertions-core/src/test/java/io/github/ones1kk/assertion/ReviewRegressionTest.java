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
package io.github.ones1kk.assertion;

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.Asserts.thatObject;
import static io.github.ones1kk.assertion.Asserts.within;
import static io.github.ones1kk.assertion.Asserts.withinPercentage;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFailsMatching;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.io.FileAssert;
import io.github.ones1kk.assertion.testing.Seam;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;

/**
 * One method per finding of the code review of 1.0.0. The method name starts with the finding id. Findings e, M12 and
 * M13 concern the build and the published POM; the build itself (JDK 17/21 matrix, coverage gate, POM check) covers
 * them.
 */
class ReviewRegressionTest {

    private static final long TWO_53 = 1L << 53;

    @Test
    void a_m8_parityAbove2Pow53() {
        that(9007199254740993L).isOdd();
        that(Long.MAX_VALUE).isOdd();
        assertFails("""
                expected to be even
                but was: 9007199254740993L""", h -> h.on(that(9007199254740993L)).isEven());
    }

    @Test
    void b_h3_longClosenessIsExact() {
        long ts = 1_700_000_000_000_000_000L;
        assertFails("""
                expected to be close to: 1700000000000000100L
                tolerance              : 10
                difference             : 100
                but was                : 1700000000000000000L""", h -> h.on(that(ts)).isCloseTo(ts + 100, within(10)));
        that(ts).isNotCloseTo(ts + 100, within(10));
        assertFails("""
                expected to be close to: 9007199254740993L
                tolerance              : 0
                difference             : 1
                but was                : 9007199254740992L""", h -> h.on(that(TWO_53)).isCloseTo(TWO_53 + 1, within(0)));
    }

    @Test
    void c_h2_closenessWithNegativesAndZero() {
        that(-5L).isCloseTo(-5L, within(1));
        that(0L).isCloseTo(0L, within(1));
        that(0.0).isCloseTo(0.0, within(0.1));
        that(-1L).isCloseTo(1L, within(5));
        that(-10.0).isNotCloseTo(100.0, within(1.0));
        that(0).isCloseTo(0, withinPercentage(5));
    }

    @Test
    void d_h1_nullInEquality() {
        that((Object) null).isEqualTo(null);
        assertFails("""
                expected: "a"
                but was : null""", h -> h.on(that((String) null)).isEqualTo("a"));
        that((Integer) null).isNotEqualTo(1);
    }

    @Test
    void c1_elementTypedEntryPoints() {
        List<String> list = List.of("a");
        that(List.of("a")).contains("a");
        that(new String[] {"a"}).contains("a");
        that(Map.of("k", 1)).containsKey("k");
        that(list).isEqualTo(new ArrayList<>(list));
    }

    @Test
    void chain_charSequenceMethodsKeepType() {
        that("abc").isNotEmpty().hasLength(3);
        that((CharSequence) "abc").isNotEmpty().hasLength(3);
    }

    @Test
    void h4_fileSizeIsSizeNotPath(@TempDir Path dir) throws IOException {
        Path big = Files.write(dir.resolve("a_big.bin"), new byte[100_000]);
        that(big).hasSize(100_000);
        that(big.toFile()).hasSize(100_000);
        assertFails("expected size in bytes: 1L\nactual size in bytes  : 100000L\nbut was               : " + big,
                h -> h.on(that(big)).hasSize(1));
    }

    @Test
    void h5_nanIsNotOrdered() {
        assertFails("""
                expected to be positive
                but was: NaN""", h -> h.on(that(Double.NaN)).isPositive());
        assertFails("""
                expected to be greater than: 1.7976931348623157E308
                but was                    : NaN""", h -> h.on(that(Double.NaN)).isGreaterThan(Double.MAX_VALUE));
        assertUsageError("tolerance must be a finite number >= 0 but was: NaN", () -> within(Double.NaN));
    }

    @Test
    void h6_descriptionPrefixesAndPersists() {
        assertFails("""
                [must be positive]
                expected to be greater than: 10
                but was                    : 5""", h -> h.on(that(5)).as("must be positive").isPositive().isGreaterThan(10));
        assertUsageError("other must not be null", () -> that(5).as("x").isLessThan((Integer) null));
    }

    @Test
    void h7_nullChecksOnImmutableCollections() {
        List<Collection<String>> groups = List.of(List.of("a"), Set.of("a"), new TreeSet<>(List.of("a")));
        for (Collection<String> group : groups) {
            that(group).doesNotContainNull();
            assertFails("expected to contain null\nbut was: [\"a\"]", h -> h.on(that(group)).containsNull());
            assertFails("expected to contain: [null]\nmissing            : [null]\nbut was            : [\"a\"]",
                    h -> h.on(that(group)).contains((String) null));
        }
        assertFails("expected to contain key: null\nbut was                : {\"k\"=1}", h -> h.on(that(Map.of("k", 1))).containsKey(null));
    }

    @Test
    void h8_failureIsNotAnException() {
        AssertionError error = assertThrows(AssertionError.class, () -> {
            try {
                that(false).isTrue();
            } catch (Exception swallowed) {
                // a failure must not be caught here
            }
        });
        assertSame(AssertionFailedError.class, error.getClass());
    }

    @Test
    void m1_m2_messagesStateTheRightThing() {
        assertFails("""
                expected to be null or empty
                but was: [1]""", h -> h.on(that(List.of(1))).isNullOrEmpty());
        assertFails("""
                expected not to be close to: 6
                tolerance                  : 1
                difference                 : 1
                but was                    : 5""", h -> h.on(that(5)).isNotCloseTo(6, within(1)));
        assertFails("""
                expected length: 5
                actual length  : 3
                but was        : "abc\"""", h -> h.on(that("abc")).hasLength(5));
        assertFails("""
                expected size: 2
                actual size  : 1
                but was      : [1]""", h -> h.on(that(List.of(1))).hasSize(2));
        assertFails("""
                expected port: 8080
                actual port  : -1
                but was      : http://a""", h -> h.on(that(URI.create("http://a"))).hasPort(8080));
        record User(String name) {
        }
        assertFails("""
                expected extracted value: "x"
                actual extracted value  : "k"
                but was                 : User[name=k]""", h -> h.on(that(new User("k"))).returns("x", User::name));
    }

    @Test
    void m3_arraysByContent() {
        that(new Integer[] {1}).isEqualTo(new Integer[] {1});
        assertFails("""
                expected: [2]
                but was : [1]""", h -> h.on(that(new Integer[] {1})).isEqualTo(new Integer[] {2}));
    }

    @Test
    void m4_descriptionNeverThrows() {
        assertFails("[coverage 100% for svc]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).as("coverage 100% for {}", "svc").isEqualTo(2));
        assertFails("[one and {}]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).as("{} and {}", "one").isEqualTo(2));
        assertFails("[plain]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).as("plain", "extra").isEqualTo(2));
        assertFails("[user null]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).as("user {}", (Object) null).isEqualTo(2));
    }

    @Test
    void m5_formatterSeesFactsWithoutDescriptionAndNoAnsi() {
        assertFails("expected to be greater than=10|but was=5|", h -> h.on(that(5)).withMessageFormatter((d, facts, r) -> {
            StringBuilder out = new StringBuilder();
            facts.forEach(f -> out.append(f.label()).append('=').append(f.valueText(r)).append('|'));
            return out.toString();
        }).isGreaterThan(10));
        AssertionFailedError e = assertFails("[x]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).as("x").isEqualTo(2));
        assertFalse(e.getMessage().contains("\u001b"));
    }

    @Test
    void m6_nullActualFailsInEveryFamily() {
        List<Consumer<Seam>> chains = List.of(
                h -> h.on(that((List<String>) null)).isEmpty(),
                h -> h.on(that((Map<String, String>) null)).hasSize(0),
                h -> h.on(that((String) null)).isEmpty(),
                h -> h.on(that((String) null)).isBlank(),
                h -> h.on(that((Boolean) null)).isTrue(),
                h -> h.on(that((Class<?>) null)).isInterface(),
                h -> h.on(that((java.time.Instant) null)).isBefore(java.time.Instant.EPOCH),
                h -> h.on(that((URI) null)).hasNoPath());
        for (Consumer<Seam> chain : chains) {
            AssertionFailedError e = assertFailsMatching("expected.*\nbut was *: null", chain::accept);
            assertSame(AssertionFailedError.class, e.getClass());
        }
    }

    @Test
    void m7_emptyPrimitiveArraysDoNotCrash() {
        that(new int[0]).isEmpty().isSorted().doesNotContain(1).containsExactly().doesNotHaveDuplicates();
        that(new double[0]).isEmpty().hasSize(0);
        assertFails("expected not to be empty\nbut was: []", h -> h.on(that(new long[0])).first().isEqualTo(1L));
    }

    @Test
    void m9_assignabilityIsTransitive() {
        that(ArrayList.class).isAssignableTo(Iterable.class).isAssignableTo(Object.class);
        that(Iterable.class).isAssignableFrom(ArrayList.class);
    }

    @Test
    void m10_httpUrlWithoutPortHasNoPort() throws Exception {
        that(URI.create("http://example.com/a")).hasNoPort();
        that(URI.create("https://example.com/a").toURL()).hasNoPort();
    }

    @Test
    void m11_literalsWiden() {
        that(5L).isGreaterThan(3);
        that((short) 5).isLessThan(10);
        that(1.5).isCloseTo(1, within(1));
    }

    @Test
    void l1_negativeZero() {
        that(-0.0).isZero().isNotNegative();
        assertFails("expected to be negative\nbut was: -0.0", h -> h.on(that(-0.0)).isNegative());
    }

    @Test
    void l3_reversedBetween() {
        assertUsageError("start must not be greater than end", () -> that(5).isBetween(10, 1));
    }

    @Test
    void l4_bigDecimalScale() {
        assertFails("expected: 1.00\nbut was : 1.0", h -> h.on(that(new BigDecimal("1.0"))).isEqualTo(new BigDecimal("1.00")));
        that(new BigDecimal("1.0")).isEqualByComparingTo("1.00").isEqualByComparingTo(new BigDecimal("1.00"));
    }

    @Test
    void v1_fileKeepsItsType() {
        that(new File("a")).isEqualTo(new File("a"));
        assertFailsMatching("expected: a \\(.*@[0-9a-f]+\\)\nbut was : a \\(java.io.File@[0-9a-f]+\\)",
                h -> h.on(that(new File("a"))).isEqualTo(Path.of("a")));
        assertEquals(FileAssert.class, that(new File("a")).getClass());
    }
}
