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

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Lays out a failure message from the description and the facts. */
@FunctionalInterface
public interface MessageFormatter {

    /**
     * Builds the message of a failure.
     *
     * @param description the description of the chain, already formatted; null when there is none
     * @param facts the facts of the failure, in order
     * @param representation renders the values of the facts
     * @return the message
     */
    String format(@Nullable String description, List<Fact> facts, Representation representation);

    /**
     * Returns the built-in layout: an optional {@code [description]} line, then one line per fact with the labels of
     * valued facts padded to the same width.
     *
     * @return the standard formatter
     */
    static MessageFormatter standard() {
        return MessageFormatter::layOut;
    }

    private static String layOut(@Nullable String description, List<Fact> facts, Representation representation) {
        int width = 0;
        for (Fact fact : facts) {
            if (fact.hasValue()) {
                width = Math.max(width, fact.label().length());
            }
        }
        List<String> lines = new ArrayList<>();
        if (description != null) {
            lines.add("[" + description + "]");
        }
        for (Fact fact : facts) {
            lines.add(fact.hasValue()
                    ? fact.label() + " ".repeat(width - fact.label().length()) + ": " + fact.valueText(representation)
                    : fact.label());
        }
        return String.join("\n", lines);
    }
}
