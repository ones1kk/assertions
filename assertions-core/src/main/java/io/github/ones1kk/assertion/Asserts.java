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
import io.github.ones1kk.assertion.collection.Tuple;
import io.github.ones1kk.assertion.config.AssertionsConfiguration;
import io.github.ones1kk.assertion.core.AbstractAssert;
import io.github.ones1kk.assertion.core.AssertFactory;
import io.github.ones1kk.assertion.core.ThrowingRunnable;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.Violations;
import io.github.ones1kk.assertion.failure.ViolationsException;
import io.github.ones1kk.assertion.internal.Args;
import io.github.ones1kk.assertion.internal.Chain;
import io.github.ones1kk.assertion.internal.GlobalConfiguration;
import io.github.ones1kk.assertion.internal.Templates;
import io.github.ones1kk.assertion.internal.Throwables;
import io.github.ones1kk.assertion.io.FileAssert;
import io.github.ones1kk.assertion.io.PathAssert;
import io.github.ones1kk.assertion.io.UriAssert;
import io.github.ones1kk.assertion.io.UrlAssert;
import io.github.ones1kk.assertion.lang.BooleanAssert;
import io.github.ones1kk.assertion.lang.CharacterAssert;
import io.github.ones1kk.assertion.lang.ClassAssert;
import io.github.ones1kk.assertion.lang.ComparableAssert;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import io.github.ones1kk.assertion.number.BigDecimalAssert;
import io.github.ones1kk.assertion.number.BigIntegerAssert;
import io.github.ones1kk.assertion.number.ByteAssert;
import io.github.ones1kk.assertion.number.DoubleAssert;
import io.github.ones1kk.assertion.number.FloatAssert;
import io.github.ones1kk.assertion.number.IntegerAssert;
import io.github.ones1kk.assertion.number.LongAssert;
import io.github.ones1kk.assertion.number.ShortAssert;
import io.github.ones1kk.assertion.number.Tolerance;
import io.github.ones1kk.assertion.object.ObjectAssert;
import io.github.ones1kk.assertion.optional.OptionalAssert;
import io.github.ones1kk.assertion.optional.OptionalDoubleAssert;
import io.github.ones1kk.assertion.optional.OptionalIntAssert;
import io.github.ones1kk.assertion.optional.OptionalLongAssert;
import io.github.ones1kk.assertion.text.CharSequenceAssert;
import io.github.ones1kk.assertion.text.StringAssert;
import io.github.ones1kk.assertion.throwable.ThrowableAssert;
import io.github.ones1kk.assertion.throwable.ThrowableTypeAssert;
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
import java.util.AbstractMap;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * The entry point: {@code Asserts.that(actual)}. Each overload returns the assert class for the static type of
 * {@code actual}; see the README for the table of types.
 */
public final class Asserts {

    private Asserts() {
    }

    // ---- primitives and wrappers ----

    /**
     * Creates an assert on a {@code boolean} value.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public static BooleanAssert that(boolean actual) {
        return new BooleanAssert(actual);
    }

    /**
     * Creates an assert on a {@code Boolean} value.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static BooleanAssert that(@Nullable Boolean actual) {
        return new BooleanAssert(actual);
    }

    /**
     * Creates an assert on a {@code byte} value.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public static ByteAssert that(byte actual) {
        return new ByteAssert(actual);
    }

    /**
     * Creates an assert on a {@code Byte} value.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static ByteAssert that(@Nullable Byte actual) {
        return new ByteAssert(actual);
    }

    /**
     * Creates an assert on a {@code short} value.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public static ShortAssert that(short actual) {
        return new ShortAssert(actual);
    }

    /**
     * Creates an assert on a {@code Short} value.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static ShortAssert that(@Nullable Short actual) {
        return new ShortAssert(actual);
    }

    /**
     * Creates an assert on a {@code int} value.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public static IntegerAssert that(int actual) {
        return new IntegerAssert(actual);
    }

    /**
     * Creates an assert on a {@code Integer} value.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static IntegerAssert that(@Nullable Integer actual) {
        return new IntegerAssert(actual);
    }

    /**
     * Creates an assert on a {@code long} value.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public static LongAssert that(long actual) {
        return new LongAssert(actual);
    }

    /**
     * Creates an assert on a {@code Long} value.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static LongAssert that(@Nullable Long actual) {
        return new LongAssert(actual);
    }

    /**
     * Creates an assert on a {@code float} value.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public static FloatAssert that(float actual) {
        return new FloatAssert(actual);
    }

    /**
     * Creates an assert on a {@code Float} value.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static FloatAssert that(@Nullable Float actual) {
        return new FloatAssert(actual);
    }

    /**
     * Creates an assert on a {@code double} value.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public static DoubleAssert that(double actual) {
        return new DoubleAssert(actual);
    }

    /**
     * Creates an assert on a {@code Double} value.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static DoubleAssert that(@Nullable Double actual) {
        return new DoubleAssert(actual);
    }

    /**
     * Creates an assert on a {@code char} value.
     *
     * @param actual the value under test
     * @return the new assert
     */
    public static CharacterAssert that(char actual) {
        return new CharacterAssert(actual);
    }

