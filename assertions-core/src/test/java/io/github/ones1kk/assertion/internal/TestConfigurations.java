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

import io.github.ones1kk.assertion.config.AssertionsConfiguration;
import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import org.jspecify.annotations.Nullable;

/** Configurations that {@code GlobalConfigurationTest} registers through class loaders it builds. */
public final class TestConfigurations {

    public static final Representation ANGLED = v -> "<" + v + ">";

    public static final Representation STARRED = v -> "***";

    public static final MessageFormatter SHORT = (d, facts, r) -> "short: " + facts.get(0).label();

    private TestConfigurations() {
    }

    /** Priority 0: a representation and a formatter. */
    public static final class Low implements AssertionsConfiguration {

        @Override
        public Representation representation() {
            return ANGLED;
        }

        @Override
        public MessageFormatter messageFormatter() {
            return SHORT;
        }
    }

    /** Priority 10: a representation and an exception factory, no formatter. */
    public static final class High implements AssertionsConfiguration {

        @Override
        public int priority() {
            return 10;
        }

        @Override
        public Representation representation() {
            return STARRED;
        }

        @Override
        public ExceptionFactory exceptionFactory() {
            return ExceptionFactory.ofMessage(IllegalStateException::new);
        }
    }

    /** Priority 0, a name after {@link Low}: loses to it on the representation. */
    public static final class Other implements AssertionsConfiguration {

        @Override
        public @Nullable Representation representation() {
            return STARRED;
        }
    }

    /** Cannot be instantiated. */
    public static final class Broken implements AssertionsConfiguration {

        public Broken() {
            throw new IllegalStateException("broken configuration");
        }
    }
}
