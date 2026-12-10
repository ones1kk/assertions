# Configuration

Three settings apply to every failure: the `Representation` that turns values into text, the `MessageFormatter`
that lays out the message, and the `ExceptionFactory` that creates the exception. Each can be set for one chain, for
the process in code, or for the process by a configuration that the library discovers.

## Precedence

Highest first:

1. The chain: `withRepresentation(...)`, `withMessageFormatter(...)`, `withExceptionFactory(...)` /
   `withException(...)`. Asserts derived from the chain (`first()`, `extracting(...)`) keep these.
2. Set in code for the process: `Asserts.setDefaultRepresentation`, `setDefaultMessageFormatter`,
   `setDefaultExceptionFactory`. `Asserts.resetDefaults()` clears this layer only.
3. Discovered: implementations of `io.github.ones1kk.assertion.config.AssertionsConfiguration`.
4. Built in: `Representation.standard()`, `MessageFormatter.standard()`, `ExceptionFactory.standard()`
   (`AssertException`).

The settings are read when a failure is built, so a change applies to chains created before it.

## Writing a configuration

```java
public final class AppAssertionsConfiguration implements AssertionsConfiguration {
    @Override
    public ExceptionFactory exceptionFactory() {
        return (failure, cause) -> new InvalidRequestException(failure.message(), cause);
    }
}
```

Every method has a default that returns null ("no opinion"), so a configuration overrides only what it needs.

Register it in one of two ways:

- Class path: a file `META-INF/services/io.github.ones1kk.assertion.config.AssertionsConfiguration` that contains
  the class name.
- Module path: `provides io.github.ones1kk.assertion.config.AssertionsConfiguration with com.example.AppAssertionsConfiguration;`
  in your `module-info.java`.

## Several configurations

A library may ship defaults and the application may override one of them. Configurations are ordered by
`priority()` (higher first, default 0), then by class name, and each setting is taken from the first configuration
that returns a value for it. Two configurations never cause an error.

## When discovery happens

Once per process: on the first failure, or on the first call of `Asserts.loadConfiguration()`. Each method of each
configuration is called once and the results are kept. The thread context class loader is searched first; when it
is missing or finds nothing, the class loader of the library.

Call `Asserts.loadConfiguration()` at start-up. It throws an `IllegalStateException` when a configuration cannot be
loaded (for example its constructor throws). Without that call the error would surface on the first failure, and a
broken configuration must not turn a failed check into a different exception, so the library then uses the
built-in values and keeps the error for the next `loadConfiguration()`.

## Masking values

A process that handles personal data masks every value and opens the types that are safe to print:

```java
public final class AppAssertionsConfiguration implements AssertionsConfiguration {
    @Override
    public Representation representation() {
        return Representation.masked().withType(OrderId.class, OrderId::toString);
    }
}
```

## Isolation

The process-wide layers are static state shared by the whole JVM. Code that needs a different behavior in one place
sets it on the chain. Tests that change a default call `Asserts.resetDefaults()` afterwards, which returns to the
discovered configuration, not to the built-in one.
