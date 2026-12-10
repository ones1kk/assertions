import com.vanniktech.maven.publish.JavaPlatform

// One version for every published module: import this BOM and leave the versions out.
plugins {
    `java-platform`
    id("assertions.publish")
}

description = "Bill of materials for assertions: the versions of every published module"

dependencies {
    constraints {
        api(project(":assertions-core"))
        api(project(":assertions-korea"))
        api(project(":assertions-kotlin"))
        api(project(":assertions-korea-kotlin"))
        api(project(":assertions-spring-boot"))
    }
}

mavenPublishing {
    configure(JavaPlatform())
    coordinates(group.toString(), "assertions-bom", version.toString())
    pom {
        name = "assertions-bom"
        description = project.description
    }
}
