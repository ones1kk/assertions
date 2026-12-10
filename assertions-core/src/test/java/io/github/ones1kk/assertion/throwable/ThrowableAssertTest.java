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
package io.github.ones1kk.assertion.throwable;

import static io.github.ones1kk.assertion.Asserts.catchThrowable;
import static io.github.ones1kk.assertion.Asserts.catchThrowableOfType;
import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.Asserts.thatCode;
import static io.github.ones1kk.assertion.Asserts.thatThrownBy;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;
import static io.github.ones1kk.assertion.testing.TestSupport.assertThrowsFailure;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class ThrowableAssertTest {

    private static final IllegalStateException NULL = null;

    private static IllegalStateException wrapped() {
        return new IllegalStateException("outer", new UncheckedIOException("mid", new IOException("root")));
    }

    @Test
    void thatThrownByWithCheckedException() {
        thatThrownBy(() -> {
            throw new IOException("disk");
        }).isInstanceOf(IOException.class).hasMessage("disk").hasNoCause().hasNoSuppressedExceptions();
    }

    @Test
    void nothingThrown() {
        assertThrowsFailure("""
                expected code to throw an exception
                but nothing was thrown""", () -> thatThrownBy(() -> { }).hasMessage("x"));
        assertUsageError("code must not be null", () -> thatThrownBy(null));
    }

    @Test
    void messages() {
        IllegalStateException e = new IllegalStateException("disk full");
        that(e).hasMessage("disk full").hasMessageContaining("full").hasMessageNotContaining("cpu").hasMessageStartingWith("disk")
                .hasMessageEndingWith("full").hasMessageMatching("d.*l").hasMessageMatching(Pattern.compile("disk \\w+"));
        that(new IllegalStateException()).hasMessage(null);
        AssertException failure = assertFails("""
                expected message: "x"
                actual message  : "disk full"
                but was         : java.lang.IllegalStateException: disk full""", h -> h.on(that(new IllegalStateException("disk full"))).hasMessage("x"));
        assertEquals(new Failure.Detail("expected message", "\"x\""), failure.failure().details().get(0));
        assertEquals(new Failure.Detail("actual message", "\"disk full\""), failure.failure().details().get(1));
        assertEquals(IllegalStateException.class, failure.getCause().getClass());
        assertFails("""
                expected message to contain: "cpu"
                actual message             : "disk full"
                but was                    : java.lang.IllegalStateException: disk full""", h -> h.on(that(new IllegalStateException("disk full"))).hasMessageContaining("cpu"));
        assertFails("""
                expected message to contain: "cpu"
                actual message             : null
                but was                    : java.lang.IllegalStateException""", h -> h.on(that(new IllegalStateException())).hasMessageContaining("cpu"));
        assertFails("""
                expected message not to contain: "cpu"
                actual message                 : null
                but was                        : java.lang.IllegalStateException""", h -> h.on(that(new IllegalStateException())).hasMessageNotContaining("cpu"));
        assertFails("""
                expected message not to contain: "disk"
                actual message                 : "disk full"
                but was                        : java.lang.IllegalStateException: disk full""", h -> h.on(that(new IllegalStateException("disk full"))).hasMessageNotContaining("disk"));
        assertFails("""
                expected message to start with: "full"
                actual message                : "disk full"
                but was                       : java.lang.IllegalStateException: disk full""", h -> h.on(that(new IllegalStateException("disk full"))).hasMessageStartingWith("full"));
        assertFails("""
                expected message to end with: "disk"
                actual message              : "disk full"
                but was                     : java.lang.IllegalStateException: disk full""", h -> h.on(that(new IllegalStateException("disk full"))).hasMessageEndingWith("disk"));
        assertFails("""
                expected message to match: "d"
                actual message           : "disk full"
                but was                  : java.lang.IllegalStateException: disk full""", h -> h.on(that(new IllegalStateException("disk full"))).hasMessageMatching("d"));
        assertFails("""
                expected message: "x"
                but was         : null""", h -> h.on(that(NULL)).hasMessage("x"));
        assertUsageError("value must not be null", () -> that(NULL).hasMessageContaining(null));
        assertUsageError("value must not be null", () -> that(e).hasMessageNotContaining(null));
        assertUsageError("prefix must not be null", () -> that(e).hasMessageStartingWith(null));
        assertUsageError("suffix must not be null", () -> that(e).hasMessageEndingWith(null));
        assertUsageError("regex must not be null", () -> that(e).hasMessageMatching((String) null));
        assertUsageError("pattern must not be null", () -> that(e).hasMessageMatching((Pattern) null));
    }

    @Test
    void causes() {
        that(wrapped()).hasCauseInstanceOf(RuntimeException.class).hasCauseExactlyInstanceOf(UncheckedIOException.class)
                .hasRootCauseInstanceOf(IOException.class).hasRootCauseMessage("root");
        assertFails("""
                expected to have no cause
                actual cause: java.io.UncheckedIOException: mid
                but was     : java.lang.IllegalStateException: outer""", h -> h.on(that(wrapped())).hasNoCause());
        assertFails("""
                expected cause to be an instance of: java.lang.IllegalArgumentException
                actual cause                       : java.io.UncheckedIOException: mid
                but was                            : java.lang.IllegalStateException: outer""", h -> h.on(that(wrapped())).hasCauseInstanceOf(IllegalArgumentException.class));
        assertFails("""
                expected cause to be an instance of: java.lang.IllegalArgumentException
                actual cause                       : none
                but was                            : java.lang.IllegalStateException: x""", h -> h.on(that(new IllegalStateException("x"))).hasCauseInstanceOf(IllegalArgumentException.class));
        assertFails("""
                expected cause to be exactly an instance of: java.lang.RuntimeException
                actual cause                               : java.io.UncheckedIOException: mid
                but was                                    : java.lang.IllegalStateException: outer""", h -> h.on(that(wrapped())).hasCauseExactlyInstanceOf(RuntimeException.class));
        assertFails("""
                expected root cause to be an instance of: java.lang.IllegalStateException
                actual root cause                       : java.io.IOException: root
                but was                                 : java.lang.IllegalStateException: outer""", h -> h.on(that(wrapped())).hasRootCauseInstanceOf(IllegalStateException.class));
        assertFails("""
                expected root cause to be an instance of: java.lang.IllegalStateException
                actual root cause                       : none
                but was                                 : java.lang.IllegalStateException: x""", h -> h.on(that(new IllegalStateException("x"))).hasRootCauseInstanceOf(IllegalStateException.class));
        assertFails("""
                expected root cause message: "x"
                actual root cause message  : "root"
                but was                    : java.lang.IllegalStateException: outer""", h -> h.on(that(wrapped())).hasRootCauseMessage("x"));
        assertFails("""
                expected root cause message: "x"
                actual root cause          : none
                but was                    : java.lang.IllegalStateException: x""", h -> h.on(that(new IllegalStateException("x"))).hasRootCauseMessage("x"));
        assertUsageError("type must not be null", () -> that(NULL).hasCauseInstanceOf(null));
        assertUsageError("type must not be null", () -> that(wrapped()).hasCauseExactlyInstanceOf(null));
        assertUsageError("type must not be null", () -> that(wrapped()).hasRootCauseInstanceOf(null));
    }

    @Test
    void selfReferentialCauseChainTerminates() {
        RuntimeException a = new RuntimeException("a");
        RuntimeException b = new RuntimeException("b", a);
        a.initCause(b);
        that(b).hasRootCauseMessage("a").rootCause().hasMessage("a");
    }

    @Test
    void suppressed() {
        IllegalStateException e = new IllegalStateException("x");
        e.addSuppressed(new IOException("s"));
        assertFails("""
                expected to have no suppressed exceptions
                suppressed: [java.io.IOException: s]
                but was   : java.lang.IllegalStateException: x""", h -> h.on(that(e)).hasNoSuppressedExceptions());
    }

    @Test
    void doesNotThrowAnyException() {
        thatCode(() -> { }).doesNotThrowAnyException();
        AssertException e = assertThrowsFailure("""
                expected no exception to be thrown
                but was: java.lang.IllegalStateException: boom""", () -> thatCode(() -> {
                    throw new IllegalStateException("boom");
                }).doesNotThrowAnyException());
        assertEquals("boom", e.getCause().getMessage());
        assertFails("""
                expected no exception to be thrown
                but was: java.lang.IllegalStateException: x""", h -> h.on(that(new IllegalStateException("x"))).doesNotThrowAnyException());
        assertUsageError("code must not be null", () -> thatCode(null));
    }

    @Test
    void navigation() {
        that(wrapped()).cause().hasMessage("mid").cause().hasMessage("root");
        that(wrapped()).rootCause().isInstanceOf(IOException.class);
        that(wrapped()).message().startsWith("out");
        that(new IllegalStateException()).message().isNull();
        assertFails("""
                expected to have a cause
                but was: java.lang.IllegalStateException: x""", h -> h.on(that(new IllegalStateException("x"))).cause().hasMessage("y"));
        assertFails("""
                expected to have a cause
                but was: java.lang.IllegalStateException: x""", h -> h.on(that(new IllegalStateException("x"))).rootCause().hasMessage("y"));
        assertFails("""
                expected not to be null
                but was: null""", h -> h.on(that(NULL)).message().isEmpty());
        assertFails("""
                expected to start with: "x"
                but was               : "outer\"""", h -> h.on(that(wrapped())).message().startsWith("x"));
    }

    @Test
    void catchThrowableVariants() {
        IllegalStateException thrown = new IllegalStateException("x");
        assertSame(thrown, catchThrowable(() -> {
            throw thrown;
        }));
        assertNull(catchThrowable(() -> { }));
        assertUsageError("code must not be null", () -> catchThrowable(null));
        assertSame(thrown, catchThrowableOfType(RuntimeException.class, () -> {
            throw thrown;
        }));
        assertNull(catchThrowableOfType(RuntimeException.class, () -> { }));
        AssertException e = assertThrowsFailure("""
                expected thrown exception to be an instance of: java.io.IOException
                but was                                       : java.lang.IllegalStateException: x""", () -> catchThrowableOfType(IOException.class, () -> {
                    throw thrown;
                }));
        assertSame(thrown, e.getCause());
        assertUsageError("type must not be null", () -> catchThrowableOfType(null, () -> { }));
        assertUsageError("code must not be null", () -> catchThrowableOfType(IOException.class, null));
    }
}
