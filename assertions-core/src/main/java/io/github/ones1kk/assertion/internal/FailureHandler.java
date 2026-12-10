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

/**
 * What happens to a failure once it is built. Package-private in 2.0: THROWING in production, a collector in the seam
 * tests. Soft assertions and assumptions are planned for 2.1 as further implementations.
 */
@FunctionalInterface
public interface FailureHandler {

    FailureHandler THROWING = error -> {
        throw error;
    };

    void handle(AssertionError error);
}
