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
/** Fluent, typed runtime checks. */
module io.github.ones1kk.assertion {
    requires static transitive org.jspecify;

    exports io.github.ones1kk.assertion;
    exports io.github.ones1kk.assertion.collection;
    exports io.github.ones1kk.assertion.config;
    exports io.github.ones1kk.assertion.core;
    exports io.github.ones1kk.assertion.failure;
    exports io.github.ones1kk.assertion.io;
    exports io.github.ones1kk.assertion.lang;
    exports io.github.ones1kk.assertion.message;
    exports io.github.ones1kk.assertion.number;
    exports io.github.ones1kk.assertion.object;
    exports io.github.ones1kk.assertion.optional;
    exports io.github.ones1kk.assertion.text;
    exports io.github.ones1kk.assertion.throwable;
    exports io.github.ones1kk.assertion.time;

    uses io.github.ones1kk.assertion.config.AssertionsConfiguration;
}
