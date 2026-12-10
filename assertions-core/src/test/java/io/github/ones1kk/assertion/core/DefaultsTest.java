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
import static io.github.ones1kk.assertion.core.TestSupport.assertFails;
import static io.github.ones1kk.assertion.core.TestSupport.assertUsageError;

import io.github.ones1kk.assertion.core.message.Representation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class DefaultsTest {

    @AfterEach
    void reset() {
        Asserts.resetDefaults();
    }

    @Test
    void defaultsApplyToChainsCreatedBefore() {
        assertFails("expected: <2>\nbut was : <1>", h -> {
            IntegerAssert early = that(1).bind(h);
            Asserts.setDefaultRepresentation(v -> "<" + v + ">");
            early.isEqualTo(2);
        });
        assertFails("1 vs 2", h -> {
            IntegerAssert early = that(1).bind(h);
            Asserts.setDefaultMessageFormatter((d, facts, r) -> "1 vs 2");
            early.isEqualTo(2);
        });
    }

    @Test
    void chainSettingsWin() {
        Asserts.setDefaultRepresentation(v -> "<" + v + ">");
        Asserts.setDefaultMessageFormatter((d, facts, r) -> "default");
        assertFails("expected: [2]\nbut was : [1]", h -> that(1).bind(h).withRepresentation(v -> "[" + v + "]")
                .withMessageFormatter(io.github.ones1kk.assertion.core.message.MessageFormatter.standard()).isEqualTo(2));
    }

    @Test
    void resetRestoresStandardRules() {
        Asserts.setDefaultRepresentation(v -> "<" + v + ">");
        Asserts.setDefaultMessageFormatter((d, facts, r) -> "default");
        Asserts.resetDefaults();
        assertFails("expected: 2L\nbut was : 1L", h -> that(1L).bind(h).isEqualTo((Object) 2L));
        that(Representation.standard()).isSameAs(Defaults.representation());
    }

    @Test
    void nullArguments() {
        assertUsageError("representation must not be null", () -> Asserts.setDefaultRepresentation(null));
        assertUsageError("formatter must not be null", () -> Asserts.setDefaultMessageFormatter(null));
    }
}