    /**
     * Creates an assert on a {@code Character} value.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static CharacterAssert that(@Nullable Character actual) {
        return new CharacterAssert(actual);
    }

    /**
     * Creates an assert on a {@code BigInteger}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static BigIntegerAssert that(@Nullable BigInteger actual) {
        return new BigIntegerAssert(actual);
    }

    /**
     * Creates an assert on a {@code BigDecimal}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static BigDecimalAssert that(@Nullable BigDecimal actual) {
        return new BigDecimalAssert(actual);
    }

    // ---- text ----

    /**
     * Creates an assert on a {@code String}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static StringAssert that(@Nullable String actual) {
        return new StringAssert(actual);
    }

    /**
     * Creates an assert on a {@code CharSequence}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static CharSequenceAssert that(@Nullable CharSequence actual) {
        return new CharSequenceAssert(actual);
    }

    /**
     * Creates an assert on a {@code StringBuilder}, which is also {@code Comparable}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static CharSequenceAssert that(@Nullable StringBuilder actual) {
        return new CharSequenceAssert(actual);
    }

    /**
     * Creates an assert on a {@code StringBuffer}, which is also {@code Comparable}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static CharSequenceAssert that(@Nullable StringBuffer actual) {
        return new CharSequenceAssert(actual);
    }

    // ---- groups ----

    /**
     * Creates an assert on a {@code Iterable}.
     *
     * @param actual the value under test; may be null
     * @param <E> the type of the elements
     * @return the new assert
     */
    public static <E extends @Nullable Object> IterableAssert<E> that(@Nullable Iterable<? extends E> actual) {
        return new IterableAssert<>(actual);
    }

    /**
     * Creates an assert on a {@code Collection}.
     *
     * @param actual the value under test; may be null
     * @param <E> the type of the elements
     * @return the new assert
     */
    public static <E extends @Nullable Object> CollectionAssert<E> that(@Nullable Collection<? extends E> actual) {
        return new CollectionAssert<>(actual);
    }

    /**
     * Creates an assert on a {@code List}.
     *
     * @param actual the value under test; may be null
     * @param <E> the type of the elements
     * @return the new assert
     */
    public static <E extends @Nullable Object> ListAssert<E> that(@Nullable List<? extends E> actual) {
        return new ListAssert<>(actual);
    }

    /**
     * Creates an assert on an object array.
     *
     * @param actual the value under test; may be null
     * @param <E> the type of the elements
     * @return the new assert
     */
    public static <E extends @Nullable Object> ObjectArrayAssert<E> that(E @Nullable [] actual) {
        return new ObjectArrayAssert<>(actual);
    }

    /**
     * Creates an assert on a {@code boolean[]}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static BooleanArrayAssert that(boolean @Nullable [] actual) {
        return new BooleanArrayAssert(actual);
    }

    /**
     * Creates an assert on a {@code byte[]}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static ByteArrayAssert that(byte @Nullable [] actual) {
        return new ByteArrayAssert(actual);
    }

    /**
     * Creates an assert on a {@code char[]}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static CharArrayAssert that(char @Nullable [] actual) {
        return new CharArrayAssert(actual);
    }

    /**
     * Creates an assert on a {@code short[]}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static ShortArrayAssert that(short @Nullable [] actual) {
        return new ShortArrayAssert(actual);
    }

    /**
     * Creates an assert on a {@code int[]}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static IntArrayAssert that(int @Nullable [] actual) {
        return new IntArrayAssert(actual);
    }

    /**
     * Creates an assert on a {@code long[]}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static LongArrayAssert that(long @Nullable [] actual) {
        return new LongArrayAssert(actual);
    }

    /**
     * Creates an assert on a {@code float[]}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static FloatArrayAssert that(float @Nullable [] actual) {
        return new FloatArrayAssert(actual);
    }

    /**
     * Creates an assert on a {@code double[]}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static DoubleArrayAssert that(double @Nullable [] actual) {
        return new DoubleArrayAssert(actual);
    }

    /**
     * Creates an assert on a {@code Map}.
     *
     * @param actual the value under test; may be null
     * @param <K> the type of the keys
     * @param <V> the type of the values
     * @return the new assert
     */
    public static <K extends @Nullable Object, V extends @Nullable Object> MapAssert<K, V> that(@Nullable Map<? extends K, ? extends V> actual) {
        return new MapAssert<>(actual);
    }

