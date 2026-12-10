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
 * The building blocks of failure messages.
 *
 * <p>A message is a list of {@link io.github.ones1kk.assertion.message.Fact}s, laid out by a
 * {@link io.github.ones1kk.assertion.message.MessageFormatter}; values are turned into text by a
 * {@link io.github.ones1kk.assertion.message.Representation}. Both can be set per chain or for the process.
 */
@org.jspecify.annotations.NullMarked
package io.github.ones1kk.assertion.message;
