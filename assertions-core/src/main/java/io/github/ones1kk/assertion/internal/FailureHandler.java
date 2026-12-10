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

import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.failure.Failure;
import org.jspecify.annotations.Nullable;

/**
 * What happens to a failure once it is built: {@link #THROWING} creates the exception with the chain's factory and
 * throws it; a collecting handler keeps the failure and lets the chain continue.
 */
@FunctionalInterface
public interface FailureHandler {

    FailureHandler THROWING = (failure, cause, factory) -> {
        RuntimeException e = factory.create(failure, cause);
        if (e == null) {
            throw new IllegalStateException("the exception factory returned null");
        }
        Nested.thrown(e);
        throw e;
    };

    void handle(Failure failure, @Nullable Throwable cause, ExceptionFactory factory);
}
