import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
    id("net.neoforged.moddev.legacyforge") version "2.0.148"
}

val mod = modBuild("forge")

repositories {
    exclusiveContent {
        forRepository { maven("https://repo.spongepowered.org/repository/maven-public/") { name = "SpongePowered" } }
        filter { includeGroup("org.spongepowered") }
    }
}

dependencies {
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
    for (dependency in mod.listProperty("deps", "sodium")) modCompileOnly(dependency)
}

legacyForge {
    version = "${mod.minecraft}-${sc.properties["deps.forge"]}"
    validateAccessTransformers = true
    accessTransformers.from(rootProject.file("src/loader/forge/resources/META-INF/accesstransformer.cfg"))

    runs {
        register("client") {
            client()
            gameDirectory = rootProject.file("runs/${project.name}")
        }
        register("server") {
            server()
            gameDirectory = rootProject.file("runs/${project.name}-server")
        }
    }

    mods {
        register(mod.id) {
            sourceSet(sourceSets.main.get())
        }
    }
}

mixin {
    add(sourceSets.main.get(), "${mod.id}.refmap.json")
    for (config in mod.sources.mixinConfigs.keys) config(config)
}

tasks {
    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
        usesService(StonecutterTaskMutexService.create(gradle, name))
    }

    processResources {
        mod.expandResources(this, "META-INF/mods.toml", mapOf(
            "forge_version" to sc.properties["deps.forge"],
            "forge_loader_version_range" to sc.properties["deps.forge_loader"],
        ))
    }

    jar {
        manifest.attributes("MixinConfigs" to mod.sources.mixinConfigs.keys.joinToString(","))
        finalizedBy("reobfJar")
    }
}

mod.publish(tasks.named<Jar>("reobfJar").flatMap { it.archiveFile })
