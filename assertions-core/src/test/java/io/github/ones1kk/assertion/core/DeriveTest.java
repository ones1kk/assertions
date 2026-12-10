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

import static io.github.ones1kk.assertion.Asserts.thatObject;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.object.ObjectAssert;
import io.github.ones1kk.assertion.text.StringAssert;
import org.junit.jupiter.api.Test;

/** {@code derive} is protected: the tests that call it directly live in its package. */
class DeriveTest {

    @Test
    void deriveRejectsBadFactories() {
        ObjectAssert<String> a = thatObject("x");
        assertUsageError("factory must not be null", () -> a.derive("y", null));
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> a.derive("y", v -> null));
        assertEquals("the factory returned null", e.getMessage());
        assertSame(IllegalStateException.class, assertThrows(IllegalStateException.class,
                () -> Asserts.that("y", v -> null)).getClass());
        assertUsageError("factory must not be null", () -> Asserts.that("y", (AssertFactory<String, StringAssert>) null));
    }
}
