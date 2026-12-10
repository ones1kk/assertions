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
package io.github.ones1kk.assertion.testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.core.ThrowingRunnable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.opentest4j.AssertionFailedError;

/** Runs every failing chain twice: once with the throwing handler, once with a collecting one. */
public final class TestSupport {

    @FunctionalInterface
    public interface Check {
        void run(Seam seam) throws Throwable;
    }

    private TestSupport() {
    }

    public static AssertionFailedError assertFails(String expectedMessage, Check chain) {
        AssertionFailedError error = thrown(chain);
        assertEquals(expectedMessage, error.getMessage());
        assertEquals(expectedMessage, collected(chain).getMessage());
        return error;
    }

    public static AssertionFailedError assertFailsMatching(String regex, Check chain) {
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
        AssertionFailedError error = thrown(chain);
        assertTrue(pattern.matcher(error.getMessage()).matches(), () -> "message does not match:\n" + error.getMessage());
        String other = collected(chain).getMessage();
        assertTrue(pattern.matcher(other).matches(), () -> "collected message does not match:\n" + other);
        return error;
    }

    public static AssertionFailedError assertThrowsFailure(String expectedMessage, ThrowingRunnable code) {
        Throwable t = Asserts.catchThrowable(code);
        if (t == null) {
            fail("expected an assertion failure");
        }
        if (t.getClass() != AssertionFailedError.class) {
            fail("expected AssertionFailedError but was " + t, t);
        }
        assertEquals(expectedMessage, t.getMessage());
        return (AssertionFailedError) t;
    }

    public static void assertUsageError(String expectedMessage, ThrowingRunnable code) {
        Throwable t = Asserts.catchThrowable(code);
        if (t == null) {
            fail("expected an IllegalArgumentException");
        }
        if (t.getClass() != IllegalArgumentException.class) {
            fail("expected IllegalArgumentException but was " + t, t);
        }
        assertEquals(expectedMessage, t.getMessage());
    }

    private static AssertionFailedError thrown(Check chain) {
        Throwable t = null;
        try {
            chain.run(Seam.THROWING);
        } catch (Throwable e) {
            t = e;
        }
        if (t == null) {
            fail("expected an assertion failure");
        }
        if (t.getClass() != AssertionFailedError.class) {
            fail("expected AssertionFailedError but was " + t, t);
        }
        return (AssertionFailedError) t;
    }

    private static AssertionError collected(Check chain) {
        List<AssertionError> collected = new ArrayList<>();
        try {
            chain.run(Seam.of(collected::add));
        } catch (Throwable t) {
            fail("a failure escaped the failure handler", t);
        }
        assertFalse(collected.isEmpty(), "the collecting handler received no failure");
        AssertionError first = collected.get(0);
        assertSame(AssertionFailedError.class, first.getClass());
        return first;
    }
}
