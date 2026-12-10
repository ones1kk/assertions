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
package io.github.ones1kk.assertion.example;

import static io.github.ones1kk.assertion.core.Asserts.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.core.AbstractComparableAssert;
import io.github.ones1kk.assertion.core.Asserts;
import io.github.ones1kk.assertion.core.message.Representation;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.CharBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

/** Every Java snippet of README.md, verbatim. */
class ReadmeExamplesTest {

    record User(String name, int age) {
    }

    public record Money(long amount, String currency) implements Comparable<Money> {
        @Override
        public int compareTo(Money other) {
            return Long.compare(amount, other.amount);
        }
    }

    public static final class MoneyAssert extends AbstractComparableAssert<MoneyAssert, Money> {

        public MoneyAssert(Money actual) {
            super(actual);
        }

        public MoneyAssert hasCurrency(String code) {
            return expectValue("currency", code, Money::currency);
        }
    }

    private final User user = new User("kim", 30);

    @Test
    void strings() {
        that("Hello, world").startsWith("Hello").contains("world").hasLength(12);
    }

    @Test
    void numbers() {
        that(0.1 + 0.2).isCloseTo(0.3, within(1e-9));
        that(105).isCloseTo(100, withinPercentage(5));
        that(5L).isGreaterThan(3).isBetween(1, 9).isOdd();
    }

    @Test
    void lists() {
        List<User> users = List.of(new User("kim", 30), new User("lee", 25));
        that(users).hasSize(2)
                .extracting(User::name, User::age)
                .containsExactly(tuple("kim", 30), tuple("lee", 25));
        that(users).first().returns("kim", User::name);
    }

    @Test
    void maps() {
        that(Map.of("host", "localhost", "port", "8080")).containsEntry("host", "localhost").containsKeys("host", "port");
    }

    @Test
    void optionals() {
        that(Optional.of("token")).isPresent().value(Asserts::that).startsWith("tok");
    }

    @Test
    void exceptions() {
        thatThrownBy(() -> Integer.parseInt("x"))
                .isInstanceOf(NumberFormatException.class)
                .hasMessageContaining("\"x\"");
        thatCode(() -> Integer.parseInt("1")).doesNotThrowAnyException();
        thatExceptionOfType(IOException.class)
                .isThrownBy(() -> Files.readString(Path.of("missing.txt")))
                .hasMessageContaining("missing.txt");
        Throwable thrown = catchThrowable(() -> Integer.parseInt("x"));
        that(thrown).isInstanceOf(NumberFormatException.class);
    }

    @Test
    void objects() {
        that(new User("kim", 30))
                .returns("kim", User::name)
                .satisfies(u -> that(u.age()).isPositive());
    }

    @Test
    void failureMessage() {
        AssertionFailedError e = assertThrows(AssertionFailedError.class, () -> {
            that(5).as("order total").isGreaterThan(10);
        });
        assertEquals("""
                [order total]
                expected to be greater than: 10
                but was                    : 5""", e.getMessage());
    }

    @Test
    void equality() {
        that(new int[] {1, 2}).isEqualTo(new int[] {1, 2});        // arrays by content
        that(5).isEqualTo(5L);                                     // numeric overload
        that(new BigDecimal("1.0")).isEqualByComparingTo("1.00");  // scale ignored
    }

    @Test
    void nanAndZero() {
        that(Double.NaN).isNaN();
        that(-0.0).isZero();
    }

    @Test
    void closeness() {
        that(1.1).isNotCloseTo(1.0, within(0.1));  // the double nearest to 1.1 is a little above 1.1
        that(1.1).isCloseTo(1.0, within(0.11));
    }

    @Test
    void descriptions() {
        that(user.age()).as("age of {}", user.name()).isPositive();
        that(user.age()).withFailMessage("user {} has no age", user.name()).isPositive();
        AssertionFailedError e = assertThrows(AssertionFailedError.class,
                () -> that(user.age()).withFailMessage("user {} is too young", user.name()).as("signup").isGreaterThan(40));
        assertEquals("[signup]\nuser kim is too young", e.getMessage());
    }

    @Test
    void severalFailuresAtOnce() {
        assertAll(
                () -> that(user.name()).isEqualTo("kim"),
                () -> that(user.age()).isEqualTo(30));
    }

    @Test
    void customAssertions() {
        that(new Money(5, "KRW"), MoneyAssert::new).hasCurrency("KRW").isGreaterThan(new Money(1, "KRW"));
        Representation money = Representation.standard().withType(Money.class, m -> m.amount() + " " + m.currency());
        that(List.of(new Money(5, "KRW"))).withRepresentation(money).hasSize(1);
    }

    @Test
    void overloads() {
        thatObject(null).isNull();
        List<? extends Number> numbers = List.of(1, 2L);
        Asserts.<Number>that(numbers).contains(1, 2L);
        that(new long[] {1, 2}).contains(1L);
        thatCharSequence(CharBuffer.wrap("abc")).hasLength(3);
    }
}
