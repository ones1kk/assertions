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

import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * Creates the exception that a failed check throws. Set per chain with {@code withExceptionFactory} or
 * {@code withException}, or for the process with {@code Asserts.setDefaultExceptionFactory} or a configuration.
 */
@FunctionalInterface
public interface ExceptionFactory {

    /**
     * Creates the exception for {@code failure}. Must not return null.
     *
     * @param failure the failure
     * @param cause the cause, for example the throwable under test; may be null
     * @return the exception to throw
     */
    RuntimeException create(Failure failure, @Nullable Throwable cause);

    /**
     * The built-in factory: an {@link AssertException}.
     *
     * @return the standard factory
     */
    static ExceptionFactory standard() {
        return AssertException::new;
    }

    /**
     * A factory that passes the message to {@code constructor}, for example {@code IllegalStateException::new}. The
     * cause is attached with {@link Throwable#initCause} when the created exception has none.
     *
     * @param constructor creates the exception from the message
     * @return the factory
     * @throws IllegalArgumentException if {@code constructor} is null
     */
    static ExceptionFactory ofMessage(Function<? super String, ? extends RuntimeException> constructor) {
        if (constructor == null) {
            throw new IllegalArgumentException("constructor must not be null");
        }
        return (failure, cause) -> {
            RuntimeException e = constructor.apply(failure.message());
            if (e == null) {
                throw new IllegalStateException("the exception constructor returned null");
            }
            if (cause != null && e.getCause() == null) {
                try {
                    e.initCause(cause);
                } catch (IllegalStateException ignored) {
                    // the exception was created with an explicit null cause; keep it as it is
                }
            }
            return e;
        };
    }
}
