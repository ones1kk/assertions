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
package io.github.ones1kk.assertion.failure;

/**
 * An exception that carries the {@link Failure} it reports. {@link AssertException} and {@link ViolationsException}
 * implement it; implement it in your own exception when it cannot extend {@code AssertException}, typically because it
 * already extends the base exception of your application, so that error handlers can read the code and the details
 * from any failed check.
 *
 * <pre>{@code
 * public class OrderException extends BusinessException implements FailureCarrier {
 *     private final Failure failure;
 *
 *     public OrderException(Failure failure, Throwable cause) {
 *         super(failure.message(), cause);
 *         this.failure = failure;
 *     }
 *
 *     public Failure failure() {
 *         return failure;
 *     }
 * }
 *
 * that(order.total()).withExceptionFactory(OrderException::new).isPositive();
 * }</pre>
 *
 * <p>A check nested in {@code satisfies} that throws a {@code FailureCarrier} keeps its failure, with code and
 * details, when the enclosing chain collects it.
 */
public interface FailureCarrier {

    /**
     * Returns the failure this exception reports.
     *
     * @return the failure, never null
     */
    Failure failure();
}
