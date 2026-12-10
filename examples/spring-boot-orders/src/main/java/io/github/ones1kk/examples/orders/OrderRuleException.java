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
package io.github.ones1kk.examples.orders;

import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.FailureCarrier;
import org.springframework.http.HttpStatus;

/**
 * A business rule of orders is broken. Thrown by checks through {@code withExceptionFactory(OrderRuleException::new)}:
 * it extends the application's {@link BusinessException} and, as a {@link FailureCarrier}, keeps the failure of the
 * check, so that its error code and message reach the response.
 */
public final class OrderRuleException extends BusinessException implements FailureCarrier {

    private static final long serialVersionUID = 1L;

    private final Failure failure;

    /** The constructor is an {@code ExceptionFactory}: it receives the failure and the cause, if any. */
    public OrderRuleException(Failure failure, Throwable cause) {
        super(failure.message(), cause);
        this.failure = failure;
    }

    @Override
    public Failure failure() {
        return failure;
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.CONFLICT;
    }
}
