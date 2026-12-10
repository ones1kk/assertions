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

import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * Assertions on {@link Map}s.
 *
 * @param <K> the type of the keys
 * @param <V> the type of the values
 */
public final class MapAssert<K extends @Nullable Object, V extends @Nullable Object>
        extends AbstractMapAssert<MapAssert<K, V>, Map<? extends K, ? extends V>, K, V> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code MapAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public MapAssert(@Nullable Map<? extends K, ? extends V> actual) {
        super(actual);
    }
}
