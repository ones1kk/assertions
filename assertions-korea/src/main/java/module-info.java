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
 * Checks for Korean values: resident, foreigner, business and corporate registration numbers, phone numbers, postal
 * codes and Hangul text. Built on the public extension API of {@code io.github.ones1kk.assertion}.
 */
module io.github.ones1kk.assertion.korea {
    requires transitive io.github.ones1kk.assertion;
    requires static transitive org.jspecify;

    exports io.github.ones1kk.assertion.korea;
}
