// An example Spring Boot application that uses assertions in its service code. Built and tested with the modules;
// not published and not in the BOM.
// Run: ./gradlew :examples:spring-boot-orders:run
plugins {
    java
    application
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
    options.encoding = "UTF-8"
    // -parameters: Spring MVC reads the names of @PathVariable parameters from the class files.
    options.compilerArgs.addAll(listOf("-parameters", "-Xlint:all", "-Werror"))
}

dependencies {
    implementation(project(":assertions-spring-boot"))
    implementation(platform(libs.spring.boot.dependencies))
    implementation(libs.spring.boot.starter.webmvc)

    testImplementation(libs.spring.boot.starter.webmvc.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

application {
    mainClass = "io.github.ones1kk.examples.orders.OrdersApplication"
}

// Tests run on JDK 21 unless -PtestJdk=<major> is given (CI matrix), like the modules.
val testJdk = providers.gradleProperty("testJdk").map(String::toInt).orElse(21)

tasks.test {
    useJUnitPlatform()
    javaLauncher = javaToolchains.launcherFor {
        languageVersion = testJdk.map(JavaLanguageVersion::of)
    }
}
