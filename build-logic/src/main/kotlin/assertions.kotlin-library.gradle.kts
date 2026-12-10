import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// A published Kotlin module: compiled with JDK 21 for Java 17, explicit API mode, warnings as errors, KDoc by Dokka.
plugins {
    `java-library`
    `jvm-test-suite`
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.dokka")
}

val libs = the<VersionCatalogsExtension>().named("libs")

kotlin {
    jvmToolchain(21)
    // every public declaration states its visibility and type, as the Java modules' public API is spelled out
    explicitApi()
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        freeCompilerArgs.add("-Xjdk-release=17")
        allWarningsAsErrors = true
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
}

// Tests run on JDK 21 unless -PtestJdk=<major> is given (CI matrix).
val testJdk = providers.gradleProperty("testJdk").map(String::toInt).orElse(21)

testing {
    suites {
        named<JvmTestSuite>("test") {
            useJUnitJupiter(libs.findVersion("junit").get().requiredVersion)
        }
    }
}

tasks.withType<Test>().configureEach {
    javaLauncher = javaToolchains.launcherFor {
        languageVersion = testJdk.map(JavaLanguageVersion::of)
    }
}

tasks.check {
    // KDoc is part of the API, as javadoc is for the Java modules
    dependsOn(tasks.named("dokkaGeneratePublicationHtml"))
}

dokka {
    dokkaPublications.html {
        failOnWarning = true
    }
    dokkaSourceSets.configureEach {
        reportUndocumented = true
        jdkVersion = 17
    }
}
