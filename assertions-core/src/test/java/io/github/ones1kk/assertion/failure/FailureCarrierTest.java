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

import static io.github.ones1kk.assertion.Asserts.that;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class FailureCarrierTest {

    /** The base exception of an application, which its own exceptions must extend. */
    static class BusinessException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        BusinessException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static final class OrderException extends BusinessException implements FailureCarrier {

        private static final long serialVersionUID = 1L;

        private final Failure failure;

        OrderException(Failure failure, Throwable cause) {
            super(failure.message(), cause);
            this.failure = failure;
        }

        @Override
        public Failure failure() {
            return failure;
        }
    }

    static final class InvalidOrderException extends AssertException {

        private static final long serialVersionUID = 1L;

        InvalidOrderException(Failure failure) {
            super(failure);
        }
    }

    @AfterEach
    void reset() {
        Asserts.resetDefaults();
    }

    @Test
    void anApplicationExceptionCarriesTheFailure() {
        OrderException e = assertThrows(OrderException.class,
                () -> that(-5L).as("total").withExceptionFactory(OrderException::new).isPositive());
        assertEquals("total", e.failure().description());
        assertEquals(new Failure.Detail("but was", "-5L"), e.failure().details().get(1));
        assertEquals(e.getMessage(), e.failure().message());
        assertInstanceOf(BusinessException.class, e);
    }

    @Test
    void theProcessDefaultCanCreateIt() {
        Asserts.setDefaultExceptionFactory(OrderException::new);
        FailureCarrier e = assertThrows(OrderException.class, () -> that("").isNotEmpty());
        assertEquals("expected not to be empty\nbut was: \"\"", e.failure().message());
    }

    @Test
    void assertExceptionCanBeExtendedWithTheFailureOnly() {
        Asserts.setDefaultExceptionFactory((failure, cause) -> new InvalidOrderException(failure));
        InvalidOrderException e = assertThrows(InvalidOrderException.class, () -> that(1).isZero());
        assertNull(e.getCause());
        assertEquals("expected to be zero\nbut was: 1", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new AssertException(null));
    }

    @Test
    void theLibraryExceptionsAreCarriers() {
        Failure failure = new Failure("c", null, "m", List.of());
        assertSame(failure, ((FailureCarrier) new AssertException(failure)).failure());
        FailureCarrier violations = new ViolationsException(List.of(failure));
        assertEquals("1 check failed\n1) m", violations.failure().message());
    }

    @Test
    void aNestedCarrierKeepsItsFailureWhenCollected() {
        Violations violations = Asserts.collect(v -> v.that("order").satisfies(
                o -> that(o).withExceptionFactory(OrderException::new).as("name").isEqualTo("x")));
        assertEquals(1, violations.list().size());
        Failure failure = violations.list().get(0);
        assertEquals("name", failure.description());
        assertEquals(new Failure.Detail("expected", "\"x\""), failure.details().get(0));
    }

    @Test
    void aNestedCarrierIsRethrownUnchanged() {
        IOException io = new IOException("disk");
        OrderException e = assertThrows(OrderException.class, () -> that("order").satisfies(
                o -> that(io).withExceptionFactory(OrderException::new).hasMessage("net")));
        assertSame(io, e.getCause());
    }

    @Test
    void aNestedExceptionWithoutAFailureIsOneStatement() {
        Violations violations = Asserts.collect(v -> v.that("order").satisfies(
                o -> that(o).withException(IllegalStateException::new).isEqualTo("x")));
        Failure failure = violations.list().get(0);
        assertEquals(List.of(new Failure.Detail(failure.message(), null)), failure.details());
    }
}
