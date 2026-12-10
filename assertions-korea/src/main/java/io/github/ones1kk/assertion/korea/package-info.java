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
 * Checks for Korean values. The entry class is {@link io.github.ones1kk.assertion.korea.KoreaAsserts}; each value type
 * has its own assert class with a public constructor, so {@code ResidentRegistrationNumberAssert::new} can be passed
 * to {@code Asserts.that(value, factory)} and {@code Validation.that(value, factory)}.
 *
 * <p>Every check fails with an error code of the form {@code korea.<value>.<rule>}. The default check of each value,
 * {@code isValid()}, uses only the format rules; the check digit formulas are not published officially and are
 * separate checks ({@code hasValidChecksum()}). {@code RULES.md} in the module lists each rule with its source and
 * whether it was verified.
 *
 * <p>A value that identifies a person is shown masked in failure messages: {@code 900101-1******} for a registration
 * number, {@code 010-****-5678} for a phone number. {@link io.github.ones1kk.assertion.korea.KoreaMasks} makes the
 * same masked forms.
 */
@org.jspecify.annotations.NullMarked
package io.github.ones1kk.assertion.korea;
