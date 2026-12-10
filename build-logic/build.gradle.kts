plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(plugin(libs.plugins.maven.publish))
    implementation(plugin(libs.plugins.kotlin.jvm))
    implementation(plugin(libs.plugins.dokka))
}

// The plugin marker of a catalog plugin, as a dependency, so that the convention plugins can apply it by id.
fun plugin(plugin: Provider<PluginDependency>): Provider<String> =
    plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }
