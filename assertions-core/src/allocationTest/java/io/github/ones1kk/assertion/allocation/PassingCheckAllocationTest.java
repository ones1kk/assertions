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
package io.github.ones1kk.assertion.allocation;

import static io.github.ones1kk.assertion.Asserts.that;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Bytes allocated by passing checks, with escape analysis switched off ({@code -XX:-DoEscapeAnalysis}, set by the
 * build): the cost when the JIT cannot remove the assert object. Each bound is the measured value (the counter
 * reports whole objects, so the values are exact multiples of 8); docs/benchmarks.md lists the measurements.
 */
class PassingCheckAllocationTest {

    private static final int WARMUP = 2_000_000;

    private static final int CALLS = 5_000_000;

    // fields, so that the JIT cannot fold the values
    static Object object = new Object();

    static String text = "hello world";

    static int small = 5;

    static int large = 4242;

    static long longValue = 4242L;

    static List<String> list = new ArrayList<>(List.of("a", "b", "c"));

    static Set<String> set = new TreeSet<>(List.of("a", "b", "c"));

    static Iterable<String> iterable = list::iterator;

    static int sink;

    static Arguments chain(String name, long bound, Runnable check) {
        return Arguments.of(name, bound, check);
    }

    static List<Arguments> chains() {
        return List.of(
                chain("that(object).isNotNull()", 24, () -> that(object).isNotNull()),
                chain("that(text).startsWith(\"hello\").hasLength(11)", 24, () -> that(text).startsWith("hello").hasLength(11)),
                chain("that(text).isNotBlank()", 24, () -> that(text).isNotBlank()),
                chain("that(5).isPositive()", 24, () -> that(small).isPositive()),
                chain("that(4242).isGreaterThan(3)", 40, () -> that(large).isGreaterThan(3)),
                chain("that(4242L).isLessThan(Long.MAX_VALUE)", 48, () -> that(longValue).isLessThan(Long.MAX_VALUE)),
                chain("that(4242).isBetween(1, 10_000)", 56, () -> that(large).isBetween(1, 10_000)),
                chain("that(list).isNotEmpty()", 24, () -> that(list).isNotEmpty()),
                chain("that(list).hasSize(3)", 24, () -> that(list).hasSize(3)),
                chain("that(set).isNotEmpty()", 24, () -> that(set).isNotEmpty()),
                chain("that(text).as(\"name\").isNotBlank()", 80, () -> that(text).as("name").isNotBlank()),
                chain("that(5).as(\"amount\").isPositive()", 80, () -> that(small).as("amount").isPositive()),
                chain("that(text).describedAs(\"name\").isNotBlank()", 80, () -> that(text).describedAs("name").isNotBlank()),
                chain("that(text).withFailMessage(\"bad name\").isNotBlank()", 80,
                        () -> that(text).withFailMessage("bad name").isNotBlank()),
                chain("that(text).as(\"name of {}\", text).isNotBlank()", 104, () -> that(text).as("name of {}", text).isNotBlank()),
                chain("that(name).as(\"name\").isNotNull().isNotBlank().hasLengthBetween(0, 50)", 80,
                        () -> that(text).as("name").isNotNull().isNotBlank().hasLengthBetween(0, 50)),
                chain("that(list).contains(\"a\")", 72, () -> that(list).contains("a")),
                chain("that(iterable).isNotEmpty()", 136, () -> that(iterable).isNotEmpty()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("chains")
    void passingChainAllocatesAtMost(String name, long bound, Runnable check) {
        double perCall = bytesPerCall(check);
        System.out.printf("%-50s %6.1f bytes per call (bound %d)%n", name, perCall, bound);
        assertTrue(perCall <= bound, name + ": " + perCall + " bytes per call, bound " + bound);
    }

    private static double bytesPerCall(Runnable check) {
        com.sun.management.ThreadMXBean threads = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        for (int i = 0; i < WARMUP; i++) {
            check.run();
        }
        long before = threads.getCurrentThreadAllocatedBytes();
        for (int i = 0; i < CALLS; i++) {
            check.run();
        }
        long after = threads.getCurrentThreadAllocatedBytes();
        return (double) (after - before) / CALLS;
    }
}
