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

import io.github.ones1kk.assertion.failure.AssertException;
import java.util.Locale;
import org.springframework.core.annotation.Order;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Answers a request whose handler failed a check with a {@link ProblemDetail} ({@link FailureProblemDetails}). Active
 * only with {@code assertions.web.enabled=true} in a Spring MVC application: a failed check may be the client's fault
 * or a broken invariant of the application, and only the application can tell.
 *
 * <p>It handles {@link AssertException} and its subclasses, {@code ViolationsException} included. It is ordered at
 * {@code 0}, before advice without an order; an application that maps these exceptions itself leaves the property
 * off. Other exceptions that carry a failure ({@code FailureCarrier}) are the application's; see
 * {@link FailureProblemDetails#of(io.github.ones1kk.assertion.failure.FailureCarrier, Locale)}.
 */
@RestControllerAdvice
@Order(0)
public final class AssertExceptionHandler {

    private final FailureProblemDetails problemDetails;

    /**
     * Creates the handler. The auto-configuration creates one when {@code assertions.web.enabled=true}.
     *
     * @param problemDetails makes the responses
     * @throws IllegalArgumentException if {@code problemDetails} is null
     */
    public AssertExceptionHandler(FailureProblemDetails problemDetails) {
        if (problemDetails == null) {
            throw new IllegalArgumentException("problemDetails must not be null");
        }
        this.problemDetails = problemDetails;
    }

    /**
     * Returns the problem detail of a failed check.
     *
     * @param exception the failure
     * @param locale the locale of the request
     * @return the response
     */
    @ExceptionHandler(AssertException.class)
    public ResponseEntity<ProblemDetail> handle(AssertException exception, Locale locale) {
        ProblemDetail problem = problemDetails.of(exception, locale);
        return ResponseEntity.status(problem.getStatus()).body(problem);
    }
}
