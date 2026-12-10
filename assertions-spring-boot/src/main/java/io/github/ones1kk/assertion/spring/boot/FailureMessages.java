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
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

/**
 * Failure messages for end users, looked up by error code in the application's {@link MessageSource}.
 *
 * <p>A failure with a code ({@code withCode(...)}, or the default code of a domain check such as
 * {@code korea.resident-registration-number.birth-date}) is resolved as that message code with two arguments:
 * {@code {0}} the description of the chain ({@code as(...)}), {@code {1}} the value as the failure shows it (masked
 * where the check masks it). Either is the empty string when absent.
 *
 * <pre>
 * # messages_ko.properties
 * order.amount.positive={0}은(는) 0보다 커야 합니다.
 * korea.resident-registration-number.birth-date=주민등록번호의 생년월일이 올바르지 않습니다.
 * </pre>
 *
 * <p>A failure without a code, or with a code the message source does not have, keeps the library's English message,
 * which is also what goes to logs.
 */
public final class FailureMessages {

    private final MessageSource messageSource;

    /**
     * Creates the lookup. The auto-configuration creates one on the application context.
     *
     * @param messageSource the message source; the application context itself is one
     * @throws IllegalArgumentException if {@code messageSource} is null
     */
    public FailureMessages(MessageSource messageSource) {
        if (messageSource == null) {
            throw new IllegalArgumentException("messageSource must not be null");
        }
        this.messageSource = messageSource;
    }

    /**
     * Returns the message for {@code failure} in {@code locale}.
     *
     * @param failure the failure
     * @param locale the locale
     * @return the resolved message, or the library's message
     * @throws IllegalArgumentException if {@code failure} or {@code locale} is null
     */
    public String message(Failure failure, Locale locale) {
        if (failure == null) {
            throw new IllegalArgumentException("failure must not be null");
        }
        if (locale == null) {
            throw new IllegalArgumentException("locale must not be null");
        }
        String code = failure.code();
        if (code == null) {
            return failure.message();
        }
        String resolved = lookup(code, new Object[] {orEmpty(failure.description()), shownValue(failure)}, locale);
        return resolved != null ? resolved : failure.message();
    }

    /**
     * Returns the message for {@code failure} in the locale of the current thread ({@link LocaleContextHolder}: the
     * request's locale in Spring MVC).
     *
     * @param failure the failure
     * @return the resolved message, or the library's message
     * @throws IllegalArgumentException if {@code failure} is null
     */
    public String message(Failure failure) {
        return message(failure, LocaleContextHolder.getLocale());
    }

    // null when the message source has no such code; the library's message is never parsed as a MessageFormat pattern
    @Nullable String lookup(String code, Object[] args, Locale locale) {
        return messageSource.getMessage(code, args, null, locale);
    }

    private static String shownValue(Failure failure) {
        for (Failure.Detail detail : failure.details()) {
            if (detail.label().equals("but was")) {
                return orEmpty(detail.value());
            }
        }
        return "";
    }

    private static String orEmpty(@Nullable String text) {
        return text == null ? "" : text;
    }
}
