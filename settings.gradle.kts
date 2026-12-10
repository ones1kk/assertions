pluginManagement {
    includeBuild("build-logic")
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// Not "assertions": no Gradle project may share the identity of the published artifact.
rootProject.name = "assertions-root"

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

include("assertions-core")
include("assertions-kotlin")
include("assertions-spring-boot")
include("assertions-bom")
include("assertions-benchmarks")
// Built and tested with the modules; not published.
include("examples:spring-boot-orders")
