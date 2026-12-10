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

import java.time.Month;
import java.time.Year;
import org.jspecify.annotations.Nullable;

/**
 * The rules behind the checks, as static functions on the text of a value. None of them allocates. RULES.md lists the
 * source of each rule and whether it is verified or de facto.
 */
final class KoreaRules {

    private static final int[] REGISTRATION_WEIGHTS = {2, 3, 4, 5, 6, 7, 8, 9, 2, 3, 4, 5};

    private static final int[] BUSINESS_WEIGHTS = {1, 3, 7, 1, 3, 7, 1, 3, 5};

    // area codes in use besides 02: Gyeonggi, Incheon, Gangwon; Chungnam, Daejeon, Chungbuk, Sejong;
    // Busan, Ulsan, Daegu, Gyeongbuk, Gyeongnam; Jeonnam, Gwangju, Jeonbuk, Jeju
    // the two digits after the leading 0
    private static final int[] AREA_CODES = {31, 32, 33, 41, 42, 43, 44, 51, 52, 53, 54, 55, 61, 62, 63, 64};

    private KoreaRules() {
    }

    // ---- registration numbers: resident (주민등록번호), foreigner (외국인등록번호), corporate (법인등록번호) ----

    /** 13 ASCII digits, or 6 digits, a hyphen and 7 digits. */
    static boolean isThirteenDigits(String value) {
        int length = value.length();
        if (length == 13) {
            return allDigits(value, 0, 13);
        }
        return length == 14 && value.charAt(6) == '-' && allDigits(value, 0, 6) && allDigits(value, 7, 14);
    }

    /** The digit at {@code index} (0 to 12) of a value accepted by {@link #isThirteenDigits(String)}. */
    static int digit(String value, int index) {
        int at = value.length() == 14 && index >= 6 ? index + 1 : index;
        return value.charAt(at) - '0';
    }

    /** 1 to 4: a Korean national; 5 to 8: a foreigner. 9 and 0 (born in the 1800s) are not accepted. */
    static boolean isKnownSeventhDigit(int digit) {
        return digit >= 1 && digit <= 8;
    }

    static boolean isForeignerSeventhDigit(int digit) {
        return digit >= 5 && digit <= 8;
    }

    /**
     * Whether the first six digits are a real date in the century of the seventh digit: 1900 for 1, 2, 5 and 6, 2000
     * for 3, 4, 7 and 8. False for any other seventh digit.
     */
    static boolean hasRealBirthDate(String value) {
        int seventh = digit(value, 6);
        if (!isKnownSeventhDigit(seventh)) {
            return false;
        }
        int century = (seventh == 3 || seventh == 4 || seventh == 7 || seventh == 8) ? 2000 : 1900;
        int year = century + digit(value, 0) * 10 + digit(value, 1);
        int month = digit(value, 2) * 10 + digit(value, 3);
        int day = digit(value, 4) * 10 + digit(value, 5);
        return month >= 1 && month <= 12 && day >= 1 && day <= Month.of(month).length(Year.isLeap(year));
    }

    /** The resident check digit: (11 - sum % 11) % 10 over the weights 2 to 9, 2 to 5. De facto. */
    static int residentCheckDigit(String value) {
        return (11 - weightedSum(value) % 11) % 10;
    }

    /** The resident formula, or the foreigner formula when the seventh digit is 5 to 8. */
    static boolean hasRegistrationCheckDigit(String value) {
        return isForeignerSeventhDigit(digit(value, 6)) ? hasForeignerCheckDigit(value) : hasResidentCheckDigit(value);
    }

    static boolean hasResidentCheckDigit(String value) {
        return digit(value, 12) == residentCheckDigit(value);
    }

    /** The resident check digit, or that digit plus 2 modulo 10. De facto. */
    static boolean hasForeignerCheckDigit(String value) {
        int check = residentCheckDigit(value);
        int last = digit(value, 12);
        return last == check || last == (check + 2) % 10;
    }

    private static int weightedSum(String value) {
        int sum = 0;
        for (int i = 0; i < REGISTRATION_WEIGHTS.length; i++) {
            sum += digit(value, i) * REGISTRATION_WEIGHTS[i];
        }
        return sum;
    }

    // ---- business registration number (사업자등록번호) ----

    /** 10 ASCII digits, or 3, 2 and 5 digits separated by hyphens. */
    static boolean isBusinessNumber(String value) {
        int length = value.length();
        if (length == 10) {
            return allDigits(value, 0, 10);
        }
        return length == 12 && value.charAt(3) == '-' && value.charAt(6) == '-'
                && allDigits(value, 0, 3) && allDigits(value, 4, 6) && allDigits(value, 7, 12);
    }

    /**
     * The check digit of a value accepted by {@link #isBusinessNumber(String)}: the weights 1, 3, 7, 1, 3, 7, 1, 3, 5,
     * plus the tens digit of the ninth digit times 5; the check digit is (10 - sum % 10) % 10. De facto.
     */
    static boolean hasBusinessCheckDigit(String value) {
        int sum = 0;
        for (int i = 0; i < BUSINESS_WEIGHTS.length; i++) {
            sum += businessDigit(value, i) * BUSINESS_WEIGHTS[i];
        }
        sum += businessDigit(value, 8) * 5 / 10;
        return businessDigit(value, 9) == (10 - sum % 10) % 10;
    }

