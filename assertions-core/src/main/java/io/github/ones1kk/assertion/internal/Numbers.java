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
package io.github.ones1kk.assertion.internal;

import io.github.ones1kk.assertion.message.Fact;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.jspecify.annotations.Nullable;

/** Exact arithmetic on numbers. Nothing here goes through {@code double} for an integral or decimal value. */
public final class Numbers {

    private Numbers() {
    }

    public static boolean isNaN(Number n) {
        return n instanceof Double d && d.isNaN() || n instanceof Float f && f.isNaN();
    }

    public static boolean isFinite(Number n) {
        if (n instanceof Double d) {
            return Double.isFinite(d);
        }
        if (n instanceof Float f) {
            return Float.isFinite(f);
        }
        return true;
    }

    /** The exact value of a finite number. */
    public static BigDecimal exact(Number n) {
        if (isLongBacked(n) || n instanceof AtomicInteger || n instanceof AtomicLong) {
            return BigDecimal.valueOf(n.longValue());
        }
        if (n instanceof Double || n instanceof Float) {
            return new BigDecimal(n.doubleValue());
        }
        if (n instanceof BigInteger b) {
            return new BigDecimal(b);
        }
        if (n instanceof BigDecimal d) {
            return d;
        }
        return new BigDecimal(n.toString());
    }

    public static boolean isLongBacked(Number n) {
        return n instanceof Byte || n instanceof Short || n instanceof Integer || n instanceof Long;
    }

    public static String plain(BigDecimal d) {
        return d.signum() == 0 ? "0" : d.stripTrailingZeros().toPlainString();
    }

    /** {@code value} as the type of {@code like} when it fits, so that messages do not print an unexpected suffix. */
    public static Number shown(long value, @Nullable Number like) {
        if (like instanceof Byte && value == (byte) value) {
            return (byte) value;
        }
        if (like instanceof Short && value == (short) value) {
            return (short) value;
        }
        if (like instanceof Integer && value == (int) value) {
            return (int) value;
        }
        if (like instanceof BigInteger) {
            return BigInteger.valueOf(value);
        }
        return value;
    }

    /** {@code value} as a {@code Float} when the actual value is a {@code Float} and the conversion is exact. */
    public static Number shown(double value, @Nullable Number like) {
        if (like instanceof Float && (double) (float) value == value) {
            return (float) value;
        }
        return value;
    }

    /** Orders two doubles exactly; NaN must be excluded by the caller. */
    public static int compare(double a, double b) {
        if (Double.isFinite(a) && Double.isFinite(b)) {
            return new BigDecimal(a).compareTo(new BigDecimal(b));
        }
        return Double.compare(a, b);
    }

    /** The fact that shows how far apart two exact values are. */
    public static List<Fact> differenceFact(BigDecimal actual, BigDecimal expected) {
        return List.of(Fact.text("difference", plain(actual.subtract(expected).abs())));
    }
}
