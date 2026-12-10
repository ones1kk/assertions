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

import static io.github.ones1kk.assertion.Asserts.catchThrowable;
import static io.github.ones1kk.assertion.Asserts.catchThrowableOfType;
import static io.github.ones1kk.assertion.Asserts.entry;
import static io.github.ones1kk.assertion.Asserts.fail;
import static io.github.ones1kk.assertion.Asserts.that;
import static io.github.ones1kk.assertion.Asserts.thatCharSequence;
import static io.github.ones1kk.assertion.Asserts.thatCode;
import static io.github.ones1kk.assertion.Asserts.thatComparable;
import static io.github.ones1kk.assertion.Asserts.thatExceptionOfType;
import static io.github.ones1kk.assertion.Asserts.thatIterable;
import static io.github.ones1kk.assertion.Asserts.thatObject;
import static io.github.ones1kk.assertion.Asserts.thatThrownBy;
import static io.github.ones1kk.assertion.Asserts.tuple;
import static io.github.ones1kk.assertion.Asserts.within;
import static io.github.ones1kk.assertion.Asserts.withinPercentage;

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
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Every entry point and navigation method returns its declared type, and the chain keeps that type. */
@SuppressWarnings("unused")
class EntryPointTypingTest {

    record User(String name, int age) {
    }

    @Test
    void groups() {
        List<String> list = List.of("a");
        ListAssert<String> l1 = that(list).contains("a").hasSize(1).doesNotContainNull().as("x").containsExactly("a").isEqualTo(List.of("a"));
        ListAssert<String> l2 = that(new ArrayList<>(list)).containsExactlyInAnyOrder("a");
        CollectionAssert<String> c1 = that(new HashSet<>(list)).contains("a");
        CollectionAssert<String> c2 = that(new ArrayDeque<>(list)).contains("a");
        Collection<Integer> coll = List.of(1, 2);
        CollectionAssert<Integer> c3 = that(coll).contains(1, 2).allMatch(i -> i > 0);
        Iterable<String> it = list;
        IterableAssert<String> i1 = that(it).contains("a");
        i1.first().isEqualTo("a");
        that(list).matches(l -> l.get(0).equals("a"));
        that(new HashSet<>(list)).matches(s -> s.size() == 1);
        List<? extends Number> nums = List.of(1, 2L);
        Asserts.<Number>that(nums).contains(1, 2L);
        that(nums).hasSize(2).allMatch(n -> n.intValue() > 0);
        Map<String, ? extends Number> wm = Map.of("a", 1);
        Asserts.<String, Number>that(wm).containsValue(1);
    }

    @Test
    void arrays() {
        ObjectArrayAssert<String> a1 = that(new String[] {"a"}).contains("a").hasSize(1);
        ObjectArrayAssert<int[]> a2 = that(new int[][] {{1}}).hasSize(1);
        IntArrayAssert a3 = that(new int[] {1, 2}).contains(1, 2).containsExactly(1, 2).hasSize(2).isEqualTo(new int[] {1, 2});
        LongArrayAssert a4 = that(new long[] {1L}).contains(1L);
        ByteArrayAssert a5 = that(new byte[] {1}).contains((byte) 1).isEqualTo(new byte[] {1});
        CharArrayAssert a6 = that(new char[] {'a'}).contains('a');
        DoubleArrayAssert a7 = that(new double[] {1.5}).contains(1.5);
        BooleanArrayAssert a8 = that(new boolean[] {true}).contains(true);
        FloatArrayAssert a9 = that(new float[] {1f}).contains(1f);
        ShortArrayAssert a10 = that(new short[] {1}).contains((short) 1);
        ObjectArrayAssert<Integer> a11 = that(new Integer[] {1}).contains(1);
    }

    @Test
    void mapsAndText() {
        MapAssert<String, Integer> m1 = that(Map.of("k", 1, "j", 2)).containsKey("k").containsEntry("k", 1).containsValue(1)
                .containsKeys("k", "j").contains(entry("k", 1));
        ObjectAssert<Integer> m2 = that(Map.of("k", 1)).extractingByKey("k");
        IntegerAssert m3 = that(Map.of("k", 1)).extractingByKey("k", Asserts::that);
        StringAssert s1 = that("abc").isNotEmpty().hasLength(3).as("d").contains("b").matches("a.c").matches(s -> s.length() == 3).startsWith("a");
        CharSequenceAssert s2 = that(new StringBuilder("a")).contains("a");
        CharSequenceAssert s3 = that(new StringBuffer("a")).isNotBlank();
        CharSequence cs = "abc";
        CharSequenceAssert s4 = that(cs).hasLength(3);
    }

