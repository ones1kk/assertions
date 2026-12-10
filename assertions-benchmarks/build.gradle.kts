// JMH benchmarks against a hand-written if, Guava, Spring and Commons Lang. Not published; `check` only compiles them.
// Run: ./gradlew :assertions-benchmarks:jmh -PjmhArgs="-f 1 -wi 3 -i 3"
plugins {
    java
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
    options.encoding = "UTF-8"
}

dependencies {
    implementation(project(":assertions-core"))
    implementation(libs.jmh.core)
    annotationProcessor(libs.jmh.generator.annprocess)
    implementation(libs.guava)
    implementation(libs.spring.core)
    implementation(libs.commons.lang3)
}

tasks.register<JavaExec>("jmh") {
    description = "Runs the JMH benchmarks; -PjmhArgs passes JMH options."
    group = "verification"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "org.openjdk.jmh.Main"
    val result = layout.buildDirectory.file("jmh/result.json")
    outputs.upToDateWhen { false }
    doFirst {
        result.get().asFile.parentFile.mkdirs()
    }
    args = listOf("-prof", "gc", "-rf", "json", "-rff", result.get().asFile.path) +
        (providers.gradleProperty("jmhArgs").orNull?.split(" ")?.filter(String::isNotEmpty) ?: emptyList())
}