    // ---- optionals ----

    /**
     * Creates an assert on an {@code Optional}.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the contained value
     * @return the new assert
     */
    public static <T> OptionalAssert<T> that(@Nullable Optional<? extends T> actual) {
        return new OptionalAssert<>(actual);
    }

    /**
     * Creates an assert on an {@code OptionalInt}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static OptionalIntAssert that(@Nullable OptionalInt actual) {
        return new OptionalIntAssert(actual);
    }

    /**
     * Creates an assert on an {@code OptionalLong}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static OptionalLongAssert that(@Nullable OptionalLong actual) {
        return new OptionalLongAssert(actual);
    }

    /**
     * Creates an assert on an {@code OptionalDouble}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static OptionalDoubleAssert that(@Nullable OptionalDouble actual) {
        return new OptionalDoubleAssert(actual);
    }

    // ---- java.time ----

    /**
     * Creates an assert on a {@code Instant}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static InstantAssert that(@Nullable Instant actual) {
        return new InstantAssert(actual);
    }

    /**
     * Creates an assert on a {@code LocalDate}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static LocalDateAssert that(@Nullable LocalDate actual) {
        return new LocalDateAssert(actual);
    }

    /**
     * Creates an assert on a {@code LocalDateTime}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static LocalDateTimeAssert that(@Nullable LocalDateTime actual) {
        return new LocalDateTimeAssert(actual);
    }

    /**
     * Creates an assert on a {@code LocalTime}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static LocalTimeAssert that(@Nullable LocalTime actual) {
        return new LocalTimeAssert(actual);
    }

    /**
     * Creates an assert on a {@code ZonedDateTime}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static ZonedDateTimeAssert that(@Nullable ZonedDateTime actual) {
        return new ZonedDateTimeAssert(actual);
    }

    /**
     * Creates an assert on a {@code OffsetDateTime}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static OffsetDateTimeAssert that(@Nullable OffsetDateTime actual) {
        return new OffsetDateTimeAssert(actual);
    }

    /**
     * Creates an assert on a {@code Year}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static YearAssert that(@Nullable Year actual) {
        return new YearAssert(actual);
    }

    /**
     * Creates an assert on a {@code Month}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static MonthAssert that(@Nullable Month actual) {
        return new MonthAssert(actual);
    }

    /**
     * Creates an assert on a {@code MonthDay}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static MonthDayAssert that(@Nullable MonthDay actual) {
        return new MonthDayAssert(actual);
    }

    // ---- files, classes, URIs ----

    /**
     * Creates an assert on a {@code Path}, which is also {@code Iterable} and {@code Comparable}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static PathAssert that(@Nullable Path actual) {
        return new PathAssert(actual);
    }

    /**
     * Creates an assert on a {@code File}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static FileAssert that(@Nullable File actual) {
        return new FileAssert(actual);
    }

    /**
     * Creates an assert on a {@code Class}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static ClassAssert that(@Nullable Class<?> actual) {
        return new ClassAssert(actual);
    }

    /**
     * Creates an assert on a {@code URI}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static UriAssert that(@Nullable URI actual) {
        return new UriAssert(actual);
    }

    /**
     * Creates an assert on a {@code URL}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static UrlAssert that(@Nullable URL actual) {
        return new UrlAssert(actual);
    }

    // ---- throwables ----

    /**
     * Creates an assert on a throwable.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the throwable
     * @return the new assert
     */
    public static <T extends Throwable> ThrowableAssert<T> that(@Nullable T actual) {
        return new ThrowableAssert<>(actual);
    }

