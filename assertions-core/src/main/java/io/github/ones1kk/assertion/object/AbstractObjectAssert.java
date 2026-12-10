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
package io.github.ones1kk.assertion.object;

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.core.AssertFactory;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.message.Fact;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * Base class for assertions on plain objects. Adds navigation to extracted values.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 */
public abstract class AbstractObjectAssert<SELF extends AbstractObjectAssert<SELF, A>, A> extends AbstractAssert<SELF, A> {

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractObjectAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Returns an assert on {@code extractor.apply(actual)}.
     *
     * @param extractor computes the new value
     * @param <R> the type of the new value
     * @return the new assert
     * @throws AssertException if the actual value is null
     * @throws IllegalArgumentException if {@code extractor} is null
     */
    public <R> ObjectAssert<R> extracting(Function<? super A, ? extends R> extractor) {
        return extracting(extractor, ObjectAssert::new);
    }

    /**
     * Returns the assert {@code factory} creates for {@code extractor.apply(actual)}, for example
     * {@code extracting(User::name, Asserts::that)}.
     *
     * @param extractor computes the new value
     * @param factory creates the new assert
     * @param <R> the type of the new value
     * @param <S> the type of the new assert
     * @return the new assert
     * @throws AssertException if the actual value is null
     * @throws IllegalArgumentException if an argument is null
     */
    public <R, S extends AbstractAssert<?, ?>> S extracting(Function<? super A, ? extends R> extractor,
                                                          AssertFactory<R, S> factory) {
        Args.notNull(extractor, "extractor");
        Args.notNull(factory, "factory");
        return navigate(a -> true, extractor, factory, Fact.statement("expected not to be null"));
    }
}
