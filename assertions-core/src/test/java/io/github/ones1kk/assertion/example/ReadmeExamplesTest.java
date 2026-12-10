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

import static io.github.ones1kk.assertion.Asserts.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.config.AssertionsConfiguration;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.ExceptionFactory;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.Violations;
import io.github.ones1kk.assertion.failure.ViolationsException;
import io.github.ones1kk.assertion.lang.AbstractComparableAssert;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.message.Representation;
import io.github.ones1kk.assertion.object.AbstractObjectAssert;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.CharBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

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

    record Account(String id) {
    }

    enum OrderStatus { NEW, PAID }

    record Order(OrderStatus status) {
    }

    static final class InvalidRequestException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        InvalidRequestException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static final class AppAssertionsConfiguration implements AssertionsConfiguration {
        @Override
        public ExceptionFactory exceptionFactory() {
            return (failure, cause) -> new InvalidRequestException(failure.message(), cause);
        }
    }

    public void transfer(Account from, Account to, long amount) {
        that(amount).as("amount").isPositive();
        that(from).as("source account").isNotEqualTo(to);
        // ...
    }

    record Request(String name, int age, String email) {
    }

    public static final class EmailAssert extends AbstractObjectAssert<EmailAssert, String> {

        public EmailAssert(String actual) {
            super(actual);
        }

        public EmailAssert isValid() {
            return expect(e -> e.contains("@"), Fact.statement("expected to be an e-mail address"));
        }
    }

    static Object badRequest(List<Failure> failures) {
        return failures;
    }

    private Object validate(Request request) {
        Violations violations = Asserts.collect(v -> {
            v.that(request.name()).as("name").isNotBlank();
            v.that(request.age()).as("age").isBetween(0, 150);
        });
        if (!violations.isEmpty()) {
            return badRequest(violations.list());
        }
        return null;
    }

    private final User user = new User("kim", 30);

    @AfterEach
    void resetDefaults() {
        Asserts.resetDefaults();
    }

    @Test
    void serviceMethod() {
        transfer(new Account("a"), new Account("b"), 10);
        AssertException e = assertThrows(AssertException.class, () -> transfer(new Account("a"), new Account("a"), 10));
        assertEquals("""
                [source account]
                expected not to be equal to: Account[id=a]
                but was                    : Account[id=a]""", e.getMessage());
    }

    record Customer(String phone) {
    }

    record OrderId(String value) {
        @Override
        public String toString() {
            return value;
        }
    }

    record CardNumber(String digits) {
    }

    record Payment(long amount) {
    }

    @Test
    void errorCodesAndMasking() {
        Payment order = new Payment(-1);
        AssertException coded = assertThrows(AssertException.class,
                () -> that(order.amount()).withCode("order.amount.positive").isPositive());
        assertEquals("order.amount.positive", coded.failure().code());
        Customer customer = new Customer("02-123-4567");
        AssertException e = assertThrows(AssertException.class,
                () -> that(customer.phone()).withRepresentation(Representation.masked()).as("phone").startsWith("010"));
        assertEquals("""
                [phone]
                expected to start with: <String>
                but was               : <String>""", e.getMessage());
        assertEquals("<CardNumber>", Representation.standard().withMasked(CardNumber.class).toStringOf(new CardNumber("4111")));
        Asserts.setDefaultRepresentation(Representation.masked());
        assertEquals("A-1", Representation.masked().withType(OrderId.class, OrderId::toString).toStringOf(new OrderId("A-1")));
    }

    @Test
    void choosingTheException() {
        Order order = new Order(OrderStatus.NEW);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> that(order.status()).withException(IllegalStateException::new).isEqualTo(OrderStatus.PAID));
        assertEquals("expected: PAID\nbut was : NEW", e.getMessage());
        Asserts.setDefaultExceptionFactory((failure, cause) -> new InvalidRequestException(failure.message(), cause));
        assertThrows(InvalidRequestException.class, () -> that(-1).isPositive());
    }

    @Test
    void configuration() {
        RuntimeException e = new AppAssertionsConfiguration().exceptionFactory()
                .create(new Failure(null, null, "m", List.of()), null);
        assertEquals(InvalidRequestException.class, e.getClass());
    }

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
        AssertException e = assertThrows(AssertException.class, () -> {
            that(5).as("order total").isGreaterThan(10);
        });
        assertEquals(AssertException.class.getName() + ": " + e.getMessage(), e.toString());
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
        AssertException e = assertThrows(AssertException.class,
                () -> that(user.age()).withFailMessage("user {} is too young", user.name()).as("signup").isGreaterThan(40));
        assertEquals("[signup]\nuser kim is too young", e.getMessage());
    }

    @Test
    void collectingEveryViolation() {
        Request request = new Request("", 200, "kim@example.com");
        ViolationsException e = assertThrows(ViolationsException.class, () -> {
            Asserts.checkAll(v -> {
                v.that(request.name()).as("name").isNotBlank();
                v.that(request.age()).as("age").isBetween(0, 150);
                v.that(request.email(), EmailAssert::new).isValid();
            });
        });
        assertEquals("""
                io.github.ones1kk.assertion.failure.ViolationsException: 2 checks failed
                1) [name]
                   expected not to be blank
                   but was: ""
                2) [age]
                   expected to be between: 0 and 150 (inclusive)
                   but was               : 200""", e.toString());
        assertEquals(2, ((List<?>) validate(request)).size());
        assertEquals(null, validate(new Request("kim", 30, "kim@example.com")));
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