    @Test
    void numbers() {
        LongAssert n1 = that(6L).isGreaterThan(3).isLessThan(10).isBetween(1, 9).isEqualTo(6).isCloseTo(7, within(2)).isEven().isPositive();
        ShortAssert n2 = that((short) 5).isLessThan(10).isEqualTo(5);
        ByteAssert n3 = that((byte) 5).isLessThan(10).isOdd();
        IntegerAssert n4 = that(5).isEqualTo(5).isGreaterThan(1).isCloseTo(5, withinPercentage(1)).isNotEqualTo(6);
        DoubleAssert n5 = that(1.5).isCloseTo(1, within(1)).isGreaterThan(1).isCloseTo(1.0, withinPercentage(50)).isEqualTo(1.5).isNotNaN();
        FloatAssert n6 = that(1.5f).isLessThan(2).isCloseTo(1, within(0.5)).isEqualTo(1.5f);
        Long boxed = 5L;
        Long smallerLong = 4L;
        LongAssert n7 = that(boxed).isGreaterThan(smallerLong).isGreaterThan(3L).isEqualTo(boxed).isEqualTo((Object) boxed);
        Integer bi = 5;
        Integer biggerInt = 6;
        IntegerAssert n8 = that(bi).isEqualTo(bi).isLessThan(biggerInt).isPositive();
        Short bs = 5;
        Short biggerShort = 6;
        ShortAssert n9 = that(bs).isLessThan(biggerShort);
        Byte bb = 5;
        Byte biggerByte = 6;
        ByteAssert n10 = that(bb).isLessThan(biggerByte);
        BigDecimalAssert n11 = that(new BigDecimal("1.0")).isCloseTo(BigDecimal.ONE, within(new BigDecimal("0.1"))).isPositive()
                .isEqualByComparingTo("1.00").isEqualByComparingTo(BigDecimal.ONE);
        BigIntegerAssert n12 = that(BigInteger.TEN).isGreaterThan(BigInteger.ONE).isGreaterThan(3).isEven().isCloseTo(9, within(1));
        IntegerAssert n13 = that((Integer) null).isEqualTo((Integer) null);
        that(5).isEqualTo(5L);
        CharacterAssert ch1 = that('a').isLessThan('b').isLowerCase();
        CharacterAssert ch2 = that(Character.valueOf('a'));
        ComparableAssert<TimeUnit> cp1 = that(TimeUnit.SECONDS).isLessThan(TimeUnit.DAYS).isIn(TimeUnit.SECONDS, TimeUnit.DAYS);
        ComparableAssert<Duration> cp2 = that(Duration.ofSeconds(1)).isLessThan(Duration.ofSeconds(2));
        ComparableAssert<YearMonth> cp3 = that(YearMonth.of(2024, 1));
        ComparableAssert<UUID> cp4 = that(UUID.randomUUID());
        BooleanAssert b1 = that(true).isTrue();
        BooleanAssert b2 = that(Boolean.TRUE).isTrue();
    }

