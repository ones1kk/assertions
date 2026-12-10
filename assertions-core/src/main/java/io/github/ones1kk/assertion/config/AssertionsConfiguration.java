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
package io.github.ones1kk.assertion.config;

import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import org.jspecify.annotations.Nullable;

/**
 * Process-wide defaults, found with {@link java.util.ServiceLoader}. Register an implementation in
 * {@code META-INF/services/io.github.ones1kk.assertion.config.AssertionsConfiguration} on the class path, or with
 * {@code provides io.github.ones1kk.assertion.config.AssertionsConfiguration with ...} in a module descriptor.
 *
 * <p>Precedence, highest first: the chain ({@code withRepresentation}, {@code withMessageFormatter},
 * {@code withExceptionFactory}); the values set with {@code Asserts.setDefault...}; the discovered configurations;
 * the built-in values. Several configurations may be registered: they are ordered by {@link #priority()}, highest
 * first, then by class name, and each setting is taken from the first configuration that returns a value for it.
 *
 * <p>Discovery happens once, on the first failure or on {@code Asserts.loadConfiguration()}; each method is called
 * once and its result is kept for the life of the process.
 */
public interface AssertionsConfiguration {

    /**
     * The priority of this configuration; a higher value wins.
     *
     * @return the priority, 0 unless overridden
     */
    default int priority() {
        return 0;
    }

    /**
     * The default representation of values in failure messages.
     *
     * @return the representation, or null for no opinion
     */
    default @Nullable Representation representation() {
        return null;
    }

    /**
     * The default layout of failure messages.
     *
     * @return the formatter, or null for no opinion
     */
    default @Nullable MessageFormatter messageFormatter() {
        return null;
    }

    /**
     * The default factory of the exceptions thrown by failed checks.
     *
     * @return the factory, or null for no opinion
     */
    default @Nullable ExceptionFactory exceptionFactory() {
        return null;
    }
}
