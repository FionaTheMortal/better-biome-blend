import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import me.modmuss50.mpp.ModPublishExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.file.RegularFile
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Copy
import org.gradle.jvm.tasks.Jar
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.maven
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.language.jvm.tasks.ProcessResources

class ModBuild(private val project: Project, val loader: String) {
    private val sc = project.extensions.getByType<StonecutterBuildExtension>()

    val minecraft: String = sc.current.version
    val id = sc.properties["mod.id"]
    val name = sc.properties["mod.name"]
    val version = sc.properties["mod.version"]
    val javaVersion: Int = sc.properties.getAs("java")
    val mcReleases = listProperty("mod", "mc_releases").ifEmpty { listOf(minecraft) }
    val sources = project.modSources(loader, listProperty("variants") + listProperty("sodium_variants"))

    init {
        project.version = version
        project.extensions.configure<BasePluginExtension> { archivesName.set("$id-$loader-$minecraft") }

        with(project.repositories) {
            exclusiveContent {
                forRepository { maven("https://maven.caffeinemc.net/releases") { name = "CaffeineMC" } }
                filter { includeGroup("net.caffeinemc") }
            }
            exclusiveContent {
                forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
                filter { includeGroup("maven.modrinth") }
            }
        }

        project.extensions.configure<JavaPluginExtension> {
            withSourcesJar()
            toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
        }

        val modName = name
        val modVersion = version
        val author = sc.properties["mod.author"]

        // NOTE: Remapped jars take the license and manifest from the jar they remap
        project.tasks.withType<Jar>().matching { it.name == "jar" || it.name == "sourcesJar" }.configureEach {
            from(project.rootProject.file("LICENSE")) { rename { "${it}_$modName" } }
            manifest.attributes(
                mapOf(
                    "Specification-Title" to modName,
                    "Specification-Vendor" to author,
                    "Specification-Version" to modVersion,
                    "Implementation-Title" to loader,
                    "Implementation-Version" to modVersion,
                    "Implementation-Vendor" to author,
                    "Built-On-Minecraft" to minecraft,
                )
            )
        }
    }

    fun listProperty(vararg path: String): List<String> =
        sc.properties.rawOrNull(*path)?.asList().orEmpty().map { it.toString() }

    fun expandResources(task: ProcessResources, metadataFile: String, loaderProps: Map<String, Any>) {
        val mixinConfigs = sources.mixinConfigs
        val props = mapOf(
            "mod_id" to id,
            "mod_name" to name,
            "version" to version,
            "description" to sc.properties["mod.description"],
            "mod_author" to sc.properties["mod.author"],
            "license" to sc.properties["mod.license"],
            "sources" to sc.properties["mod.sources"],
            "minecraft_compat" to sc.properties["mod.mc_compat"],
            "mixin_compat_level" to "JAVA_${minOf(javaVersion, 21)}",
        ) + loaderProps

        with(task) {
            inputs.properties(props)
            inputs.property("mixin_classes", mixinConfigs.toString())

            filesMatching(listOf(metadataFile, "pack.mcmeta", "*.mixins.json")) { expand(props) }
            exclude { !it.isDirectory && it.name.endsWith(".mixins.json") && it.name !in mixinConfigs }

            for ((config, classes) in mixinConfigs) editJson(config) { put("client", classes) }
        }
    }

    fun publish(jar: Provider<RegularFile>, vararg dependencies: String) {
        val modVersion = version
        val releaseName = "$minecraft-$modVersion-$loader"

        project.tasks.register<Copy>("collectJars") {
            group = "build"
            from(jar)
            into(project.rootProject.layout.buildDirectory.dir("libs/$modVersion"))
        }

        val modrinthToken = project.providers.environmentVariable("MODRINTH_TOKEN")
        val curseforgeToken = project.providers.environmentVariable("CURSEFORGE_TOKEN")

        project.pluginManager.apply("me.modmuss50.mod-publish-plugin")
        project.extensions.configure<ModPublishExtension> {
            file.set(jar)
            displayName.set(releaseName)
            version.set(releaseName)
            changelog.set(project.providers.provider { changelogNotes(project.rootProject.file("CHANGELOG.md"), modVersion) })
            type.set(
                when {
                    "alpha" in modVersion -> ALPHA
                    "beta" in modVersion -> BETA
                    else -> STABLE
                }
            )
            modLoaders.add(loader)
            dryRun.set(project.providers.provider { modrinthToken.orNull.isNullOrBlank() || curseforgeToken.orNull.isNullOrBlank() })

            modrinth {
                accessToken.set(modrinthToken)
                projectId.set(sc.properties["publish.modrinth_id"])
                minecraftVersions.addAll(mcReleases)
                requires(*dependencies)
            }

            curseforge {
                displayName.set(jar.map { it.asFile.name })
                accessToken.set(curseforgeToken)
                projectId.set(sc.properties["publish.curseforge_id"])
                minecraftVersions.addAll(mcReleases)
                javaVersions.add(JavaVersion.toVersion(javaVersion))
                client.set(true)
                requires(*dependencies)
            }
        }
    }
}

fun Project.modBuild(loader: String) = ModBuild(this, loader)
