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

import java.util.List;
import java.util.function.Function;

/**
 * The failures collected by one validation block, in the order the checks failed. Immutable.
 *
 * <pre>{@code
 * Violations violations = Asserts.collect(v -> {
 *     v.that(order.amount()).as("amount").isPositive();
 *     v.that(order.items()).as("items").isNotEmpty();
 * });
 * if (!violations.isEmpty()) {
 *     return badRequest(violations.list());
 * }
 * }</pre>
 */
public final class Violations {

    private final List<Failure> failures;

    /**
     * Creates the violations made of {@code failures}.
     *
     * @param failures the failures, in order; copied
     * @throws IllegalArgumentException if {@code failures} is null or contains null
     */
    public Violations(List<Failure> failures) {
        if (failures == null) {
            throw new IllegalArgumentException("failures must not be null or contain null");
        }
        for (Failure failure : failures) {
            if (failure == null) {
                throw new IllegalArgumentException("failures must not be null or contain null");
            }
        }
        this.failures = List.copyOf(failures);
    }

    /**
     * Returns the failures, in the order the checks failed.
     *
     * @return an unmodifiable list; empty when every check passed
     */
    public List<Failure> list() {
        return failures;
    }

    /**
     * Returns whether every check passed.
     *
     * @return true when there is no failure
     */
    public boolean isEmpty() {
        return failures.isEmpty();
    }

    /**
     * Throws a {@link ViolationsException} with every failure, unless there is none. The process default
     * {@link ExceptionFactory} is not used; call {@link #throwIfAny(Function)} to throw another exception.
     *
     * @throws ViolationsException if there is at least one failure
     */
    public void throwIfAny() {
        if (!failures.isEmpty()) {
            throw new ViolationsException(failures);
        }
    }

    /**
     * Throws the exception {@code exception} creates from these violations, unless there is no failure.
     *
     * <pre>{@code
     * violations.throwIfAny(v -> new InvalidRequestException(v.list()));
     * }</pre>
     *
     * @param exception creates the exception; called only when there is a failure
     * @throws RuntimeException the exception {@code exception} returns, if there is at least one failure
     * @throws IllegalArgumentException if {@code exception} is null
     * @throws IllegalStateException if {@code exception} returns null
     */
    public void throwIfAny(Function<? super Violations, ? extends RuntimeException> exception) {
        if (exception == null) {
            throw new IllegalArgumentException("exception must not be null");
        }
        if (failures.isEmpty()) {
            return;
        }
        RuntimeException e = exception.apply(this);
        if (e == null) {
            throw new IllegalStateException("the exception function returned null");
        }
        throw e;
    }

    /**
     * Returns the number of failures and their messages, as {@link ViolationsException} shows them.
     *
     * @return the text
     */
    @Override
    public String toString() {
        return failures.isEmpty() ? "no violations" : ViolationsException.message(failures);
    }
}