    @Test
    void time() {
        Instant now = Instant.parse("2024-01-01T00:00:00Z");
        ZonedDateTime zoned = ZonedDateTime.of(2024, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        InstantAssert t1 = that(now).isBefore(now.plusSeconds(1)).isCloseTo(now.plusMillis(500), Duration.ofSeconds(1));
        ZonedDateTimeAssert t2 = that(zoned.plusSeconds(1)).isAfter(zoned);
        OffsetDateTimeAssert t3 = that(OffsetDateTime.of(2024, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC));
        LocalDateTimeAssert t4 = that(LocalDateTime.of(2024, 1, 1, 0, 0)).isLeapYear();
        LocalTimeAssert t5 = that(LocalTime.NOON).isNoon();
        LocalDateAssert t6 = that(LocalDate.of(2024, 1, 1)).isBefore(LocalDate.MAX).isBetween(LocalDate.MIN, LocalDate.MAX);
        YearAssert t7 = that(Year.of(2024)).isLeapYear().isBefore(Year.of(2025));
        MonthAssert t8 = that(Month.MAY).isBefore(Month.JUNE);
        MonthDayAssert t9 = that(MonthDay.of(1, 1)).isBefore(MonthDay.of(1, 2));
    }

    @Test
    void filesClassesUris(@TempDir Path dir) throws IOException {
        Path x = Files.write(dir.resolve("x"), new byte[] {1});
        PathAssert p1 = that(x).exists();
        FileAssert p2 = that(x.toFile()).hasSize(1).isEqualTo(new File(x.toString()));
        ClassAssert cl1 = that(String.class).isFinal().isAssignableTo(CharSequence.class);
        UriAssert u1 = that(URI.create("http://a")).hasHost("a").hasNoPort();
        UrlAssert u2 = that(URI.create("http://a").toURL()).hasHost("a");
    }

    @Test
    void optionalsAndThrowables() {
        OptionalAssert<String> o1 = that(Optional.of("x")).isPresent().hasValue("x").hasValueMatching(v -> v.length() == 1)
                .hasValueSatisfying(v -> that(v).hasLength(1));
        StringAssert o2 = that(Optional.of("x")).value(Asserts::that);
        OptionalIntAssert o3 = that(OptionalInt.of(1)).hasValue(1);
        OptionalLongAssert o4 = that(OptionalLong.of(1)).hasValue(1);
        OptionalDoubleAssert o5 = that(OptionalDouble.of(1)).hasValue(1);
        ThrowableAssert<IllegalStateException> th1 = that(new IllegalStateException("x", new RuntimeException())).hasMessage("x")
                .hasCauseInstanceOf(RuntimeException.class).matches(e -> e.getMessage() != null);
        ThrowableAssert<Throwable> th2 = thatThrownBy(() -> {
            throw new Exception();
        }).isInstanceOf(Exception.class).hasMessage(null);
        ThrowableAssert<IOException> th3 = thatExceptionOfType(IOException.class).isThrownBy(() -> {
            throw new IOException("x");
        }).hasMessage("x");
        thatCode(() -> { }).doesNotThrowAnyException();
        Throwable caught = catchThrowable(() -> {
            throw new Exception();
        });
        IllegalStateException typed = catchThrowableOfType(IllegalStateException.class, () -> {
            throw new IllegalStateException();
        });
        StringAssert th4 = thatThrownBy(() -> {
            throw new Exception("m", new RuntimeException("c"));
        }).cause().message();
    }

    @Test
    void objectsAndNavigation() {
        ObjectAssert<User> ob1 = that(new User("k", 1)).returns("k", User::name).returns(1, User::age).matches(u -> u.age() > 0)
                .satisfies(u -> that(u.name()).isEqualTo("k"), u -> that(u.age()).isPositive());
        ObjectAssert<String> ob2 = that(new User("k", 1)).extracting(User::name);
        StringAssert ob3 = that(new User("k", 1)).extracting(User::name, Asserts::that);
        IntegerAssert ob4 = that(new User("k", 1)).extracting(User::age, Asserts::that);
        ObjectAssert<Object> ob5 = that((Object) null).isNull();
        ObjectAssert<Object> ob6 = thatObject(null).isNull();
        Object any = "text";
        StringAssert ob7 = that(any).asInstanceOf(String.class, Asserts::that).startsWith("t");
        ObjectAssert<String> ob8 = that(any).asInstanceOf(String.class);
        StringAssert ob9 = that(any).asString();
        ObjectAssert<Thread> ob10 = that(Thread.currentThread());
        List<User> users = List.of(new User("a", 1));
        ObjectAssert<User> g1 = that(users).first();
        ListAssert<String> g2 = that(users).extracting(User::name).containsExactly("a");
        ListAssert<Tuple> g3 = that(users).extracting(User::name, User::age).containsExactly(tuple("a", 1));
        ListAssert<User> g4 = that(users).filteredOn(u -> u.age() > 0).hasSize(1);
        StringAssert g5 = that(List.of("a")).singleElement(Asserts::that).startsWith("a");
        that(users).allSatisfy(u -> that(u.name()).isNotBlank()).anySatisfy(u -> that(u.age()).isPositive())
                .satisfiesExactly(u -> that(u.age()).isEqualTo(1));
        ListAssert<Character> g6 = that(List.of("ab")).flatExtracting(s -> List.of(s.charAt(0), s.charAt(1)));
        List<String> list = List.of("a");
        ObjectAssert<List<String>> e1 = thatObject(list);
        ComparableAssert<Path> e2 = thatComparable(Path.of("x"));
        IterableAssert<Path> e3 = thatIterable(Path.of("x"));
        CharSequenceAssert e4 = thatCharSequence(java.nio.CharBuffer.wrap("a"));
        String f = Optional.of("x").orElseGet(() -> fail("no value for {}", "x"));
    }
}
