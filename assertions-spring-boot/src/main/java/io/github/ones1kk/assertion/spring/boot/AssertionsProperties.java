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

import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * The application properties under {@code assertions}.
 *
 * <pre>
 * assertions.values=masked          # shown | masked; unset keeps the default (shown, or a discovered configuration)
 * assertions.web.enabled=true       # map failed checks to ProblemDetail responses; off by default
 * assertions.web.status=422         # the status of those responses; 400 by default
 * </pre>
 *
 * @param values how failure messages show values: shown or masked; unset leaves the process default alone
 * @param web the Spring MVC settings
 */
@ConfigurationProperties("assertions")
public record AssertionsProperties(@Nullable Values values, @DefaultValue Web web) {

    /** How failure messages show values. */
    public enum Values {
        /** Values are shown: {@code Representation.standard()}. */
        SHOWN,
        /** Every value is shown as its type, {@code <String>}: {@code Representation.masked()}. */
        MASKED,
    }

    /**
     * The Spring MVC settings, {@code assertions.web.*}.
     *
     * @param enabled whether a failed check that reaches Spring MVC becomes a ProblemDetail response
     * @param status the HTTP status of those responses, from 400 to 599
     */
    public record Web(boolean enabled, @DefaultValue("400") int status) {

        /**
         * Creates the settings.
         *
         * @param enabled whether a failed check becomes a {@code ProblemDetail} response
         * @param status the HTTP status of those responses
         * @throws IllegalArgumentException if {@code status} is not from 400 to 599
         */
        public Web {
            if (status < 400 || status > 599) {
                throw new IllegalArgumentException("assertions.web.status must be from 400 to 599 but was " + status);
            }
        }
    }
}
