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

import io.github.ones1kk.assertion.message.Representation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * A row of values produced by {@code extracting(f1, f2, ...)} and created with {@code Asserts.tuple(...)}. Equal to
 * another {@code Tuple} when all values are equal by {@link Objects#deepEquals}. {@code toString()} renders the values
 * with the standard representation, for example {@code ("a", 1)}; type formatters registered with
 * {@code StandardRepresentation.withType} do not apply inside a tuple.
 */
public final class Tuple {

    private final List<@Nullable Object> values;

    private Tuple(@Nullable Object[] values) {
        this.values = Collections.unmodifiableList(Arrays.asList(values.clone()));
    }

    /**
     * Creates a tuple of {@code values}. A null array is one null value.
     *
     * @param values the values
     * @return the tuple
     */
    public static Tuple of(@Nullable Object... values) {
        return new Tuple(values == null ? new Object[] {null} : values);
    }

    /**
     * Returns the values of this tuple.
     *
     * @return an unmodifiable list of the values, which may contain null
     */
    public List<@Nullable Object> values() {
        return values;
    }

    /**
     * Compares the values of two tuples by {@link Objects#deepEquals}.
     *
     * @param other another object
     * @return whether {@code other} is a tuple with equal values
     */
    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof Tuple tuple && Objects.deepEquals(values.toArray(), tuple.values.toArray());
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Arrays.deepHashCode(values.toArray());
    }

    /**
     * Renders the values, for example {@code ("a", 1)}.
     *
     * @return the text
     */
    @Override
    public String toString() {
        List<String> parts = new ArrayList<>();
        for (Object value : values) {
            parts.add(Representation.standard().toStringOf(value));
        }
        return "(" + String.join(", ", parts) + ")";
    }
}
