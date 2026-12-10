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

import org.jspecify.annotations.Nullable;

/**
 * Creates an assert object for a value. Implemented by constructor references ({@code MoneyAssert::new}) and by
 * {@code Asserts::that}.
 *
 * @param <T> the type of the value
 * @param <S> the type of the assert object
 */
@FunctionalInterface
public interface AssertFactory<T, S extends AbstractAssert<?, ?>> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     * @return the assert object, never null
     */
    S create(@Nullable T actual);
}
