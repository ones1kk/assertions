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
package io.github.ones1kk.assertion.collection;

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ElementsExtensionTest {

    /** A container that is not Iterable. */
    record Shelf(List<String> books) {
    }

    static final class ShelfAssert extends AbstractElementsAssert<ShelfAssert, Shelf, String> {

        static final AtomicInteger CALLS = new AtomicInteger();

        ShelfAssert(Shelf actual) {
            super(actual);
        }

        @Override
        protected List<String> elements(Shelf actual) {
            CALLS.incrementAndGet();
            return actual.books();
        }
    }

    @Test
    void customContainerGetsEveryGroupAssertion() {
        ShelfAssert.CALLS.set(0);
        that(new Shelf(List.of("a", "b")), ShelfAssert::new).contains("a").containsExactly("a", "b").hasSize(2).isSorted();
        assertEquals(1, ShelfAssert.CALLS.get());
        ShelfAssert.CALLS.set(0);
        that(new Shelf(List.of("a", "b")), ShelfAssert::new).first().isEqualTo("a");
        assertEquals(1, ShelfAssert.CALLS.get());
        assertFails("""
                expected size: 3
                actual size  : 2
                but was      : ["a", "b"]""", h -> h.on(that(new Shelf(List.of("a", "b")), ShelfAssert::new)).hasSize(3));
        assertFails("""
                expected to contain: ["a"]
                but was            : null""", h -> h.on(that((Shelf) null, ShelfAssert::new)).contains("a"));
    }
}
