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

import org.jspecify.annotations.Nullable;

/** Fills {@code {}} placeholders. No other character is special, and formatting never throws. */
public final class Templates {

    private Templates() {
    }

    public static String format(String template, @Nullable Object[] args) {
        StringBuilder out = new StringBuilder(template.length());
        int next = 0;
        int from = 0;
        while (next < args.length) {
            int at = template.indexOf("{}", from);
            if (at < 0) {
                break;
            }
            out.append(template, from, at).append(text(args[next++]));
            from = at + 2;
        }
        return out.append(template, from, template.length()).toString();
    }

    private static String text(@Nullable Object arg) {
        if (arg == null) {
            return "null";
        }
        try {
            return String.valueOf(arg.toString());
        } catch (RuntimeException e) {
            return arg.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(arg))
                    + " (toString() threw " + e.getClass().getName() + ")";
        }
    }
}
