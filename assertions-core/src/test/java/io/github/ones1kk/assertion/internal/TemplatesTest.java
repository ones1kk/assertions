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
package io.github.ones1kk.assertion.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TemplatesTest {

    @Test
    void percentIsLiteral() {
        assertEquals("coverage 100% for svc", Templates.format("coverage 100% for {}", new Object[] {"svc"}));
    }

    @Test
    void missingArgumentKeepsPlaceholder() {
        assertEquals("one and {}", Templates.format("{} and {}", new Object[] {"one"}));
    }

    @Test
    void surplusArgumentsAreIgnored() {
        assertEquals("plain", Templates.format("plain", new Object[] {"extra"}));
    }

    @Test
    void nullArgument() {
        assertEquals("user null", Templates.format("user {}", new Object[] {null}));
    }

    @Test
    void throwingToStringIsReplaced() {
        Object bomb = new Object() {
            @Override
            public String toString() {
                throw new IllegalStateException();
            }
        };
        String text = Templates.format("x {} y", new Object[] {bomb});
        assertEquals(true, text.matches("x .*@[0-9a-f]+ \\(toString\\(\\) threw java.lang.IllegalStateException\\) y"), text);
    }
}
