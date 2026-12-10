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
package io.github.ones1kk.assertion.internal;

import io.github.ones1kk.assertion.config.AssertionsConfiguration;
import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import org.jspecify.annotations.Nullable;

/**
 * Process-wide defaults, read when a failure is built. Two layers below the chain: values set programmatically, then
 * the configurations discovered with {@link ServiceLoader}, then the built-in values.
 */
public final class GlobalConfiguration {

    /** The discovered values, how many configurations were found, and the error discovery ran into, if any. */
    public record Resolved(Representation representation, MessageFormatter formatter, ExceptionFactory exceptionFactory,
                           int found, @Nullable RuntimeException error) {
    }

    private static final Object LOCK = new Object();

    // the programmatic layer; null means not set
    private static volatile @Nullable Representation representation;

    private static volatile @Nullable MessageFormatter formatter;

    private static volatile @Nullable ExceptionFactory exceptionFactory;

    // the discovered layer, published once
    private static volatile @Nullable Resolved resolved;

    private GlobalConfiguration() {
    }

    public static Representation representation() {
        Representation r = representation;
        return r != null ? r : resolved().representation();
    }

    public static MessageFormatter formatter() {
        MessageFormatter f = formatter;
        return f != null ? f : resolved().formatter();
    }

    public static ExceptionFactory exceptionFactory() {
        ExceptionFactory f = exceptionFactory;
        return f != null ? f : resolved().exceptionFactory();
    }

    public static void setRepresentation(Representation value) {
        representation = value;
    }

    public static void setFormatter(MessageFormatter value) {
        formatter = value;
    }

    public static void setExceptionFactory(ExceptionFactory value) {
        exceptionFactory = value;
    }

    /** Clears the programmatic layer; the discovered configuration applies again. */
    public static void reset() {
        representation = null;
        formatter = null;
        exceptionFactory = null;
    }

    /** Runs discovery now if it has not run, and throws the error it ran into, if any. */
    public static void load() {
        RuntimeException error = resolved().error();
        if (error != null) {
            throw error;
        }
    }

    /** Forgets the discovered configuration, so that the next use discovers again. For tests. */
    public static void forget() {
        synchronized (LOCK) {
            resolved = null;
        }
    }

    static Resolved resolved() {
        Resolved r = resolved;
        if (r == null) {
            synchronized (LOCK) {
                r = resolved;
                if (r == null) {
                    r = discover();
                    resolved = r;
                }
            }
        }
        return r;
    }

    private static Resolved discover() {
        // application servers and fat jars load the application and this library with different loaders: the
        // context loader sees the application's providers, the library's own loader is the fallback
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        ClassLoader own = GlobalConfiguration.class.getClassLoader();
        if (context != null && context != own) {
            Resolved fromContext = discover(context);
            if (fromContext.error() != null || fromContext.found() > 0) {
                return fromContext;
            }
        }
        return discover(own);
    }

    /**
     * Discovers the configurations visible to {@code loader} and merges them. Never throws: an error is kept in the
     * result, which then holds the built-in values.
     *
     * @param loader the class loader to search; null for the system class loader
     * @return the merged values
     */
    public static Resolved discover(@Nullable ClassLoader loader) {
        try {
            List<Provided> provided = new ArrayList<>();
            for (AssertionsConfiguration configuration : ServiceLoader.load(AssertionsConfiguration.class, loader)) {
                provided.add(new Provided(configuration.getClass().getName(), configuration.priority(),
                        configuration.representation(), configuration.messageFormatter(), configuration.exceptionFactory()));
            }
            provided.sort(Comparator.comparingInt(Provided::priority).reversed().thenComparing(Provided::name));
            Representation r = null;
            MessageFormatter f = null;
            ExceptionFactory e = null;
            for (Provided p : provided) {
                r = r != null ? r : p.representation();
                f = f != null ? f : p.formatter();
                e = e != null ? e : p.exceptionFactory();
            }
            return new Resolved(r != null ? r : Representation.standard(), f != null ? f : MessageFormatter.standard(),
                    e != null ? e : ExceptionFactory.standard(), provided.size(), null);
        } catch (ServiceConfigurationError | RuntimeException failure) {
            // discovery often runs while a failure is being reported; a broken provider must not replace that
            // failure with another exception, so the error is kept for loadConfiguration() to throw
            return new Resolved(Representation.standard(), MessageFormatter.standard(), ExceptionFactory.standard(), 0,
                    new IllegalStateException("could not load the assertions configuration: " + failure.getMessage(), failure));
        }
    }

    private record Provided(String name, int priority, @Nullable Representation representation,
                            @Nullable MessageFormatter formatter, @Nullable ExceptionFactory exceptionFactory) {
    }
}
