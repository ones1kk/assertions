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
/**
 * The entry point, {@link io.github.ones1kk.assertion.Asserts}: one {@code that(...)} overload per family of types,
 * process-wide defaults and configuration.
 *
 * <pre>{@code
 * import static io.github.ones1kk.assertion.Asserts.that;
 *
 * that(order.total()).as("total of order {}", order.id()).isPositive();
 * }</pre>
 *
 * <p>A failed check throws {@link io.github.ones1kk.assertion.failure.AssertException} unless the chain or the process
 * chooses another exception. A wrongly written check (a null argument where none makes sense) throws
 * {@code IllegalArgumentException}.
 */
@org.jspecify.annotations.NullMarked
package io.github.ones1kk.assertion;
