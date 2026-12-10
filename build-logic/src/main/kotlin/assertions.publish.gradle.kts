// Maven Central publishing: the POM parts every artifact shares. Each module sets its platform
// (JavaLibrary, KotlinJvm, JavaPlatform), its coordinates and its POM name and description.
plugins {
    id("com.vanniktech.maven.publish")
}

mavenPublishing {
    publishToMavenCentral()
    // Sign only when a key is supplied, so publishToMavenLocal works without one.
    if (providers.gradleProperty("signingInMemoryKey").isPresent) {
        signAllPublications()
    }
    pom {
        inceptionYear = "2022"
        url = "https://github.com/ones1kk/assertions"
        licenses {
            license {
                name = "The Apache License, Version 2.0"
                url = "https://www.apache.org/licenses/LICENSE-2.0.txt"
                distribution = "repo"
            }
        }
        developers {
            developer {
                id = "ones1kk"
                name = "Wonsik Kim"
                email = "ones1k95@gmail.com"
            }
        }
        scm {
            url = "https://github.com/ones1kk/assertions"
            connection = "scm:git:https://github.com/ones1kk/assertions.git"
            developerConnection = "scm:git:ssh://git@github.com/ones1kk/assertions.git"
        }
    }
}
