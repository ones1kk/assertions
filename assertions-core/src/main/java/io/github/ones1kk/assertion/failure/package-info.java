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
 * What a failed check produces.
 *
 * <p>{@link io.github.ones1kk.assertion.failure.Failure} is the failure as data: error code, description, message and
 * the facts as rendered text. {@link io.github.ones1kk.assertion.failure.AssertException}, a {@code RuntimeException},
 * is thrown by default; an {@link io.github.ones1kk.assertion.failure.ExceptionFactory} chooses another exception,
 * per chain or for the process. An application exception that cannot extend {@code AssertException} implements
 * {@link io.github.ones1kk.assertion.failure.FailureCarrier} to expose the failure.
 *
 * <pre>{@code
 * that(amount).withException(IllegalArgumentException::new).isPositive();
 * }</pre>
 */
@org.jspecify.annotations.NullMarked
package io.github.ones1kk.assertion.failure;
