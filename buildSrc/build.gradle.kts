plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
    gradlePluginPortal()
    maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
}

dependencies {
    // NOTE: Stonecutter itself is loaded by settings.gradle.kts, keep the versions in sync
    compileOnly("dev.kikugie:stonecutter:0.10.1")
    implementation("me.modmuss50:mod-publish-plugin:2.2.1")
}
