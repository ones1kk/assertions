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

import io.github.ones1kk.assertion.failure.FailureCarrier;
import io.github.ones1kk.assertion.spring.boot.FailureProblemDetails;
import java.util.Locale;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Answers the application's own exceptions. A failed check that throws the library's {@code AssertException} (and
 * {@code ViolationsException}) is answered by assertions-spring-boot ({@code assertions.web.enabled=true}); a check
 * that throws a {@link BusinessException} through {@code withExceptionFactory} ends up here.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private final FailureProblemDetails problemDetails;

    public ApiExceptionHandler(FailureProblemDetails problemDetails) {
        this.problemDetails = problemDetails;
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handle(BusinessException exception, Locale locale) {
        // The same mapper as the library's handler: the code, the description and the message for the request's
        // locale. An exception without a failure keeps its own message.
        ProblemDetail problem = exception instanceof FailureCarrier carrier
                ? problemDetails.of(carrier, locale)
                : ProblemDetail.forStatusAndDetail(exception.status(), exception.getMessage());
        problem.setStatus(exception.status());
        return ResponseEntity.status(exception.status()).body(problem);
    }
}
