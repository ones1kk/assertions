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
package io.github.ones1kk.assertion.spring.boot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.ones1kk.assertion.Asserts;
import io.github.ones1kk.assertion.failure.Failure;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.StaticMessageSource;

class FailureMessagesTest {

    private final StaticMessageSource source = new StaticMessageSource();

    private final FailureMessages messages = new FailureMessages(source);

    FailureMessagesTest() {
        source.addMessage("order.amount.positive", Locale.KOREAN, "{0}은(는) 0보다 커야 합니다. 입력값: {1}");
        source.addMessage("order.amount.positive", Locale.ENGLISH, "{0} must be positive");
        source.addMessage("order.items.not-empty", Locale.KOREAN, "{0}에 상품을 하나 이상 담아 주세요.");
    }

    @AfterEach
    void reset() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void resolvesTheCodeWithDescriptionAndShownValue() {
        Failure failure = Asserts.collect(v -> v.that(-1).as("주문 금액").withCode("order.amount.positive").isPositive())
                .list().get(0);
        assertEquals("주문 금액은(는) 0보다 커야 합니다. 입력값: -1", messages.message(failure, Locale.KOREAN));
        assertEquals("주문 금액 must be positive", messages.message(failure, Locale.ENGLISH));
        LocaleContextHolder.setLocale(Locale.KOREAN);
        assertEquals("주문 금액은(는) 0보다 커야 합니다. 입력값: -1", messages.message(failure));
    }

    @Test
    void keepsTheLibraryMessageWithoutACodeOrAMessage() {
        Failure noCode = new Failure(null, null, "expected to be positive\nbut was: -1", List.of());
        assertEquals("expected to be positive\nbut was: -1", messages.message(noCode, Locale.KOREAN));
        // braces and quotes in the library's message are not read as a MessageFormat pattern
        Failure unknown = new Failure("no.such.code", null, "expected: {a=1} 'x'", List.of());
        assertEquals("expected: {a=1} 'x'", messages.message(unknown, Locale.KOREAN));
    }

    @Test
    void absentDescriptionAndValueAreEmpty() {
        source.addMessage("bare", Locale.ROOT, "[{0}][{1}]");
        assertEquals("[][]", messages.message(new Failure("bare", null, "m", List.of()), Locale.ROOT));
        assertEquals("[][x]", messages.message(new Failure("bare", null, "m",
                List.of(new Failure.Detail("expected", "y"), new Failure.Detail("but was", "x"))), Locale.ROOT));
        assertEquals("[][]", messages.message(new Failure("bare", null, "m",
                List.of(new Failure.Detail("but was", null))), Locale.ROOT));
    }

    @Test
    void resolvesTheCodeOfACollectionCheck() {
        Failure failure = Asserts.collect(v -> v.that(List.of()).as("장바구니").withCode("order.items.not-empty")
                .isNotEmpty()).list().get(0);
        assertEquals("장바구니에 상품을 하나 이상 담아 주세요.", messages.message(failure, Locale.KOREAN));
    }

    @Test
    void nullArgumentsAreMistakes() {
        assertThrows(IllegalArgumentException.class, () -> new FailureMessages(null));
        Failure failure = new Failure(null, null, "m", List.of());
        assertThrows(IllegalArgumentException.class, () -> messages.message(null, Locale.ROOT));
        assertThrows(IllegalArgumentException.class, () -> messages.message(failure, null));
    }
}
