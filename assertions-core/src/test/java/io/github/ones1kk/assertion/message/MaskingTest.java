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
package io.github.ones1kk.assertion.message;

import static io.github.ones1kk.assertion.Asserts.that;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.collection.Tuple;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class MaskingTest {

    record CardNumber(String digits) {
    }

    record OrderId(String value) {
        @Override
        public String toString() {
            return value;
        }
    }

    private static final String SECRET = "4111-1111-1111-1111";

    @AfterEach
    void reset() {
        Asserts.resetDefaults();
    }

    @Test
    void maskedPrintsTheTypeOfEveryValue() {
        Representation masked = Representation.masked();
        assertEquals("null", masked.toStringOf(null));
        assertEquals("<String>", masked.toStringOf(SECRET));
        assertEquals("<Integer>", masked.toStringOf(5));
        assertEquals("<CardNumber>", masked.toStringOf(new CardNumber(SECRET)));
        assertEquals("<ArrayList>", masked.toStringOf(new ArrayList<>(List.of(SECRET))));
        Object anonymous = new Object() { };
        assertEquals("<" + anonymous.getClass().getName() + ">", masked.toStringOf(anonymous));
    }

    @Test
    void maskedMasksATupleAsAWhole() {
        // Tuple.toString() renders with the standard representation, so a masked chain must not call it
        assertEquals("<Tuple>", Representation.masked().toStringOf(Tuple.of(SECRET, 1)));
        AssertException e = assertThrows(AssertException.class, () -> that(List.of(new CardNumber(SECRET)))
                .withRepresentation(Representation.masked())
                .extracting(CardNumber::digits, c -> 1)
                .containsExactly(Tuple.of("x", 2)));
        assertNoTrace(e);
    }

    @Test
    void maskedOpensTypesWithWithType() {
        Representation r = Representation.masked().withType(OrderId.class, OrderId::toString);
        assertEquals("A-1", r.toStringOf(new OrderId("A-1")));
        assertEquals("<String>", r.toStringOf(SECRET));
        assertEquals("<StandardRepresentation>", Representation.masked().withMaxElements(3).toStringOf(r));
    }

    @Test
    void withMaskedMasksTheGivenTypesOnly() {
        StandardRepresentation r = Representation.standard().withMasked(CardNumber.class);
        assertEquals("<CardNumber>", r.toStringOf(new CardNumber(SECRET)));
        assertEquals("[<CardNumber>, \"open\"]", r.toStringOf(List.of(new CardNumber(SECRET), "open")));
        assertEquals("{\"card\"=<CardNumber>}", r.toStringOf(Map.of("card", new CardNumber(SECRET))));
        assertEquals("\"open\"", r.toStringOf("open"));
        assertEquals("<CardNumber>", r.withType(String.class, s -> "s").toStringOf(new CardNumber(SECRET)));
        assertEquals(r.toStringOf(List.of()), Representation.standard().withMasked().toStringOf(List.of()));
        assertThrows(IllegalArgumentException.class, () -> Representation.standard().withMasked((Class<?>[]) null));
        assertThrows(IllegalArgumentException.class, () -> Representation.standard().withMasked(String.class, null));
    }

    @Test
    void theExceptionHoldsNoMaskedValue() {
        AssertException e = assertThrows(AssertException.class,
                () -> that(SECRET).withRepresentation(Representation.masked()).as("card").startsWith("5500"));
        assertEquals("""
                [card]
                expected to start with: <String>
                but was               : <String>""", e.getMessage());
        assertEquals(List.of(new Failure.Detail("expected to start with", "<String>"), new Failure.Detail("but was", "<String>")),
                e.failure().details());
        assertNoTrace(e);
    }

    @Test
    void theProcessDefaultMasksEveryChain() {
        Asserts.setDefaultRepresentation(Representation.masked());
        AssertException e = assertThrows(AssertException.class, () -> that(new CardNumber(SECRET)).isNull());
        assertEquals("expected: null\nbut was : <CardNumber>", e.getMessage());
        assertNoTrace(e);
        AssertException list = assertThrows(AssertException.class, () -> that(List.of(SECRET)).contains("x"));
        assertNoTrace(list);
    }

    private static void assertNoTrace(Throwable e) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        e.printStackTrace(new PrintStream(out, true, StandardCharsets.UTF_8));
        String all = out.toString(StandardCharsets.UTF_8) + e.toString()
                + (e instanceof AssertException a ? a.failure().toString() : "");
        assertFalse(all.contains("4111"), all);
    }
}
