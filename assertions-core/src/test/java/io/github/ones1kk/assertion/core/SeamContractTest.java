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

import static io.github.ones1kk.assertion.Asserts.that;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.collection.ListAssert;
import io.github.ones1kk.assertion.collection.MapAssert;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.internal.Throwables;
import io.github.ones1kk.assertion.object.ObjectAssert;
import io.github.ones1kk.assertion.optional.OptionalAssert;
import io.github.ones1kk.assertion.testing.Seam;
import io.github.ones1kk.assertion.text.StringAssert;
import io.github.ones1kk.assertion.throwable.ThrowableAssert;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The only test that constructs assert objects directly: it checks the contract with a collecting failure handler. */
class SeamContractTest {

    private final List<Failure> collected = new ArrayList<>();

    private final Seam collector = Seam.of((failure, cause, factory) -> collected.add(failure));

    @BeforeEach
    void clear() {
        collected.clear();
    }

    @Test
    void chainKeepsRunningAfterCollectedFailures() {
        collector.on(new StringAssert(null)).isNotNull().matches(s -> s.isEmpty()).isEqualTo("a").isNull();
        assertEquals(3, collected.size());
    }

    @Test
    void navigationAfterFailureIsSkipped() {
        Object notAString = 42;
        collector.on(new ObjectAssert<>(notAString)).asInstanceOf(String.class, Asserts::that).startsWith("x").hasLength(3);
        assertEquals(1, collected.size());
        assertTrue(collected.get(0).message().startsWith("expected to be an instance of"));
    }

    @Test
    void derivedAssertsInheritHandlerAndDescription() {
        collector.on(new ObjectAssert<>("abc")).as("ctx").asInstanceOf(String.class, Asserts::that).isEqualTo("x");
        assertEquals(1, collected.size());
        assertTrue(collected.get(0).message().startsWith("[ctx]"));
    }

    @Test
    void requireThrownSkipsTheRest() {
        ThrowableAssert<Throwable> a = collector.on(new ThrowableAssert<>(null));
        Throwables.requireThrown(a, null);
        a.hasMessage("x").cause().hasMessage("y");
        assertEquals(1, collected.size());
        assertTrue(collected.get(0).message().endsWith("but nothing was thrown"));
    }

    @Test
    void failedNavigationIsOneFailure() {
        collector.on(new ListAssert<String>(List.of())).first().isEqualTo("a");
        collector.on(new MapAssert<String, Integer>(Map.of())).extractingByKey("k").isEqualTo(1);
        collector.on(new OptionalAssert<String>(Optional.empty())).value().isEqualTo("a");
        assertEquals(3, collected.size());
    }

    @Test
    void skippedChainStillValidatesArguments() {
        Object notAString = 42;
        StringAssert skipped = collector.on(new ObjectAssert<>(notAString)).asInstanceOf(String.class, Asserts::that);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> skipped.startsWith(null));
        assertEquals("prefix must not be null", e.getMessage());
    }

    @Test
    void nestedThatThrowsAndOuterChainCollects() {
        collector.on(new ListAssert<>(List.of("", "b"))).allSatisfy(e -> that(e).isBlank());
        assertEquals(1, collected.size());
        assertEquals("""
                expected all elements to satisfy the given requirements
                element [1]: "b"
                  expected to be blank
                  but was: "b"
                but was    : ["", "b"]""", collected.get(0).message());
    }
}
