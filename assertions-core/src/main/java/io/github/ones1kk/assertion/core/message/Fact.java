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
package io.github.ones1kk.assertion.core.message;

import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * One line of a failure message: {@code label: value} or a bare statement. Values are rendered only when a failure is
 * built.
 */
public final class Fact {

    private final String label;

    // null for a statement
    private final @Nullable Function<? super Representation, String> text;

    private Fact(String label, @Nullable Function<? super Representation, String> text) {
        this.label = label;
        this.text = text;
    }

    /**
     * Creates a fact whose value is rendered by the chain's {@link Representation} when a failure is built.
     *
     * @param label the label, for example {@code "expected"}
     * @param value the raw value; may be null
     * @return the fact
     * @throws IllegalArgumentException if {@code label} is null
     */
    public static Fact of(String label, @Nullable Object value) {
        return new Fact(requireLabel(label), r -> r.toStringOf(value));
    }

    /**
     * Creates a fact whose value is printed verbatim.
     *
     * @param label the label
     * @param text the text printed after the label
     * @return the fact
     * @throws IllegalArgumentException if an argument is null
     */
    public static Fact text(String label, String text) {
        requireLabel(label);
        if (text == null) {
            throw new IllegalArgumentException("text must not be null");
        }
        return new Fact(label, r -> text);
    }

    /**
     * Creates a fact whose value text is computed from the chain's {@link Representation} when a failure is built.
     *
     * @param label the label
     * @param text computes the value text
     * @return the fact
     * @throws IllegalArgumentException if an argument is null
     */
    public static Fact rendered(String label, Function<? super Representation, String> text) {
        requireLabel(label);
        if (text == null) {
            throw new IllegalArgumentException("text must not be null");
        }
        return new Fact(label, text);
    }

    /**
     * Creates a line without a value.
     *
     * @param statement the whole line
     * @return the fact
     * @throws IllegalArgumentException if {@code statement} is null
     */
    public static Fact statement(String statement) {
        if (statement == null) {
            throw new IllegalArgumentException("statement must not be null");
        }
        return new Fact(statement, null);
    }

    /**
     * Returns the label, or the whole line of a statement.
     *
     * @return the label
     */
    public String label() {
        return label;
    }

    /**
     * Tells whether this fact has a value, that is, whether it is not a statement.
     *
     * @return true unless this fact is a statement
     */
    public boolean hasValue() {
        return text != null;
    }

    /**
     * Renders the value with the given representation; returns an empty string for a statement.
     *
     * @param representation the representation of the failing chain
     * @return the value text
     */
    public String valueText(Representation representation) {
        Function<? super Representation, String> t = text;
        return t == null ? "" : t.apply(representation);
    }

    private static String requireLabel(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must not be null");
        }
        return label;
    }
}
