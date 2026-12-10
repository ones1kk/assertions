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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ExceptionFactoryTest {

    /** An application exception that keeps the failure. */
    static final class ValidationException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        final Failure failure;

        ValidationException(Failure failure, Throwable cause) {
            super(failure.message(), cause);
            this.failure = failure;
        }
    }

    @AfterEach
    void reset() {
        Asserts.resetDefaults();
    }

    @Test
    void failureIsAnAssertExceptionByDefault() {
        AssertException e = assertThrows(AssertException.class, () -> that(5).as("amount").isNegative());
        assertEquals("[amount]\nexpected to be negative\nbut was: 5", e.getMessage());
        assertEquals(new Failure(null, "amount", e.getMessage(),
                List.of(new Failure.Detail("expected to be negative", null), new Failure.Detail("but was", "5"))), e.failure());
        assertNull(e.getCause());
    }

    @Test
    void withExceptionThrowsTheGivenTypeWithTheMessage() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> that(5).withException(IllegalStateException::new).isNegative());
        assertEquals("expected to be negative\nbut was: 5", e.getMessage());
        IllegalArgumentException withCause = assertThrows(IllegalArgumentException.class,
                () -> that(new IOException("disk")).withException(IllegalArgumentException::new).hasMessage("net"));
        assertSame(IOException.class, withCause.getCause().getClass());
    }

    @Test
    void withExceptionFactoryReceivesTheFailureAndTheCause() {
        IOException io = new IOException("disk");
        ValidationException e = assertThrows(ValidationException.class,
                () -> that(io).withExceptionFactory(ValidationException::new).hasMessage("net"));
        assertSame(io, e.getCause());
        assertEquals(new Failure.Detail("expected message", "\"net\""), e.failure.details().get(0));
    }

    @Test
    void derivedAssertsInheritTheFactory() {
        assertThrows(IllegalStateException.class,
                () -> that(List.of("a")).withException(IllegalStateException::new).first().isEqualTo("b"));
        assertThrows(IllegalStateException.class,
                () -> that(List.<String>of()).withException(IllegalStateException::new).first().isEqualTo("b"));
    }

    @Test
    void processDefaultAppliesToChainsWithoutTheirOwn() {
        Asserts.setDefaultExceptionFactory(ExceptionFactory.ofMessage(IllegalStateException::new));
        assertThrows(IllegalStateException.class, () -> that(5).isNegative());
        assertThrows(IllegalArgumentException.class, () -> that(5).withException(IllegalArgumentException::new).isNegative());
        IllegalStateException failed = assertThrows(IllegalStateException.class, () -> Asserts.fail("no {}", "way"));
        assertEquals("no way", failed.getMessage());
        IllegalStateException wrongType = assertThrows(IllegalStateException.class,
                () -> Asserts.catchThrowableOfType(IOException.class, () -> {
                    throw new IllegalArgumentException("x");
                }));
        assertSame(IllegalArgumentException.class, wrongType.getCause().getClass());
        Asserts.resetDefaults();
        assertThrows(AssertException.class, () -> that(5).isNegative());
    }

    @Test
    void nestedChainWithAnotherExceptionTypeIsANestedFailure() {
        AssertException e = assertThrows(AssertException.class, () -> that(List.of("", "b"))
                .allSatisfy(s -> that(s).withException(IllegalStateException::new).isBlank()));
        assertEquals("""
                expected all elements to satisfy the given requirements
                element [1]: "b"
                  expected to be blank
                  but was: "b"
                but was    : ["", "b"]""", e.getMessage());
    }

    @Test
    void nestedFailureWithoutDescriptionPassesThroughUnchanged() {
        IllegalStateException[] inner = new IllegalStateException[1];
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> that("a").satisfies(s -> {
            try {
                that(s).withException(IllegalStateException::new).isEmpty();
            } catch (IllegalStateException thrown) {
                inner[0] = thrown;
                throw thrown;
            }
        }));
        assertSame(inner[0], e);
        AssertException described = assertThrows(AssertException.class,
                () -> that("a").as("name").satisfies(s -> that(s).withException(IllegalStateException::new).isEmpty()));
        assertEquals("[name]\nexpected to be empty\nbut was: \"a\"", described.getMessage());
        assertSame(IllegalStateException.class, described.getCause().getClass());
    }

    @Test
    void aBugInARequirementPropagates() {
        NullPointerException bug = new NullPointerException("bug");
        assertSame(bug, assertThrows(NullPointerException.class, () -> that(List.of("a")).allSatisfy(s -> {
            throw bug;
        })));
        IllegalStateException rethrown = new IllegalStateException("not a failure of this library");
        assertSame(rethrown, assertThrows(IllegalStateException.class, () -> that("a").satisfies(s -> {
            throw rethrown;
        })));
    }

    @Test
    void assertExceptionIsSerializable() throws Exception {
        AssertException e = assertThrows(AssertException.class, () -> that("a").as("name").isEmpty());
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(e);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            AssertException copy = (AssertException) in.readObject();
            assertEquals(e.getMessage(), copy.getMessage());
            assertEquals(e.failure(), copy.failure());
        }
    }

    @Test
    void usageErrors() {
        assertEquals("factory must not be null",
                assertThrows(IllegalArgumentException.class, () -> that(1).withExceptionFactory(null)).getMessage());
        assertEquals("constructor must not be null",
                assertThrows(IllegalArgumentException.class, () -> that(1).withException(null)).getMessage());
        assertEquals("constructor must not be null",
                assertThrows(IllegalArgumentException.class, () -> ExceptionFactory.ofMessage(null)).getMessage());
        assertEquals("factory must not be null",
                assertThrows(IllegalArgumentException.class, () -> Asserts.setDefaultExceptionFactory(null)).getMessage());
        assertEquals("failure must not be null",
                assertThrows(IllegalArgumentException.class, () -> new AssertException(null, null)).getMessage());
        assertEquals("message must not be null",
                assertThrows(IllegalArgumentException.class, () -> new Failure(null, null, null, List.of())).getMessage());
        assertEquals("details must not be null or contain null",
                assertThrows(IllegalArgumentException.class, () -> new Failure(null, null, "m", null)).getMessage());
        assertEquals("details must not be null or contain null", assertThrows(IllegalArgumentException.class,
                () -> new Failure(null, null, "m", Arrays.asList((Failure.Detail) null))).getMessage());
        assertEquals("label must not be null",
                assertThrows(IllegalArgumentException.class, () -> new Failure.Detail(null, "v")).getMessage());
        IllegalStateException nullException = assertThrows(IllegalStateException.class,
                () -> that(1).withException(m -> null).isZero());
        assertEquals("the exception constructor returned null", nullException.getMessage());
        IllegalStateException nullFromFactory = assertThrows(IllegalStateException.class,
                () -> that(1).withExceptionFactory((f, c) -> null).isZero());
        assertEquals("the exception factory returned null", nullFromFactory.getMessage());
    }
}
