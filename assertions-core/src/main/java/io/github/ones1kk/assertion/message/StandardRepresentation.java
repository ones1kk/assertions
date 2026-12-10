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
package io.github.ones1kk.assertion.message;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * The built-in rendering rules. Immutable; {@code withType}, {@code withMasked} and {@code withMaxElements} return a
 * new instance.
 *
 * <p>Strings are quoted, characters are in single quotes, {@code Long} and {@code Float} values carry an {@code L} or
 * {@code f} suffix, collections and arrays print their elements, maps print their entries, and everything else prints
 * its {@code toString()}. A container that contains itself prints {@code (cycle)}; a {@code toString()} that throws
 * is reported instead of propagating.
 *
 * <p>A masked value is printed as its simple class name in angle brackets, for example {@code <CardNumber>}.
 * {@link Representation#masked()} masks every value except the types opened with {@code withType}:
 *
 * <pre>{@code
 * Representation.masked().withType(OrderId.class, OrderId::toString)
 * Representation.standard().withMasked(CardNumber.class, ResidentRegistrationNumber.class)
 * }</pre>
 */
public final class StandardRepresentation implements Representation {

    static final StandardRepresentation DEFAULT = new StandardRepresentation(List.of(), 1000, false);

    static final StandardRepresentation MASKED = new StandardRepresentation(List.of(), 1000, true);

    private record TypeFormatter<T>(Class<T> type, Function<? super T, String> formatter) {

        @Nullable String format(Object value) {
            return type.isInstance(value) ? formatter.apply(type.cast(value)) : null;
        }
    }

    // latest registration first
    private final List<TypeFormatter<?>> formatters;

    private final int maxElements;

    private final boolean maskAll;

    private StandardRepresentation(List<TypeFormatter<?>> formatters, int maxElements, boolean maskAll) {
        this.formatters = formatters;
        this.maxElements = maxElements;
        this.maskAll = maskAll;
    }

    /**
     * Returns a copy that renders instances of {@code type} with {@code formatter}. Type formatters are tried before
     * the built-in rules, also for nested elements; the latest registration wins. A formatter that returns null
     * leaves the value to the next rule.
     *
     * @param type the type to format
     * @param formatter renders a value of that type
     * @param <T> the type
     * @return a new representation
     * @throws IllegalArgumentException if an argument is null
     */
    public <T> StandardRepresentation withType(Class<T> type, Function<? super T, String> formatter) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        if (formatter == null) {
            throw new IllegalArgumentException("formatter must not be null");
        }
        List<TypeFormatter<?>> copy = new ArrayList<>();
        copy.add(new TypeFormatter<>(type, formatter));
        copy.addAll(formatters);
        return new StandardRepresentation(List.copyOf(copy), maxElements, maskAll);
    }

    /**
     * Returns a copy that masks instances of {@code types}, also as elements of containers: each is printed as its
     * simple class name in angle brackets, for example {@code <CardNumber>}. A masking registration is a type
     * formatter like those of {@link #withType}; the latest registration wins.
     *
     * @param types the types to mask
     * @return a new representation
     * @throws IllegalArgumentException if {@code types} is null or contains null
     */
    public StandardRepresentation withMasked(Class<?>... types) {
        if (types == null) {
            throw new IllegalArgumentException("types must not be null or contain null");
        }
        StandardRepresentation result = this;
        for (Class<?> type : types) {
            if (type == null) {
                throw new IllegalArgumentException("types must not be null or contain null");
            }
            result = result.withType(type, StandardRepresentation::masked);
        }
        return result;
    }

    /**
     * Returns a copy that prints at most {@code maxElements} elements of each container. The default is 1000.
     *
     * @param maxElements the limit
     * @return a new representation
     * @throws IllegalArgumentException if {@code maxElements} is less than 1
     */
    public StandardRepresentation withMaxElements(int maxElements) {
        if (maxElements < 1) {
            throw new IllegalArgumentException("maxElements must be at least 1 but was: " + maxElements);
        }
        return new StandardRepresentation(formatters, maxElements, maskAll);
    }

    /**
     * Renders {@code value} by the standard rules.
     *
     * @param value the value; may be null
     * @return the text
     */
    @Override
    public String toStringOf(@Nullable Object value) {
        return render(value, Collections.newSetFromMap(new IdentityHashMap<>()));
    }

    private String render(@Nullable Object value, Set<Object> inProgress) {
        if (value == null) {
            return "null";
        }
        for (TypeFormatter<?> formatter : formatters) {
            String text;
            try {
                text = formatter.format(value);
            } catch (RuntimeException e) {
                return identity(value) + " (formatter threw " + e.getClass().getName() + ")";
            }
            if (text != null) {
                return text;
            }
        }
        if (maskAll) {
            return masked(value);
        }
        if (value instanceof CharSequence) {
            return "\"" + safeToString(value) + "\"";
        }
        if (value instanceof Character) {
            return "'" + value + "'";
        }
        if (value instanceof Long) {
            return value + "L";
        }
        if (value instanceof Float f) {
            return Float.toString(f) + "f";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return safeToString(value);
        }
        if (value instanceof Class<?> type) {
            return type.getTypeName();
        }
        if (value instanceof Optional<?> optional) {
            return optional.isPresent() ? "Optional[" + render(optional.get(), inProgress) + "]" : "Optional.empty";
        }
        if (value instanceof OptionalInt optional) {
            return optional.isPresent() ? "OptionalInt[" + render(optional.getAsInt(), inProgress) + "]"
                    : "OptionalInt.empty";
        }
        if (value instanceof OptionalLong optional) {
            return optional.isPresent() ? "OptionalLong[" + render(optional.getAsLong(), inProgress) + "]"
                    : "OptionalLong.empty";
        }
        if (value instanceof OptionalDouble optional) {
            return optional.isPresent() ? "OptionalDouble[" + render(optional.getAsDouble(), inProgress) + "]"
                    : "OptionalDouble.empty";
        }
        if (value instanceof Map.Entry<?, ?> entry) {
            return render(entry.getKey(), inProgress) + "=" + render(entry.getValue(), inProgress);
        }
        if (value instanceof Map<?, ?> map) {
            if (!inProgress.add(value)) {
                return "(cycle)";
            }
            try {
                List<String> parts = new ArrayList<>();
                int count = 0;
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (count++ == maxElements) {
                        break;
                    }
                    parts.add(render(entry.getKey(), inProgress) + "=" + render(entry.getValue(), inProgress));
                }
                return "{" + String.join(", ", parts) + more(map.size()) + "}";
            } finally {
                inProgress.remove(value);
            }
        }
        if (value instanceof Collection<?> collection) {
            if (!inProgress.add(value)) {
                return "(cycle)";
            }
            try {
                List<String> parts = new ArrayList<>();
                int count = 0;
                for (Object element : collection) {
                    if (count++ == maxElements) {
                        break;
                    }
                    parts.add(render(element, inProgress));
                }
                return "[" + String.join(", ", parts) + more(collection.size()) + "]";
            } finally {
                inProgress.remove(value);
            }
        }
        if (value.getClass().isArray()) {
            if (!inProgress.add(value)) {
                return "(cycle)";
            }
            try {
                int length = Array.getLength(value);
                List<String> parts = new ArrayList<>();
                for (int i = 0; i < Math.min(length, maxElements); i++) {
                    parts.add(render(Array.get(value, i), inProgress));
                }
                return "[" + String.join(", ", parts) + more(length) + "]";
            } finally {
                inProgress.remove(value);
            }
        }
        return safeToString(value);
    }

    private static String masked(Object value) {
        String name = value.getClass().getSimpleName();
        return "<" + (name.isEmpty() ? value.getClass().getName() : name) + ">";
    }

    private String more(int size) {
        return size > maxElements ? ", ... (" + (size - maxElements) + " more)" : "";
    }

    private static String safeToString(Object value) {
        try {
            String text = value.toString();
            return text == null ? "null" : text;
        } catch (RuntimeException e) {
            return identity(value) + " (toString() threw " + e.getClass().getName() + ")";
        }
    }

    private static String identity(Object value) {
        return value.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(value));
    }
}
