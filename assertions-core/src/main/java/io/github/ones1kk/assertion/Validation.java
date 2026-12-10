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

import io.github.ones1kk.assertion.collection.BooleanArrayAssert;
import io.github.ones1kk.assertion.collection.ByteArrayAssert;
import io.github.ones1kk.assertion.collection.CharArrayAssert;
import io.github.ones1kk.assertion.collection.CollectionAssert;
import io.github.ones1kk.assertion.collection.DoubleArrayAssert;
import io.github.ones1kk.assertion.collection.FloatArrayAssert;
import io.github.ones1kk.assertion.collection.IntArrayAssert;
import io.github.ones1kk.assertion.collection.IterableAssert;
import io.github.ones1kk.assertion.collection.ListAssert;
import io.github.ones1kk.assertion.collection.LongArrayAssert;
import io.github.ones1kk.assertion.collection.MapAssert;
import io.github.ones1kk.assertion.collection.ObjectArrayAssert;
import io.github.ones1kk.assertion.collection.ShortArrayAssert;
import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.core.AssertFactory;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.Violations;
import io.github.ones1kk.assertion.internal.Chain;
import io.github.ones1kk.assertion.internal.FailureHandler;
import io.github.ones1kk.assertion.io.FileAssert;
import io.github.ones1kk.assertion.io.PathAssert;
import io.github.ones1kk.assertion.io.UriAssert;
import io.github.ones1kk.assertion.io.UrlAssert;
import io.github.ones1kk.assertion.lang.BooleanAssert;
import io.github.ones1kk.assertion.lang.CharacterAssert;
import io.github.ones1kk.assertion.lang.ClassAssert;
import io.github.ones1kk.assertion.lang.ComparableAssert;
import io.github.ones1kk.assertion.number.BigDecimalAssert;
import io.github.ones1kk.assertion.number.BigIntegerAssert;
import io.github.ones1kk.assertion.number.ByteAssert;
import io.github.ones1kk.assertion.number.DoubleAssert;
import io.github.ones1kk.assertion.number.FloatAssert;
import io.github.ones1kk.assertion.number.IntegerAssert;
import io.github.ones1kk.assertion.number.LongAssert;
import io.github.ones1kk.assertion.number.ShortAssert;
import io.github.ones1kk.assertion.object.ObjectAssert;
import io.github.ones1kk.assertion.optional.OptionalAssert;
import io.github.ones1kk.assertion.optional.OptionalDoubleAssert;
import io.github.ones1kk.assertion.optional.OptionalIntAssert;
import io.github.ones1kk.assertion.optional.OptionalLongAssert;
import io.github.ones1kk.assertion.text.CharSequenceAssert;
import io.github.ones1kk.assertion.text.StringAssert;
import io.github.ones1kk.assertion.throwable.ThrowableAssert;
import io.github.ones1kk.assertion.time.InstantAssert;
import io.github.ones1kk.assertion.time.LocalDateAssert;
import io.github.ones1kk.assertion.time.LocalDateTimeAssert;
import io.github.ones1kk.assertion.time.LocalTimeAssert;
import io.github.ones1kk.assertion.time.MonthAssert;
import io.github.ones1kk.assertion.time.MonthDayAssert;
import io.github.ones1kk.assertion.time.OffsetDateTimeAssert;
import io.github.ones1kk.assertion.time.YearAssert;
import io.github.ones1kk.assertion.time.ZonedDateTimeAssert;
import java.io.File;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.Year;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import org.jspecify.annotations.Nullable;

/**
 * The checks of one validation block: the same {@code that(...)} overloads as {@link Asserts}, on an instance whose
 * failures are collected instead of thrown. A failed check does not stop the block; the next check runs. Get an
 * instance from {@link Asserts#collect(java.util.function.Consumer)} or
 * {@link Asserts#checkAll(java.util.function.Consumer)}.
 *
 * <pre>{@code
 * Asserts.checkAll(v -> {
 *     v.that(order.amount()).as("amount").isPositive();
 *     v.that(order.items()).as("items").isNotEmpty();
 *     v.that(order.customer(), CustomerAssert::new).hasEmail();
 * });
 * }</pre>
 *
 * <p>Only failed checks are collected. A wrongly written check ({@code IllegalArgumentException}) and any other
 * exception thrown in the block propagate. A failed navigation ({@code first()} on an empty list) is one failure, and
 * the checks after it on the derived assert do nothing. An instance belongs to one block and is not thread-safe: use
 * it from one thread at a time.
 */
