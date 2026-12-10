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

import java.lang.reflect.Array;
import java.util.AbstractList;
import java.util.List;
import java.util.RandomAccess;
import org.jspecify.annotations.Nullable;

/**
 * Shared by the eight primitive array asserts. {@code A} is the array type, {@code E} its wrapper type. Not meant for
 * extension outside the library.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the array type
 * @param <E> the wrapper type of the elements
 */
public abstract class AbstractPrimitiveArrayAssert<SELF extends AbstractPrimitiveArrayAssert<SELF, A, E>, A, E>
        extends AbstractElementsAssert<SELF, A, E> {

    AbstractPrimitiveArrayAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Returns a boxed, read-only view of {@code actual}.
     *
     * @param actual the non-null array
     * @return the elements
     */
    @Override
    protected final List<E> elements(A actual) {
        return new ArrayView<>(actual);
    }

    // a view, not a copy: elements are boxed one at a time, only when a check reads them
    private static final class ArrayView<E> extends AbstractList<E> implements RandomAccess {

        private final Object array;

        ArrayView(Object array) {
            this.array = array;
        }

        @Override
        @SuppressWarnings("unchecked")
        public E get(int index) {
            return (E) Array.get(array, index);
        }

        @Override
        public int size() {
            return Array.getLength(array);
        }
    }
}
