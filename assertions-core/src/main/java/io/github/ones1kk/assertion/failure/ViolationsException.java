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
import java.util.List;

/**
 * Thrown by {@link Violations#throwIfAny()} and {@code Asserts.checkAll}: every failure of a validation block in one
 * exception. The message is the number of failures followed by each failure's message, numbered:
 *
 * <pre>
 * 2 checks failed
 * 1) [amount]
 *    expected to be greater than: 0
 *    but was                    : -1
 * 2) [items]
 *    expected not to be empty
 *    but was: []
 * </pre>
 *
 * <p>{@link #failure()} has no description and no details; {@link #failures()} holds each failure.
 */
public final class ViolationsException extends AssertException {

    @Serial
    private static final long serialVersionUID = 1L;

    /** The failures, in order. */
    @SuppressWarnings("serial") // List.copyOf returns a serializable list
    private final List<Failure> failures;

    /**
     * Creates the exception for {@code failures}.
     *
     * @param failures the failures, in order; copied
     * @throws IllegalArgumentException if {@code failures} is null, empty or contains null
     */
    public ViolationsException(List<Failure> failures) {
        super(new Failure(null, null, message(requireFailures(failures)), List.of()), null);
        this.failures = List.copyOf(failures);
    }

    /**
     * Returns every failure, in the order the checks failed.
     *
     * @return an unmodifiable, non-empty list
     */
    public List<Failure> failures() {
        return failures;
    }

    static String message(List<Failure> failures) {
        StringBuilder text = new StringBuilder();
        text.append(failures.size()).append(failures.size() == 1 ? " check failed" : " checks failed");
        for (int i = 0; i < failures.size(); i++) {
            String number = (i + 1) + ") ";
            text.append('\n').append(number)
                    .append(failures.get(i).message().replace("\n", "\n" + " ".repeat(number.length())));
        }
        return text.toString();
    }

    private static List<Failure> requireFailures(List<Failure> failures) {
        if (failures == null || failures.isEmpty()) {
            throw new IllegalArgumentException("failures must not be null or empty");
        }
        for (Failure failure : failures) {
            if (failure == null) {
                throw new IllegalArgumentException("failures must not contain null");
            }
        }
        return failures;
    }
}
