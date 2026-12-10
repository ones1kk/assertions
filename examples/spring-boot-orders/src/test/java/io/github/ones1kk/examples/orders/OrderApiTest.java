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
package io.github.ones1kk.examples.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.ones1kk.assertion.failure.ViolationsException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// The JSON in these tests is the JSON in the README: change both together.
@SpringBootTest
@AutoConfigureMockMvc
class OrderApiTest {

    private static final String INVALID_ORDER = """
            {"customerEmail": "kim@example", "cardNumber": "4111-1111-1111-1111", "productCode": "", "quantity": 0}
            """;

    @Autowired
    private MockMvc mvc;

    @Test
    void reportsEveryViolationOfARequestAtOnce() throws Exception {
        MvcResult result = mvc.perform(json(post("/orders"), INVALID_ORDER, "en"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json("""
                        {
                          "title": "Bad Request",
                          "status": 400,
                          "detail": "4 fields are invalid.",
                          "violations": [
                            {"code": "order.email.format", "description": "customerEmail", "message": "Enter a valid email address."},
                            {"code": "order.card-number.format", "description": "cardNumber", "message": "The card number must be 16 digits."},
                            {"code": "order.product-code.required", "description": "productCode", "message": "Choose a product."},
                            {"code": "order.quantity.positive", "description": "quantity", "message": "The quantity must be at least 1, but was 0."}
                          ]
                        }
                        """, JsonCompareMode.STRICT))
                .andReturn();

        // The message of the exception is what a log line would show: the masked values appear as their type only.
        assertThat(result.getResolvedException()).isInstanceOf(ViolationsException.class);
        assertThat(result.getResolvedException().getMessage()).isEqualTo("""
                4 checks failed
                1) [customerEmail]
                   expected to match: <String>
                   but was          : <String>
                2) [cardNumber]
                   expected to match: <String>
                   but was          : <String>
                3) [productCode]
                   expected not to be blank
                   but was: ""
                4) [quantity]
                   expected to be positive
                   but was: 0""");
        assertThat(result.getResponse().getContentAsString()).doesNotContain("4111", "kim@example");
    }

    @Test
    void messagesFollowTheLocaleOfTheRequest() throws Exception {
        mvc.perform(json(post("/orders"), INVALID_ORDER, "ko"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "title": "Bad Request",
                          "status": 400,
                          "detail": "4개 항목이 올바르지 않습니다.",
                          "violations": [
                            {"code": "order.email.format", "description": "customerEmail", "message": "이메일 주소를 확인해 주세요."},
                            {"code": "order.card-number.format", "description": "cardNumber", "message": "카드 번호는 16자리 숫자여야 합니다."},
                            {"code": "order.product-code.required", "description": "productCode", "message": "상품을 선택해 주세요."},
                            {"code": "order.quantity.positive", "description": "quantity", "message": "수량은 1 이상이어야 합니다. 입력값: 0"}
                          ]
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void placesAValidOrder() throws Exception {
        long id = place(2);
        mvc.perform(get("/orders/" + id))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"id": %d, "productCode": "BOOK-1", "quantity": 2, "status": "PLACED"}
                        """.formatted(id), JsonCompareMode.STRICT));
    }

    @Test
    void aGuardClauseAnswersWithItsCode() throws Exception {
        long id = place(2);
        mvc.perform(json(patch("/orders/" + id), """
                        {"quantity": 0}
                        """, "en"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "title": "Bad Request",
                          "status": 400,
                          "detail": "The quantity must be at least 1, but was 0.",
                          "code": "order.quantity.positive",
                          "description": "quantity"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void aBrokenBusinessRuleIsAConflict() throws Exception {
        long id = place(2);
        mvc.perform(json(patch("/orders/" + id), """
                        {"quantity": 50}
                        """, "en"))
                .andExpect(status().isConflict())
                .andExpect(content().json("""
                        {
                          "title": "Conflict",
                          "status": 409,
                          "detail": "Not enough stock for a quantity of 50.",
                          "code": "order.quantity.in-stock",
                          "description": "quantity"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void aCancelledOrderCannotBeCancelledAgain() throws Exception {
        long id = place(2);
        mvc.perform(post("/orders/" + id + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"id": %d, "productCode": "BOOK-1", "quantity": 2, "status": "CANCELLED"}
                        """.formatted(id), JsonCompareMode.STRICT));
        mvc.perform(post("/orders/" + id + "/cancel").header("Accept-Language", "ko"))
                .andExpect(status().isConflict())
                .andExpect(content().json("""
                        {
                          "title": "Conflict",
                          "status": 409,
                          "detail": "접수된 주문만 바꾸거나 취소할 수 있습니다. 현재 상태: CANCELLED",
                          "code": "order.status.placed",
                          "description": "status"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void anExceptionWithoutAFailureKeepsItsMessage() throws Exception {
        mvc.perform(get("/orders/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().json("""
                        {"title": "Not Found", "status": 404, "detail": "Order 999 was not found."}
                        """, JsonCompareMode.STRICT));
    }

    private long place(int quantity) throws Exception {
        String location = mvc.perform(json(post("/orders"), """
                        {"customerEmail": "kim@example.com", "cardNumber": "4111111111111111", "productCode": "BOOK-1", "quantity": %d}
                        """.formatted(quantity), "en"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getHeader("Location");
        return Long.parseLong(location.substring("/orders/".length()));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body, String language) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).header("Accept-Language", language);
    }
}
