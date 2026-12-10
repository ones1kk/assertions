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

import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;

/**
 * Auto-configuration for assertions, registered in
 * {@code META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports}.
 *
 * <ul>
 *   <li>{@link AssertionsDefaults}: applies {@code assertions.values} and the application's {@code Representation},
 *   {@code MessageFormatter} and {@code ExceptionFactory} beans as the process defaults.</li>
 *   <li>{@link FailureMessages}: messages by error code from the application context's message source.</li>
 *   <li>With {@code assertions.web.enabled=true} in a Spring MVC application: {@link FailureProblemDetails} and
 *   {@link AssertExceptionHandler}.</li>
 * </ul>
 *
 * <p>Each bean except {@code AssertionsDefaults} backs off when the application defines its own.
 */
@AutoConfiguration
@EnableConfigurationProperties(AssertionsProperties.class)
public final class AssertionsAutoConfiguration {

    /** Creates the auto-configuration; Spring Boot does this. */
    public AssertionsAutoConfiguration() {
    }

    @Bean
    AssertionsDefaults assertionsDefaults(AssertionsProperties properties,
                                          ObjectProvider<Representation> representation,
                                          ObjectProvider<MessageFormatter> formatter,
                                          ObjectProvider<ExceptionFactory> exceptionFactory) {
        return new AssertionsDefaults(properties, representation.getIfUnique(), formatter.getIfUnique(),
                exceptionFactory.getIfUnique());
    }

    @Bean
    @ConditionalOnMissingBean
    FailureMessages assertionsFailureMessages(ApplicationContext context) {
        // the context delegates to its "messageSource" bean, whatever other MessageSource beans exist
        return new FailureMessages(context);
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass(name = {
        "org.springframework.web.servlet.DispatcherServlet", "org.springframework.http.ProblemDetail",
    })
    @ConditionalOnProperty(prefix = "assertions.web", name = "enabled", havingValue = "true")
    static class WebConfiguration {

        @Bean
        @ConditionalOnMissingBean
        FailureProblemDetails assertionsFailureProblemDetails(FailureMessages messages,
                                                              AssertionsProperties properties) {
            return new FailureProblemDetails(messages, HttpStatusCode.valueOf(properties.web().status()));
        }

        @Bean
        @ConditionalOnMissingBean
        AssertExceptionHandler assertExceptionHandler(FailureProblemDetails problemDetails) {
            return new AssertExceptionHandler(problemDetails);
        }
    }
}
