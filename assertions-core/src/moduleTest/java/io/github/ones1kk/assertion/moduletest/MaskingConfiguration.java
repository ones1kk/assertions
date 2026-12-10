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
package io.github.ones1kk.assertion.moduletest;

import io.github.ones1kk.assertion.config.AssertionsConfiguration;
import io.github.ones1kk.assertion.message.Representation;

/** Registered with {@code provides} in this module's descriptor: masks every {@link Secret}. */
public final class MaskingConfiguration implements AssertionsConfiguration {

    /** A value that must not appear in messages. */
    public record Secret(String value) {
    }

    @Override
    public Representation representation() {
        return Representation.standard().withType(Secret.class, s -> "<secret>");
    }
}
