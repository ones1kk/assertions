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
package io.github.ones1kk.assertion.korea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.core.ThrowingRunnable;
import io.github.ones1kk.assertion.failure.AssertException;

/** Runs a failing check and returns its exception. */
final class Failures {

    private Failures() {
    }

    static AssertException failure(ThrowingRunnable check) {
        Throwable t = Asserts.catchThrowable(check);
        assertNotNull(t, "expected the check to fail");
        return assertInstanceOf(AssertException.class, t);
    }

    /** Fails the check, then compares the error code and the whole message. */
    static void assertFails(String code, String message, ThrowingRunnable check) {
        AssertException e = failure(check);
        assertEquals(code, e.failure().code());
        assertEquals(message, e.getMessage());
    }

    /** Fails the check, then compares the error code only. */
    static void assertFailsWithCode(String code, ThrowingRunnable check) {
        assertEquals(code, failure(check).failure().code());
    }
}
