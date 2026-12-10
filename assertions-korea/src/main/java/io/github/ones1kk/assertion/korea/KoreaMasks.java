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
package io.github.ones1kk.assertion.korea;

/**
 * Masked forms of Korean values that identify a person, for logs and messages. The asserts of this module show their
 * value in these forms when a check fails.
 *
 * <pre>{@code
 * KoreaMasks.registrationNumber("900101-1234567");   // "900101-1******"
 * KoreaMasks.phoneNumber("010-1234-5678");           // "010-****-5678"
 * }</pre>
 *
 * <p>The masking happens in memory; nothing is stored. A value that does not have the expected format is masked
 * completely: every digit becomes {@code *} and other characters are kept.
 */
public final class KoreaMasks {

    private KoreaMasks() {
    }

    /**
     * Masks a resident or foreigner registration number: the date of birth and the seventh digit are kept, the last six
     * digits are hidden, and the result always has the hyphen: {@code 9001011234567} becomes {@code 900101-1******}.
     *
     * @param value the registration number
     * @return the masked number
     * @throws IllegalArgumentException if {@code value} is null
     */
    public static String registrationNumber(String value) {
        requireValue(value);
        if (!KoreaRules.isThirteenDigits(value)) {
            return maskDigits(value);
        }
        StringBuilder masked = new StringBuilder(14);
        for (int i = 0; i < 6; i++) {
            masked.append((char) ('0' + KoreaRules.digit(value, i)));
        }
        return masked.append('-').append((char) ('0' + KoreaRules.digit(value, 6))).append("******").toString();
    }

    /**
     * Masks a phone number: the middle group is hidden and the hyphens are kept as given:
     * {@code 010-1234-5678} becomes {@code 010-****-5678}, {@code 0212345678} becomes {@code 02****5678}. A 15xx,
     * 16xx or 18xx number belongs to a business and is returned unchanged.
     *
     * @param value the phone number
     * @return the masked number
     * @throws IllegalArgumentException if {@code value} is null
     */
    public static String phoneNumber(String value) {
        requireValue(value);
        KoreaRules.PhoneKind kind = KoreaRules.phoneKind(value);
        if (kind == null) {
            return maskDigits(value);
        }
        if (kind == KoreaRules.PhoneKind.REPRESENTATIVE) {
            return value;
        }
        int prefix = KoreaRules.phonePrefixLength(value);
        int middle = KoreaRules.phoneMiddleLength(value);
        int from = value.charAt(prefix) == '-' ? prefix + 1 : prefix;
        StringBuilder masked = new StringBuilder(value);
        for (int i = from; i < from + middle; i++) {
            masked.setCharAt(i, '*');
        }
        return masked.toString();
    }

    private static String maskDigits(String value) {
        StringBuilder masked = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            masked.append(c >= '0' && c <= '9' ? '*' : c);
        }
        return masked.toString();
    }

    private static void requireValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("value must not be null");
        }
    }
}
