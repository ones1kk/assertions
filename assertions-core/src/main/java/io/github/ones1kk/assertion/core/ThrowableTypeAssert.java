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
package io.github.ones1kk.assertion.core;

import io.github.ones1kk.assertion.core.message.Fact;
import org.jspecify.annotations.Nullable;

/**
 * Returned by {@code Asserts.thatExceptionOfType(type)}: {@code thatExceptionOfType(IOException.class).isThrownBy(...)}.
 *
 * @param <T> the expected type
 */
public final class ThrowableTypeAssert<T extends Throwable> {

    private final Class<T> type;

    private @Nullable String description;

    private Object[] descriptionArgs = {};

    ThrowableTypeAssert(Class<T> type) {
        this.type = type;
    }

    /**
     * Sets the description of the assert that {@link #isThrownBy(ThrowingRunnable)} returns.
     *
     * @param description the description, with {@code {}} placeholders
     * @param args the values of the placeholders
     * @return this object
     * @throws IllegalArgumentException if {@code description} is null
     */
    public ThrowableTypeAssert<T> describedAs(String description, Object... args) {
        this.description = Args.notNull(description, "description");
        this.descriptionArgs = args == null ? new Object[0] : args;
        return this;
    }

    /**
     * Runs {@code code} and verifies that it throws an instance of the expected type.
     *
     * @param code the code to run
     * @return an assert on the thrown throwable
     * @throws AssertionError if nothing is thrown or the thrown object is not an instance of the expected type
     * @throws IllegalArgumentException if {@code code} is null
     */
    public ThrowableAssert<T> isThrownBy(ThrowingRunnable code) {
        Throwable thrown = Asserts.catchThrowable(code);
        if (thrown != null && type.isInstance(thrown)) {
            return described(new ThrowableAssert<>(type.cast(thrown)));
        }
        ThrowableAssert<T> failed = described(new ThrowableAssert<>(null));
        if (thrown == null) {
            failed.failWithCause(null, Fact.of("expected to be thrown", type), Fact.statement("but nothing was thrown"));
        } else {
            failed.failWithCause(thrown, Fact.of("expected thrown exception to be an instance of", type),
                    Fact.of("but was", thrown));
        }
        failed.context().skipped = true;
        return failed;
    }

    private ThrowableAssert<T> described(ThrowableAssert<T> a) {
        String d = description;
        return d == null ? a : a.describedAs(d, descriptionArgs);
    }
}
