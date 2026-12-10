# Writing a domain module

A domain module adds checks for the values of one domain, such as money and currency. No domain module ships with
2.0.0; this page is the procedure for the first one. The code examples use Hangul text as an illustration.

## 1. Rules first

Create `assertions-<domain>/RULES.md` before any code. For each rule record:

- the rule, in words precise enough to implement;
- the source: URL, article or section, and the date you read it;
- the status: **VERIFIED** (official or near-official source read, or checked against data the JDK ships),
  **DE-FACTO** (only blog posts, other libraries, common practice), or **UNKNOWN**.

A rule without an entry is not implemented. Only **VERIFIED** rules ship:

| Status | Use |
|---|---|
| VERIFIED | implemented; part of the default check, `isValid()` |
| DE-FACTO | not implemented; listed in RULES.md under "Not included and why" until an official source is read |
| UNKNOWN | not implemented; listed in RULES.md under "Not included and why" |

A production check that rejects a legitimate value is worse than no check, so a rule taken from blog posts or other
libraries does not ship, however common it is.

## 2. Layout

| Item | Value |
|---|---|
| Gradle project and artifact | `assertions-<domain>` |
| Module and package | `io.github.ones1kk.assertion.<domain>` |
| Build file | plugins `assertions.java-library` and `assertions.publish`; `api(project(":assertions-core"))`; `mavenPublishing { configure(JavaLibrary(...)); coordinates(...); pom { name; description } }` |
| `module-info.java` | `requires transitive io.github.ones1kk.assertion; requires static transitive org.jspecify; exports io.github.ones1kk.assertion.<domain>;` |
| `package-info.java` | `@org.jspecify.annotations.NullMarked` |
| Other dependencies | none |

Add the project to `settings.gradle.kts`, the constraint to `assertions-bom`, and a row to the module table of the
root README.

## 3. Classes

- One entry class `<Domain>Asserts` with static `thatXxx(value)` methods. The values are usually strings, so the
  methods are named rather than overloads of `that`.
- One final assert class per value type with a public constructor taking the nullable value, so that
  `XxxAssert::new` works with `Asserts.that(value, factory)` and `Validation.that(value, factory)`.
- Extend the base class of the representation: `AbstractCharSequenceAssert<XxxAssert, String>` for text, so the text
  checks remain available.
- Use only the exported packages of the core: `core`, `text`, `message`, `failure` and so on. Never
  `io.github.ones1kk.assertion.internal`; on the module path it is not readable, and `moduleTest` proves it.
- Write each check in the inline form and fail with a code:

  ```java
  public HangulAssert containsOnlySyllables() {
      String a = actual;
      if (a != null && !a.isEmpty() && every(a, Kind.SYLLABLE)) {
          return self();
      }
      return failWithCode("korea.hangul.syllables", Fact.statement("expected only Hangul syllables (U+AC00 to U+D7A3)"));
  }
  ```

  Codes are `<domain>.<value>.<rule>`, lower case with hyphens. They are API: do not rename them in a minor release.
- A value that identifies a person overrides `shownActual()` and returns a masked form; offer the same masking as a
  public static function for applications' own logs.
- The rules are static functions in a package-private class, free of allocation where possible, and documented with
  their status.
- Javadoc for every public type and member; the build fails on a missing comment. Each unofficial check says so in
  bold in its Javadoc.

## 4. Tests

| Suite | Content |
|---|---|
| `test` (class path) | tables of valid and invalid values per rule, taken from the sources where they give examples; the full message of every failure, masked; codes; the assert classes as factories in `Asserts.collect` and `checkAll` |
| `test`, data checks | where a rule comes from data the JDK has (Unicode), compare the implementation with the JDK over the whole range |
| `moduleTest` (module path) | the module's name, exports and requires; a failing check with code and masked value; a collecting block |
| `ReadmeExamplesTest` | every snippet of the README |

The coverage gate of `assertions.java-library` (line 0.90, branch 0.85) applies.

## 5. Documents

- `README.md` in English and `README.ko.md` (or the language of the domain's users), with install, quick start, a
  table of checks and codes, what is unofficial, masking, and any legal note.
- `RULES.md` as above.
- A Kotlin companion, if any, is its own artifact `assertions-<domain>-kotlin` depending on this module and on
  `assertions-kotlin`, so that `assertions-kotlin` has no optional dependencies.
