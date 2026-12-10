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
 * The base of every assert class, {@link io.github.ones1kk.assertion.core.AbstractAssert}, the functional
 * interfaces that assertions accept, and {@link io.github.ones1kk.assertion.core.AssertFactory}.
 *
 * <p>{@code AbstractAssert} holds the value under test and the settings of the chain (description, message override,
 * representation, formatter, exception factory), and offers the protected API that assert classes are written with:
 * {@code expect}, {@code expectValue}, {@code fail}, {@code derive} and {@code navigate}. Start with
 * {@link io.github.ones1kk.assertion.Asserts#that(Object)}; write your own assert class by extending one of the
 * {@code Abstract...Assert} base classes.
 */
@org.jspecify.annotations.NullMarked
package io.github.ones1kk.assertion.core;
