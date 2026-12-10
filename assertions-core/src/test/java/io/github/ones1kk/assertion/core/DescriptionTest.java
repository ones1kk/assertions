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
import static io.github.ones1kk.assertion.core.Asserts.thatObject;
import static io.github.ones1kk.assertion.core.TestSupport.assertFails;
import static io.github.ones1kk.assertion.core.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.ones1kk.assertion.core.message.Fact;
import io.github.ones1kk.assertion.core.message.MessageFormatter;
import io.github.ones1kk.assertion.core.message.Representation;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opentest4j.AssertionFailedError;

class DescriptionTest {

    private static final Representation BRACKETS = value -> "<" + value + ">";

    private static final MessageFormatter ONE_LINE = (description, facts, r) -> {
        StringBuilder out = new StringBuilder(description == null ? "" : description + ": ");
        for (Fact fact : facts) {
            out.append(fact.label()).append(fact.hasValue() ? "=" + fact.valueText(r) : "").append("; ");
        }
        return out.toString().trim();
    };

    @Test
    void descriptionPrefixesTheMessage() {
        assertFails("""
                [order total]
                expected to be greater than: 10
                but was                    : 5""", h -> that(5).bind(h).as("order total").isGreaterThan(10));
    }

    @Test
    void descriptionPersistsAndCanBeReplaced() {
        assertFails("""
                [must be positive]
                expected to be greater than: 10
                but was                    : 5""", h -> that(5).bind(h).as("must be positive").isPositive().isGreaterThan(10));
        assertFails("""
                [second]
                expected to be greater than: 10
                but was                    : 5""", h -> that(5).bind(h).as("first").isPositive().as("second").isGreaterThan(10));
    }

    @Test
    void asAndDescribedAsAreTheSame() {
        AssertionFailedError a = assertFails("""
                [x 1]
                expected: 2
                but was : 1""", h -> that(1).bind(h).as("x {}", 1).isEqualTo(2));
        AssertionFailedError b = assertFails("""
                [x 1]
                expected: 2
                but was : 1""", h -> that(1).bind(h).describedAs("x {}", 1).isEqualTo(2));
        assertEquals(a.getMessage(), b.getMessage());
        assertFails("""
                [x]
                expected: 2
                but was : 1""", h -> that(1).bind(h).as("x", (Object[]) null).isEqualTo(2));
    }

    @Test
    void failMessageReplacesFactsAndKeepsDescription() {
        assertFails("""
                [ctx]
                money 5 is wrong""", h -> that(5).bind(h).withFailMessage("money {} is wrong", 5).as("ctx").isZero());
        assertFails("""
                plain""", h -> that(5).bind(h).withFailMessage("plain", (Object[]) null).isZero());
    }

    @Test
    void failMessageKeepsPayload() {
        AssertionFailedError e = assertFails("""
                custom""", h -> thatObject("a").bind(h).withFailMessage("custom").isEqualTo("b"));
        assertEquals("\"b\"", e.getExpected().getStringRepresentation());
        assertEquals("\"a\"", e.getActual().getStringRepresentation());
    }

    @Test
    void derivedAssertsInheritDescriptionRepresentationAndFormatter(@TempDir Path dir) throws Exception {
        record User(String name) {
        }
        assertFails("""
                [u]
                expected: <y>
                but was : <x>""", h -> that(new User("x")).bind(h).as("u").withRepresentation(BRACKETS).extracting(User::name).isEqualTo("y"));
        assertFails("[l]\nexpected: <b>\nbut was : <a>",
                h -> that(List.of("a")).bind(h).as("l").withRepresentation(BRACKETS).first().isEqualTo("b"));
        assertFails("c: expected message=\"y\"; actual message=\"x\"; but was=java.lang.RuntimeException: x;",
                h -> that(new IllegalStateException("w", new RuntimeException("x"))).bind(h).as("c")
                        .withMessageFormatter(ONE_LINE).cause().hasMessage("y").isNull());
        assertFails("[o]\nexpected: \"b\"\nbut was : \"a\"", h -> that(Optional.of("a")).bind(h).as("o").value().isEqualTo("b"));
        assertFails("[m]\nexpected: 2\nbut was : 1", h -> that(Map.of("k", 1)).bind(h).as("m").extractingByKey("k").isEqualTo(2));
        Path file = Files.writeString(dir.resolve("a.txt"), "abc", StandardCharsets.UTF_8);
        assertFails("[f]\nexpected: \"x\"\nbut was : \"abc\"", h -> that(file).bind(h).as("f").content().isEqualTo("x"));
    }

    @Test
    void usageErrorsAreNotPrefixed() {
        assertUsageError("other must not be null", () -> that(5).as("x").isLessThan((Integer) null));
        assertUsageError("description must not be null", () -> that(5).as(null));
        assertUsageError("description must not be null", () -> that(5).describedAs(null));
        assertUsageError("message must not be null", () -> that(5).withFailMessage(null));
        assertUsageError("representation must not be null", () -> that(5).withRepresentation(null));
        assertUsageError("formatter must not be null", () -> that(5).withMessageFormatter(null));
    }

    @Test
    void placeholders() {
        assertFails("[coverage 100% for svc]\nexpected: 2\nbut was : 1", h -> that(1).bind(h).as("coverage 100% for {}", "svc").isEqualTo(2));
        assertFails("[one and {}]\nexpected: 2\nbut was : 1", h -> that(1).bind(h).as("{} and {}", "one").isEqualTo(2));
        assertFails("[plain]\nexpected: 2\nbut was : 1", h -> that(1).bind(h).as("plain", "extra").isEqualTo(2));
        assertFails("[user null]\nexpected: 2\nbut was : 1", h -> that(1).bind(h).as("user {}", (Object) null).isEqualTo(2));
    }

    @Test
    void customFormatterAndRepresentation() {
        assertFails("expected=<b>; but was=<a>;",
                h -> thatObject("a").bind(h).withMessageFormatter(ONE_LINE).withRepresentation(BRACKETS).isEqualTo("b"));
    }
}
