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

import static io.github.ones1kk.assertion.Asserts.that;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.config.AssertionsConfiguration;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GlobalConfigurationTest {

    @TempDir
    Path dir;

    private final ClassLoader original = Thread.currentThread().getContextClassLoader();

    @AfterEach
    void reset() {
        Thread.currentThread().setContextClassLoader(original);
        Asserts.resetDefaults();
        GlobalConfiguration.forget();
    }

    @Test
    void noProviderGivesTheBuiltInValues() throws IOException {
        GlobalConfiguration.Resolved r = GlobalConfiguration.discover(loader());
        assertSame(Representation.standard(), r.representation());
        assertEquals(0, r.found());
        assertNull(r.error());
    }

    @Test
    void oneProvider() throws IOException {
        GlobalConfiguration.Resolved r = GlobalConfiguration.discover(loader(TestConfigurations.Low.class));
        assertSame(TestConfigurations.ANGLED, r.representation());
        assertSame(TestConfigurations.SHORT, r.formatter());
        assertEquals(1, r.found());
    }

    @Test
    void providersAreMergedPerSettingByPriority() throws IOException {
        GlobalConfiguration.Resolved r = GlobalConfiguration.discover(
                loader(TestConfigurations.Low.class, TestConfigurations.High.class));
        assertSame(TestConfigurations.STARRED, r.representation());
        assertSame(TestConfigurations.SHORT, r.formatter());
        assertSame(IllegalStateException.class, r.exceptionFactory().create(
                new io.github.ones1kk.assertion.failure.Failure(null, null, "m", java.util.List.of()), null).getClass());
    }

    @Test
    void equalPrioritiesAreOrderedByClassName() throws IOException {
        GlobalConfiguration.Resolved r = GlobalConfiguration.discover(
                loader(TestConfigurations.Other.class, TestConfigurations.Low.class));
        assertSame(TestConfigurations.ANGLED, r.representation());
        assertEquals(2, r.found());
    }

    @Test
    void aBrokenProviderIsKeptAsAnErrorAndTheBuiltInValuesApply() throws IOException {
        GlobalConfiguration.Resolved r = GlobalConfiguration.discover(
                loader(TestConfigurations.Low.class, TestConfigurations.Broken.class));
        assertSame(Representation.standard(), r.representation());
        assertSame(MessageFormatter.standard().getClass(), r.formatter().getClass());
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> {
            throw r.error();
        });
        assertEquals(java.util.ServiceConfigurationError.class, error.getCause().getClass());

        Thread.currentThread().setContextClassLoader(loader(TestConfigurations.Broken.class));
        GlobalConfiguration.forget();
        AssertException failure = assertThrows(AssertException.class, () -> that(1).isEqualTo(2));
        assertEquals("expected: 2\nbut was : 1", failure.getMessage());
        IllegalStateException loaded = assertThrows(IllegalStateException.class, Asserts::loadConfiguration);
        assertEquals(error.getMessage(), loaded.getMessage());
    }

    @Test
    void precedenceIsChainThenProgrammaticThenDiscoveredThenBuiltIn() throws IOException {
        Thread.currentThread().setContextClassLoader(loader(TestConfigurations.High.class));
        GlobalConfiguration.forget();
        Asserts.loadConfiguration();
        IllegalStateException discovered = assertThrows(IllegalStateException.class, () -> that(1).isEqualTo(2));
        assertEquals("expected: ***\nbut was : ***", discovered.getMessage());

        Asserts.setDefaultRepresentation(TestConfigurations.ANGLED);
        Asserts.setDefaultExceptionFactory(ExceptionFactory.standard());
        AssertException programmatic = assertThrows(AssertException.class, () -> that(1).isEqualTo(2));
        assertEquals("expected: <2>\nbut was : <1>", programmatic.getMessage());

        AssertException chain = assertThrows(AssertException.class,
                () -> that(1).withRepresentation(Representation.standard()).isEqualTo(2));
        assertEquals("expected: 2\nbut was : 1", chain.getMessage());

        Asserts.resetDefaults();
        IllegalStateException again = assertThrows(IllegalStateException.class, () -> that(1).isEqualTo(2));
        assertEquals("expected: ***\nbut was : ***", again.getMessage());
    }

    @Test
    void theLibraryLoaderIsSearchedWhenTheContextLoaderHasNoProvider() {
        Thread.currentThread().setContextClassLoader(null);
        GlobalConfiguration.forget();
        Asserts.loadConfiguration();
        AssertException e = assertThrows(AssertException.class, () -> that(1).isEqualTo(2));
        assertEquals("expected: 2\nbut was : 1", e.getMessage());
    }

    @SafeVarargs
    private ClassLoader loader(Class<? extends AssertionsConfiguration>... providers) throws IOException {
        Path services = dir.resolve("META-INF/services");
        Files.createDirectories(services);
        Files.writeString(services.resolve(AssertionsConfiguration.class.getName()),
                Arrays.stream(providers).map(Class::getName).collect(Collectors.joining("\n")) + "\n");
        return new URLClassLoader(new URL[] {dir.toUri().toURL()}, getClass().getClassLoader());
    }
}
