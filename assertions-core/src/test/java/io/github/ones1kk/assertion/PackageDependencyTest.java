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
package io.github.ones1kk.assertion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.spi.ToolProvider;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

/**
 * The package dependencies of the compiled library, as reported by {@code jdeps}, must be exactly the checked-in list.
 * A new edge fails here until it is added to {@code package-dependencies.txt}, which is when to check it against the
 * dependency rules of the design (section 4.6).
 */
class PackageDependencyTest {

    private static final String ROOT = "io.github.ones1kk.assertion";

    private static final Pattern EDGE = Pattern.compile(
            "^\\s+(" + Pattern.quote(ROOT) + "[\\w.]*)\\s+->\\s+(" + Pattern.quote(ROOT) + "[\\w.]*)\\s", Pattern.MULTILINE);

    @Test
    void packageDependenciesAreExactlyTheListedOnes() throws Exception {
        List<String> expected;
        try (InputStream in = PackageDependencyTest.class.getResourceAsStream("/package-dependencies.txt")) {
            expected = Arrays.stream(new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n"))
                    .map(String::trim).filter(s -> !s.isEmpty()).sorted().collect(Collectors.toList());
        }
        assertEquals(expected, new ArrayList<>(actualEdges()));
    }

    private static TreeSet<String> actualEdges() throws Exception {
        ToolProvider jdeps = ToolProvider.findFirst("jdeps").orElseThrow();
        // the modules the library requires must be on the module path for jdeps to resolve its descriptor
        String modulePath = location(AssertionFailedError.class) + File.pathSeparator + location(Nullable.class);
        StringWriter out = new StringWriter();
        StringWriter err = new StringWriter();
        int status = jdeps.run(new PrintWriter(out), new PrintWriter(err), "--module-path", modulePath,
                "-verbose:package", "-e", ROOT.replace(".", "\\.") + ".*", location(Asserts.class));
        assertEquals(0, status, err::toString);
        TreeSet<String> edges = new TreeSet<>();
        Matcher m = EDGE.matcher(out.toString());
        while (m.find()) {
            if (!m.group(1).equals(m.group(2))) {
                edges.add(shortName(m.group(1)) + " -> " + shortName(m.group(2)));
            }
        }
        assertTrue(!edges.isEmpty(), () -> "no package edge in the output of jdeps:\n" + out);
        return edges;
    }

    private static String location(Class<?> type) throws Exception {
        return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
    }

    private static String shortName(String pkg) {
        return pkg.equals(ROOT) ? "(root)" : pkg.substring(ROOT.length() + 1);
    }
}
