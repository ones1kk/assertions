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

import static io.github.ones1kk.assertion.Asserts.that;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.StaticMessageSource;

class AssertionsAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AssertionsAutoConfiguration.class));

    private final WebApplicationContextRunner webRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AssertionsAutoConfiguration.class));

    @AfterEach
    void reset() {
        Asserts.resetDefaults();
    }

    private static String failureOf(Runnable check) {
        return assertThrows(RuntimeException.class, check::run).getMessage();
    }

    @Test
    void registeredForSpringBoot() {
        assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()).getCandidates())
                .contains(AssertionsAutoConfiguration.class.getName());
    }

    @Test
    void defaultsAreLeftAloneWithoutProperties() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(AssertionsDefaults.class).hasSingleBean(FailureMessages.class)
                    .doesNotHaveBean(AssertExceptionHandler.class).doesNotHaveBean(FailureProblemDetails.class);
            assertEquals("expected: \"b\"\nbut was : \"a\"", failureOf(() -> that("a").isEqualTo("b")));
        });
    }

    @Test
    void maskedValuesWhileTheContextRuns() {
        runner.withPropertyValues("assertions.values=masked").run(context ->
                assertEquals("expected not to be blank\nbut was: <String>", failureOf(() -> that(" ").isNotBlank())));
        // closing the context removes the defaults it applied
        assertEquals("expected not to be blank\nbut was: \" \"", failureOf(() -> that(" ").isNotBlank()));
    }

    @Test
    void shownValuesReplaceAMaskedDefaultSetInCode() {
        Asserts.setDefaultRepresentation(Representation.masked());
        runner.withPropertyValues("assertions.values=shown").run(context ->
                assertEquals("expected: \"b\"\nbut was : \"a\"", failureOf(() -> that("a").isEqualTo("b"))));
    }

    @Test
    void beansOfTheApplicationBecomeTheDefaults() {
        runner.withUserConfiguration(CustomDefaults.class).withPropertyValues("assertions.values=masked")
                .run(context -> {
                    IllegalStateException e = assertThrows(IllegalStateException.class,
                            () -> that("a").isEqualTo("b"));
                    // the Representation bean wins over assertions.values
                    assertEquals("FORMATTED expected: [b]", e.getMessage());
                });
        assertThrows(AssertException.class, () -> that("a").isEqualTo("b"));
    }

    @Test
    void webSupportIsOptIn() {
        webRunner.run(context -> assertThat(context).doesNotHaveBean(AssertExceptionHandler.class));
        webRunner.withPropertyValues("assertions.web.enabled=true").run(context ->
                assertThat(context).hasSingleBean(AssertExceptionHandler.class)
                        .hasSingleBean(FailureProblemDetails.class));
        // not a web application
        runner.withPropertyValues("assertions.web.enabled=true")
                .run(context -> assertThat(context).doesNotHaveBean(AssertExceptionHandler.class));
    }

    @Test
    void applicationBeansReplaceTheModulesBeans() {
        webRunner.withUserConfiguration(OwnMessages.class).withPropertyValues("assertions.web.enabled=true")
                .run(context -> assertThat(context.getBean(FailureMessages.class))
                        .isSameAs(context.getBean(OwnMessages.class).messages));
    }

    @Test
    void anInvalidStatusStopsTheContext() {
        webRunner.withPropertyValues("assertions.web.enabled=true", "assertions.web.status=200").run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).rootCause()
                    .hasMessage("assertions.web.status must be from 400 to 599 but was 200");
        });
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomDefaults {

        @Bean
        Representation representation() {
            return Representation.standard().withType(String.class, s -> "[" + s + "]");
        }

        @Bean
        MessageFormatter formatter() {
            return (description, facts, representation) -> "FORMATTED " + facts.get(0).label() + ": "
                    + facts.get(0).valueText(representation);
        }

        @Bean
        ExceptionFactory exceptionFactory() {
            return ExceptionFactory.ofMessage(IllegalStateException::new);
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class OwnMessages {

        final FailureMessages messages = new FailureMessages(new StaticMessageSource());

        @Bean
        FailureMessages failureMessages() {
            return messages;
        }
    }
}
