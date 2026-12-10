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
package io.github.ones1kk.assertion.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.opentest4j.AssertionFailedError;

/** Calls that must not compile, so that a wrong element type is a compile error and not a silent failure. */
class CompileErrorTest {

    private static final int CALL_LINE = 7;

    @TempDir
    Path out;

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            that(null)                                                                  | false
            that(java.util.List.of(1L)).contains(1)                                     | false
            that(new long[]{1}).contains(1)                                             | false
            that(new byte[]{1}).contains(1)                                             | false
            that(nums).contains(1)                                                      | false
            that(java.util.Map.of("k", 1)).containsKey(1)                               | false
            that(java.nio.CharBuffer.wrap("a"))                                         | false
            that(both)                                                                  | false
            that(tc)                                                                    | false
            that((short) 5).isLessThan(Integer.valueOf(10))                             | true
            io.github.ones1kk.assertion.core.Asserts.<Number>that(nums).contains(1, 2L) | true
            """)
    void compiles(String line, boolean compiles) throws Exception {
        String source = String.join("\n",
                "import static io.github.ones1kk.assertion.core.Asserts.that;",
                "class T {",
                "    static abstract class Both implements Comparable<Both>, Iterable<String> { }",
                "    static abstract class ThrowComp extends RuntimeException implements Comparable<ThrowComp> { }",
                "    void m(Both both, ThrowComp tc, java.util.List<? extends Number> nums) {",
                "        // line " + CALL_LINE + " holds the call",
                "        " + line + ";",
                "    }",
                "}");
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        JavaFileObject file = new SimpleJavaFileObject(URI.create("string:///T.java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };
        String classpath = Stream.of(Asserts.class, AssertionFailedError.class, Nullable.class)
                .map(CompileErrorTest::location).collect(Collectors.joining(File.pathSeparator));
        List<String> options = List.of("-proc:none", "-d", out.toString(), "-classpath", classpath);
        boolean ok = compiler.getTask(null, null, diagnostics, options, null, List.of(file)).call();
        // getDiagnostics() is a live view; on JDK 25 rendering a message can append to it, so take a snapshot first.
        List<Diagnostic<? extends JavaFileObject>> reported = List.copyOf(diagnostics.getDiagnostics());
        String report = reported.stream().map(d -> d.getLineNumber() + ": " + d.getMessage(Locale.ROOT))
                .collect(Collectors.joining("\n"));
        assertEquals(compiles, ok, report);
        if (!compiles) {
            assertTrue(reported.stream()
                    .anyMatch(d -> d.getKind() == Diagnostic.Kind.ERROR && d.getLineNumber() == CALL_LINE), report);
        }
    }

    private static String location(Class<?> type) {
        try {
            return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        } catch (java.net.URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}
