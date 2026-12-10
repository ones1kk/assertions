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
package io.github.ones1kk.assertion.failure;

import static io.github.ones1kk.assertion.Asserts.that;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.object.AbstractObjectAssert;
import java.util.List;
import org.junit.jupiter.api.Test;

class ErrorCodeTest {

    record Rrn(String value) {
    }

    /** A domain assert whose check has a stable default code. */
    static final class RrnAssert extends AbstractObjectAssert<RrnAssert, Rrn> {

        RrnAssert(Rrn actual) {
            super(actual);
        }

        RrnAssert isValid() {
            Rrn r = actual;
            if (r != null && r.value().length() == 14) {
                return self();
            }
            return failWithCode("rrn.invalid", Fact.statement("expected to be a valid resident registration number"));
        }

        RrnAssert failNull() {
            return failWithCode(null);
        }
    }

    @Test
    void noCodeByDefault() {
        AssertException e = assertThrows(AssertException.class, () -> that(-1).isPositive());
        assertNull(e.failure().code());
    }

    @Test
    void withCodeSetsTheCodeOfTheChain() {
        AssertException e = assertThrows(AssertException.class,
                () -> that(-1).withCode("order.amount.positive").isNotNull().isPositive());
        assertEquals("order.amount.positive", e.failure().code());
        assertEquals("expected to be positive\nbut was: -1", e.getMessage());
    }

    @Test
    void derivedChainsInheritTheCode() {
        AssertException e = assertThrows(AssertException.class,
                () -> that(List.of("a")).withCode("items").first().isEqualTo("b"));
        assertEquals("items", e.failure().code());
        AssertException nav = assertThrows(AssertException.class,
                () -> that(List.of()).withCode("items").first());
        assertEquals("items", nav.failure().code());
    }

    @Test
    void failWithCodeUsesItsDefaultUnlessTheChainHasACode() {
        AssertException e = assertThrows(AssertException.class, () -> that(new Rrn("1"), RrnAssert::new).isValid());
        assertEquals("rrn.invalid", e.failure().code());
        assertEquals("expected to be a valid resident registration number\nbut was: Rrn[value=1]", e.getMessage());
        AssertException own = assertThrows(AssertException.class,
                () -> that(new Rrn("1"), RrnAssert::new).withCode("signup.rrn").isValid());
        assertEquals("signup.rrn", own.failure().code());
        that(new Rrn("900101-1234567"), RrnAssert::new).isValid();
        AssertException nul = assertThrows(AssertException.class, () -> that((Rrn) null, RrnAssert::new).isValid());
        assertEquals("rrn.invalid", nul.failure().code());
    }

    @Test
    void aCodeOnTheEnclosingChainAppliesToANestedFailure() {
        AssertException e = assertThrows(AssertException.class,
                () -> that("order").withCode("order.invalid").satisfies(o -> that(o).isEqualTo("x")));
        assertEquals("order.invalid", e.failure().code());
        assertEquals("expected: \"x\"\nbut was : \"order\"", e.getMessage());
        assertEquals(AssertException.class, e.getCause().getClass());
        AssertException passed = assertThrows(AssertException.class,
                () -> that("order").satisfies(o -> that(o).withCode("inner").isEqualTo("x")));
        assertEquals("inner", passed.failure().code());
    }

    @Test
    void collectedFailuresKeepTheirCodes() {
        Violations violations = Asserts.collect(v -> {
            v.that(-1).withCode("amount").isPositive();
            v.that("").isNotEmpty();
        });
        assertEquals("amount", violations.list().get(0).code());
        assertNull(violations.list().get(1).code());
    }

    @Test
    void nullCodesAreUsageErrors() {
        assertThrows(IllegalArgumentException.class, () -> that(1).withCode(null));
        assertThrows(IllegalArgumentException.class, () -> that(new Rrn("1"), RrnAssert::new).failNull());
    }
}
