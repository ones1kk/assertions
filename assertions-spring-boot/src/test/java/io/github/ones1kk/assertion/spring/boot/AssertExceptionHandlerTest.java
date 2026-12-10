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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.FailureCarrier;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.json.JsonMapper;

class AssertExceptionHandlerTest {

    private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AssertionsAutoConfiguration.class))
            .withUserConfiguration(WebConfig.class)
            .withPropertyValues("assertions.web.enabled=true");

    private final JsonMapper json = JsonMapper.builder().build();

    @AfterEach
    void reset() {
        Asserts.resetDefaults();
    }

    private Map<?, ?> problem(MockMvc mvc, String path, String language, int status) throws Exception {
        MvcResult result = mvc.perform(get(path).header("Accept-Language", language)).andReturn();
        assertEquals(status, result.getResponse().getStatus());
        assertEquals("application/problem+json", result.getResponse().getContentType());
        return json.readValue(result.getResponse().getContentAsByteArray(), Map.class);
    }

    @Test
    void aFailedCheckBecomesAProblemDetail() {
        runner.run(context -> {
            MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
            assertEquals(Map.of(
                    "title", "Bad Request",
                    "status", 400,
                    "detail", "주문 금액은 0보다 커야 합니다.",
                    "code", "order.amount.positive",
                    "description", "amount"), problem(mvc, "/orders/-1", "ko", 400));
            assertEquals("amount must be positive", problem(mvc, "/orders/-1", "en", 400).get("detail"));
            assertEquals(200, mvc.perform(get("/orders/1")).andReturn().getResponse().getStatus());
        });
    }

    @Test
    void withoutACodeTheLibraryMessageIsTheDetail() {
        runner.run(context -> {
            MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
            Map<?, ?> body = problem(mvc, "/plain", "ko", 400);
            assertEquals("expected not to be blank\nbut was: \" \"", body.get("detail"));
            assertEquals(false, body.containsKey("code"));
            assertEquals(false, body.containsKey("description"));
        });
    }

    @Test
    void violationsBecomeAnArray() {
        runner.run(context -> {
            MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
            Map<?, ?> body = problem(mvc, "/signup?name=&age=200", "ko", 400);
            assertEquals("2개 항목이 올바르지 않습니다.", body.get("detail"));
            assertEquals(List.of(
                    Map.of("code", "signup.name", "description", "name", "message", "이름을 입력하세요."),
                    Map.of("description", "age", "message",
                            "[age]\nexpected to be between: 0 and 150 (inclusive)\nbut was               : 200")),
                    body.get("violations"));
            assertEquals("2 checks failed", problem(mvc, "/signup?name=&age=200", "en", 400).get("detail"));
        });
    }

    @Test
    void theStatusIsConfigurable() {
        runner.withPropertyValues("assertions.web.status=422").run(context -> {
            MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
            assertEquals("Unprocessable Content", problem(mvc, "/orders/-1", "en", 422).get("title"));
        });
    }

    @Test
    void otherExceptionsAreNotHandled() {
        runner.run(context -> {
            MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
            Exception e = assertThrows(Exception.class, () -> mvc.perform(get("/state")));
            assertEquals(IllegalStateException.class, e.getCause().getClass());
        });
    }

    @Test
    void applicationExceptionsThatCarryAFailureCanUseTheMapper() {
        FailureProblemDetails details = new FailureProblemDetails(new FailureMessages(new StaticMessageSource()),
                HttpStatusCode.valueOf(409));
        OrderException e = assertThrows(OrderException.class,
                () -> that(0).withCode("order.empty").withExceptionFactory(OrderException::new).isPositive());
        ProblemDetail problem = details.of(e, Locale.ROOT);
        assertEquals(409, problem.getStatus());
        assertEquals("expected to be positive\nbut was: 0", problem.getDetail());
        assertEquals(Map.of("code", "order.empty"), problem.getProperties());
        assertThrows(IllegalArgumentException.class, () -> details.of(null, Locale.ROOT));
        assertThrows(IllegalArgumentException.class, () -> new FailureProblemDetails(null, null));
        assertThrows(IllegalArgumentException.class, () -> new AssertExceptionHandler(null));
    }

    @Test
    void oneViolationIsOneCheck() {
        FailureProblemDetails details = new FailureProblemDetails(new FailureMessages(new StaticMessageSource()),
                HttpStatusCode.valueOf(400));
        AssertException e = assertThrows(AssertException.class, () -> Asserts.checkAll(v -> v.that(-1).isPositive()));
        assertEquals("1 check failed", details.of(e, Locale.ROOT).getDetail());
    }

    static final class OrderException extends RuntimeException implements FailureCarrier {

        private static final long serialVersionUID = 1L;

        private final transient Failure failure;

        OrderException(Failure failure, Throwable cause) {
            super(failure.message(), cause);
            this.failure = failure;
        }

        @Override
        public Failure failure() {
            return failure;
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebMvc
    static class WebConfig {

        @Bean
        OrderController orderController() {
            return new OrderController();
        }

        @Bean
        StaticMessageSource messageSource() {
            StaticMessageSource source = new StaticMessageSource();
            source.addMessage("order.amount.positive", Locale.KOREAN, "주문 금액은 0보다 커야 합니다.");
            source.addMessage("order.amount.positive", Locale.ENGLISH, "{0} must be positive");
            source.addMessage("signup.name", Locale.KOREAN, "이름을 입력하세요.");
            source.addMessage("assertions.violations", Locale.KOREAN, "{0}개 항목이 올바르지 않습니다.");
            return source;
        }
    }

    @RestController
    static class OrderController {

        @GetMapping("/orders/{amount}")
        String order(@PathVariable("amount") long amount) {
            that(amount).as("amount").withCode("order.amount.positive").isPositive();
            return "ok";
        }

        @GetMapping("/plain")
        String plain() {
            that(" ").isNotBlank();
            return "ok";
        }

        @GetMapping("/signup")
        String signup(@RequestParam("name") String name, @RequestParam("age") int age) {
            Asserts.checkAll(v -> {
                v.that(name).as("name").withCode("signup.name").isNotBlank();
                v.that(age).as("age").isBetween(0, 150);
            });
            return "ok";
        }

        @GetMapping("/state")
        String state() {
            that(1).withException(IllegalStateException::new).isNegative();
            return "ok";
        }
    }
}
