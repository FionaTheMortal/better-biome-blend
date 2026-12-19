plugins {
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

val loader = "fabric"
val target = project.name
val minecraft = sc.current.version
val modId = sc.properties["mod.id"]
val modName = sc.properties["mod.name"]
val modVersion = sc.properties["mod.version"]
val javaVersion: Int = sc.properties.getAs("java")

fun listProperty(vararg path: String): List<String> =
    sc.properties.rawOrNull(*path)?.asList().orEmpty().map { it.toString() }

val mcReleases = listProperty("mod", "mc_releases")
val sources = modSources(loader, listProperty("variants") + listProperty("sodium_variants"))

version = modVersion
base.archivesName = "$modId-$loader-$minecraft"

repositories {
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
    modCompileOnly(sc.properties["deps.sodium"])
}

loom {
    accessWidenerPath = sc.process(
        rootProject.file("src/loader/fabric/resources/betterbiomeblend.accesswidener"),
        "build/processed.accesswidener"
    )

    runConfigs.all {
        runDirectory = rootProject.file("runs/$target")
    }
}

java {
    withSourcesJar()
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
}

tasks {
    processResources {
        val mixinConfigs = sources.mixinConfigs

        val sodiumConfigEntrypoint = "fionathemortal.betterbiomeblend.common.compat.sodium.SodiumConfigEntryPoint"
            .takeIf { sources.hasClass(it) }

        val props = mapOf(
            "mod_id" to modId,
            "mod_name" to modName,
            "version" to modVersion,
            "description" to sc.properties["mod.description"],
            "mod_author" to sc.properties["mod.author"],
            "license" to sc.properties["mod.license"],
            "sources" to sc.properties["mod.sources"],
            "fabric_loader_version" to sc.properties["deps.fabric_loader"],
            "minecraft_compat" to sc.properties["mod.mc_compat"],
            "java_version" to javaVersion.toString(),
        )
        inputs.properties(props)
        inputs.property("mixin_classes", mixinConfigs.toString())
        inputs.property("sodium_entrypoint", sodiumConfigEntrypoint.orEmpty())

        filesMatching(listOf("fabric.mod.json", "pack.mcmeta", "*.mixins.json")) { expand(props) }
        exclude { !it.isDirectory && it.name.endsWith(".mixins.json") && it.name !in mixinConfigs }

        for ((config, classes) in mixinConfigs) editJson(config) { put("client", classes) }
        editJson("fabric.mod.json") {
            put("mixins", mixinConfigs.keys.toList())
            if (sodiumConfigEntrypoint != null) {
                @Suppress("UNCHECKED_CAST")
                val entrypoints = (get("entrypoints") as Map<String, Any?>).toMutableMap()
                entrypoints["sodium:config_api_user"] = listOf(sodiumConfigEntrypoint)
                put("entrypoints", entrypoints)
            }
        }
    }

    withType<Jar>().configureEach {
        from(rootProject.file("LICENSE")) { rename { "${it}_$modName" } }
        manifest.attributes(
            "Specification-Title" to modName,
            "Specification-Vendor" to sc.properties["mod.author"],
            "Specification-Version" to modVersion,
            "Implementation-Title" to loader,
            "Implementation-Version" to modVersion,
            "Implementation-Vendor" to sc.properties["mod.author"],
            "Built-On-Minecraft" to minecraft,
        )
    }

    register<Copy>("collectJars") {
        group = "build"
        from(loomx.modJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.dir("libs/$modVersion"))
    }
}

val modrinthToken = providers.environmentVariable("MODRINTH_TOKEN")
val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN")

publishMods {
    file = loomx.modJar.flatMap { it.archiveFile }
    displayName = "$modName $modVersion"
    version = "$minecraft-$modVersion-$loader"
    changelog = providers.provider { changelogNotes(rootProject.file("CHANGELOG.md"), modVersion) }
    type = when {
        "alpha" in modVersion -> ALPHA
        "beta" in modVersion -> BETA
        else -> STABLE
    }
    modLoaders.add(loader)
    dryRun = providers.provider { modrinthToken.orNull.isNullOrBlank() || curseforgeToken.orNull.isNullOrBlank() }

    modrinth {
        accessToken = modrinthToken
        projectId = sc.properties["publish.modrinth_id"]
        minecraftVersions.addAll(mcReleases)
        requires("fabric-api")
    }

    curseforge {
        accessToken = curseforgeToken
        projectId = sc.properties["publish.curseforge_id"]
        minecraftVersions.addAll(mcReleases)
        javaVersions.add(JavaVersion.toVersion(javaVersion))
        client = true
        requires("fabric-api")
    }
}
