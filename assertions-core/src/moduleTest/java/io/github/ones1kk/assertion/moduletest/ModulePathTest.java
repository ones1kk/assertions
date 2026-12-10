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
package io.github.ones1kk.assertion.moduletest;

import static io.github.ones1kk.assertion.Asserts.that;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.lang.AbstractComparableAssert;
import io.github.ones1kk.assertion.message.Fact;
import java.util.List;
import org.junit.jupiter.api.Test;

/** What a consumer on the module path sees: the module name, its exports, and the extension API. */
class ModulePathTest {

    private static final List<String> EXPORTED = List.of(
            "io.github.ones1kk.assertion",
            "io.github.ones1kk.assertion.collection",
            "io.github.ones1kk.assertion.config",
            "io.github.ones1kk.assertion.core",
            "io.github.ones1kk.assertion.failure",
            "io.github.ones1kk.assertion.io",
            "io.github.ones1kk.assertion.lang",
            "io.github.ones1kk.assertion.message",
            "io.github.ones1kk.assertion.number",
            "io.github.ones1kk.assertion.object",
            "io.github.ones1kk.assertion.optional",
            "io.github.ones1kk.assertion.text",
            "io.github.ones1kk.assertion.throwable",
            "io.github.ones1kk.assertion.time");

    /** A money amount in minor units, ordered by amount. */
    record Money(long amount) implements Comparable<Money> {

        @Override
        public int compareTo(Money other) {
            return Long.compare(amount, other.amount);
        }
    }

    /** An assert declared in another module, written with the protected extension API only. */
    static final class MoneyAssert extends AbstractComparableAssert<MoneyAssert, Money> {

        MoneyAssert(Money actual) {
            super(actual);
        }

        MoneyAssert isRound() {
            return expect(m -> m.amount() % 100 == 0, Fact.statement("expected a round amount"));
        }

        MoneyAssert isFree() {
            Money m = actual;
            if (m != null && m.amount() == 0) {
                return self();
            }
            return fail(Fact.statement("expected to be free"));
        }
    }

    @Test
    void libraryIsANamedModule() {
        Module module = Asserts.class.getModule();
        assertTrue(module.isNamed());
        assertEquals("io.github.ones1kk.assertion", module.getName());
    }

    @Test
    void exportsTheApiPackagesAndNotInternal() {
        Module module = Asserts.class.getModule();
        for (String name : EXPORTED) {
            assertTrue(module.isExported(name), name + " must be exported");
        }
        assertFalse(module.isExported("io.github.ones1kk.assertion.internal"), "internal must not be exported");
        assertFalse(module.isOpen("io.github.ones1kk.assertion.internal"), "internal must not be open");
        assertEquals(EXPORTED.size(), module.getDescriptor().exports().size());
    }

    @Test
    void internalIsNotAccessibleReflectively() throws Exception {
        Class<?> chain = Class.forName("io.github.ones1kk.assertion.internal.Chain");
        assertThrows(IllegalAccessException.class, () -> chain.getMethod("of", Object.class).invoke(null, that("x")));
    }

    @Test
    void failureIsAnAssertExceptionThatCarriesTheFailure() {
        AssertException e = assertThrows(AssertException.class, () -> that("").as("name").isNotEmpty());
        assertEquals("[name]\nexpected not to be empty\nbut was: \"\"", e.getMessage());
        assertEquals(List.of(new Failure.Detail("expected not to be empty", null), new Failure.Detail("but was", "\"\"")),
                e.failure().details());
        IllegalStateException custom = assertThrows(IllegalStateException.class,
                () -> that(5).withException(IllegalStateException::new).isNegative());
        assertEquals("expected to be negative\nbut was: 5", custom.getMessage());
    }

    @Test
    void configurationDeclaredWithProvidesIsDiscovered() {
        Asserts.loadConfiguration();
        AssertException e = assertThrows(AssertException.class,
                () -> that(new MaskingConfiguration.Secret("900101-1234567")).isNull());
        assertEquals("expected: null\nbut was : <secret>", e.getMessage());
    }

    @Test
    void extensionApiWorksAcrossModules() {
        new MoneyAssert(new Money(200)).isRound().isGreaterThan(new Money(100));
        AssertException e = assertThrows(AssertException.class, () -> new MoneyAssert(new Money(150)).isRound());
        assertEquals("expected a round amount\nbut was: Money[amount=150]", e.getMessage());
        AssertException order = assertThrows(AssertException.class,
                () -> that(new Money(5), MoneyAssert::new).as("price").isGreaterThan(new Money(10)));
        assertEquals("""
                [price]
                expected to be greater than: Money[amount=10]
                but was                    : Money[amount=5]""", order.getMessage());
        assertSame(MoneyAssert.class, that(new Money(0), MoneyAssert::new).isFree().getClass());
    }
}