    /**
     * Runs {@code code} and creates an assert on what it throws.
     *
     * @param code the code to run
     * @return an assert on the thrown throwable
     * @throws AssertException if nothing is thrown
     * @throws IllegalArgumentException if {@code code} is null
     */
    public static ThrowableAssert<Throwable> thatThrownBy(ThrowingRunnable code) {
        Throwable thrown = catchThrowable(code);
        ThrowableAssert<Throwable> assertion = new ThrowableAssert<>(thrown);
        Throwables.requireThrown(assertion, thrown);
        return assertion;
    }

    /**
     * Runs {@code code} and creates an assert on what it throws, or on null when nothing is thrown; use {@code doesNotThrowAnyException()}.
     *
     * @param code the code to run
     * @return an assert on the thrown throwable or on null
     * @throws IllegalArgumentException if {@code code} is null
     */
    public static ThrowableAssert<Throwable> thatCode(ThrowingRunnable code) {
        return new ThrowableAssert<>(catchThrowable(code));
    }

    /**
     * Starts an assertion that code throws an instance of {@code type}: {@code thatExceptionOfType(IOException.class).isThrownBy(...)}.
     *
     * @param type the expected type
     * @param <T> the expected type
     * @return an object whose {@code isThrownBy} runs the code
     * @throws IllegalArgumentException if {@code type} is null
     */
    public static <T extends Throwable> ThrowableTypeAssert<T> thatExceptionOfType(Class<T> type) {
        return new ThrowableTypeAssert<>(Args.notNull(type, "type"));
    }

