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
import static io.github.ones1kk.assertion.testing.TestSupport.assertUsageError;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PathAssertTest {

    @TempDir
    Path dir;

    Path text;

    Path big;

    Path empty;

    Path missing;

    @BeforeEach
    void files() throws IOException {
        text = Files.writeString(dir.resolve("a.txt"), "héllo", StandardCharsets.UTF_8);
        big = Files.write(dir.resolve("a_big.bin"), new byte[100_000]);
        empty = Files.createFile(dir.resolve("empty.txt"));
        missing = dir.resolve("missing");
    }

    private static String butWas(Path path) {
        return "but was" + " : " + path;
    }

    @Test
    void existenceAndKind() throws IOException {
        that(text).exists().isRegularFile().isReadable().isWritable();
        that(dir).isDirectory().exists();
        that(missing).doesNotExist();
        assertFails("expected to exist\nbut was: " + missing, h -> h.on(that(missing)).exists());
        assertFails("expected not to exist\nbut was: " + text, h -> h.on(that(text)).doesNotExist());
        assertFails("expected to be a regular file\nbut was: " + dir, h -> h.on(that(dir)).isRegularFile());
        assertFails("expected to be a directory\nbut was: " + text, h -> h.on(that(text)).isDirectory());
        assertFails("expected to be readable\nbut was: " + missing, h -> h.on(that(missing)).isReadable());
        assertFails("expected to be writable\nbut was: " + missing, h -> h.on(that(missing)).isWritable());
        assertFails("expected to be executable\nbut was: " + text, h -> h.on(that(text)).isExecutable());
        assertFails("expected to be hidden\nbut was: " + text, h -> h.on(that(text)).isHidden());
        that(Files.createFile(dir.resolve(".hidden"))).isHidden();
        assertFails("expected to exist\nbut was: null", h -> h.on(that((Path) null)).exists());
    }

    @Test
    void names() {
        that(text).hasFileName("a.txt").hasExtension("txt");
        that(Path.of("a")).hasNoExtension();
        that(Path.of(".hidden")).hasNoExtension();
        that(Path.of("a.")).hasNoExtension();
        that(Path.of("a.tar.gz")).hasExtension("gz");
        that(Path.of("/")).hasNoExtension();
        assertFails("expected file name: \"b.txt\"\nactual file name  : \"a.txt\"\nbut was           : " + text,
                h -> h.on(that(text)).hasFileName("b.txt"));
        assertFails("""
                expected extension: "txt"
                actual extension  : none
                but was           : a""", h -> h.on(that(Path.of("a"))).hasExtension("txt"));
        assertFails("""
                expected extension: "tar.gz"
                actual extension  : "gz"
                but was           : a.tar.gz""", h -> h.on(that(Path.of("a.tar.gz"))).hasExtension("tar.gz"));
        assertFails("""
                expected to have no extension
                actual extension: "txt"
                but was         : a.txt""", h -> h.on(that(Path.of("a.txt"))).hasNoExtension());
        assertUsageError("extension must be given without the leading dot", () -> that((Path) null).hasExtension(".txt"));
        assertUsageError("expected must not be null", () -> that(text).hasExtension(null));
        assertUsageError("expected must not be null", () -> that(text).hasFileName(null));
    }

    @Test
    void sizes() throws IOException {
        that(big).hasSize(100_000).isNotEmptyFile();
        that(empty).hasSize(0).isEmptyFile();
        assertFails("expected size in bytes: 1L\nactual size in bytes  : 100000L\n" + "but was               : " + big,
                h -> h.on(that(big)).hasSize(1));
        assertFails("expected size in bytes: 1L\nnot a regular file\nbut was               : " + dir, h -> h.on(that(dir)).hasSize(1));
        assertFails("expected to be an empty file\nactual size in bytes: 100000L\nbut was             : " + big,
                h -> h.on(that(big)).isEmptyFile());
        assertFails("expected to be an empty file\nnot a regular file\nbut was: " + dir, h -> h.on(that(dir)).isEmptyFile());
        assertFails("expected to be a non-empty file\nbut was: " + empty, h -> h.on(that(empty)).isNotEmptyFile());
        assertFails("expected to be a non-empty file\nnot a regular file\nbut was: " + missing, h -> h.on(that(missing)).isNotEmptyFile());
        assertUsageError("expectedBytes must not be negative", () -> that((Path) null).hasSize(-1));
    }

    @Test
    void directories() throws IOException {
        Path sub = Files.createDirectory(dir.resolve("sub"));
        that(sub).isEmptyDirectory();
        that(dir).isNotEmptyDirectory();
        assertFails("expected to be an empty directory\nentries: [\"a.txt\", \"a_big.bin\", \"empty.txt\", \"sub\"]\nbut was: " + dir,
                h -> h.on(that(dir)).isEmptyDirectory());
        assertFails("expected to be an empty directory\nnot a directory\nbut was: " + text, h -> h.on(that(text)).isEmptyDirectory());
        assertFails("expected to be a non-empty directory\nbut was: " + sub, h -> h.on(that(sub)).isNotEmptyDirectory());
        assertFails("expected to be a non-empty directory\nnot a directory\nbut was: " + text,
                h -> h.on(that(text)).isNotEmptyDirectory());
        for (int i = 0; i < 12; i++) {
            Files.createFile(sub.resolve("f" + (char) ('a' + i)));
        }
        assertFails("expected to be an empty directory\nentries: [\"fa\", \"fb\", \"fc\", \"fd\", \"fe\", \"ff\", \"fg\", \"fh\", \"fi\", \"fj\"]\n"
                + "but was: " + sub, h -> h.on(that(sub)).isEmptyDirectory());
    }

    @Test
    void content() throws IOException {
        that(text).hasContent("héllo").hasContent("héllo", StandardCharsets.UTF_8).hasBinaryContent("héllo".getBytes(StandardCharsets.UTF_8));
        Path latin = Files.writeString(dir.resolve("latin.txt"), "é", StandardCharsets.ISO_8859_1);
        that(latin).hasContent("é", StandardCharsets.ISO_8859_1).hasBinaryContent(new byte[] {(byte) 0xE9});
        AssertException e = assertFails("expected content: \"bye\"\nactual content  : \"héllo\"\nbut was         : " + text,
                h -> h.on(that(text)).hasContent("bye"));
        assertEquals(new Failure.Detail("expected content", "\"bye\""), e.failure().details().get(0));
        assertEquals(new Failure.Detail("actual content", "\"héllo\""), e.failure().details().get(1));
        assertFails("expected content: \"x\"\nnot a regular file\nbut was         : " + dir, h -> h.on(that(dir)).hasContent("x"));
        assertFails("expected binary content: [1]\nactual binary content  : [-23]\nbut was                : " + latin,
                h -> h.on(that(latin)).hasBinaryContent(new byte[] {1}));
        assertFails("expected binary content: [1]\nnot a regular file\nbut was                : " + missing,
                h -> h.on(that(missing)).hasBinaryContent(new byte[] {1}));
        assertFails("expected content: \"x\"\nbut was         : null", h -> h.on(that((Path) null)).hasContent("x"));
        assertUsageError("expected must not be null", () -> that(text).hasContent(null));
        assertUsageError("charset must not be null", () -> that(text).hasContent("x", null));
        assertUsageError("expected must not be null", () -> that(text).hasBinaryContent(null));
    }

    @Test
    void contentNavigation() {
        that(text).content().startsWith("hé").hasLength(5);
        that(text).content(StandardCharsets.UTF_8).isEqualTo("héllo");
        assertFails("expected to be a regular file\nbut was: " + dir, h -> h.on(that(dir)).content().isEmpty());
        assertFails("expected to end with: \"x\"\nbut was             : \"héllo\"", h -> h.on(that(text)).content().endsWith("x"));
        assertUsageError("charset must not be null", () -> that(text).content(null));
    }

    @Test
    void pathIsAlsoComparable() {
        that(Path.of("a")).isEqualTo(Path.of("a")).isNotEqualTo(Path.of("b"));
        assertEquals("but was : x", butWas(Path.of("x")));
    }
}
