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

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.internal.Chain;
import io.github.ones1kk.assertion.internal.FailureHandler;

/** Binds a failure handler to an assert object, so that a test can run the same chain throwing and collecting. */
public interface Seam {

    Seam THROWING = of(FailureHandler.THROWING);

    FailureHandler handler();

    default <S extends AbstractAssert<?, ?>> S on(S assertion) {
        Chain.of(assertion).bind(handler());
        return assertion;
    }

    static Seam of(FailureHandler handler) {
        return () -> handler;
    }
}
