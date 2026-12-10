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

import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.FailureCarrier;
import io.github.ones1kk.assertion.failure.ViolationsException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

/**
 * Turns a failed check into an RFC 9457 {@link ProblemDetail}.
 *
 * <ul>
 *   <li>{@code status}: {@code assertions.web.status} (400 by default).</li>
 *   <li>{@code detail}: the message of the failure, looked up by its code ({@link FailureMessages}).</li>
 *   <li>{@code code}, {@code description}: the error code and the description of the chain, when present.</li>
 *   <li>For a {@link ViolationsException}: {@code detail} is {@code "2 checks failed"} (message code
 *   {@code assertions.violations}, argument {@code {0}} the count), and {@code violations} is an array with
 *   {@code code}, {@code description} and {@code message} for each failure.</li>
 * </ul>
 *
 * <p>{@link AssertExceptionHandler} uses it for {@code AssertException}. An application whose own exception implements
 * {@link FailureCarrier} can call {@link #of(FailureCarrier, Locale)} from its own handler.
 */
public final class FailureProblemDetails {

    /** The message code of the {@code detail} of a {@link ViolationsException}. */
    public static final String VIOLATIONS_CODE = "assertions.violations";

    private final FailureMessages messages;

    private final HttpStatusCode status;

    /**
     * Creates the mapper.
     *
     * @param messages resolves the messages
     * @param status the status of the problem details
     * @throws IllegalArgumentException if an argument is null
     */
    public FailureProblemDetails(FailureMessages messages, HttpStatusCode status) {
        if (messages == null || status == null) {
            throw new IllegalArgumentException("messages and status must not be null");
        }
        this.messages = messages;
        this.status = status;
    }

    /**
     * Returns the problem detail for {@code exception}.
     *
     * @param exception the exception of a failed check
     * @param locale the locale of the messages
     * @return the problem detail
     * @throws IllegalArgumentException if an argument is null
     */
    public ProblemDetail of(FailureCarrier exception, Locale locale) {
        if (exception == null || locale == null) {
            throw new IllegalArgumentException("exception and locale must not be null");
        }
        ProblemDetail problem = ProblemDetail.forStatus(status);
        if (exception instanceof ViolationsException violations) {
            List<Failure> failures = violations.failures();
            String summary = messages.lookup(VIOLATIONS_CODE, new Object[] {failures.size()}, locale);
            problem.setDetail(summary != null ? summary
                    : failures.size() + (failures.size() == 1 ? " check failed" : " checks failed"));
            List<Map<String, Object>> list = new ArrayList<>(failures.size());
            for (Failure failure : failures) {
                Map<String, Object> entry = new LinkedHashMap<>();
                putIfPresent(entry, "code", failure.code());
                putIfPresent(entry, "description", failure.description());
                entry.put("message", messages.message(failure, locale));
                list.add(entry);
            }
            problem.setProperty("violations", list);
            return problem;
        }
        Failure failure = exception.failure();
        problem.setDetail(messages.message(failure, locale));
        if (failure.code() != null) {
            problem.setProperty("code", failure.code());
        }
        if (failure.description() != null) {
            problem.setProperty("description", failure.description());
        }
        return problem;
    }

    private static void putIfPresent(Map<String, Object> map, String key, @Nullable String value) {
        if (value != null) {
            map.put(key, value);
        }
    }
}