    private static int businessDigit(String value, int index) {
        if (value.length() == 10) {
            return value.charAt(index) - '0';
        }
        return value.charAt(index < 3 ? index : index < 5 ? index + 1 : index + 2) - '0';
    }

    // ---- phone numbers ----

    /** The kind of a phone number, or null when the value has none of the de facto formats. */
    static @Nullable PhoneKind phoneKind(String value) {
        int parsed = parsePhone(value);
        return parsed < 0 ? null : PhoneKind.values()[parsed >> 8];
    }

    /** The number of digits in the prefix of a value {@link #phoneKind(String)} accepts. */
    static int phonePrefixLength(String value) {
        return (parsePhone(value) >> 4) & 0xF;
    }

    /** The number of digits in the middle group of a value {@link #phoneKind(String)} accepts; 0 for 15xx and the like. */
    static int phoneMiddleLength(String value) {
        return parsePhone(value) & 0xF;
    }

    /**
     * Parses a phone number into {@code kind << 8 | prefix length << 4 | middle length}, or -1. The last group is always
     * four digits. A value is either digits only or hyphenated as prefix-middle-last (prefix-last for a 15xx, 16xx or
     * 18xx number).
     */
    private static int parsePhone(String value) {
        int length = value.length();
        int digits = 0;
        int hyphens = 0;
        for (int i = 0; i < length; i++) {
            char c = value.charAt(i);
            if (c == '-') {
                hyphens++;
            } else if (c >= '0' && c <= '9') {
                digits++;
            } else {
                return -1;
            }
        }
        if (digits < 8) {
            return -1;
        }
        int parsed = classifyPhone(value, digits);
        return parsed < 0 || hyphens == 0 || hyphensMatch(value, parsed, hyphens) ? parsed : -1;
    }

    private static int classifyPhone(String value, int digits) {
        int d0 = phoneDigit(value, 0);
        int d1 = phoneDigit(value, 1);
        int d2 = phoneDigit(value, 2);
        if (d0 == 1) {
            return digits == 8 && (d1 == 5 || d1 == 6 || d1 == 8) ? pack(PhoneKind.REPRESENTATIVE, 4, 0) : -1;
        }
        if (d0 != 0) {
            return -1;
        }
        if (d1 == 2) {
            return withMiddle(PhoneKind.LANDLINE, 2, digits, 3, 4);
        }
        int prefix = d1 * 10 + d2;
        if (prefix == 10) {
            return withMiddle(PhoneKind.MOBILE, 3, digits, 4, 4);
        }
        if (prefix == 11 || (prefix >= 16 && prefix <= 19)) {
            return withMiddle(PhoneKind.MOBILE, 3, digits, 3, 4);
        }
        if (prefix == 70) {
            int m = phoneDigit(value, 3);
            return m == 4 || m == 7 || m == 8 ? withMiddle(PhoneKind.INTERNET, 3, digits, 4, 4) : -1;
        }
        for (int area : AREA_CODES) {
            if (prefix == area) {
                return withMiddle(PhoneKind.LANDLINE, 3, digits, 3, 4);
            }
        }
        return -1;
    }

    private static int withMiddle(PhoneKind kind, int prefix, int digits, int min, int max) {
        int middle = digits - prefix - 4;
        return middle >= min && middle <= max ? pack(kind, prefix, middle) : -1;
    }

    private static int pack(PhoneKind kind, int prefix, int middle) {
        return kind.ordinal() << 8 | prefix << 4 | middle;
    }

    // the index-th digit, hyphens skipped; the caller has checked that there are enough digits
    private static int phoneDigit(String value, int index) {
        int seen = 0;
        for (int i = 0; ; i++) {
            char c = value.charAt(i);
            if (c != '-') {
                if (seen == index) {
                    return c - '0';
                }
                seen++;
            }
        }
    }

    private static boolean hyphensMatch(String value, int parsed, int hyphens) {
        int prefix = (parsed >> 4) & 0xF;
        int middle = parsed & 0xF;
        if (middle == 0) {
            return hyphens == 1 && value.charAt(prefix) == '-';
        }
        return hyphens == 2 && value.charAt(prefix) == '-' && value.charAt(prefix + middle + 1) == '-';
    }

    /** The kinds of phone number the de facto formats distinguish. */
    enum PhoneKind {
        /** 010, or 011 and 016 to 019. */
        MOBILE,
        /** 02 or a three-digit area code. */
        LANDLINE,
        /** 070. */
        INTERNET,
        /** 15xx, 16xx and 18xx. */
        REPRESENTATIVE,
    }

    // ---- postal code (우편번호) ----

    static boolean isPostalCode(String value) {
        return value.length() == 5 && allDigits(value, 0, 5);
    }

    // ---- shared ----

    static boolean allDigits(CharSequence value, int from, int to) {
        for (int i = from; i < to; i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
