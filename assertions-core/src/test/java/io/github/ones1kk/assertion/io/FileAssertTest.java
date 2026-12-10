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
package io.github.ones1kk.assertion.io;

import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.testing.TestSupport.assertFails;

import io.github.ones1kk.assertion.testing.TestSupport;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileAssertTest {

    @Test
    void fileMethods(@TempDir Path dir) throws IOException {
        File file = Files.writeString(dir.resolve("a.txt"), "abc", StandardCharsets.UTF_8).toFile();
        that(file).exists().isRegularFile().hasSize(3).hasContent("abc").hasExtension("txt").hasFileName("a.txt").content().hasLength(3);
        that(dir.toFile()).isDirectory().isNotEmptyDirectory();
        assertFails("expected size in bytes: 4L\nactual size in bytes  : 3L\nbut was               : " + file, h -> h.on(that(file)).hasSize(4));
        assertFails("expected not to exist\nbut was: " + file, h -> h.on(that(file)).doesNotExist());
    }

    @Test
    void equality() {
        that(new File("a")).isEqualTo(new File("a"));
        TestSupport.assertFailsMatching("expected: a \\(.*Path@[0-9a-f]+\\)\nbut was : a \\(java.io.File@[0-9a-f]+\\)",
                h -> h.on(that(new File("a"))).isEqualTo(Path.of("a")));
    }

    @Test
    void nullFile() {
        assertFails("""
                expected to exist
                but was: null""", h -> h.on(that((File) null)).exists());
    }
}
