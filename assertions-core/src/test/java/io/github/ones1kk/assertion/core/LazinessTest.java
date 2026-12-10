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
import static io.github.ones1kk.assertion.core.TestSupport.assertFailsMatching;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LazinessTest {

    private static final Object BOMB = new Object() {
        @Override
        public String toString() {
            throw new IllegalStateException("rendered on a passing path");
        }
    };

    @Test
    void passingAssertionsNeverRender() {
        that(BOMB).isEqualTo(BOMB).isNotNull().isSameAs(BOMB).matches(o -> true).as("d {}", BOMB).isInstanceOf(Object.class);
        that(List.of(BOMB)).contains(BOMB).hasSize(1).containsExactly(BOMB).doesNotContainNull();
        that(Map.of("k", BOMB)).containsKey("k").containsValue(BOMB);
        that(Optional.of(BOMB)).isPresent().hasValue(BOMB);
        that(new Object[] {BOMB}).contains(BOMB);
    }

    @Test
    void failingAssertionStillRenders() {
        assertFailsMatching("expected: null\nbut was : .*@[0-9a-f]+ \\(toString\\(\\) threw java.lang.IllegalStateException\\)",
                h -> that(BOMB).bind(h).isNull());
    }
}
