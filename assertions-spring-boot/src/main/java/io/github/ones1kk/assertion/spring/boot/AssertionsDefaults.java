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
package io.github.ones1kk.assertion.spring.boot;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;

/**
 * Applies the process defaults of assertions when the application context starts, and removes them when it closes.
 *
 * <p>On start it calls {@link Asserts#loadConfiguration()}, so that a broken {@code AssertionsConfiguration} provider
 * stops the application, and then sets the defaults through {@code Asserts.setDefault...}: the
 * {@link Representation}, {@link MessageFormatter} and {@link ExceptionFactory} beans the application defines, and,
 * when there is no {@code Representation} bean, the one {@code assertions.values} names. On close it calls
 * {@link Asserts#resetDefaults()}.
 *
 * <p>The defaults are static: several application contexts in one JVM share them, and the last one started wins.
 * Checks that run before the context starts use the discovered configuration.
 */
public final class AssertionsDefaults implements InitializingBean, DisposableBean {

    private final AssertionsProperties properties;

    private final @Nullable Representation representation;

    private final @Nullable MessageFormatter formatter;

    private final @Nullable ExceptionFactory exceptionFactory;

    AssertionsDefaults(AssertionsProperties properties, @Nullable Representation representation,
                       @Nullable MessageFormatter formatter, @Nullable ExceptionFactory exceptionFactory) {
        this.properties = properties;
        this.representation = representation;
        this.formatter = formatter;
        this.exceptionFactory = exceptionFactory;
    }

    /** Loads the discovered configuration and applies the defaults. */
    @Override
    public void afterPropertiesSet() {
        Asserts.loadConfiguration();
        Representation shown = representation != null ? representation : fromProperty(properties.values());
        if (shown != null) {
            Asserts.setDefaultRepresentation(shown);
        }
        if (formatter != null) {
            Asserts.setDefaultMessageFormatter(formatter);
        }
        if (exceptionFactory != null) {
            Asserts.setDefaultExceptionFactory(exceptionFactory);
        }
    }

    /** Removes the defaults this context applied, with every other default set in code. */
    @Override
    public void destroy() {
        Asserts.resetDefaults();
    }

    private static @Nullable Representation fromProperty(AssertionsProperties.@Nullable Values values) {
        if (values == null) {
            return null;
        }
        return values == AssertionsProperties.Values.MASKED ? Representation.masked() : Representation.standard();
    }
}
