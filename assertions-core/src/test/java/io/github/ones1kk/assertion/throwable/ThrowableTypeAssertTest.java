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

import static io.github.ones1kk.assertion.Asserts.thatExceptionOfType;
import static io.github.ones1kk.assertion.testing.TestSupport.assertThrowsFailure;
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.github.ones1kk.assertion.failure.AssertException;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class ThrowableTypeAssertTest {

    @Test
    void rightType() {
        thatExceptionOfType(IOException.class).isThrownBy(() -> {
            throw new IOException("disk");
        }).hasMessage("disk");
        thatExceptionOfType(RuntimeException.class).isThrownBy(() -> {
            throw new IllegalStateException("x");
        }).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void wrongType() {
        AssertException e = assertThrowsFailure("""
                expected thrown exception to be an instance of: java.io.IOException
                but was                                       : java.lang.IllegalStateException: x""", () -> thatExceptionOfType(IOException.class).isThrownBy(() -> {
                    throw new IllegalStateException("x");
                }).hasMessage("never checked"));
        assertEquals(IllegalStateException.class, e.getCause().getClass());
    }

    @Test
    void nothingThrown() {
        AssertException e = assertThrowsFailure("""
                expected to be thrown: java.io.IOException
                but nothing was thrown""", () -> thatExceptionOfType(IOException.class).isThrownBy(() -> { }));
        assertNull(e.getCause());
    }

    @Test
    void description() {
        assertThrowsFailure("""
                [reading config 1]
                expected to be thrown: java.io.IOException
                but nothing was thrown""", () -> thatExceptionOfType(IOException.class).describedAs("reading config {}", 1).isThrownBy(() -> { }));
        assertThrowsFailure("""
                [reading]
                expected message: "y"
                actual message  : "x"
                but was         : java.io.IOException: x""", () -> thatExceptionOfType(IOException.class).describedAs("reading").isThrownBy(() -> {
                    throw new IOException("x");
                }).hasMessage("y"));
        assertUsageError("description must not be null", () -> thatExceptionOfType(IOException.class).describedAs(null));
        assertUsageError("code must not be null", () -> thatExceptionOfType(IOException.class).isThrownBy(null));
        assertUsageError("type must not be null", () -> thatExceptionOfType(null));
    }
}
