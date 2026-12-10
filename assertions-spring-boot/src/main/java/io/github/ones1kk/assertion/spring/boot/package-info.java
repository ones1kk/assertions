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
 * Spring Boot support for assertions: application properties for the process defaults, failure messages looked up by
 * error code in the application's {@code MessageSource}, and an opt-in mapping of failed checks to RFC 9457
 * {@code ProblemDetail} responses in Spring MVC. Everything is set up by
 * {@link io.github.ones1kk.assertion.spring.boot.AssertionsAutoConfiguration}.
 */
@org.jspecify.annotations.NullMarked
package io.github.ones1kk.assertion.spring.boot;
