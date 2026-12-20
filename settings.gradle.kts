pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "FabricMC" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    id("dev.kikugie.loom-back-compat") version "0.4.3"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        fun target(minecraft: String, vararg loaders: String) {
            for (loader in loaders) version("$minecraft-$loader", minecraft).buildscript("build.$loader.gradle.kts")
        }

        target("26.4", "fabric", "neoforge")
        target("26.3", "fabric", "neoforge")
        target("26.2", "fabric", "neoforge")
        target("26.1", "fabric", "neoforge")
        target("1.21.11", "fabric", "neoforge")
        target("1.21.1", "fabric", "neoforge")
        target("1.20.6", "fabric", "neoforge")
        target("1.20.1", "fabric", "forge")
        target("1.19.4", "fabric", "forge")
        target("1.19.2", "fabric", "forge")

        vcsVersion = "26.3-fabric"
    }
}

rootProject.name = "better-biome-blend"
