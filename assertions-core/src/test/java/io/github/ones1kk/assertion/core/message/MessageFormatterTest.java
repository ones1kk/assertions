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
package io.github.ones1kk.assertion.core.message;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class MessageFormatterTest {

    private final MessageFormatter formatter = MessageFormatter.standard();

    private final Representation r = Representation.standard();

    @Test
    void padsValuedFactsAndLeavesStatements() {
        assertEquals("""
                expected not to be null
                but was: null""", formatter.format(null,
                List.of(Fact.statement("expected not to be null"), Fact.of("but was", null)), r));
        assertEquals("""
                expected: "abc"
                but was : "abd\"""", formatter.format(null, List.of(Fact.of("expected", "abc"), Fact.of("but was", "abd")), r));
    }

    @Test
    void descriptionLine() {
        assertEquals("""
                [order total]
                expected to be greater than: 10
                but was                    : 5""", formatter.format("order total",
                List.of(Fact.of("expected to be greater than", 10), Fact.of("but was", 5)), r));
    }

    @Test
    void noValuedFacts() {
        assertEquals("""
                expected code to throw an exception
                but nothing was thrown""", formatter.format(null,
                List.of(Fact.statement("expected code to throw an exception"), Fact.statement("but nothing was thrown")), r));
        assertEquals("""
                [ctx]
                money 5 is wrong""", formatter.format("ctx", List.of(Fact.statement("money 5 is wrong")), r));
        assertEquals("", formatter.format(null, List.of(), r));
    }

    @Test
    void mixedFacts() {
        assertEquals("""
                expected to contain: ["a", "x"]
                missing            : ["x"]
                but was            : ["a", "b"]""", formatter.format(null, List.of(Fact.of("expected to contain", List.of("a", "x")),
                Fact.of("missing", List.of("x")), Fact.of("but was", List.of("a", "b"))), r));
        assertEquals("""
                expected to be close to: 1700000000000000100L
                tolerance              : 10
                difference             : 100
                but was                : 1700000000000000000L""", formatter.format(null, List.of(
                Fact.of("expected to be close to", 1_700_000_000_000_000_100L), Fact.text("tolerance", "10"),
                Fact.text("difference", "100"), Fact.of("but was", 1_700_000_000_000_000_000L)), r));
    }

    @Test
    void factAccessors() {
        Fact statement = Fact.statement("s");
        assertEquals("s", statement.label());
        assertEquals(false, statement.hasValue());
        assertEquals("", statement.valueText(r));
        assertEquals("<x>", Fact.rendered("l", rep -> "<x>").valueText(r));
        assertEquals("t", Fact.text("l", "t").valueText(r));
    }

    @Test
    void factArgumentsAreValidated() {
        assertIae("label must not be null", () -> Fact.of(null, 1));
        assertIae("label must not be null", () -> Fact.text(null, "t"));
        assertIae("text must not be null", () -> Fact.text("l", null));
        assertIae("label must not be null", () -> Fact.rendered(null, x -> ""));
        assertIae("text must not be null", () -> Fact.rendered("l", null));
        assertIae("statement must not be null", () -> Fact.statement(null));
    }

    static void assertIae(String message, Runnable code) {
        IllegalArgumentException e = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, code::run);
        assertEquals(message, e.getMessage());
    }
}
