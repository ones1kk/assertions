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

import static io.github.ones1kk.assertion.Asserts.that;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.collection.AbstractElementsAssert;
import io.github.ones1kk.assertion.collection.AbstractMapAssert;
import io.github.ones1kk.assertion.failure.AssertException;
import io.github.ones1kk.assertion.failure.Failure;
import io.github.ones1kk.assertion.failure.FailureCarrier;
import io.github.ones1kk.assertion.failure.Violations;
import io.github.ones1kk.assertion.lang.AbstractComparableAssert;
import io.github.ones1kk.assertion.message.Fact;
import io.github.ones1kk.assertion.message.MessageFormatter;
import io.github.ones1kk.assertion.message.Representation;
import io.github.ones1kk.assertion.number.LongAssert;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The classes and snippets of docs/EXTENDING.md, compiled and run. Seen from outside the library package. */
class ExtendingGuideTest {

    // ---- the domain ----

    public record Money(long amount, String currency) implements Comparable<Money> {
        @Override
        public int compareTo(Money other) {
            return Long.compare(amount, other.amount);
        }
    }

    public record Page<T>(List<T> items, int number) {
    }

    public enum OrderStatus { OPEN, PAID }

    public record Order(OrderStatus status, java.time.Instant paidAt, long total, List<String> lines) {
    }

    // ---- MoneyAssert ----

    public static final class MoneyAssert extends AbstractComparableAssert<MoneyAssert, Money> {

        public MoneyAssert(Money actual) {
            super(actual);
        }

        public static MoneyAssert assertThat(Money actual) {
            return new MoneyAssert(actual);
        }

        public MoneyAssert hasCurrency(String code) {
            if (code == null) {
                throw new IllegalArgumentException("code must not be null");
            }
            return expectValue("currency", code, Money::currency);
        }

        public MoneyAssert isZero() {
            return expect(m -> m.amount() == 0, Fact.statement("expected to be zero"));
        }

        public MoneyAssert hasAmountAtLeast(long min) {
            Money m = actual;
            if (m != null && m.amount() >= min) {
                return self();
            }
            return fail(Fact.of("expected amount at least", min));
        }

        public MoneyAssert isSettled() {
            Money m = actual;
            if (m != null && m.amount() >= 0) {
                return self();
            }
            return failWithCode("money.unsettled", Fact.statement("expected to be settled"));
        }

        public MoneyAssert hasAmountBelow(long limit) {
            return expect(m -> m.amount() < limit,
                    List.of(Fact.of("expected amount below", limit)),
                    m -> List.of(Fact.of("actual amount", m.amount())));
        }

        public MoneyAssert isSettledIn(String... currencies) {
            if (actual != null && !List.of(currencies).contains(actual.currency())) {
                return fail(Fact.of("expected one of the currencies", List.of(currencies)),
                        Fact.of("actual currency", actual.currency()));
            }
            return isNotNull();
        }

        public MoneyAssert hasSameAmountAs(Money other) {
            if (other == null) {
                throw new IllegalArgumentException("other must not be null");
            }
            if (actual != null && !areEqual(actual.amount(), other.amount())) {
                return failComparing(other.amount(), actual.amount(), Fact.of("expected amount", other.amount()));
            }
            return isNotNull();
        }

        public LongAssert amount() {
            return navigate(m -> true, Money::amount, Asserts::that, Fact.statement("expected not to be null"));
        }
    }

    // ---- a container that is not Iterable ----

    public static final class PageAssert<T> extends AbstractElementsAssert<PageAssert<T>, Page<T>, T> {

        public PageAssert(Page<T> actual) {
            super(actual);
        }

        @Override
        protected List<T> elements(Page<T> actual) {
            return actual.items();
        }

        public PageAssert<T> hasNumber(int expected) {
            return expectValue("page number", expected, Page::number);
        }
    }

    // ---- a domain map ----

    public static final class HeadersAssert extends AbstractMapAssert<HeadersAssert, Map<String, String>, String, String> {

        public HeadersAssert(Map<String, String> actual) {
            super(actual);
        }

        public HeadersAssert hasContentType(String type) {
            return containsEntry("Content-Type", type);
        }
    }

    // ---- your own exception type ----

    public static class BusinessException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public BusinessException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static class InvalidOrderException extends AssertException {

        private static final long serialVersionUID = 1L;

        public InvalidOrderException(Failure failure, Throwable cause) {
            super(failure, cause);
        }
    }

    public static class OrderException extends BusinessException implements FailureCarrier {

        private static final long serialVersionUID = 1L;

        private final Failure failure;

        public OrderException(Failure failure, Throwable cause) {
            super(failure.message(), cause);
            this.failure = failure;
        }

        @Override
        public Failure failure() {
            return failure;
        }
    }

    // ---- representation and formatter ----

