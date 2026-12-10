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

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Base class for assertions on {@link Iterable}s. The iterable is traversed exactly once per assert object, so a
 * one-shot iterable supports several assertions in one chain.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 * @param <E> the type of the elements
 */
public abstract class AbstractIterableAssert<SELF extends AbstractIterableAssert<SELF, A, E>, A extends Iterable<? extends E>, E extends @Nullable Object>
        extends AbstractElementsAssert<SELF, A, E> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractIterableAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Returns the elements of {@code actual} in iteration order.
     *
     * @param actual the non-null iterable
     * @return its elements
     */
    @Override
    protected final List<E> elements(A actual) {
        List<E> elements = new ArrayList<>();
        for (E element : actual) {
            elements.add(element);
        }
        return elements;
    }
}
