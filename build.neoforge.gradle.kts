import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
    id("net.neoforged.moddev") version "2.0.148"
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

val loader = "neoforge"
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
        forRepository { maven("https://maven.caffeinemc.net/releases") { name = "CaffeineMC" } }
        filter { includeGroup("net.caffeinemc") }
    }
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    compileOnly(sc.properties["deps.sodium"])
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
            gameDirectory = rootProject.file("runs/$target")
        }
        register("server") {
            server()
            gameDirectory = rootProject.file("runs/$target-server")
        }
    }

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

java {
    withSourcesJar()
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
}

tasks {
    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
        usesService(StonecutterTaskMutexService.create(gradle, name))
    }

    processResources {
        val mixinConfigs = sources.mixinConfigs

        val props = mapOf(
            "mod_id" to modId,
            "mod_name" to modName,
            "version" to modVersion,
            "description" to sc.properties["mod.description"],
            "mod_author" to sc.properties["mod.author"],
            "license" to sc.properties["mod.license"],
            "neoforge_version" to sc.properties["deps.neoforge"],
            "neoforge_loader_version_range" to sc.properties["deps.neoforge_loader"],
            "minecraft_compat" to sc.properties["mod.mc_compat"],
        )
        inputs.properties(props)
        inputs.property("mixin_classes", mixinConfigs.toString())

        filesMatching(listOf("META-INF/neoforge.mods.toml", "pack.mcmeta", "*.mixins.json")) { expand(props) }
        exclude { !it.isDirectory && it.name.endsWith(".mixins.json") && it.name !in mixinConfigs }

        val mixinsMarker = "#[[mixins]]"
        val mixinsToml = mixinConfigs.keys.joinToString("\n\n") { "[[mixins]]\nconfig = \"$it\"" }
        filesMatching("META-INF/neoforge.mods.toml") { filter { if (it == mixinsMarker) mixinsToml else it } }
        for ((config, classes) in mixinConfigs) editJson(config) { put("client", classes) }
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
        from(jar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.dir("libs/$modVersion"))
    }
}

val modrinthToken = providers.environmentVariable("MODRINTH_TOKEN")
val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN")

publishMods {
    file = tasks.jar.flatMap { it.archiveFile }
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
    }

    curseforge {
        accessToken = curseforgeToken
        projectId = sc.properties["publish.curseforge_id"]
        minecraftVersions.addAll(mcReleases)
        javaVersions.add(JavaVersion.toVersion(javaVersion))
        client = true
    }
}
