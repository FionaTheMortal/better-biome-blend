import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
    id("net.neoforged.moddev") version "2.0.148"
}

val mod = modBuild("neoforge")

dependencies {
    for (dependency in mod.listProperty("deps", "sodium")) compileOnly(dependency)
}

neoForge {
    version = sc.properties["deps.neoforge"]
    accessTransformers.from(
        sc.process(
            rootProject.file("src/loader/neoforge/resources/META-INF/accesstransformer.cfg"),
            "build/processed.accesstransformer.cfg"
        )
    )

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

tasks {
    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
        usesService(StonecutterTaskMutexService.create(gradle, name))
    }

    processResources {
        mod.expandResources(this, "META-INF/neoforge.mods.toml", mapOf(
            "neoforge_version" to sc.properties["deps.neoforge"],
            "neoforge_loader_version_range" to sc.properties["deps.neoforge_loader"],
        ))

        val mixinsMarker = "#[[mixins]]"
        val mixinsToml = mod.sources.mixinConfigs.keys.joinToString("\n\n") { "[[mixins]]\nconfig = \"$it\"" }
        filesMatching("META-INF/neoforge.mods.toml") { filter { if (it == mixinsMarker) mixinsToml else it } }
    }
}

mod.publish(tasks.jar.flatMap { it.archiveFile })
