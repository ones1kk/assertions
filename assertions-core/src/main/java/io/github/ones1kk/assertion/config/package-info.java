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
 * Process-wide configuration, discovered with {@link java.util.ServiceLoader}.
 *
 * <p>Implement {@link io.github.ones1kk.assertion.config.AssertionsConfiguration} and register it in
 * {@code META-INF/services/io.github.ones1kk.assertion.config.AssertionsConfiguration}, or with
 * {@code provides ... with ...} in a module descriptor. Call {@code Asserts.loadConfiguration()} at start-up. The
 * precedence, highest first: the chain, {@code Asserts.setDefault...}, the discovered configurations, the built-in
 * values.
 */
@org.jspecify.annotations.NullMarked
package io.github.ones1kk.assertion.config;
