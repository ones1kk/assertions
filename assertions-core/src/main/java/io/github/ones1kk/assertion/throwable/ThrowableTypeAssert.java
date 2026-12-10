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

import io.github.ones1kk.assertion.core.ThrowingRunnable;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Chain;
import io.github.ones1kk.assertion.message.Fact;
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

    /**
     * Creates the object for {@code type}. {@code Asserts.thatExceptionOfType(type)} is the documented way.
     *
     * @param type the expected type
     * @throws IllegalArgumentException if {@code type} is null
     */
    public ThrowableTypeAssert(Class<T> type) {
        this.type = Args.notNull(type, "type");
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
     * @throws AssertException if nothing is thrown or the thrown object is not an instance of the expected type
     * @throws IllegalArgumentException if {@code code} is null
     */
    public ThrowableAssert<T> isThrownBy(ThrowingRunnable code) {
        Throwable thrown = thrownBy(code);
        if (thrown != null && type.isInstance(thrown)) {
            return described(new ThrowableAssert<>(type.cast(thrown)));
        }
        ThrowableAssert<T> failed = described(new ThrowableAssert<>(null));
        Chain chain = Chain.of(failed);
        if (thrown == null) {
            chain.report(new Fact[] {Fact.of("expected to be thrown", type), Fact.statement("but nothing was thrown")},
                    null, null);
        } else {
            chain.report(new Fact[] {Fact.of("expected thrown exception to be an instance of", type), Fact.of("but was", thrown)},
                    null, thrown);
        }
        chain.skip();
        return failed;
    }

    private static @Nullable Throwable thrownBy(ThrowingRunnable code) {
        Args.notNull(code, "code");
        try {
            code.run();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    private ThrowableAssert<T> described(ThrowableAssert<T> a) {
        String d = description;
        return d == null ? a : a.describedAs(d, descriptionArgs);
    }
}