public final class Validation {

    private final List<Failure> failures = new ArrayList<>();

    private final FailureHandler collector = (failure, cause, factory) -> failures.add(failure);

    /**
     * Creates an empty validation. {@link Asserts#collect(java.util.function.Consumer)} and
     * {@link Asserts#checkAll(java.util.function.Consumer)} are the usual way to get one; create it directly when the
     * checks cannot run inside a {@code Consumer}, for example in a Kotlin inline function whose block suspends. Make
     * the checks, then read {@link #violations()}.
     */
    public Validation() {
    }

    /**
     * Creates an assert on a {@code boolean} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public BooleanAssert that(boolean actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Boolean} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public BooleanAssert that(@Nullable Boolean actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code byte} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public ByteAssert that(byte actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Byte} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public ByteAssert that(@Nullable Byte actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code short} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public ShortAssert that(short actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Short} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public ShortAssert that(@Nullable Short actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code int} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public IntegerAssert that(int actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Integer} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public IntegerAssert that(@Nullable Integer actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code long} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public LongAssert that(long actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Long} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public LongAssert that(@Nullable Long actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code float} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public FloatAssert that(float actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Float} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public FloatAssert that(@Nullable Float actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code double} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public DoubleAssert that(double actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Double} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public DoubleAssert that(@Nullable Double actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code char} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public CharacterAssert that(char actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Character} value.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public CharacterAssert that(@Nullable Character actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code BigInteger}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public BigIntegerAssert that(@Nullable BigInteger actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code BigDecimal}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public BigDecimalAssert that(@Nullable BigDecimal actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code String}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public StringAssert that(@Nullable String actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code CharSequence}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public CharSequenceAssert that(@Nullable CharSequence actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code StringBuilder}, which is also {@code Comparable}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public CharSequenceAssert that(@Nullable StringBuilder actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code StringBuffer}, which is also {@code Comparable}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public CharSequenceAssert that(@Nullable StringBuffer actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Iterable}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <E> the type of the elements
     * @return the new assert
     */
    public <E extends @Nullable Object> IterableAssert<E> that(@Nullable Iterable<? extends E> actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Collection}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <E> the type of the elements
     * @return the new assert
     */
    public <E extends @Nullable Object> CollectionAssert<E> that(@Nullable Collection<? extends E> actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code List}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <E> the type of the elements
     * @return the new assert
     */
    public <E extends @Nullable Object> ListAssert<E> that(@Nullable List<? extends E> actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on an object array.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <E> the type of the elements
     * @return the new assert
     */
    public <E extends @Nullable Object> ObjectArrayAssert<E> that(E @Nullable [] actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code boolean[]}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public BooleanArrayAssert that(boolean @Nullable [] actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code byte[]}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public ByteArrayAssert that(byte @Nullable [] actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code char[]}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public CharArrayAssert that(char @Nullable [] actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code short[]}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public ShortArrayAssert that(short @Nullable [] actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code int[]}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public IntArrayAssert that(int @Nullable [] actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code long[]}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public LongArrayAssert that(long @Nullable [] actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code float[]}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public FloatArrayAssert that(float @Nullable [] actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code double[]}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public DoubleArrayAssert that(double @Nullable [] actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Map}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <K> the type of the keys
     * @param <V> the type of the values
     * @return the new assert
     */
    public <K extends @Nullable Object, V extends @Nullable Object> MapAssert<K, V> that(@Nullable Map<? extends K, ? extends V> actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on an {@code Optional}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the contained value
     * @return the new assert
     */
    public <T> OptionalAssert<T> that(@Nullable Optional<? extends T> actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on an {@code OptionalInt}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public OptionalIntAssert that(@Nullable OptionalInt actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on an {@code OptionalLong}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public OptionalLongAssert that(@Nullable OptionalLong actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on an {@code OptionalDouble}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public OptionalDoubleAssert that(@Nullable OptionalDouble actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Instant}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public InstantAssert that(@Nullable Instant actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code LocalDate}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public LocalDateAssert that(@Nullable LocalDate actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code LocalDateTime}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public LocalDateTimeAssert that(@Nullable LocalDateTime actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code LocalTime}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public LocalTimeAssert that(@Nullable LocalTime actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code ZonedDateTime}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public ZonedDateTimeAssert that(@Nullable ZonedDateTime actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code OffsetDateTime}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public OffsetDateTimeAssert that(@Nullable OffsetDateTime actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Year}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public YearAssert that(@Nullable Year actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Month}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public MonthAssert that(@Nullable Month actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code MonthDay}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public MonthDayAssert that(@Nullable MonthDay actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Path}, which is also {@code Iterable} and {@code Comparable}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public PathAssert that(@Nullable Path actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code File}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public FileAssert that(@Nullable File actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code Class}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public ClassAssert that(@Nullable Class<?> actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code URI}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public UriAssert that(@Nullable URI actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a {@code URL}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public UrlAssert that(@Nullable URL actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on a throwable.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the throwable
     * @return the new assert
     */
    public <T extends Throwable> ThrowableAssert<T> that(@Nullable T actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on any {@code Comparable} value without a dedicated overload.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the value
     * @return the new assert
     */
    public <T extends Comparable<? super T>> ComparableAssert<T> that(@Nullable T actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an assert on any value without a dedicated overload.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the value
     * @return the new assert
     */
    public <T> ObjectAssert<T> that(@Nullable T actual) {
        return collect(Asserts.that(actual));
    }

    /**
     * Creates an {@link ObjectAssert}, whatever the type of {@code actual}; use it for a {@code null} literal.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the value
     * @return the new assert
     */
    public <T> ObjectAssert<T> thatObject(@Nullable T actual) {
        return collect(Asserts.thatObject(actual));
    }

    /**
     * Creates a {@link ComparableAssert} for a value that matches several overloads.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the value
     * @return the new assert
     */
    public <T extends Comparable<? super T>> ComparableAssert<T> thatComparable(@Nullable T actual) {
        return collect(Asserts.thatComparable(actual));
    }

    /**
     * Creates an {@link IterableAssert} for a value that matches several overloads.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param <E> the type of the elements
     * @return the new assert
     */
    public <E extends @Nullable Object> IterableAssert<E> thatIterable(@Nullable Iterable<? extends E> actual) {
        return collect(Asserts.thatIterable(actual));
    }

    /**
     * Creates a {@link CharSequenceAssert} for a value that matches several overloads, such as a {@code CharBuffer}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public CharSequenceAssert thatCharSequence(@Nullable CharSequence actual) {
        return collect(Asserts.thatCharSequence(actual));
    }

    /**
     * Creates the assert {@code factory} makes for {@code actual}: {@code that(money, MoneyAssert::new)}.
     * A failure of the assert, or of an assert derived from it, is collected by this validation.
     *
     * @param actual the value under test; may be null
     * @param factory creates the assert
     * @param <T> the type of the value
     * @param <S> the type of the assert
     * @return the new assert
     * @throws IllegalArgumentException if {@code factory} is null
     * @throws IllegalStateException if {@code factory} returns null
     */
    public <T, S extends AbstractAssert<?, ?>> S that(@Nullable T actual, AssertFactory<T, S> factory) {
        return collect(Asserts.that(actual, factory));
    }

    /**
     * Returns the failures collected so far.
     *
     * @return the violations; a snapshot
     */
    public Violations violations() {
        return new Violations(failures);
    }

    private <S extends AbstractAssert<?, ?>> S collect(S assertion) {
        Chain.of(assertion).bind(collector);
        return assertion;
    }
}
