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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.collection.ListAssert;
import io.github.ones1kk.assertion.internal.Chain;
import io.github.ones1kk.assertion.object.ObjectAssert;
import io.github.ones1kk.assertion.text.StringAssert;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The chain state is created only when a chain needs it (design 14.2, rule 1). */
class ChainAllocationTest {

    @Test
    void passingChainHasNoState() {
        StringAssert a = that("a").isNotNull().startsWith("a").hasLength(1);
        assertNull(Chain.peek(a));
        assertFalse(Chain.skipped(a));
        ObjectAssert<String> first = that(List.of("x")).isNotEmpty().first();
        assertNull(Chain.peek(first));
    }

    @Test
    void settingsCreateTheState() {
        assertNotNull(Chain.peek(that("a").as("x")));
        assertNotNull(Chain.peek(that("a").withFailMessage("x")));
        assertNotNull(Chain.peek(that("a").withException(IllegalStateException::new)));
    }

    @Test
    void ofCreatesTheStateOnce() {
        StringAssert a = that("a");
        Chain chain = Chain.of(a);
        assertSame(chain, Chain.peek(a));
        assertSame(chain, Chain.of(a));
    }

    @Test
    void derivedAssertsInheritTheSettings() {
        ListAssert<String> list = that(List.of("a")).as("names").withException(IllegalStateException::new);
        ObjectAssert<String> first = list.first();
        assertNotNull(Chain.peek(first));
        assertNotSameChain(list, first);
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> first.isEqualTo("b"));
        assertEquals("[names]\nexpected: \"b\"\nbut was : \"a\"", e.getMessage());
    }

    private static void assertNotSameChain(Object a, Object b) {
        assertFalse(Chain.peek(a) == Chain.peek(b), "a derived assert gets a copy of the chain");
    }
}