    /**
     * Runs {@code code} and returns what it throws.
     *
     * @param code the code to run
     * @return the thrown throwable, or null when nothing is thrown
     * @throws IllegalArgumentException if {@code code} is null
     */
    public static @Nullable Throwable catchThrowable(ThrowingRunnable code) {
        Args.notNull(code, "code");
        try {
            code.run();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    /**
     * Runs {@code code} and returns what it throws when that is an instance of {@code type}.
     *
     * @param type the expected type
     * @param code the code to run
     * @param <T> the expected type
     * @return the thrown throwable, or null when nothing is thrown
     * @throws AssertException if something that is not an instance of {@code type} is thrown
     * @throws IllegalArgumentException if an argument is null
     */
    public static <T extends Throwable> @Nullable T catchThrowableOfType(Class<T> type, ThrowingRunnable code) {
        Args.notNull(type, "type");
        Throwable thrown = catchThrowable(code);
        if (thrown == null) {
            return null;
        }
        if (type.isInstance(thrown)) {
            return type.cast(thrown);
        }
        throw Chain.raise(Chain.standalone(Fact.of("expected thrown exception to be an instance of", type),
                Fact.of("but was", thrown)), thrown);
    }


    // ---- fallbacks (keep these two last of the that overloads) ----

    /**
     * Creates an assert on any {@code Comparable} value without a dedicated overload.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the value
     * @return the new assert
     */
    public static <T extends Comparable<? super T>> ComparableAssert<T> that(@Nullable T actual) {
        return new ComparableAssert<>(actual);
    }

    /**
     * Creates an assert on any value without a dedicated overload.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the value
     * @return the new assert
     */
    public static <T> ObjectAssert<T> that(@Nullable T actual) {
        return new ObjectAssert<>(actual);
    }

    // ---- explicit entry points, for arguments that match several overloads ----

    /**
     * Creates an {@link ObjectAssert}, whatever the type of {@code actual}; use it for a {@code null} literal.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the value
     * @return the new assert
     */
    public static <T> ObjectAssert<T> thatObject(@Nullable T actual) {
        return new ObjectAssert<>(actual);
    }

    /**
     * Creates a {@link ComparableAssert} for a value that matches several overloads.
     *
     * @param actual the value under test; may be null
     * @param <T> the type of the value
     * @return the new assert
     */
    public static <T extends Comparable<? super T>> ComparableAssert<T> thatComparable(@Nullable T actual) {
        return new ComparableAssert<>(actual);
    }

    /**
     * Creates an {@link IterableAssert} for a value that matches several overloads.
     *
     * @param actual the value under test; may be null
     * @param <E> the type of the elements
     * @return the new assert
     */
    public static <E extends @Nullable Object> IterableAssert<E> thatIterable(@Nullable Iterable<? extends E> actual) {
        return new IterableAssert<>(actual);
    }

    /**
     * Creates a {@link CharSequenceAssert} for a value that matches several overloads, such as a {@code CharBuffer}.
     *
     * @param actual the value under test; may be null
     * @return the new assert
     */
    public static CharSequenceAssert thatCharSequence(@Nullable CharSequence actual) {
        return new CharSequenceAssert(actual);
    }

    // ---- custom assert classes ----

    /**
     * Creates the assert {@code factory} makes for {@code actual}: {@code that(money, MoneyAssert::new)}.
     *
     * @param actual the value under test; may be null
     * @param factory creates the assert
     * @param <T> the type of the value
     * @param <S> the type of the assert
     * @return the new assert
     * @throws IllegalArgumentException if {@code factory} is null
     * @throws IllegalStateException if {@code factory} returns null
     */
    public static <T, S extends AbstractAssert<?, ?>> S that(@Nullable T actual, AssertFactory<T, S> factory) {
        Args.notNull(factory, "factory");
        S created = factory.create(actual);
        if (created == null) {
            throw new IllegalStateException("the factory returned null");
        }
        return created;
    }

    // ---- collecting every failure ----

    /**
     * Runs {@code block} with a {@link Validation} and returns the failures of its checks instead of throwing the
     * first one. Every check of the block runs.
     *
     * <pre>{@code
     * Violations violations = Asserts.collect(v -> {
     *     v.that(order.amount()).as("amount").isPositive();
     *     v.that(order.items()).as("items").isNotEmpty();
     * });
     * }</pre>
     *
     * @param block the checks, made through the {@code Validation} it receives
     * @return the failures, in the order the checks failed; empty when every check passed
     * @throws IllegalArgumentException if {@code block} is null, or a check in it is wrongly written
     */
    public static Violations collect(Consumer<? super Validation> block) {
        Args.notNull(block, "block");
        Validation validation = new Validation();
        block.accept(validation);
        return validation.violations();
    }

    /**
     * Runs {@code block} with a {@link Validation} and throws one exception with every failure of its checks, if
     * any check failed. The same as {@code collect(block).throwIfAny()}.
     *
     * <pre>{@code
     * Asserts.checkAll(v -> {
     *     v.that(request.name()).as("name").isNotBlank();
     *     v.that(request.age()).as("age").isBetween(0, 150);
     * });
     * }</pre>
     *
     * @param block the checks, made through the {@code Validation} it receives
     * @throws ViolationsException if at least one check failed
     * @throws IllegalArgumentException if {@code block} is null, or a check in it is wrongly written
     */
    public static void checkAll(Consumer<? super Validation> block) {
        collect(block).throwIfAny();
    }

    // ---- helpers ----

    /**
     * A tolerance that accepts {@code |actual - expected| <= tolerance}.
     *
     * @param tolerance the allowed difference
     * @return the tolerance
     * @throws IllegalArgumentException if {@code tolerance} is negative
     */
    public static Tolerance within(long tolerance) {
        Args.check(tolerance >= 0, "tolerance must be a finite number >= 0 but was: " + tolerance);
        return Tolerance.within(BigDecimal.valueOf(tolerance));
    }

    /**
     * A tolerance that accepts {@code |actual - expected| <= tolerance}, reading {@code tolerance} as the decimal
     * written ({@code BigDecimal.valueOf}).
     *
     * @param tolerance the allowed difference
     * @return the tolerance
     * @throws IllegalArgumentException if {@code tolerance} is NaN, infinite or negative
     */
    public static Tolerance within(double tolerance) {
        Args.check(Double.isFinite(tolerance) && tolerance >= 0, "tolerance must be a finite number >= 0 but was: " + tolerance);
        return Tolerance.within(BigDecimal.valueOf(tolerance));
    }

    /**
     * A tolerance that accepts {@code |actual - expected| <= tolerance}.
     *
     * @param tolerance the allowed difference
     * @return the tolerance
     * @throws IllegalArgumentException if {@code tolerance} is null or negative
     */
    public static Tolerance within(BigDecimal tolerance) {
        return Tolerance.within(tolerance);
    }

    /**
     * A tolerance that accepts {@code |actual - expected| < tolerance}.
     *
     * @param tolerance the bound of the difference
     * @return the tolerance
     * @throws IllegalArgumentException if {@code tolerance} is not positive
     */
    public static Tolerance byLessThan(long tolerance) {
        Args.check(tolerance > 0, "tolerance must be a finite number > 0 but was: " + tolerance);
        return Tolerance.byLessThan(BigDecimal.valueOf(tolerance));
    }

    /**
     * A tolerance that accepts {@code |actual - expected| < tolerance}.
     *
     * @param tolerance the bound of the difference
     * @return the tolerance
     * @throws IllegalArgumentException if {@code tolerance} is NaN, infinite or not positive
     */
    public static Tolerance byLessThan(double tolerance) {
        Args.check(Double.isFinite(tolerance) && tolerance > 0, "tolerance must be a finite number > 0 but was: " + tolerance);
        return Tolerance.byLessThan(BigDecimal.valueOf(tolerance));
    }

    /**
     * A tolerance that accepts {@code |actual - expected| < tolerance}.
     *
     * @param tolerance the bound of the difference
     * @return the tolerance
     * @throws IllegalArgumentException if {@code tolerance} is null or not positive
     */
    public static Tolerance byLessThan(BigDecimal tolerance) {
        return Tolerance.byLessThan(tolerance);
    }

    /**
     * A tolerance that accepts {@code |actual - expected| <= |expected| * percentage / 100}. With {@code expected}
     * zero only zero is close.
     *
     * @param percentage the allowed difference in percent of {@code expected}
     * @return the tolerance
     * @throws IllegalArgumentException if {@code percentage} is NaN, infinite or negative
     */
    public static Tolerance withinPercentage(double percentage) {
        Args.check(Double.isFinite(percentage) && percentage >= 0, "percentage must be a finite number >= 0 but was: " + percentage);
        return Tolerance.withinPercentage(BigDecimal.valueOf(percentage));
    }

    /**
     * Creates a {@link Tuple}, for example to compare with {@code extracting(f1, f2)}. A null array is one null value.
     *
     * @param values the values
     * @return the tuple
     */
    public static Tuple tuple(@Nullable Object... values) {
        return Tuple.of(values);
    }

    /**
     * Creates a map entry; unlike {@code Map.entry}, the key and the value may be null.
     *
     * @param key the key
     * @param value the value
     * @param <K> the type of the key
     * @param <V> the type of the value
     * @return the entry
     */
    public static <K extends @Nullable Object, V extends @Nullable Object> Map.Entry<K, V> entry(K key, V value) {
        return new AbstractMap.SimpleImmutableEntry<>(key, value);
    }

    /**
     * Always fails with {@code message}, whose {@code {}} placeholders are filled with {@code args}. Declared to
     * return {@code T} so that it can be used as an expression.
     *
     * @param message the message
     * @param args the values of the placeholders
     * @param <T> any type
     * @return never returns
     * @throws AssertException always
     * @throws IllegalArgumentException if {@code message} is null
     */
    public static <T> T fail(String message, Object... args) {
        Args.notNull(message, "message");
        String text = Templates.format(message, args == null ? new Object[0] : args);
        throw Chain.raise(new Failure(null, null, text, List.of()), null);
    }

    // ---- process-wide defaults ----

    /**
     * Sets the representation used by every chain that has none of its own, including chains created earlier.
     *
     * @param representation the representation
     * @throws IllegalArgumentException if {@code representation} is null
     */
    public static void setDefaultRepresentation(Representation representation) {
        GlobalConfiguration.setRepresentation(Args.notNull(representation, "representation"));
    }

    /**
     * Sets the message formatter used by every chain that has none of its own, including chains created earlier.
     *
     * @param formatter the formatter
     * @throws IllegalArgumentException if {@code formatter} is null
     */
    public static void setDefaultMessageFormatter(MessageFormatter formatter) {
        GlobalConfiguration.setFormatter(Args.notNull(formatter, "formatter"));
    }

    /**
     * Sets the exception factory used by every chain that has none of its own, including chains created earlier,
     * and by {@link #fail(String, Object...)} and {@link #catchThrowableOfType(Class, ThrowingRunnable)}.
     *
     * @param factory the exception factory
     * @throws IllegalArgumentException if {@code factory} is null
     */
    public static void setDefaultExceptionFactory(ExceptionFactory factory) {
        GlobalConfiguration.setExceptionFactory(Args.notNull(factory, "factory"));
    }

    /**
     * Clears the defaults set with the {@code setDefault...} methods. The discovered configuration applies again
     * (see {@link #loadConfiguration()}), or the built-in values when there is none.
     */
    public static void resetDefaults() {
        GlobalConfiguration.reset();
    }

    /**
     * Discovers the {@link AssertionsConfiguration} implementations now, if that has not happened yet. Call it at
     * start-up: discovery otherwise happens on the first failure, where an error in a configuration cannot be
     * reported and the built-in values are used instead.
     *
     * @throws IllegalStateException if a configuration could not be loaded; its error is the cause
     */
    public static void loadConfiguration() {
        GlobalConfiguration.load();
    }
}
