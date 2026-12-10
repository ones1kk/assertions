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
package io.github.ones1kk.assertion.io;

import java.net.URI;
import org.jspecify.annotations.Nullable;

/** Assertions on the components of a {@link URI}. */
public final class UriAssert extends AbstractUriAssert<UriAssert, URI> {

    /**
     * Creates an assert object for {@code actual}. {@code Asserts.that(...)} is the usual way to create one;
     * the constructor serves as an {@code AssertFactory}, for example {@code UriAssert::new}.
     *
     * @param actual the value under test; may be null
     */
    public UriAssert(@Nullable URI actual) {
        super(actual);
    }

    @Override
    @Nullable String scheme(URI a) {
        return a.getScheme();
    }

    @Override
    @Nullable String host(URI a) {
        return a.getHost();
    }

    @Override
    int port(URI a) {
        return a.getPort();
    }

    @Override
    @Nullable String path(URI a) {
        return a.getPath();
    }

    @Override
    @Nullable String query(URI a) {
        return a.getQuery();
    }

    @Override
    @Nullable String fragment(URI a) {
        return a.getFragment();
    }
}
