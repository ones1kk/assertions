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
package io.github.ones1kk.assertion.lang;

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;

import org.junit.jupiter.api.Test;

class BooleanAssertTest {

    @Test
    void primitiveAndBoxed() {
        that(true).isTrue();
        that(false).isFalse();
        that(Boolean.TRUE).isTrue().isEqualTo(true);
        assertFails("""
                expected: true
                but was : false""", h -> h.on(that(false)).isTrue());
        assertFails("""
                expected: false
                but was : true""", h -> h.on(that(Boolean.TRUE)).isFalse());
    }

    @Test
    void nullActual() {
        assertFails("""
                expected: true
                but was : null""", h -> h.on(that((Boolean) null)).isTrue());
        assertFails("""
                expected: false
                but was : null""", h -> h.on(that((Boolean) null)).isFalse());
    }
}
