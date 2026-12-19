plugins {
    id("dev.kikugie.loom-back-compat")
}

val mod = modBuild("fabric")

dependencies {
    minecraft("com.mojang:minecraft:${mod.minecraft}")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
    for (dependency in mod.listProperty("deps", "sodium")) modCompileOnly(dependency)
}

loom {
    accessWidenerPath = sc.process(
        rootProject.file("src/loader/fabric/resources/betterbiomeblend.accesswidener"),
        "build/processed.accesswidener"
    )

    runConfigs.all {
        runDirectory = rootProject.file("runs/${project.name}")
    }
}

tasks.processResources {
    val sodiumConfigEntrypoint = "fionathemortal.betterbiomeblend.common.compat.sodium.SodiumConfigEntryPoint"
        .takeIf { mod.sources.hasClass(it) }
    inputs.property("sodium_entrypoint", sodiumConfigEntrypoint.orEmpty())

    mod.expandResources(this, "fabric.mod.json", mapOf(
        "fabric_loader_version" to sc.properties["deps.fabric_loader"],
        "java_version" to mod.javaVersion.toString(),
    ))

    editJson("fabric.mod.json") {
        put("mixins", mod.sources.mixinConfigs.keys.toList())
        if (sodiumConfigEntrypoint != null) {
            @Suppress("UNCHECKED_CAST")
            val entrypoints = (get("entrypoints") as Map<String, Any?>).toMutableMap()
            entrypoints["sodium:config_api_user"] = listOf(sodiumConfigEntrypoint)
            put("entrypoints", entrypoints)
        }
    }
}

mod.publish(loomx.modJar.flatMap { it.archiveFile }, "fabric-api")