    static final Representation MONEY_AS_TEXT =
            Representation.standard().withType(Money.class, m -> m.amount() + " " + m.currency());

    static final MessageFormatter ONE_LINE = (description, facts, representation) -> {
        StringBuilder line = new StringBuilder(description == null ? "" : "[" + description + "] ");
        for (Fact fact : facts) {
            line.append(fact.label());
            if (fact.hasValue()) {
                line.append('=').append(fact.valueText(representation));
            }
            line.append("; ");
        }
        return line.toString().trim();
    };

    private static final Money FIVE = new Money(5, "KRW");

    @AfterEach
    void reset() {
        Asserts.resetDefaults();
    }

    @Test
    void whenNoClassIsNeeded() {
        Order order = new Order(OrderStatus.PAID, java.time.Instant.EPOCH, 10, List.of("book"));
        that(order).matches("is paid", o -> o.paidAt() != null);
        that(order).satisfies(o -> that(o.total()).isPositive(), o -> that(o.lines()).isNotEmpty());
        that(order).returns(OrderStatus.PAID, Order::status);
    }

    @Test
    void moneyAssertPasses() {
        MoneyAssert.assertThat(FIVE).hasCurrency("KRW").isLessThan(new Money(9, "KRW")).as("x").isNotNull().amount().isEqualTo(5);
        that(FIVE, MoneyAssert::new).hasCurrency("KRW").hasAmountBelow(6).isSettledIn("KRW", "USD").hasSameAmountAs(new Money(5, "USD"));
        that(new Money(0, "KRW"), MoneyAssert::new).isZero();
        that(FIVE, MoneyAssert::new).hasAmountAtLeast(5).hasAmountAtLeast(1);
        that(List.of(FIVE)).first(MoneyAssert::new).hasCurrency("KRW");
    }

    @Test
    void moneyAssertFails() {
        assertFailure("""
                [order 7]
                expected currency: "USD"
                actual currency  : "KRW"
                but was          : Money[amount=5, currency=KRW]""", () -> MoneyAssert.assertThat(FIVE).as("order {}", 7).hasCurrency("USD"));
        assertFailure("""
                expected amount below: 3L
                actual amount        : 5L
                but was              : Money[amount=5, currency=KRW]""", () -> MoneyAssert.assertThat(FIVE).hasAmountBelow(3));
        assertFailure("""
                expected one of the currencies: ["USD", "EUR"]
                actual currency               : "KRW"
                but was                       : Money[amount=5, currency=KRW]""", () -> that(FIVE, MoneyAssert::new).isSettledIn("USD", "EUR"));
        AssertException e = assertFailure("""
                expected amount: 6L
                but was        : Money[amount=5, currency=KRW]""", () -> that(FIVE, MoneyAssert::new).hasSameAmountAs(new Money(6, "KRW")));
        assertEquals(new Failure.Detail("expected amount", "6L"), e.failure().details().get(0));
        assertFailure("""
                expected to be zero
                but was: Money[amount=5, currency=KRW]""", () -> that(List.of(FIVE)).first(MoneyAssert::new).isZero());
        assertFailure("""
                expected: 6L
                but was : 5L""", () -> MoneyAssert.assertThat(FIVE).amount().isEqualTo(6));
        assertFailure("""
                expected amount at least: 10L
                but was                 : Money[amount=5, currency=KRW]""", () -> that(FIVE, MoneyAssert::new).hasAmountAtLeast(10));
        assertFailure("""
                expected amount at least: 10L
                but was                 : null""", () -> MoneyAssert.assertThat(null).hasAmountAtLeast(10));
    }

    @Test
    void errorCode() {
        that(FIVE, MoneyAssert::new).isSettled();
        AssertException e = assertFailure("""
                expected to be settled
                but was: Money[amount=-1, currency=KRW]""", () -> that(new Money(-1, "KRW"), MoneyAssert::new).isSettled());
        assertEquals("money.unsettled", e.failure().code());
        assertEquals("refund", assertThrows(AssertException.class,
                () -> that(new Money(-1, "KRW"), MoneyAssert::new).withCode("refund").isSettled()).failure().code());
    }

    @Test
    void collectingBlock() {
        Violations violations = Asserts.collect(v -> v.that(FIVE, MoneyAssert::new).hasCurrency("USD").isZero());
        assertEquals(2, violations.list().size());
    }

