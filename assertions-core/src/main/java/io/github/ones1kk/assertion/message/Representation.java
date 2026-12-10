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
package io.github.ones1kk.assertion.message;

import org.jspecify.annotations.Nullable;

/** Turns a value into the text shown in failure messages. Must not return null and must not throw. */
@FunctionalInterface
public interface Representation {

    /**
     * Returns the text shown for {@code value} in a failure message.
     *
     * @param value the value; may be null
     * @return the text, never null
     */
    String toStringOf(@Nullable Object value);

    /**
     * Returns the built-in representation.
     *
     * @return the standard representation
     */
    static StandardRepresentation standard() {
        return StandardRepresentation.DEFAULT;
    }

    /**
     * Returns a representation that prints no value: {@code null} as {@code null}, every other value as its simple
     * class name in angle brackets, for example {@code <String>}. Use it where messages reach logs or responses and
     * values may be personal data; open individual types with {@code withType}.
     *
     * <pre>{@code
     * that(customer.phone()).withRepresentation(Representation.masked()).startsWith("010");
     * // the message shows <String> in place of the expected prefix and the phone number
     * }</pre>
     *
     * @return the masking representation
     */
    static StandardRepresentation masked() {
        return StandardRepresentation.MASKED;
    }
}
