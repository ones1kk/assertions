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

import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;

/** Process-wide defaults, read when a failure is built. */
public final class Defaults {

    private static volatile Representation representation = Representation.standard();

    private static volatile MessageFormatter formatter = MessageFormatter.standard();

    private static volatile ExceptionFactory exceptionFactory = ExceptionFactory.standard();

    private Defaults() {
    }

    public static Representation representation() {
        return representation;
    }

    public static MessageFormatter formatter() {
        return formatter;
    }

    public static ExceptionFactory exceptionFactory() {
        return exceptionFactory;
    }

    public static void setRepresentation(Representation value) {
        representation = value;
    }

    public static void setFormatter(MessageFormatter value) {
        formatter = value;
    }

    public static void setExceptionFactory(ExceptionFactory value) {
        exceptionFactory = value;
    }

    public static void reset() {
        representation = Representation.standard();
        formatter = MessageFormatter.standard();
        exceptionFactory = ExceptionFactory.standard();
    }
}