    @Test
    void moneyAssertNullActual() {
        assertFailure("""
                expected amount below: 3L
                but was              : null""", () -> MoneyAssert.assertThat(null).hasAmountBelow(3));
        assertFailure("""
                expected not to be null
                but was: null""", () -> MoneyAssert.assertThat(null).isSettledIn("KRW"));
        assertFailure("""
                expected not to be null
                but was: null""", () -> MoneyAssert.assertThat(null).amount().isZero());
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> MoneyAssert.assertThat(null).hasCurrency(null));
        assertEquals("code must not be null", e.getMessage());
    }

    @Test
    void descriptionAndFailMessageOnCustomMethods() {
        assertFailure("""
                [ctx]
                money 5 is wrong""", () -> MoneyAssert.assertThat(FIVE).withFailMessage("money {} is wrong", FIVE.amount()).as("ctx").isZero());
        assertFailure("""
                [refund]
                expected amount below: 1L
                actual amount        : 5L
                but was              : Money[amount=5, currency=KRW]""", () -> that(FIVE, MoneyAssert::new).as("refund").hasAmountBelow(1));
    }

    @Test
    void pageAssert() {
        Page<String> page = new Page<>(List.of("a", "b"), 1);
        that(page, PageAssert::new).contains("a").containsExactly("a", "b").hasSize(2).hasNumber(1).first().isEqualTo("a");
        assertFailure("""
                expected page number: 2
                actual page number  : 1
                but was             : ["a", "b"]""", () -> that(page, PageAssert::new).hasNumber(2));
        assertFailure("""
                expected to contain: ["x"]
                missing            : ["x"]
                but was            : ["a", "b"]""", () -> that(page, PageAssert::new).contains("x"));
        assertFailure("""
                expected size: 1
                but was      : null""", () -> that((Page<String>) null, PageAssert::new).hasSize(1));
        assertFailure("""
                [page]
                no page 2""", () -> that(page, PageAssert::new).as("page").withFailMessage("no page {}", 2).hasNumber(2));
    }

    @Test
    void headersAssert() {
        Map<String, String> headers = Map.of("Content-Type", "json");
        that(headers, HeadersAssert::new).hasContentType("json").hasSize(1).containsKey("Content-Type");
        assertFailure("""
                expected to contain entry: "Content-Type"="xml"
                actual value for key     : "json"
                but was                  : {"Content-Type"="json"}""", () -> that(headers, HeadersAssert::new).hasContentType("xml"));
        assertFailure("""
                expected to contain entry: "Content-Type"="xml"
                but was                  : null""", () -> that((Map<String, String>) null, HeadersAssert::new).hasContentType("xml"));
        assertFailure("""
                [response]
                bad type""", () -> that(headers, HeadersAssert::new).as("response").withFailMessage("bad type").hasContentType("xml"));
    }

    @Test
    void representation() {
        that(List.of(FIVE)).withRepresentation(MONEY_AS_TEXT).contains(FIVE);
        assertFailure("""
                expected: []
                but was : [5 KRW]""", () -> that(List.of(FIVE)).withRepresentation(MONEY_AS_TEXT).isEqualTo(List.of()));
        assertFailure("""
                [wallet]
                expected to be zero
                but was: 5 KRW""", () -> that(FIVE, MoneyAssert::new).withRepresentation(MONEY_AS_TEXT).as("wallet").isZero());
        Asserts.setDefaultRepresentation(MONEY_AS_TEXT);
        assertFailure("""
                expected: null
                but was : 5 KRW""", () -> that(FIVE).isNull());
        assertFailure("""
                expected: 5 KRW
                but was : null""", () -> that((Money) null, MoneyAssert::new).isEqualTo(FIVE));
    }

    @Test
    void formatter() {
        that("a").withMessageFormatter(ONE_LINE).isEqualTo("a");
        assertFailure("expected=\"b\"; but was=\"a\";", () -> that("a").withMessageFormatter(ONE_LINE).isEqualTo("b"));
        assertFailure("[money] expected to be zero; but was=Money[amount=5, currency=KRW];",
                () -> that(FIVE, MoneyAssert::new).withMessageFormatter(ONE_LINE).as("money").isZero());
        assertFailure("[m] custom;", () -> that(FIVE, MoneyAssert::new).withMessageFormatter(ONE_LINE).as("m").withFailMessage("custom").isZero());
        assertFailure("expected to be zero; but was=null;", () -> that((Money) null, MoneyAssert::new).withMessageFormatter(ONE_LINE).isZero());
    }

    @Test
    void ownExceptionType() {
        Order order = new Order(OrderStatus.OPEN, null, -1, List.of());
        OrderException e = assertThrows(OrderException.class,
                () -> that(order.total()).withExceptionFactory(OrderException::new).isPositive());
        assertEquals("expected to be positive\nbut was: -1L", e.failure().message());
        Asserts.setDefaultExceptionFactory(OrderException::new);
        assertThrows(OrderException.class, () -> that(order.total()).isPositive());
        Asserts.setDefaultExceptionFactory(InvalidOrderException::new);
        assertThrows(InvalidOrderException.class, () -> that(order.total()).isPositive());
    }

    private static AssertException assertFailure(String message, Runnable code) {
        AssertException e = assertThrows(AssertException.class, code::run);
        assertEquals(message, e.getMessage());
        return e;
    }
}
