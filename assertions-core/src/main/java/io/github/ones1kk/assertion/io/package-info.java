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
 * Asserts for file-system paths ({@code Path}, {@code File}) and for {@code URI} and {@code URL}.
 *
 * <p>Path checks read the file system when they run; an I/O error is an {@code UncheckedIOException}, not a failed
 * check. URI and URL checks compare the parsed components.
 */
@org.jspecify.annotations.NullMarked
package io.github.ones1kk.assertion.io;
