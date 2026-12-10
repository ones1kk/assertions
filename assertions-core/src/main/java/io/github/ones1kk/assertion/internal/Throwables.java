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
package io.github.ones1kk.assertion.internal;

import io.github.ones1kk.assertion.message.Fact;
import org.jspecify.annotations.Nullable;

/** Support for the asserts on code that is expected to throw. */
public final class Throwables {

    private Throwables() {
    }

    /**
     * Fails the chain of {@code assertion} when {@code thrown} is null, then skips the rest of that chain.
     *
     * @param assertion the assert on the throwable
     * @param thrown what the code threw, or null
     */
    public static void requireThrown(Object assertion, @Nullable Throwable thrown) {
        Chain chain = Chain.of(assertion);
        if (thrown == null && !chain.skipped()) {
            chain.report(new Fact[] {Fact.statement("expected code to throw an exception"),
                    Fact.statement("but nothing was thrown")}, null, false, null, null, null);
            chain.skip();
        }
    }
}
