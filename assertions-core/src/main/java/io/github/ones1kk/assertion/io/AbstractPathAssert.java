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

import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Chain;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.text.StringAssert;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * File-system assertions for {@link Path} and {@link java.io.File}. All checks run on {@link #path(Object)}. I/O
 * errors are rethrown as {@link UncheckedIOException}.
 *
 * @param <SELF> the type of the concrete assert class
 * @param <A> the type of the value under test
 */
public abstract class AbstractPathAssert<SELF extends AbstractPathAssert<SELF, A>, A> extends AbstractAssert<SELF, A> {

    private static final int MAX_ENTRIES = 10;

    /**
     * Creates an assert object for {@code actual}.
     *
     * @param actual the value under test; may be null
     */
    protected AbstractPathAssert(@Nullable A actual) {
        super(actual);
    }

    /**
     * Returns the path of a non-null actual value.
     *
     * @param actual the non-null value under test
     * @return its path
     */
    protected abstract Path path(A actual);

    /**
     * Verifies that the path exists.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or the path does not exist
     */
    public SELF exists() {
        return expect(a -> Files.exists(path(a)), Fact.statement("expected to exist"));
    }

    /**
     * Verifies that the path does not exist.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or the path exists
     */
    public SELF doesNotExist() {
        return expect(a -> Files.notExists(path(a)), Fact.statement("expected not to exist"));
    }

    /**
     * Verifies that the path is a regular file.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not a regular file
     */
    public SELF isRegularFile() {
        return expect(a -> Files.isRegularFile(path(a)), Fact.statement("expected to be a regular file"));
    }

    /**
     * Verifies that the path is a directory.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not a directory
     */
    public SELF isDirectory() {
        return expect(a -> Files.isDirectory(path(a)), Fact.statement("expected to be a directory"));
    }

    /**
     * Verifies that the path is readable.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not readable
     */
    public SELF isReadable() {
        return expect(a -> Files.isReadable(path(a)), Fact.statement("expected to be readable"));
    }

    /**
     * Verifies that the path is writable.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not writable
     */
    public SELF isWritable() {
        return expect(a -> Files.isWritable(path(a)), Fact.statement("expected to be writable"));
    }

    /**
     * Verifies that the path is executable.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not executable
     */
    public SELF isExecutable() {
        return expect(a -> Files.isExecutable(path(a)), Fact.statement("expected to be executable"));
    }

    /**
     * Verifies that the path is hidden.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or not hidden
     */
    public SELF isHidden() {
        return expect(a -> io(() -> Files.isHidden(path(a))), Fact.statement("expected to be hidden"));
    }

    /**
     * Verifies that the file name of the path is {@code expected}.
     *
     * @param expected the expected file name
     * @return this assert
     * @throws AssertException if the actual value is null or has another file name
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public SELF hasFileName(String expected) {
        Args.notNull(expected, "expected");
        return expectValue("file name", expected, a -> String.valueOf(path(a).getFileName()));
    }

    /**
     * Verifies that the file name of the path has the extension {@code expected}, given without the dot.
     *
     * @param expected the expected extension, for example {@code "txt"}
     * @return this assert
     * @throws AssertException if the actual value is null or has another or no extension
     * @throws IllegalArgumentException if {@code expected} is null or starts with a dot
     */
    public SELF hasExtension(String expected) {
        Args.notNull(expected, "expected");
        Args.check(!expected.startsWith("."), "extension must be given without the leading dot");
        return expect(a -> areEqual(extension(path(a)), expected), List.of(Fact.of("expected extension", expected)), a -> {
            String extension = extension(path(a));
            return List.of(extension == null ? Fact.text("actual extension", "none") : Fact.of("actual extension", extension));
        });
    }

    /**
     * Verifies that the file name of the path has no extension.
     *
     * @return this assert
     * @throws AssertException if the actual value is null or has an extension
     */
    public SELF hasNoExtension() {
        return expect(a -> extension(path(a)) == null, List.of(Fact.statement("expected to have no extension")),
                a -> List.of(Fact.of("actual extension", extension(path(a)))));
    }

    /**
     * Verifies that the path is a regular file of {@code expectedBytes} bytes.
     *
     * @param expectedBytes the expected size in bytes
     * @return this assert
     * @throws AssertException if the actual value is null, not a regular file or of another size
     * @throws IllegalArgumentException if {@code expectedBytes} is negative
     */
    public SELF hasSize(long expectedBytes) {
        Args.notNegative(expectedBytes, "expectedBytes");
        return expect(a -> regularFile(a) && size(a) == expectedBytes, List.of(Fact.of("expected size in bytes", expectedBytes)),
                a -> List.of(regularFile(a) ? Fact.of("actual size in bytes", size(a)) : Fact.statement("not a regular file")));
    }

    /**
     * Verifies that the path is an empty regular file.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, not a regular file or not empty
     */
    public SELF isEmptyFile() {
        return expect(a -> regularFile(a) && size(a) == 0, List.of(Fact.statement("expected to be an empty file")),
                a -> List.of(regularFile(a) ? Fact.of("actual size in bytes", size(a)) : Fact.statement("not a regular file")));
    }

    /**
     * Verifies that the path is a regular file with content.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, not a regular file or empty
     */
    public SELF isNotEmptyFile() {
        return expect(a -> regularFile(a) && size(a) > 0, List.of(Fact.statement("expected to be a non-empty file")),
                a -> regularFile(a) ? List.of() : List.of(Fact.statement("not a regular file")));
    }

    /**
     * Verifies that the path is an empty directory.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, not a directory or has entries
     */
    public SELF isEmptyDirectory() {
        return expect(a -> directory(a) && entries(a).isEmpty(), List.of(Fact.statement("expected to be an empty directory")),
                a -> List.of(directory(a) ? Fact.of("entries", entries(a)) : Fact.statement("not a directory")));
    }

    /**
     * Verifies that the path is a directory with at least one entry.
     *
     * @return this assert
     * @throws AssertException if the actual value is null, not a directory or empty
     */
    public SELF isNotEmptyDirectory() {
        return expect(a -> directory(a) && !entries(a).isEmpty(), List.of(Fact.statement("expected to be a non-empty directory")),
                a -> directory(a) ? List.of() : List.of(Fact.statement("not a directory")));
    }

    /**
     * Verifies that the path is a regular file whose UTF-8 content is {@code expected}.
     *
     * @param expected the expected content
     * @return this assert
     * @throws AssertException if the actual value is null, not a regular file or has other content
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public SELF hasContent(String expected) {
        return hasContent(expected, StandardCharsets.UTF_8);
    }

    /**
     * Verifies that the path is a regular file whose content, decoded with {@code charset}, is {@code expected}.
     *
     * @param expected the expected content
     * @param charset the charset of the file
     * @return this assert
     * @throws AssertException if the actual value is null, not a regular file or has other content
     * @throws IllegalArgumentException if an argument is null
     */
    public SELF hasContent(String expected, Charset charset) {
        Args.notNull(expected, "expected");
        Args.notNull(charset, "charset");
        return compareContent(expected, a -> read(path(a), charset), "content");
    }

    /**
     * Verifies that the path is a regular file whose bytes are {@code expected}.
     *
     * @param expected the expected bytes
     * @return this assert
     * @throws AssertException if the actual value is null, not a regular file or has other content
     * @throws IllegalArgumentException if {@code expected} is null
     */
    public SELF hasBinaryContent(byte[] expected) {
        Args.notNull(expected, "expected");
        return compareContent(expected, a -> io(() -> Files.readAllBytes(path(a))), "binary content");
    }

    /**
     * Returns an assert on the UTF-8 content of the file.
     *
     * @return the new assert
     * @throws AssertException if the actual value is null or not a regular file
     */
    public StringAssert content() {
        return content(StandardCharsets.UTF_8);
    }

    /**
     * Returns an assert on the content of the file, decoded with {@code charset}.
     *
     * @param charset the charset of the file
     * @return the new assert
     * @throws AssertException if the actual value is null or not a regular file
     * @throws IllegalArgumentException if {@code charset} is null
     */
    public StringAssert content(Charset charset) {
        Args.notNull(charset, "charset");
        return navigate(this::regularFile, a -> read(path(a), charset), StringAssert::new,
                Fact.statement("expected to be a regular file"));
    }

    private interface IoSupplier<T> {
        T get() throws IOException;
    }

    private static <T> T io(IoSupplier<T> supplier) {
        try {
            return supplier.get();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private <V> SELF compareContent(V expected, Function<A, V> reader, String what) {
        if (Chain.skipped(this)) {
            return self();
        }
        Fact expectation = Fact.of("expected " + what, expected);
        A a = actual;
        if (a == null) {
            return fail(expectation);
        }
        if (!regularFile(a)) {
            return fail(expectation, Fact.statement("not a regular file"));
        }
        V content = reader.apply(a);
        if (areEqual(content, expected)) {
            return self();
        }
        return failComparing(expected, content, expectation, Fact.of("actual " + what, content));
    }

    private boolean regularFile(A a) {
        return Files.isRegularFile(path(a));
    }

    private boolean directory(A a) {
        return Files.isDirectory(path(a));
    }

    private long size(A a) {
        return io(() -> Files.size(path(a)));
    }

    private List<String> entries(A a) {
        return io(() -> {
            try (Stream<Path> stream = Files.list(path(a))) {
                return stream.map(p -> String.valueOf(p.getFileName())).sorted().limit(MAX_ENTRIES)
                        .collect(Collectors.toCollection(ArrayList::new));
            }
        });
    }

    private static String read(Path path, Charset charset) {
        return io(() -> Files.readString(path, charset));
    }

    private static @Nullable String extension(Path path) {
        Path fileName = path.getFileName();
        if (fileName == null) {
            return null;
        }
        String name = fileName.toString();
        int dot = name.lastIndexOf('.');
        return dot <= 0 || dot == name.length() - 1 ? null : name.substring(dot + 1);
    }
}
