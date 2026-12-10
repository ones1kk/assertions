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
import static io.github.ones1kk.assertion.Asserts.thatObject;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
                but was                    : 5""", h -> h.on(that(5)).as("order total").isGreaterThan(10));
    }

    @Test
    void descriptionPersistsAndCanBeReplaced() {
        assertFails("""
                [must be positive]
                expected to be greater than: 10
                but was                    : 5""", h -> h.on(that(5)).as("must be positive").isPositive().isGreaterThan(10));
        assertFails("""
                [second]
                expected to be greater than: 10
                but was                    : 5""", h -> h.on(that(5)).as("first").isPositive().as("second").isGreaterThan(10));
    }

    @Test
    void asAndDescribedAsAreTheSame() {
        AssertException a = assertFails("""
                [x 1]
                expected: 2
                but was : 1""", h -> h.on(that(1)).as("x {}", 1).isEqualTo(2));
        AssertException b = assertFails("""
                [x 1]
                expected: 2
                but was : 1""", h -> h.on(that(1)).describedAs("x {}", 1).isEqualTo(2));
        assertEquals(a.getMessage(), b.getMessage());
        assertFails("""
                [x]
                expected: 2
                but was : 1""", h -> h.on(that(1)).as("x", (Object[]) null).isEqualTo(2));
    }

    @Test
    void textWithoutArgumentsIsPrintedAsItIs() {
        assertFails("[x {}]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).as("x {}").isEqualTo(2));
        assertFails("[x {}]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).describedAs("x {}").isEqualTo(2));
        assertFails("plain {}", h -> h.on(that(5)).withFailMessage("plain {}").isZero());
    }

    @Test
    void callsWithoutArgumentsChooseTheOverloadWithoutAnArray() {
        Recording r = new Recording();
        r.as("x");
        assertEquals("describedAs(String)", r.called);
        r.describedAs("x");
        assertEquals("describedAs(String)", r.called);
        r.withFailMessage("x");
        assertEquals("withFailMessage(String)", r.called);
        r.as("x {}", 1);
        assertEquals("describedAs(String, Object...)", r.called);
        r.as("x", (Object[]) null);
        assertEquals("describedAs(String, Object...)", r.called);
        r.describedAs("x {}", 1);
        assertEquals("describedAs(String, Object...)", r.called);
        r.withFailMessage("x {}", 1);
        assertEquals("withFailMessage(String, Object...)", r.called);
        r.withFailMessage("x", (Object[]) null);
        assertEquals("withFailMessage(String, Object...)", r.called);
    }

    @Test
    void failMessageReplacesFactsAndKeepsDescription() {
        assertFails("""
                [ctx]
                money 5 is wrong""", h -> h.on(that(5)).withFailMessage("money {} is wrong", 5).as("ctx").isZero());
        assertFails("""
                plain""", h -> h.on(that(5)).withFailMessage("plain", (Object[]) null).isZero());
    }

    @Test
    void failMessageReplacesTheDetails() {
        AssertException e = assertFails("""
                custom""", h -> h.on(thatObject("a")).withFailMessage("custom").isEqualTo("b"));
        assertEquals(List.of(new Failure.Detail("custom", null)), e.failure().details());
    }

    @Test
    void derivedAssertsInheritDescriptionRepresentationAndFormatter(@TempDir Path dir) throws Exception {
        record User(String name) {
        }
        assertFails("""
                [u]
                expected: <y>
                but was : <x>""", h -> h.on(that(new User("x"))).as("u").withRepresentation(BRACKETS).extracting(User::name).isEqualTo("y"));
        assertFails("[l]\nexpected: <b>\nbut was : <a>",
                h -> h.on(that(List.of("a"))).as("l").withRepresentation(BRACKETS).first().isEqualTo("b"));
        assertFails("c: expected message=\"y\"; actual message=\"x\"; but was=java.lang.RuntimeException: x;",
                h -> h.on(that(new IllegalStateException("w", new RuntimeException("x")))).as("c")
                        .withMessageFormatter(ONE_LINE).cause().hasMessage("y").isNull());
        assertFails("[o]\nexpected: \"b\"\nbut was : \"a\"", h -> h.on(that(Optional.of("a"))).as("o").value().isEqualTo("b"));
        assertFails("[m]\nexpected: 2\nbut was : 1", h -> h.on(that(Map.of("k", 1))).as("m").extractingByKey("k").isEqualTo(2));
        Path file = Files.writeString(dir.resolve("a.txt"), "abc", StandardCharsets.UTF_8);
        assertFails("[f]\nexpected: \"x\"\nbut was : \"abc\"", h -> h.on(that(file)).as("f").content().isEqualTo("x"));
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
        assertFails("[coverage 100% for svc]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).as("coverage 100% for {}", "svc").isEqualTo(2));
        assertFails("[one and {}]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).as("{} and {}", "one").isEqualTo(2));
        assertFails("[plain]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).as("plain", "extra").isEqualTo(2));
        assertFails("[user null]\nexpected: 2\nbut was : 1", h -> h.on(that(1)).as("user {}", (Object) null).isEqualTo(2));
    }

    @Test
    void customFormatterAndRepresentation() {
        assertFails("expected=<b>; but was=<a>;",
                h -> h.on(thatObject("a")).withMessageFormatter(ONE_LINE).withRepresentation(BRACKETS).isEqualTo("b"));
    }

    // records which overload a call binds to
    private static final class Recording extends AbstractAssert<Recording, Object> {

        String called = "";

        Recording() {
            super(1);
        }

        @Override
        public Recording describedAs(String description) {
            called = "describedAs(String)";
            return super.describedAs(description);
        }

        @Override
        public Recording describedAs(String description, Object... args) {
            called = "describedAs(String, Object...)";
            return super.describedAs(description, args);
        }

        @Override
        public Recording withFailMessage(String message) {
            called = "withFailMessage(String)";
            return super.withFailMessage(message);
        }

        @Override
        public Recording withFailMessage(String message, Object... args) {
            called = "withFailMessage(String, Object...)";
            return super.withFailMessage(message, args);
        }
    }
}
