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
package io.github.ones1kk.assertion.failure;

import java.io.Serializable;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A failed check as data: the error code, the description of the chain, the message and the facts it was laid out
 * from. It holds only rendered text, never a reference to a checked value.
 *
 * @param code the error code of the chain, or null
 * @param description the description of the chain with its placeholders filled, or null
 * @param message the message, as laid out by the chain's message formatter
 * @param details the facts of the message, in order
 */
public record Failure(@Nullable String code, @Nullable String description, String message, List<Detail> details)
        implements Serializable {

    /**
     * Creates a failure.
     *
     * @param code the error code of the chain, or null
     * @param description the description of the chain, or null
     * @param message the message
     * @param details the facts of the message; copied
     * @throws IllegalArgumentException if {@code message} or {@code details} is null, or {@code details} contains null
     */
    public Failure {
        if (message == null) {
            throw new IllegalArgumentException("message must not be null");
        }
        if (details == null) {
            throw new IllegalArgumentException("details must not be null or contain null");
        }
        for (Detail detail : details) {
            if (detail == null) {
                throw new IllegalArgumentException("details must not be null or contain null");
            }
        }
        details = List.copyOf(details);
    }

    /**
     * One fact of a failure message.
     *
     * @param label the label, for example {@code expected to be greater than}; for a statement the whole statement
     * @param value the rendered value, or null for a statement
     */
    public record Detail(String label, @Nullable String value) implements Serializable {

        /**
         * Creates a detail.
         *
         * @param label the label
         * @param value the rendered value, or null for a statement
         * @throws IllegalArgumentException if {@code label} is null
         */
        public Detail {
            if (label == null) {
                throw new IllegalArgumentException("label must not be null");
            }
        }
    }
}
