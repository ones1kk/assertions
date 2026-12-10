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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The only test that constructs assert objects directly: it checks the contract with a collecting failure handler. */
class SeamContractTest {

    private final List<AssertionError> collected = new ArrayList<>();

    private final FailureHandler collector = collected::add;

    @BeforeEach
    void clear() {
        collected.clear();
    }

    @Test
    void chainKeepsRunningAfterCollectedFailures() {
        new StringAssert(null).bind(collector).isNotNull().matches(s -> s.isEmpty()).isEqualTo("a").isNull();
        assertEquals(3, collected.size());
    }

    @Test
    void navigationAfterFailureIsSkipped() {
        Object notAString = 42;
        new ObjectAssert<>(notAString).bind(collector).asInstanceOf(String.class, Asserts::that).startsWith("x").hasLength(3);
        assertEquals(1, collected.size());
        assertTrue(collected.get(0).getMessage().startsWith("expected to be an instance of"));
    }

    @Test
    void derivedAssertsInheritHandlerAndDescription() {
        new ObjectAssert<>("abc").bind(collector).as("ctx").asInstanceOf(String.class, Asserts::that).isEqualTo("x");
        assertEquals(1, collected.size());
        assertTrue(collected.get(0).getMessage().startsWith("[ctx]"));
    }

    @Test
    void requireThrownSkipsTheRest() {
        new ThrowableAssert<>(null).bind(collector).requireThrown().hasMessage("x").cause().hasMessage("y");
        assertEquals(1, collected.size());
        assertTrue(collected.get(0).getMessage().endsWith("but nothing was thrown"));
    }

    @Test
    void failedNavigationIsOneFailure() {
        new ListAssert<String>(List.of()).bind(collector).first().isEqualTo("a");
        new MapAssert<String, Integer>(Map.of()).bind(collector).extractingByKey("k").isEqualTo(1);
        new OptionalAssert<String>(Optional.empty()).bind(collector).value().isEqualTo("a");
        assertEquals(3, collected.size());
    }

    @Test
    void skippedChainStillValidatesArguments() {
        Object notAString = 42;
        StringAssert skipped = new ObjectAssert<>(notAString).bind(collector).asInstanceOf(String.class, Asserts::that);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> skipped.startsWith(null));
        assertEquals("prefix must not be null", e.getMessage());
    }

    @Test
    void nestedThatThrowsAndOuterChainCollects() {
        new ListAssert<>(List.of("", "b")).bind(collector).allSatisfy(e -> that(e).isBlank());
        assertEquals(1, collected.size());
        assertEquals("""
                expected all elements to satisfy the given requirements
                element [1]: "b"
                  expected to be blank
                  but was: "b"
                but was    : ["", "b"]""", collected.get(0).getMessage());
    }
}
