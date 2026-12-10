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

import java.io.Serial;
import org.jspecify.annotations.Nullable;

/**
 * The exception a failed check throws unless the chain or the process chooses another one. It is a
 * {@link RuntimeException}: a failed check in production code passes through {@code catch (Exception e)} boundaries
 * and transaction rollback rules like any other runtime error.
 *
 * <p>Extend it for an exception of your own that is still an {@code AssertException}:
 *
 * <pre>{@code
 * public class InvalidOrderException extends AssertException {
 *     public InvalidOrderException(Failure failure, Throwable cause) {
 *         super(failure, cause);
 *     }
 * }
 *
 * Asserts.setDefaultExceptionFactory(InvalidOrderException::new);
 * }</pre>
 *
 * <p>An exception that must extend another class implements {@link FailureCarrier} instead.
 */
public class AssertException extends RuntimeException implements FailureCarrier {

    @Serial
    private static final long serialVersionUID = 1L;

    /** The failure this exception reports. */
    private final Failure failure;

    /**
     * Creates the exception for {@code failure}, without a cause. The message is {@link Failure#message()}.
     *
     * @param failure the failure
     * @throws IllegalArgumentException if {@code failure} is null
     */
    public AssertException(Failure failure) {
        this(failure, null);
    }

    /**
     * Creates the exception for {@code failure}. The message is {@link Failure#message()}.
     *
     * @param failure the failure
     * @param cause the cause; may be null
     * @throws IllegalArgumentException if {@code failure} is null
     */
    public AssertException(Failure failure, @Nullable Throwable cause) {
        super(requireFailure(failure).message(), cause);
        this.failure = failure;
    }

    /**
     * Returns the failure this exception reports.
     *
     * @return the failure
     */
    @Override
    public Failure failure() {
        return failure;
    }

    private static Failure requireFailure(@Nullable Failure failure) {
        if (failure == null) {
            throw new IllegalArgumentException("failure must not be null");
        }
        return failure;
    }
}
