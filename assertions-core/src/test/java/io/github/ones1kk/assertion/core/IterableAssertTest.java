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
import static io.github.ones1kk.assertion.core.Asserts.thatIterable;
import static io.github.ones1kk.assertion.core.TestSupport.assertFails;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class IterableAssertTest {

    /** Can be iterated once; a second iteration throws. */
    static final class OneShot implements Iterable<String> {

        private final List<String> values;

        final AtomicInteger iterations = new AtomicInteger();

        OneShot(String... values) {
            this.values = List.of(values);
        }

        @Override
        public Iterator<String> iterator() {
            if (iterations.incrementAndGet() > 1) {
                throw new IllegalStateException("already iterated");
            }
            return values.iterator();
        }
    }

    @Test
    void oneShotIterableIsIteratedOnce() {
        OneShot oneShot = new OneShot("a", "b");
        that(oneShot).hasSize(2).contains("a").containsExactly("a", "b").doesNotHaveDuplicates();
        assertEquals(1, oneShot.iterations.get());
        assertFails("""
                expected to contain: ["x"]
                missing            : ["x"]
                but was            : ["a", "b"]""", h -> that(new OneShot("a", "b")).bind(h).hasSize(2).contains("x"));
    }

    @Test
    void iterableTypes() {
        IterableAssert<String> typed = that((Iterable<String>) List.of("a"));
        typed.singleElement().isEqualTo("a");
        thatIterable(Path.of("a", "b")).hasSize(2).first().isEqualTo(Path.of("a"));
        assertFails("""
                expected not to be empty
                but was: null""", h -> that((Iterable<String>) null).bind(h).isNotEmpty());
    }

    @Test
    void hasSameSizeAsIteratesOtherOnce() {
        that(List.of(1, 2)).hasSameSizeAs(new OneShot("x", "y"));
    }
}
