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

import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Assertions on object arrays.
 *
 * @param <E> the type of the elements
 */
public final class ObjectArrayAssert<E extends @Nullable Object> extends AbstractElementsAssert<ObjectArrayAssert<E>, E[], E> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code ObjectArrayAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public ObjectArrayAssert(E @Nullable [] actual) {
        super(actual);
    }

    /**
     * Returns the elements of {@code actual}.
     *
     * @param actual the non-null array
     * @return a list view of the array
     */
    @Override
    protected List<E> elements(E[] actual) {
        return Arrays.asList(actual);
    }
}
