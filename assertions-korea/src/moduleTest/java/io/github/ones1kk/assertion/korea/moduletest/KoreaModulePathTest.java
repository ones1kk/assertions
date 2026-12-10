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
package io.github.ones1kk.assertion.korea.moduletest;

import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatPhoneNumber;
import static io.github.ones1kk.assertion.korea.KoreaAsserts.thatResidentRegistrationNumber;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.korea.KoreaAsserts;
import io.github.ones1kk.assertion.korea.ResidentRegistrationNumberAssert;
import java.lang.module.ModuleDescriptor;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** The module as a consumer on the module path sees it. */
class KoreaModulePathTest {

    @Test
    void runsAsANamedModuleOnTheCoreAlone() {
        Module korea = KoreaAsserts.class.getModule();
        assertEquals("io.github.ones1kk.assertion.korea", korea.getName());
        ModuleDescriptor descriptor = korea.getDescriptor();
        assertEquals(Set.of("io.github.ones1kk.assertion.korea"),
                descriptor.exports().stream().map(ModuleDescriptor.Exports::source).collect(Collectors.toSet()));
        assertEquals(Set.of("java.base", "io.github.ones1kk.assertion", "org.jspecify"),
                descriptor.requires().stream().map(ModuleDescriptor.Requires::name).collect(Collectors.toSet()));
        // the core is read through requires transitive: this module does not require it itself
        assertEquals(true, getClass().getModule().canRead(Asserts.class.getModule()));
    }

    @Test
    void failsWithCodeAndMaskedValue() {
        thatResidentRegistrationNumber("900101-1234568").isValid();
        AssertException e = assertThrows(AssertException.class,
                () -> thatResidentRegistrationNumber("900230-1234567").isValid());
        assertEquals("korea.resident-registration-number.birth-date", e.failure().code());
        assertEquals("""
                expected the first six digits to be a real date of birth (YYMMDD)
                but was: "900230-1******\"""", e.getMessage());
    }

    @Test
    void collectsThroughTheCoreFactoryApi() {
        List<Failure> failures = Asserts.collect(v -> {
            v.that("9001011234568", ResidentRegistrationNumberAssert::new).isValid();
            v.that("010-1234-567", s -> thatPhoneNumber(s)).isMobile();
        }).list();
        assertEquals(1, failures.size());
        assertEquals("korea.phone-number.mobile", failures.get(0).code());
    }
}
